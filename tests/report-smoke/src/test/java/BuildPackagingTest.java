import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

class BuildPackagingTest {
    @Test
    void loadsAndCompilesTemplateFromPackagedJar() throws Exception {
        try (PackagedInvoiceJar packaged = PackagedInvoiceJar.create()) {
            Resource resource = new DefaultResourceLoader(packaged.classLoader())
                    .getResource("classpath:" + PackagedInvoiceJar.TEMPLATE_RESOURCE);
            assertEquals("jar", resource.getURL().getProtocol());

            JasperReport report;
            try (InputStream input = resource.getInputStream()) {
                report = JasperCompileManager.compileReport(input);
            }
            assertNotNull(report);
        }
    }
}
