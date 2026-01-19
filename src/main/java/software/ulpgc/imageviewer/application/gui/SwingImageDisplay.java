package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.Canvas;
import software.ulpgc.imageviewer.architecture.ImageDisplay;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SwingImageDisplay extends JPanel implements ImageDisplay {
    private Shift shift;
    private Released released;
    private Paint[] paints;

    private double scale = 1.0;

    public SwingImageDisplay() {
        MouseAdapter mouseAdapter = new MouseAdapter();
        this.addMouseListener(mouseAdapter);
        this.addMouseMotionListener(mouseAdapter);
    }

    public void zoomIn() {
        setScale(scale * 1.15);
    }

    public void zoomOut() {
        setScale(scale / 1.15);
    }

    public void fitToScreen() {
        setScale(1.0);
    }

    public double scale() {
        return scale;
    }

    private void setScale(double value) {
        scale = Math.max(0.1, Math.min(5.0, value));
        repaint();
    }

    @Override
    public void paint(Paint... paints) {
        this.paints = paints;
        this.repaint();
    }

    @Override
    public int width() {
        return this.getWidth();
    }

    private final Map<Integer, BufferedImage> images = new HashMap<>();

    private BufferedImage toBufferedImage(byte[] bitmap) {
        return images.computeIfAbsent(Arrays.hashCode(bitmap), _ -> read(bitmap));
    }

    private BufferedImage read(byte[] bitmap) {
        try (InputStream is = new ByteArrayInputStream(bitmap)) {
            return ImageIO.read(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        if (paints == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setClip(0, 0, getWidth(), getHeight());

        for (Paint paint : paints) {
            BufferedImage bitmap = toBufferedImage(paint.bitmap());

            int drawW = (int) Math.round(bitmap.getWidth() * scale);
            int drawH = (int) Math.round(bitmap.getHeight() * scale);

            if (scale <= 1.0) {
                Canvas canvas = Canvas.ofSize(this.getWidth(), this.getHeight()).fit(drawW, drawH);
                int x = (this.getWidth() - canvas.width()) / 2;
                int y = (this.getHeight() - canvas.height()) / 2;
                g2.drawImage(bitmap, x + paint.offset(), y, canvas.width(), canvas.height(), null);
            } else {
                int x = (this.getWidth() - drawW) / 2;
                int y = (this.getHeight() - drawH) / 2;
                g2.drawImage(bitmap, x + paint.offset(), y, drawW, drawH, null);
            }
        }

        g2.dispose();
    }


    private class MouseAdapter implements MouseListener, MouseMotionListener {
        private int x;

        @Override public void mouseClicked(MouseEvent e) {}
        @Override public void mousePressed(MouseEvent e) { x = e.getX(); }
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}
        @Override public void mouseMoved(MouseEvent e) {}

        @Override
        public void mouseReleased(MouseEvent e) {
            SwingImageDisplay.this.released.offset(e.getX() - x);
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            SwingImageDisplay.this.shift.offset(e.getX() - x);
        }
    }

    @Override
    public void on(Shift shift) {
        this.shift = shift;
    }

    @Override
    public void on(Released released) {
        this.released = released;
    }
}
