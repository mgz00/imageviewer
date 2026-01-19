package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.application.FileImageStore;
import software.ulpgc.imageviewer.architecture.*;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class Main {
    private static File root;

    public static void main(String[] args) throws IOException {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }

        root = new File("images");

        ImageStore store = new FileImageStore(root);
        ImageProvider imageProvider = ImageProvider.with(store.images());

        SwingImageDisplay imageDisplay = new SwingImageDisplay();
        ImagePresenter imagePresenter = new ImagePresenter(imageDisplay);

        Desktop desktop = Desktop.create(imageDisplay);

        Image first = imageProvider.first(Main::readImage);
        imagePresenter.show(first);
        desktop.setCurrentImage(first);

        desktop.put("next", () -> {
            Image next = imagePresenter.image().next();
            imagePresenter.show(next);
            desktop.setCurrentImage(next);
        });

        desktop.put("prev", () -> {
            Image prev = imagePresenter.image().previous();
            imagePresenter.show(prev);
            desktop.setCurrentImage(prev);
        });

        desktop.setVisible(true);
    }

    private static byte[] readImage(String id) {
        try {
            return Files.readAllBytes(new File(root, id).toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
