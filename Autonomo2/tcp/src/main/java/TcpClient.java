
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class TcpClient implements AutoCloseable {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    private Socket socket;
    private BufferedReader input;
    private BufferedWriter output;
    private Thread receiverThread;

    private final AtomicBoolean connected =
            new AtomicBoolean(false);

    private final Consumer<JsonObject> messageListener;
    private final Consumer<String> statusListener;

    // Constructor del cliente.
    public TcpClient(
            Consumer<JsonObject> messageListener,
            Consumer<String> statusListener) {

        this.messageListener = messageListener;
        this.statusListener = statusListener;
    }

    // Establecer conexion con el servidor TCP.
    public synchronized void connect(
            String host, int port) throws IOException {

        if (connected.get()) {
            throw new IllegalStateException(
                    "El cliente ya esta conectado");
        }

        Socket newSocket = new Socket();

        try {

            newSocket.connect(
                    new InetSocketAddress(host, port),
                    5000);

            socket = newSocket;

            input = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8));

            output = new BufferedWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8));

            connected.set(true);

            statusListener.accept(
                    "Conectado a " + host + ":" + port);

            receiverThread = new Thread(
                    this::receiveMessages,
                    "tcp-receiver");

            receiverThread.setDaemon(true);
            receiverThread.start();

        } catch (IOException e) {

            connected.set(false);
            newSocket.close();
            throw e;
        }
    }

    // Recibir mensajes sin bloquear la interfaz.
    private void receiveMessages() {

        try {

            String line;

            while (connected.get()
                    && (line = input.readLine()) != null) {

                JsonObject message;

                try {

                    message =
                            JsonProtocol.parseMessage(line);

                } catch (RuntimeException e) {

                    statusListener.accept(
                            "Mensaje invalido recibido: "
                            + e.getMessage());

                    continue;
                }

                messageListener.accept(message);

                if ("bye".equals(
                        JsonProtocol.getType(message))) {

                    break;
                }
            }

        } catch (IOException e) {

            if (connected.get()) {

                statusListener.accept(
                        "Error de comunicacion: "
                        + e.getMessage());
            }

        } finally {

            close();
        }
    }

    // Enviar un mensaje JSON al servidor.
    public synchronized void send(
            String type,
            JsonObject payload) throws IOException {

        sendRaw(
                JsonProtocol.createMessage(type, payload));
    }

    // Enviar un comando sin contenido adicional.
    public void send(String type) throws IOException {

        send(type, new JsonObject());
    }

    // Enviar datos directamente para pruebas.
    public synchronized void sendRaw(
            String message) throws IOException {

        if (!connected.get()) {

            throw new IOException(
                    "No hay conexion con el servidor");
        }

        output.write(message);
        output.newLine();
        output.flush();
    }

    // Identificar al jugador.
    public void hello(String name) throws IOException {

        JsonObject payload = new JsonObject();

        payload.addProperty("name", name);

        send("hello", payload);
    }

    // Iniciar una partida.
    public void startGame() throws IOException {

        send("start");
    }

    // Enviar un intento de respuesta.
    public void guess(String answer) throws IOException {

        JsonObject payload = new JsonObject();

        payload.addProperty("answer", answer);

        send("guess", payload);
    }

    // Solicitar otra pista.
    public void more() throws IOException {

        send("more");
    }

    // Solicitar otro personaje.
    public void next() throws IOException {

        send("next");
    }

    // Decidir si se inicia otra partida.
    public void playAgain(boolean again)
            throws IOException {

        JsonObject payload = new JsonObject();

        payload.addProperty("again", again);

        send("continue", payload);
    }

    public boolean isConnected() {

        return connected.get();
    }

    // Cerrar la conexion.
    @Override
    public synchronized void close() {

        boolean wasConnected =
                connected.getAndSet(false);

        if (socket != null) {

            try {

                socket.close();

            } catch (IOException e) {

                statusListener.accept(
                        "Error al cerrar el socket");
            }
        }

        if (wasConnected) {

            statusListener.accept(
                    "Conexion cerrada");
        }
    }

    // Mostrar mensajes recibidos durante las pruebas.
    private static void printMessage(
            JsonObject message) {

        String type =
                JsonProtocol.getType(message);

        if ("time".equals(type)) {
            return;
        }

        JsonObject copy = message.deepCopy();

        JsonObject payload =
                JsonProtocol.getPayload(copy);

        if (payload.has("image")) {

            String image =
                    payload.get("image").getAsString();

            payload.addProperty(
                    "image",
                    "[Base64: "
                    + image.length()
                    + " caracteres]");
        }

        System.out.println("\nRECIBIDO: " + copy);
    }

    // Cliente de consola para pruebas iniciales.
    public static void main(String[] args) {

        String host = args.length > 0
                ? args[0]
                : DEFAULT_HOST;

        int port = args.length > 1
                ? Integer.parseInt(args[1])
                : DEFAULT_PORT;

        try (TcpClient client = new TcpClient(
                TcpClient::printMessage,
                System.out::println);

             Scanner scanner = new Scanner(
                     System.in, StandardCharsets.UTF_8)) {

            client.connect(host, port);

            System.out.println(
                    "\n=== CLIENTE TCP - MOVIE QUIZ ===");

            System.out.println("Comandos disponibles:");
            System.out.println("hello Nombre");
            System.out.println("start");
            System.out.println("guess Personaje");
            System.out.println("more");
            System.out.println("next");
            System.out.println("yes");
            System.out.println("no");
            System.out.println("raw Mensaje");
            System.out.println("exit");

            while (client.isConnected()
                    && scanner.hasNextLine()) {

                String command =
                        scanner.nextLine().trim();

                if ("exit".equals(command)) {
                    break;
                }

                if (command.isBlank()) {
                    continue;
                }

                String[] parts =
                        command.split("\\s+", 2);

                String value = parts.length > 1
                        ? parts[1]
                        : "";

                switch (parts[0]) {

                    case "hello" -> client.hello(value);

                    case "start" -> client.startGame();

                    case "guess" -> client.guess(value);

                    case "more" -> client.more();

                    case "next" -> client.next();

                    case "yes" -> client.playAgain(true);

                    case "no" -> client.playAgain(false);

                    case "raw" -> client.sendRaw(value);

                    default -> client.send(parts[0]);
                }
            }

        } catch (Exception e) {

            System.err.println(
                    "Error del cliente: "
                    + e.getMessage());
        }
    }
}
