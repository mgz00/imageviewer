package software.ulpgc.imageviewer.architecture;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public class ImageProvider {
    private final List<String> images;

    private ImageProvider(Stream<String> images) {
        this.images = images.toList();
    }

    public static ImageProvider with(Stream<String> images) {
        return new ImageProvider(images);
    }

    public Image first(Function<String, byte[]> loader) {
        return load(0, loader);
    }

    private Image load(int index, Function<String, byte[]> loader) {
        return new PositionedImage() {
            private final int size = images.size();
            private byte[] bitmap;

            @Override
            public int index() {
                return index;
            }

            @Override
            public int size() {
                return size;
            }

            @Override
            public String id() {
                return images.get(index);
            }

            @Override
            public byte[] bitmap() {
                if (bitmap == null) bitmap = loader.apply(images.get(index));
                return bitmap;
            }

            @Override
            public Image next() {
                return index == size - 1 ? load(0, loader) : load(index + 1, loader);
            }

            @Override
            public Image previous() {
                return index == 0 ? load(size - 1, loader) : load(index - 1, loader);
            }
        };
    }
}
