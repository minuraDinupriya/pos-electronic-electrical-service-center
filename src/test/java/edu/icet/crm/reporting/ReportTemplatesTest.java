package edu.icet.crm.reporting;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ReportTemplatesTest {
    @ParameterizedTest
    @ValueSource(strings = {"bill.jrxml", "customerReports.jrxml", "orderReports.jrxml"})
    void compilesBundledTemplate(String filename) throws IOException, JRException {
        try (InputStream template = getClass().getResourceAsStream("/reports/" + filename)) {
            assertNotNull(template, "Missing report template " + filename);
            JasperCompileManager.compileReport(template);
        }
    }
}
