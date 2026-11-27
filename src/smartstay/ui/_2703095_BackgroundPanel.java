package smartstay.ui;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

// A panel that paints a picture behind its contents
// If the picture is missing, it paints a soft gradient instead.
public class _2703095_BackgroundPanel extends JPanel {

    private final BufferedImage image;

    public _2703095_BackgroundPanel(String imagePath) {
        this.image = loadImage(imagePath);
        setLayout(new GridBagLayout());   // centres whatever is added to it
    }

    
    private static BufferedImage loadImage(String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                return ImageIO.read(file);
            }
        } catch (IOException e) {
            System.out.println("Could not load background image: " + e.getMessage());
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (image == null) {
            // No picture found: soft blue-grey gradient
            g2.setPaint(new GradientPaint(0, 0, new Color(0xE8EEF5),
                    0, getHeight(), new Color(0xCFDDE8)));
            g2.fillRect(0, 0, getWidth(), getHeight());
        } else {
           
            double scale = Math.max((double) getWidth() / image.getWidth(),
                                    (double) getHeight() / image.getHeight());
            int width = (int) (image.getWidth() * scale);
            int height = (int) (image.getHeight() * scale);
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;
            g2.drawImage(image, x, y, width, height, null);
        }
        g2.dispose();
    }
}