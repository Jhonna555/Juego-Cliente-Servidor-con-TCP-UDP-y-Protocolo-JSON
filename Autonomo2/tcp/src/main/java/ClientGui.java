
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class ClientGui extends JFrame {

    private static final Color BACKGROUND =
            new Color(24, 24, 24);

    private static final Color GOLD =
            new Color(235, 180, 70);

    private static final Color WHITE =
            new Color(240, 240, 240);

    private final String host;
    private final int port;

    private TcpClient client;

    private JTextField nameField;
    private JTextField answerField;

    private JLabel statusLabel;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JLabel correctLabel;
    private JLabel quoteLabel;
    private JLabel hintLabel;

    private JButton connectButton;
    private JButton startButton;
    private JButton guessButton;
    private JButton moreButton;
    private JButton nextButton;

    private PicturePanel picturePanel;
    private OutputPanel outputPanel;

    private DefaultTableModel leaderboardModel;

    private boolean gameActive;
    private boolean questionSolved;

    public ClientGui(String host, int port) {

        this.host = host;
        this.port = port;

        setTitle("Movie Quiz - Adivina el personaje");

        setSize(950, 800);
        setMinimumSize(new Dimension(780, 650));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        buildInterface();

        setGameControls(false);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {

                if (client != null) {
                    client.close();
                }
            }
        });
    }

    // Construir la interfaz principal.
    private void buildInterface() {

        JPanel root = new JPanel(
                new BorderLayout(12, 12));

        root.setBackground(BACKGROUND);

        root.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15));

        setContentPane(root);

        // Encabezado.
        JPanel header = new JPanel(
                new BorderLayout(8, 8));

        header.setOpaque(false);

        JLabel title = new JLabel("MOVIE QUIZ");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 30));

        title.setForeground(GOLD);

        header.add(title, BorderLayout.NORTH);

        JPanel connection = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        connection.setOpaque(false);

        JLabel nameLabel = new JLabel("Jugador:");

        nameLabel.setForeground(WHITE);

        nameField = new JTextField(15);

        connectButton = new JButton("Conectar");

        startButton = new JButton("Iniciar partida");

        startButton.setEnabled(false);

        statusLabel = new JLabel("Desconectado");

        statusLabel.setForeground(Color.LIGHT_GRAY);

        connection.add(nameLabel);
        connection.add(nameField);
        connection.add(connectButton);
        connection.add(startButton);
        connection.add(statusLabel);

        header.add(connection, BorderLayout.CENTER);

        JPanel stats = new JPanel(
                new GridLayout(1, 3, 10, 10));

        stats.setOpaque(false);

        timerLabel = createStat("Tiempo: 60 s");
        scoreLabel = createStat("Puntos: 0");
        correctLabel = createStat("Aciertos: 0/3");

        stats.add(timerLabel);
        stats.add(scoreLabel);
        stats.add(correctLabel);

        header.add(stats, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);

        // Zona central del juego.
        JPanel gamePanel = new JPanel(
                new BorderLayout(8, 8));

        gamePanel.setOpaque(false);

        picturePanel = new PicturePanel();

        gamePanel.add(
                picturePanel, BorderLayout.CENTER);

        JPanel questionPanel = new JPanel();

        questionPanel.setOpaque(false);

        questionPanel.setLayout(
                new BoxLayout(
                        questionPanel, BoxLayout.Y_AXIS));

        quoteLabel = new JLabel(
                "Conectate para comenzar.",
                SwingConstants.CENTER);

        quoteLabel.setForeground(GOLD);

        quoteLabel.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        quoteLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        hintLabel = new JLabel("Pista: -");

        hintLabel.setForeground(WHITE);

        hintLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        questionPanel.add(quoteLabel);

        questionPanel.add(
                Box.createVerticalStrut(8));

        questionPanel.add(hintLabel);

        JPanel answers = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        answers.setOpaque(false);

        answerField = new JTextField(22);

        guessButton = new JButton("Adivinar");
        moreButton = new JButton("Otra pista");
        nextButton = new JButton("Siguiente");

        answers.add(answerField);
        answers.add(guessButton);
        answers.add(moreButton);
        answers.add(nextButton);

        questionPanel.add(answers);

        gamePanel.add(
                questionPanel, BorderLayout.SOUTH);

        root.add(gamePanel, BorderLayout.CENTER);

        // Marcador y eventos.
        JPanel bottom = new JPanel(
                new BorderLayout(8, 8));

        bottom.setOpaque(false);

        leaderboardModel = new DefaultTableModel(
                new String[]{
                    "Posicion",
                    "Jugador",
                    "Puntos",
                    "Aciertos",
                    "Resultado"
                }, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        JTable leaderboardTable =
                new JTable(leaderboardModel);

        leaderboardTable.setRowHeight(23);

        JScrollPane leaderboardScroll =
                new JScrollPane(leaderboardTable);

        leaderboardScroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Leaderboard - Mejores puntuaciones"));

        leaderboardScroll.setPreferredSize(
                new Dimension(600, 130));

        bottom.add(
                leaderboardScroll, BorderLayout.NORTH);

        outputPanel = new OutputPanel();

        bottom.add(outputPanel, BorderLayout.CENTER);

        root.add(bottom, BorderLayout.SOUTH);

        // Eventos de los botones.
        connectButton.addActionListener(
                e -> connectToServer());

        startButton.addActionListener(e -> {

            startButton.setEnabled(false);

            executeCommand(
                    () -> client.startGame());
        });

        guessButton.addActionListener(
                e -> sendGuess());

        answerField.addActionListener(
                e -> sendGuess());

        moreButton.addActionListener(e ->
                executeCommand(() -> client.more()));

        nextButton.addActionListener(e ->
                executeCommand(() -> client.next()));
    }

    private JLabel createStat(String text) {

        JLabel label = new JLabel(
                text, SwingConstants.CENTER);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        label.setForeground(GOLD);

        label.setOpaque(true);

        label.setBackground(
                new Color(40, 40, 40));

        label.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 8, 12, 8));

        return label;
    }

    // Conectar sin bloquear la interfaz grafica.
    private void connectToServer() {

        String name = nameField.getText().trim();

        if (name.isBlank() || name.length() > 40) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa un nombre de 1 a 40 caracteres.",
                    "Nombre invalido",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        connectButton.setEnabled(false);
        nameField.setEnabled(false);

        statusLabel.setText("Conectando...");

        client = new TcpClient(

                message -> SwingUtilities.invokeLater(
                        () -> handleMessage(message)),

                status -> SwingUtilities.invokeLater(
                        () -> handleStatus(status))
        );

        TcpClient connection = client;

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground()
                    throws Exception {

                connection.connect(host, port);
                connection.hello(name);

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                } catch (Exception e) {

                    connection.close();

                    statusLabel.setText(
                            "Error de conexion");

                    outputPanel.appendMessage(
                            "No se pudo conectar al servidor.");

                    connectButton.setEnabled(true);
                    nameField.setEnabled(true);
                }
            }

        }.execute();
    }

    // Procesar los mensajes recibidos.
    private void handleMessage(JsonObject message) {

        String type =
                JsonProtocol.getType(message);

        JsonObject payload =
                JsonProtocol.getPayload(message);

        try {

            switch (type) {

                case "welcome" -> {

                    outputPanel.appendMessage(
                            payload.get("message")
                                    .getAsString());

                    startButton.setEnabled(true);

                    quoteLabel.setText(
                            "Presiona Iniciar partida");
                }

                case "question" -> {

                    picturePanel.setImage(
                            payload.get("image")
                                    .getAsString());

                    String quote =
                            payload.get("quote")
                                    .getAsString();

                    quoteLabel.setText(
                            "<html><div style='text-align:center;'>"
                            + escapeHtml(quote)
                            + "</div></html>");

                    hintLabel.setText(
                            "Pista "
                            + payload.get("hintNumber")
                                    .getAsInt()
                            + " de "
                            + payload.get("totalHints")
                                    .getAsInt());

                    updateScore(payload);

                    updateTimer(
                            payload.get("remainingSeconds")
                                    .getAsInt());

                    gameActive = true;
                    questionSolved = false;

                    setGameControls(true);

                    startButton.setEnabled(false);

                    answerField.setText("");
                    answerField.requestFocusInWindow();
                }

                case "result" -> {

                    boolean correct =
                            payload.get("correct")
                                    .getAsBoolean();

                    updateScore(payload);

                    outputPanel.appendMessage(
                            payload.get("message")
                                    .getAsString()
                            + " | Intentos: "
                            + payload.get("attempts")
                                    .getAsInt());

                    if (correct) {

                        questionSolved = true;

                        guessButton.setEnabled(false);
                        moreButton.setEnabled(false);
                        answerField.setEnabled(false);

                        hintLabel.setText(
                                "Correcto. Presiona Siguiente.");
                    }

                    answerField.setText("");
                }

                case "time" -> {

                    updateTimer(
                            payload.get("remainingSeconds")
                                    .getAsInt());
                }

                case "leaderboard" -> {

                    updateLeaderboard(payload);
                }

                case "game_over" -> {

                    gameActive = false;

                    setGameControls(false);

                    updateScore(payload);

                    picturePanel.setImage(
                            payload.get("image")
                                    .getAsString());

                    boolean won =
                            payload.get("won")
                                    .getAsBoolean();

                    quoteLabel.setText(
                            won ? "VICTORIA!" : "DERROTA");

                    hintLabel.setText(
                            payload.get("message")
                                    .getAsString());

                    if (!won) {
                        updateTimer(0);
                    }

                    outputPanel.appendMessage(
                            payload.get("message")
                                    .getAsString());
                }

                case "play_again" -> {

                    int option = JOptionPane.showOptionDialog(

                        this,
                        "¿Deseas jugar otra partida?",
                        "Partida finalizada",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        new String[]{"Sí", "No"},
                        "Sí");

                    boolean again =
                            option == JOptionPane.YES_OPTION;

                    executeCommand(
                            () -> client.playAgain(again));
                }

                case "error" -> {

                    outputPanel.appendMessage(
                            "Error ["
                            + payload.get("code")
                                    .getAsString()
                            + "]: "
                            + payload.get("message")
                                    .getAsString());
                }

                case "bye" -> {

                    outputPanel.appendMessage(
                            payload.get("message")
                                    .getAsString());

                    gameActive = false;

                    setGameControls(false);
                    startButton.setEnabled(false);

                    statusLabel.setText(
                            "Partida finalizada");
                }

                default -> {

                    outputPanel.appendMessage(
                            "Mensaje recibido: " + type);
                }
            }

        } catch (Exception e) {

            outputPanel.appendMessage(
                    "Error al procesar mensaje: "
                    + e.getMessage());
        }
    }

    private void handleStatus(String status) {

        statusLabel.setText(status);

        outputPanel.appendMessage(status);

        if ("Conexion cerrada".equals(status)) {

            gameActive = false;

            setGameControls(false);

            startButton.setEnabled(false);

            connectButton.setEnabled(true);
            nameField.setEnabled(true);
        }
    }

    // Enviar el intento de respuesta.
    private void sendGuess() {

        if (!gameActive || questionSolved) {
            return;
        }

        String answer = answerField.getText().trim();

        if (answer.isBlank()) {

            outputPanel.appendMessage(
                    "Escribe el nombre del personaje.");

            return;
        }

        executeCommand(
                () -> client.guess(answer));
    }

    // Actualizar puntuacion y aciertos.
    private void updateScore(JsonObject payload) {

        scoreLabel.setText(
                "Puntos: "
                + payload.get("score").getAsInt());

        correctLabel.setText(
                "Aciertos: "
                + payload.get("correctAnswers").getAsInt()
                + "/3");
    }

    // Actualizar el temporizador.
    private void updateTimer(int remaining) {

        timerLabel.setText(
                String.format(
                        "Tiempo: %02d:%02d",
                        remaining / 60,
                        remaining % 60));

        timerLabel.setForeground(
                remaining <= 10
                        ? Color.RED
                        : GOLD);
    }

    // Actualizar la tabla de posiciones.
    private void updateLeaderboard(JsonObject payload) {

        leaderboardModel.setRowCount(0);

        int position = 1;

        for (JsonElement element :
                payload.getAsJsonArray("entries")) {

            JsonObject entry =
                    element.getAsJsonObject();

            leaderboardModel.addRow(
                    new Object[]{
                        position++,
                        entry.get("name").getAsString(),
                        entry.get("score").getAsInt(),
                        entry.get("correctAnswers").getAsInt(),
                        entry.get("won").getAsBoolean()
                                ? "Victoria"
                                : "Derrota"
                    });
        }
    }

    // Habilitar o deshabilitar controles del juego.
    private void setGameControls(boolean enabled) {

        answerField.setEnabled(enabled);
        guessButton.setEnabled(enabled);
        moreButton.setEnabled(enabled);
        nextButton.setEnabled(enabled);
    }

    // Ejecutar comandos y controlar errores de red.
    private void executeCommand(NetworkCommand command) {

        try {

            if (client == null || !client.isConnected()) {

                throw new IOException(
                        "No hay conexion con el servidor");
            }

            command.execute();

        } catch (IOException e) {

            outputPanel.appendMessage(
                    "Error de comunicacion: "
                    + e.getMessage());
        }
    }

    private static String escapeHtml(String text) {

        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @FunctionalInterface
    private interface NetworkCommand {

        void execute() throws IOException;
    }

    // Punto de entrada de la interfaz grafica.
    public static void main(String[] args) {

        String host = args.length > 0
                ? args[0]
                : "localhost";

        int port = args.length > 1
                ? Integer.parseInt(args[1])
                : 8080;

        SwingUtilities.invokeLater(() -> {

            ClientGui gui =
                    new ClientGui(host, port);

            gui.setVisible(true);
        });
    }
}
