package software.ulpgc.imageviewer.architecture;

public interface PositionedImage extends Image {
    int index();
    int size();
}
