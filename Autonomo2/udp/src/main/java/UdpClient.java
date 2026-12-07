
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.net.PortUnreachableException;

public class UdpClient {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;

    private static final int BUFFER_SIZE = 16384;
    private static final int TIMEOUT = 5000;

    private final String host;
    private final int port;

    public UdpClient(String host, int port) {

        this.host = host;
        this.port = port;
    }

    // Enviar el nombre al servidor.
    public JsonObject requestImage(String name)
            throws IOException {

        if (name == null
                || name.isBlank()
                || name.trim().length() > 40) {

            throw new IllegalArgumentException(
                    "Ingresa un nombre valido");
        }

        JsonObject payload = new JsonObject();

        payload.addProperty("name", name.trim());

        String request = JsonProtocol.createMessage(
                "hello", payload);

        return sendRequest(request);
    }

    // Enviar un datagrama y recibir la respuesta.
    public JsonObject sendRequest(String request)
            throws IOException {

        InetAddress address =
                InetAddress.getByName(host);

        byte[] requestBytes =
                request.getBytes(StandardCharsets.UTF_8);

        if (requestBytes.length > 8192) {
            throw new IOException(
                    "Solicitud demasiado grande");
        }

        try (DatagramSocket socket =
                new DatagramSocket()) {

            socket.connect(address, port);

            socket.setSoTimeout(TIMEOUT);

            DatagramPacket packet =
                    new DatagramPacket(
                            requestBytes,
                            requestBytes.length,
                            address,
                            port);

            socket.send(packet);

            System.out.println(
                    "ENVIADO: " + request);

            System.out.println(
                    "Bytes enviados: "
                    + requestBytes.length);

            byte[] buffer = new byte[BUFFER_SIZE];

            DatagramPacket response =
                    new DatagramPacket(
                            buffer,
                            buffer.length);

            try {

                socket.receive(response);

            } catch (PortUnreachableException e) {


                throw new IOException(

                    "Servidor UDP no disponible. Verifica que esté ejecutándose.",
                    e);

            } catch (SocketTimeoutException e) {

                throw new IOException(
                    "El servidor no respondió en 5 segundos.",
                    e);
            }

            String received = new String(
                    response.getData(),
                    response.getOffset(),
                    response.getLength(),
                    StandardCharsets.UTF_8);

            System.out.println(
                    "Bytes recibidos: "
                    + response.getLength());

            JsonObject message =
                    JsonProtocol.parseMessage(received);

            printMessage(message);

            return message;
        }
    }

    // Mostrar el JSON sin imprimir toda la imagen.
    private void printMessage(JsonObject message) {

        JsonObject copy = message.deepCopy();

        JsonObject payload =
                JsonProtocol.getPayload(copy);

        if (payload.has("image")) {

            String image = payload
                    .get("image").getAsString();

            payload.addProperty(
                    "image",
                    "[Base64: "
                    + image.length()
                    + " caracteres]");
        }

        System.out.println("RECIBIDO: " + copy);
    }

    // Punto de entrada del cliente.
    public static void main(String[] args) {

        String host = args.length > 0
                ? args[0]
                : DEFAULT_HOST;

        int port = args.length > 1
                ? Integer.parseInt(args[1])
                : DEFAULT_PORT;

        UdpClientGui.launch(host, port);
    }
}
