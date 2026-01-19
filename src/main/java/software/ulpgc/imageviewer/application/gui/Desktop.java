package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.Command;
import software.ulpgc.imageviewer.architecture.Image;
import software.ulpgc.imageviewer.architecture.PositionedImage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.util.HashMap;
import java.util.Map;

public class Desktop extends JFrame {
    private final Map<String, Command> commands;
    private final SwingImageDisplay imageDisplay;

    private JLabel infoLabel;
    private JLabel zoomLabel;
    private JLabel speedLabel;

    private Timer slideshowTimer;
    private int slideshowMs = 1500;
    private boolean slideshowOn = false;

    private Image currentImage;

    public static Desktop create(SwingImageDisplay imageDisplay) {
        return new Desktop(imageDisplay);
    }

    private Desktop(SwingImageDisplay imageDisplay) throws HeadlessException {
        this.commands = new HashMap<>();
        this.imageDisplay = imageDisplay;

        setTitle("Image Viewer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JComponent root = buildContent();
        setContentPane(root);

        installKeyBindings();
        installMouseWheel();

        slideshowTimer = new Timer(slideshowMs, e -> executeAndRefresh("next"));
        slideshowTimer.setRepeats(true);

        updateSpeedLabel();
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        root.add(topBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new MatteBorder(1, 1, 1, 1, new Color(0, 0, 0, 40)));
        center.add(imageDisplay, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        root.add(bottomBar(), BorderLayout.SOUTH);
        return root;
    }

    private JComponent topBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(0, 0, 10, 0));

        infoLabel = new JLabel(" ");
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.PLAIN, 14f));

        zoomLabel = new JLabel("100%");
        zoomLabel.setFont(zoomLabel.getFont().deriveFont(Font.PLAIN, 12f));

        speedLabel = new JLabel();
        speedLabel.setFont(speedLabel.getFont().deriveFont(Font.PLAIN, 12f));
        updateSpeedLabel();

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JButton slower = new JButton("<<");
        JButton play = new JButton("Play");
        JButton faster = new JButton(">>");

        JButton fit = new JButton("Fit");
        JButton zoomOut = new JButton("−");
        JButton zoomIn = new JButton("+");

        slower.addActionListener(e -> changeSlideshowMs(+500));
        faster.addActionListener(e -> changeSlideshowMs(-500));
        play.addActionListener(e -> toggleSlideshow(play));

        fit.addActionListener(e -> { imageDisplay.fitToScreen(); updateZoom(); });
        zoomOut.addActionListener(e -> { imageDisplay.zoomOut(); updateZoom(); });
        zoomIn.addActionListener(e -> { imageDisplay.zoomIn(); updateZoom(); });

        right.add(slower);
        right.add(play);
        right.add(faster);
        right.add(speedLabel);
        right.add(new JSeparator(SwingConstants.VERTICAL));
        right.add(fit);
        right.add(zoomOut);
        right.add(zoomIn);
        right.add(zoomLabel);

        bar.add(infoLabel, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent bottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bar.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton prev = new JButton("Prev");
        JButton next = new JButton("Next");

        prev.addActionListener(e -> executeAndRefresh("prev"));
        next.addActionListener(e -> executeAndRefresh("next"));

        bar.add(prev);
        bar.add(next);

        JLabel hint = new JLabel("Wheel: zoom   Shift+Wheel: prev/next   ←/→: prev/next   Space: play/pause   F: fit   +/-: zoom");
        hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 11f));
        hint.setForeground(new Color(0, 0, 0, 120));
        bar.add(hint);

        return bar;
    }

    private void installMouseWheel() {
        imageDisplay.addMouseWheelListener(this::onWheel);
    }

    private void onWheel(MouseWheelEvent e) {
        if (e.isShiftDown()) {
            if (e.getWheelRotation() > 0) executeAndRefresh("next");
            else executeAndRefresh("prev");
            return;
        }

        if (e.getWheelRotation() > 0) imageDisplay.zoomOut();
        else imageDisplay.zoomIn();
        updateZoom();
    }

    private void installKeyBindings() {
        JComponent root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke("LEFT"), "prev");
        im.put(KeyStroke.getKeyStroke("RIGHT"), "next");
        im.put(KeyStroke.getKeyStroke('+'), "zoomIn");
        im.put(KeyStroke.getKeyStroke('='), "zoomIn");
        im.put(KeyStroke.getKeyStroke('-'), "zoomOut");
        im.put(KeyStroke.getKeyStroke('F'), "fit");
        im.put(KeyStroke.getKeyStroke("SPACE"), "togglePlay");
        im.put(KeyStroke.getKeyStroke("UP"), "faster");
        im.put(KeyStroke.getKeyStroke("DOWN"), "slower");

        am.put("prev", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { executeAndRefresh("prev"); }
        });
        am.put("next", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { executeAndRefresh("next"); }
        });
        am.put("zoomIn", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { imageDisplay.zoomIn(); updateZoom(); }
        });
        am.put("zoomOut", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { imageDisplay.zoomOut(); updateZoom(); }
        });
        am.put("fit", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { imageDisplay.fitToScreen(); updateZoom(); }
        });
        am.put("togglePlay", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { toggleSlideshow(null); }
        });
        am.put("faster", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { changeSlideshowMs(-500); }
        });
        am.put("slower", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { changeSlideshowMs(+500); }
        });
    }

    private void toggleSlideshow(JButton playButton) {
        slideshowOn = !slideshowOn;
        if (slideshowOn) slideshowTimer.start();
        else slideshowTimer.stop();
        if (playButton != null) playButton.setText(slideshowOn ? "Pause" : "Play");
        updateSpeedLabel();
    }

    private void changeSlideshowMs(int delta) {
        slideshowMs = Math.max(250, Math.min(10000, slideshowMs + delta));
        slideshowTimer.setDelay(slideshowMs);
        updateSpeedLabel();
        flash(speedLabel);
    }

    private void updateSpeedLabel() {
        double fps = 1000.0 / slideshowMs;
        speedLabel.setText(slideshowMs + " ms (" + String.format("%.1f", fps) + " img/s)");
    }

    private void flash(JLabel label) {
        Color original = label.getForeground();
        label.setForeground(new Color(0, 0, 0));
        Timer t = new Timer(180, e -> label.setForeground(original));
        t.setRepeats(false);
        t.start();
    }

    private void executeAndRefresh(String name) {
        Command c = commands.get(name);
        if (c == null) return;
        c.execute();
        refreshInfo();
    }

    public Desktop put(String name, Command command) {
        commands.put(name, command);
        return this;
    }

    public void setCurrentImage(Image image) {
        this.currentImage = image;
        refreshInfo();
    }

    private void refreshInfo() {
        if (currentImage == null) {
            infoLabel.setText(" ");
            return;
        }
        String id = currentImage.id();
        if (currentImage instanceof PositionedImage pi) {
            infoLabel.setText(id + "   (" + (pi.index() + 1) + "/" + pi.size() + ")");
        } else {
            infoLabel.setText(id);
        }
        updateZoom();
    }

    private void updateZoom() {
        zoomLabel.setText((int) Math.round(imageDisplay.scale() * 100) + "%");
    }
}
