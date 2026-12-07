
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class TcpServer {

    private static final int DEFAULT_PORT = 8080;

    private final CharacterRepository repository;
    private final Leaderboard leaderboard;

    public TcpServer() throws IOException {

        repository = new CharacterRepository();
        leaderboard = new Leaderboard();
    }

    // Punto de entrada del servidor.
    public static void main(String[] args) {

        try {

            int port = args.length > 0
                    ? Integer.parseInt(args[0])
                    : DEFAULT_PORT;

            TcpServer server = new TcpServer();

            server.start(port);

        } catch (Exception e) {

            System.err.println(
                    "Error del servidor: " + e.getMessage());

                System.exit(1);
        }
    }

    // Iniciar el servidor y aceptar clientes.
    public void start(int port) throws IOException {

        try (ServerSocket serverSocket = new ServerSocket(port);
             ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            System.out.println(
                    "\n================================");
            System.out.println(" SERVIDOR TCP - MOVIE QUIZ");
            System.out.println("================================");
            System.out.println("Puerto: " + port);
            System.out.println("Esperando clientes...\n");

            while (true) {

                Socket client = serverSocket.accept();

                System.out.println(
                        "Cliente conectado: "
                        + client.getRemoteSocketAddress());

                executor.submit(
                        () -> handleClient(client));
            }
        }
    }

    // Gestionar la comunicacion con un cliente.
    private void handleClient(Socket client) {

        try (Socket socket = client;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8));
             BufferedWriter output = new BufferedWriter(
                     new OutputStreamWriter(
                             socket.getOutputStream(),
                             StandardCharsets.UTF_8))) {

            socket.setSoTimeout(250);

            String playerName = null;
            GameSession session = null;

            boolean resultSent = false;
            boolean connected = true;

            int lastSecond = -1;

            StringBuilder buffer = new StringBuilder();

            while (connected) {

                // Verificar el tiempo aunque el cliente
                // no envie ningun comando.
                if (session != null && !resultSent) {

                    if (session.isFinished()) {

                        finishGame(output, session);
                        resultSent = true;

                    } else {

                        int remaining =
                                session.getRemainingSeconds();

                        if (remaining != lastSecond) {

                            lastSecond = remaining;

                            JsonObject time = new JsonObject();

                            time.addProperty(
                                    "remainingSeconds",
                                    remaining);

                            send(output, "time", time);
                        }
                    }
                }

                String line;

                try {

                    int character = input.read();

                    if (character == -1) {
                        break;
                    }

                    if (character != '\n') {

                        if (character != '\r') {
                            buffer.append((char) character);
                        }

                        if (buffer.length() > 8192) {

                            sendError(output,
                                    "MESSAGE_TOO_LARGE",
                                    "Mensaje demasiado grande");

                            break;
                        }

                        continue;
                    }

                    line = buffer.toString();
                    buffer.setLength(0);

                } catch (SocketTimeoutException e) {

                    continue;
                }

                try {

                    JsonObject message =
                            JsonProtocol.parseMessage(line);

                    String type =
                            JsonProtocol.getType(message);

                    JsonObject payload =
                            JsonProtocol.getPayload(message);

                    System.out.println(
                            "RECIBIDO [" + type + "]: "
                            + line);

                    // Identificacion inicial.
                    if ("hello".equals(type)) {

                        if (playerName != null) {

                            sendError(output,
                                    "INVALID_STATE",
                                    "Jugador ya identificado");

                            continue;
                        }

                        String name =
                                requireString(payload, "name");

                        if (name.length() > 40) {

                            throw new IllegalArgumentException(
                                    "Nombre demasiado largo");
                        }

                        playerName = name;

                        JsonObject welcome = new JsonObject();

                        welcome.addProperty(
                                "name", playerName);

                        welcome.addProperty(
                                "message",
                                "Bienvenido a Movie Quiz, "
                                + playerName);

                        welcome.addProperty(
                                "duration",
                                GameSession.GAME_DURATION);

                        welcome.addProperty(
                                "requiredCorrect",
                                GameSession.REQUIRED_CORRECT);

                        send(output, "welcome", welcome);

                        sendLeaderboard(output);

                        continue;
                    }

                    if (playerName == null) {

                        sendError(output,
                                "NOT_IDENTIFIED",
                                "Debes identificarte primero");

                        continue;
                    }

                    switch (type) {

                        case "start" -> {

                            if (session != null) {

                                sendError(output,
                                        "INVALID_STATE",
                                        "Utiliza continue al finalizar");

                                continue;
                            }

                            session = new GameSession(
                                    playerName,
                                    repository.getCharacters());

                            session.start();

                            resultSent = false;
                            lastSecond = -1;

                            sendQuestion(output, session);

                            System.out.println(
                                    "Partida iniciada: "
                                    + playerName);
                        }

                        case "guess" -> {

                            if (!checkActive(output, session)) {
                                continue;
                            }

                            if (session.isCurrentSolved()) {

                                sendError(output,
                                        "ALREADY_SOLVED",
                                        "Utiliza next");

                                continue;
                            }

                            String answer =
                                    requireString(
                                            payload, "answer");

                            boolean correct =
                                    session.guess(answer);

                            JsonObject result =
                                    new JsonObject();

                            result.addProperty(
                                    "correct", correct);

                            result.addProperty(
                                    "score",
                                    session.getScore());

                            result.addProperty(
                                    "attempts",
                                    session.getAttempts());

                            result.addProperty(
                                    "correctAnswers",
                                    session.getCorrectAnswers());

                            result.addProperty(
                                    "message",
                                    correct
                                        ? "Respuesta correcta"
                                        : "Respuesta incorrecta");

                            send(output, "result", result);
                        }

                        case "more" -> {

                            if (!checkActive(output, session)) {
                                continue;
                            }

                            if (session.more()) {

                                sendQuestion(output, session);

                            } else {

                                sendError(output,
                                        "NO_MORE_HINTS",
                                        "No hay mas pistas disponibles");
                            }
                        }

                        case "next" -> {

                            if (!checkActive(output, session)) {
                                continue;
                            }

                            if (session.next()) {

                                sendQuestion(output, session);

                            } else {

                                sendError(output,
                                        "NO_MORE_CHARACTERS",
                                        "No hay otro personaje disponible");
                            }
                        }

                        case "continue" -> {

                            if (session == null
                                    || !resultSent) {

                                sendError(output,
                                        "INVALID_STATE",
                                        "La partida no ha terminado");

                                continue;
                            }

                            boolean again =
                                    requireBoolean(
                                            payload, "again");

                            if (again) {

                                session = new GameSession(
                                        playerName,
                                        repository.getCharacters());

                                session.start();

                                resultSent = false;
                                lastSecond = -1;

                                sendQuestion(output, session);

                            } else {

                                JsonObject bye =
                                        new JsonObject();

                                bye.addProperty(
                                        "message",
                                        "Gracias por jugar");

                                send(output, "bye", bye);

                                connected = false;
                            }
                        }

                        default -> sendError(output,
                                "INVALID_COMMAND",
                                "Comando no reconocido: "
                                + type);
                    }

                } catch (JsonParseException
                         | IllegalArgumentException e) {

                    sendError(output,
                            "INVALID_MESSAGE",
                            e.getMessage());
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Conexion finalizada: "
                    + e.getMessage());

        } finally {

            System.out.println(
                    "Cliente desconectado. "
                    + "Servidor disponible.");
        }
    }

    // Enviar la frase y la imagen del personaje.
    private void sendQuestion(
            BufferedWriter output,
            GameSession session) throws IOException {

        JsonObject payload = new JsonObject();

        payload.addProperty(
                "quote", session.getCurrentQuote());

        payload.addProperty(
                "hintNumber", session.getQuoteNumber());

        payload.addProperty("totalHints", 4);

        payload.addProperty(
                "score", session.getScore());

        payload.addProperty(
                "correctAnswers",
                session.getCorrectAnswers());

        payload.addProperty(
                "remainingSeconds",
                session.getRemainingSeconds());

        payload.addProperty(
                "image",
                encodeImage(
                    session.getCurrentCharacter().getImage()));

        send(output, "question", payload);
    }

    // Finalizar la partida y guardar la puntuacion.
    private void finishGame(
            BufferedWriter output,
            GameSession session) throws IOException {

        boolean won = session.isWon();

        JsonObject payload = new JsonObject();

        payload.addProperty("won", won);

        payload.addProperty(
                "score", session.getScore());

        payload.addProperty(
                "correctAnswers",
                session.getCorrectAnswers());

        payload.addProperty(
                "message",
                won
                    ? "Felicitaciones! Has ganado."
                    : "Tiempo agotado. Has perdido.");

        payload.addProperty(
                "image",
                encodeImage(won
                    ? "img/victory.png"
                    : "img/defeat.png"));

        try {

            leaderboard.addResult(
                    session.getPlayerName(),
                    session.getScore(),
                    session.getCorrectAnswers(),
                    won);

        } catch (IOException e) {

            System.err.println(
                    "Error al guardar el marcador: "
                    + e.getMessage());

            sendError(output,
                    "STORAGE_ERROR",
                    "No se pudo guardar el resultado");
        }

        send(output, "game_over", payload);

        sendLeaderboard(output);

        JsonObject again = new JsonObject();

        again.addProperty(
                "message",
                "Deseas jugar otra partida?");

        send(output, "play_again", again);

        System.out.println(
                "Partida finalizada: "
                + session.getPlayerName()
                + " | "
                + (won ? "Victoria" : "Derrota")
                + " | Puntos: "
                + session.getScore());
    }

    // Enviar el marcador al cliente.
    private void sendLeaderboard(
            BufferedWriter output) throws IOException {

        JsonObject payload = new JsonObject();

        payload.add(
                "entries", leaderboard.toJson());

        send(output, "leaderboard", payload);
    }

    // Verificar si hay una partida activa.
    private boolean checkActive(
            BufferedWriter output,
            GameSession session) throws IOException {

        if (session == null || !session.isActive()) {

            sendError(output,
                    "NO_ACTIVE_GAME",
                    "No hay una partida activa");

            return false;
        }

        return true;
    }

    // Validar un campo de texto obligatorio.
    private String requireString(
            JsonObject payload, String field) {

        if (!payload.has(field)
                || !payload.get(field).isJsonPrimitive()
                || !payload.getAsJsonPrimitive(field).isString()
                || payload.get(field).getAsString().isBlank()) {

            throw new IllegalArgumentException(
                    "Campo invalido: " + field);
        }

        return payload.get(field).getAsString().trim();
    }

    // Validar un campo booleano obligatorio.
    private boolean requireBoolean(
            JsonObject payload, String field) {

        if (!payload.has(field)
                || !payload.get(field).isJsonPrimitive()
                || !payload.getAsJsonPrimitive(field).isBoolean()) {

            throw new IllegalArgumentException(
                    "Campo booleano invalido: " + field);
        }

        return payload.get(field).getAsBoolean();
    }

    // Convertir una imagen a Base64.
    private String encodeImage(String path)
            throws IOException {

        byte[] bytes =
                Files.readAllBytes(Path.of(path));

        return Base64.getEncoder()
                .encodeToString(bytes);
    }

    // Enviar un mensaje JSON terminado en salto de linea.
    private void send(
            BufferedWriter output,
            String type,
            JsonObject payload) throws IOException {

        output.write(
                JsonProtocol.createMessage(type, payload));

        output.newLine();
        output.flush();

        // Evitar mostrar cadenas Base64 en la terminal.
        if (!"time".equals(type)) {

            JsonObject log = payload.deepCopy();

            if (log.has("image")) {

                log.addProperty(
                        "image", "[Imagen Base64]");
            }

            System.out.println(
                    "ENVIADO [" + type + "]: "
                    + JsonProtocol.createMessage(type, log));
        }
    }

    // Enviar errores utilizando el protocolo JSON.
    private void sendError(
            BufferedWriter output,
            String code,
            String message) throws IOException {

        output.write(
                JsonProtocol.createError(code, message));

        output.newLine();
        output.flush();

        System.out.println(
                "ERROR [" + code + "]: " + message);
    }
}
