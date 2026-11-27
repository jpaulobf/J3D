package j3d.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** Opens external assets and falls back to bundled assets for relative paths. */
public final class ResourceLoader {

    private ResourceLoader() {
    }

    public static InputStream open(String name) throws IOException {
        Path path = Path.of(name);
        try {
            return Files.newInputStream(path);
        } catch (NoSuchFileException e) {
            if (!path.isAbsolute()) {
                String resource = "/" + path.normalize().toString().replace('\\', '/');
                InputStream stream = ResourceLoader.class.getResourceAsStream(resource);
                if (stream != null) {
                    return stream;
                }
            }
            throw e;
        }
    }
}