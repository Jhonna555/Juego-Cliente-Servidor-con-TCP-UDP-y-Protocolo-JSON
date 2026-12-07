
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

public class UdpClientGui extends JFrame {

    private static final Color BACKGROUND =
            new Color(24, 24, 24);

    private static final Color GOLD =
            new Color(235, 180, 70);

    private static final Color WHITE =
            new Color(240, 240, 240);

    private final UdpClient client;

    private final JTextField nameField;
    private final JButton sendButton;

    private final JLabel imageLabel;
    private final JLabel messageLabel;
    private final JLabel statusLabel;

    public UdpClientGui(String host, int port) {

        client = new UdpClient(host, port);

        setTitle("Movie Quiz - UDP");

        setSize(620, 540);

        setMinimumSize(new Dimension(520, 480));

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel root = new JPanel(
                new BorderLayout(12, 12));

        root.setBackground(BACKGROUND);

        root.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        setContentPane(root);

        // Encabezado.
        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(
                new BoxLayout(
                        header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("MOVIE QUIZ - UDP");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        title.setForeground(GOLD);

        title.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel serverLabel = new JLabel(
                "Servidor: " + host + ":" + port);

        serverLabel.setForeground(WHITE);

        serverLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        header.add(title);

        header.add(Box.createVerticalStrut(8));

        header.add(serverLabel);

        header.add(Box.createVerticalStrut(15));

        // Formulario del jugador.
        JPanel form = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        form.setOpaque(false);

        JLabel nameLabel =
                new JLabel("Jugador:");

        nameLabel.setForeground(WHITE);

        nameField = new JTextField(18);

        sendButton = new JButton("Enviar nombre");

        sendButton.setBackground(GOLD);
        sendButton.setForeground(Color.BLACK);

        form.add(nameLabel);
        form.add(nameField);
        form.add(sendButton);

        header.add(form);

        root.add(header, BorderLayout.NORTH);

        // Panel de imagen.
        JPanel center = new JPanel(
                new BorderLayout(8, 8));

        center.setBackground(
                new Color(35, 35, 35));

        imageLabel = new JLabel(
                "Esperando imagen del servidor",
                SwingConstants.CENTER);

        imageLabel.setForeground(WHITE);

        center.add(
                imageLabel, BorderLayout.CENTER);

        messageLabel = new JLabel(
                "Ingresa tu nombre para comenzar",
                SwingConstants.CENTER);

        messageLabel.setForeground(GOLD);

        messageLabel.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        center.add(
                messageLabel, BorderLayout.SOUTH);

        root.add(center, BorderLayout.CENTER);

        // Estado de la comunicacion.
        JPanel footer = new JPanel();

        footer.setOpaque(false);

        footer.setLayout(
                new BoxLayout(
                        footer, BoxLayout.Y_AXIS));

        statusLabel = new JLabel(
                "Estado: Listo para enviar");

        statusLabel.setForeground(WHITE);

        statusLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel protocolLabel = new JLabel(
                "Protocolo: UDP + JSON + Base64");

        protocolLabel.setForeground(
                Color.LIGHT_GRAY);

        protocolLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        footer.add(statusLabel);

        footer.add(Box.createVerticalStrut(8));

        footer.add(protocolLabel);

        root.add(footer, BorderLayout.SOUTH);

        // Eventos.
        sendButton.addActionListener(
                e -> requestImage());

        nameField.addActionListener(
                e -> requestImage());
    }

    // Solicitar imagen sin bloquear la interfaz.
    private void requestImage() {

        String name = nameField.getText().trim();

        if (name.isBlank() || name.length() > 40) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa un nombre de 1 a 40 caracteres.",
                    "Nombre invalido",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        sendButton.setEnabled(false);
        nameField.setEnabled(false);

        statusLabel.setForeground(GOLD);

        statusLabel.setText(
                "Estado: Esperando respuesta...");

        imageLabel.setIcon(null);

        imageLabel.setText(
                "Esperando imagen del servidor");

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                    throws Exception {

                return client.requestImage(name);
            }

            @Override
            protected void done() {

                try {

                    showResponse(get());

                } catch (Exception e) {

                    Throwable cause = e.getCause() != null
                            ? e.getCause()
                            : e;

                    statusLabel.setForeground(
                            Color.RED);

                    String errorMessage = cause.getMessage();

                        if (errorMessage == null || errorMessage.isBlank()) {
                                errorMessage = "No se pudo comunicar con el servidor UDP.";
                                }

                                statusLabel.setText(
                                        "Error: " + errorMessage);

                                messageLabel.setText(
                                        "Verifica la disponibilidad del servidor");

                } finally {

                    sendButton.setEnabled(true);
                    nameField.setEnabled(true);
                }
            }

        }.execute();
    }

    // Procesar la respuesta del servidor.
    private void showResponse(JsonObject message)
            throws IOException {

        String type =
                JsonProtocol.getType(message);

        JsonObject payload =
                JsonProtocol.getPayload(message);

        if ("error".equals(type)) {

            statusLabel.setForeground(Color.RED);

            statusLabel.setText(
                    "Error: "
                    + payload.get("message")
                            .getAsString());

            return;
        }

        if (!"image".equals(type)) {

            throw new IOException(
                    "Respuesta desconocida");
        }

        String base64 =
                payload.get("image").getAsString();

        byte[] bytes =
                Base64.getDecoder().decode(base64);

        BufferedImage image = ImageIO.read(
                new ByteArrayInputStream(bytes));

        if (image == null) {

            throw new IOException(
                    "Imagen recibida no valida");
        }

        double scale = Math.min(
                230.0 / image.getWidth(),
                230.0 / image.getHeight());

        int width = Math.max(
                1, (int) (image.getWidth() * scale));

        int height = Math.max(
                1, (int) (image.getHeight() * scale));

        Image scaledImage = image.getScaledInstance(
                width, height, Image.SCALE_SMOOTH);

        imageLabel.setText("");

        imageLabel.setIcon(
                new ImageIcon(scaledImage));

        messageLabel.setText(
                payload.get("message").getAsString());

        statusLabel.setForeground(
                new Color(100, 220, 140));

        statusLabel.setText(
                "Imagen recibida: "
                + bytes.length + " bytes");
    }

    // Iniciar la interfaz grafica.
    public static void launch(String host, int port) {

        SwingUtilities.invokeLater(() -> {

            UdpClientGui gui =
                    new UdpClientGui(host, port);

            gui.setVisible(true);
        });
    }
}
