
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class UdpServer {

    private static final int DEFAULT_PORT = 8080;

    private static final int BUFFER_SIZE = 8192;

    private static final int MAX_RESPONSE_SIZE = 16384;

    private final String encodedImage;

    // Cargar la imagen que enviara el servidor.
    public UdpServer() throws IOException {

        Path imagePath = Path.of(
                "img", "udp_image.jpg");

        byte[] imageBytes =
                Files.readAllBytes(imagePath);

        encodedImage = Base64.getEncoder()
                .encodeToString(imageBytes);

        System.out.println(
                "Imagen cargada: " + imagePath);

        System.out.println(
                "Tamano original: "
                + imageBytes.length + " bytes");

        System.out.println(
                "Tamano Base64: "
                + encodedImage.length()
                + " caracteres");

        if (encodedImage.length() + 1024
                > MAX_RESPONSE_SIZE) {

            throw new IOException(
                    "La imagen es demasiado grande para UDP");
        }
    }

    // Punto de entrada del servidor UDP.
    public static void main(String[] args)
            throws IOException {

        int port = args.length > 0
                ? Integer.parseInt(args[0])
                : DEFAULT_PORT;

        UdpServer server = new UdpServer();

        server.start(port);
    }

    // Iniciar el servidor y recibir datagramas.
    public void start(int port) throws IOException {

        try (DatagramSocket socket =
                new DatagramSocket(port)) {

            System.out.println(
                    "\n================================");

            System.out.println(
                    " SERVIDOR UDP - MOVIE QUIZ");

            System.out.println(
                    "================================");

            System.out.println("Puerto: " + port);

            System.out.println(
                    "Esperando datagramas...\n");

            while (true) {

                byte[] buffer =
                        new byte[BUFFER_SIZE];

                DatagramPacket request =
                        new DatagramPacket(
                                buffer, buffer.length);

                // Esperar un datagrama del cliente.
                socket.receive(request);

                String received = new String(
                        request.getData(),
                        request.getOffset(),
                        request.getLength(),
                        StandardCharsets.UTF_8);

                System.out.println(
                        "Cliente: "
                        + request.getAddress()
                        .getHostAddress()
                        + ":" + request.getPort());

                System.out.println(
                        "RECIBIDO: " + received);

                String response;

                try {

                    response = processMessage(received);

                } catch (JsonParseException
                         | IllegalArgumentException e) {

                    response = JsonProtocol.createError(
                            "INVALID_MESSAGE",
                            "Mensaje JSON invalido");
                }

                byte[] responseBytes =
                        response.getBytes(
                                StandardCharsets.UTF_8);

                if (responseBytes.length
                        > MAX_RESPONSE_SIZE) {

                    responseBytes =
                            JsonProtocol.createError(
                                "IMAGE_TOO_LARGE",
                                "Respuesta demasiado grande")
                            .getBytes(
                                StandardCharsets.UTF_8);
                }

                // Responder al mismo cliente.
                DatagramPacket reply =
                        new DatagramPacket(
                                responseBytes,
                                responseBytes.length,
                                request.getAddress(),
                                request.getPort());

                socket.send(reply);

                System.out.println(
                        "ENVIADO: "
                        + responseBytes.length
                        + " bytes");

                System.out.println(
                        "Esperando otro datagrama...\n");
            }
        }
    }

    // Procesar el mensaje JSON recibido.
    private String processMessage(String received) {

        JsonObject message =
                JsonProtocol.parseMessage(received);

        String type =
                JsonProtocol.getType(message);

        JsonObject payload =
                JsonProtocol.getPayload(message);

        if (!"hello".equals(type)) {

            return JsonProtocol.createError(
                    "INVALID_COMMAND",
                    "Comando no reconocido");
        }

        if (!payload.has("name")
                || !payload.get("name").isJsonPrimitive()
                || !payload.getAsJsonPrimitive("name")
                           .isString()) {

            return JsonProtocol.createError(
                    "INVALID_NAME",
                    "Debes enviar un nombre valido");
        }

        String name =
                payload.get("name")
                        .getAsString().trim();

        if (name.isBlank() || name.length() > 40) {

            return JsonProtocol.createError(
                    "INVALID_NAME",
                    "El nombre debe tener entre 1 y 40 caracteres");
        }

        JsonObject response = new JsonObject();

        response.addProperty("name", name);

        response.addProperty(
                "message",
                "Bienvenido a Movie Quiz UDP, " + name);

        response.addProperty("format", "jpg");

        response.addProperty("image", encodedImage);

        return JsonProtocol.createMessage(
                "image", response);
    }
}
