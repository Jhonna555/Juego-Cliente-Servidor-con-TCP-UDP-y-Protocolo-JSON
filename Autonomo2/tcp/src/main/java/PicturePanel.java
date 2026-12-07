
import javax.swing.JPanel;
import javax.imageio.ImageIO;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

public class PicturePanel extends JPanel {

    private BufferedImage image;

    public PicturePanel() {

        setPreferredSize(new Dimension(480, 300));
        setBackground(new Color(25, 25, 25));
    }

    // Decodificar una imagen recibida desde el servidor.
    public void setImage(String base64) throws IOException {

        byte[] bytes = Base64.getDecoder()
                .decode(base64);

        BufferedImage decodedImage = ImageIO.read(
                new ByteArrayInputStream(bytes));

        if (decodedImage == null) {

            throw new IOException(
                    "Formato de imagen no valido");
        }

        image = decodedImage;

        repaint();
    }

    public void clearImage() {

        image = null;

        repaint();
    }

    // Dibujar la imagen conservando sus proporciones.
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (image == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            double scale = Math.min(
                    (double) getWidth() / image.getWidth(),
                    (double) getHeight() / image.getHeight());

            int width =
                    (int) (image.getWidth() * scale);

            int height =
                    (int) (image.getHeight() * scale);

            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;

            g2.drawImage(
                    image, x, y, width, height, this);

        } finally {

            g2.dispose();
        }
    }
}
