import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

final class PackagedInvoiceJar implements AutoCloseable {
    static final String TEMPLATE_RESOURCE = "reports/invoice.jrxml";

    private final Path jar;
    private final URLClassLoader classLoader;

    private PackagedInvoiceJar(Path jar, URLClassLoader classLoader) {
        this.jar = jar;
        this.classLoader = classLoader;
    }

    static PackagedInvoiceJar create() throws IOException {
        Path jar = Files.createTempFile("jasperreports-packaged-invoice-", ".jar");
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar));
                InputStream source = PackagedInvoiceJar.class.getResourceAsStream(
                        "/" + TEMPLATE_RESOURCE)) {
            if (source == null) {
                throw new IOException("Missing test template: " + TEMPLATE_RESOURCE);
            }
            output.putNextEntry(new JarEntry(TEMPLATE_RESOURCE));
            source.transferTo(output);
            output.closeEntry();
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(jar);
            throw e;
        }

        try {
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[] {jar.toUri().toURL()}, PackagedInvoiceJar.class.getClassLoader()) {
                @Override
                public URL getResource(String name) {
                    if (TEMPLATE_RESOURCE.equals(name)) {
                        URL packaged = findResource(name);
                        if (packaged != null) {
                            return packaged;
                        }
                    }
                    return super.getResource(name);
                }
            };
            return new PackagedInvoiceJar(jar, classLoader);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(jar);
            throw e;
        }
    }

    URLClassLoader classLoader() {
        return classLoader;
    }

    @Override
    public void close() throws IOException {
        try {
            classLoader.close();
        } finally {
            Files.deleteIfExists(jar);
        }
    }
}
