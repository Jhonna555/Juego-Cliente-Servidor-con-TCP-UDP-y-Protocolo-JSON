
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class OutputPanel extends JPanel {

    private final JTextArea output;

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public OutputPanel() {

        setLayout(new BorderLayout());

        setBorder(
                BorderFactory.createTitledBorder(
                        "Eventos del juego"));

        output = new JTextArea();

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        output.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        output.setBackground(
                new Color(30, 30, 30));

        output.setForeground(
                new Color(120, 220, 150));

        JScrollPane scroll =
                new JScrollPane(output);

        scroll.setPreferredSize(
                new Dimension(300, 110));

        add(scroll, BorderLayout.CENTER);
    }

    public void appendMessage(String message) {

        String time =
                LocalTime.now().format(FORMAT);

        output.append(
                "[" + time + "] "
                + message
                + "\n");

        output.setCaretPosition(
                output.getDocument().getLength());
    }

    public void clear() {

        output.setText("");
    }
}
