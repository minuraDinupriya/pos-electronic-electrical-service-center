package edu.icet.crm.mail;

import org.junit.jupiter.api.Test;

import javax.mail.Message;
import javax.mail.internet.MimeMessage;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SmtpMailSenderTest {
    private static final String SENDER = "service@example.test";
    private static final String RECIPIENT = "customer@example.test";
    private static final Map<String, String> CREDENTIALS = Map.of(
            "POS_SMTP_USERNAME", SENDER,
            "POS_SMTP_PASSWORD", "test-only-value");

    @Test
    void createsMessageWithDefaultServerAndRequiredTls() throws Exception {
        SmtpMailSender sender = new SmtpMailSender(CREDENTIALS);

        MimeMessage message = sender.createMessage(RECIPIENT, "Repair completed", "Your device is ready.");

        assertEquals(SENDER, message.getFrom()[0].toString());
        assertEquals(RECIPIENT, message.getRecipients(Message.RecipientType.TO)[0].toString());
        assertEquals("Repair completed", message.getSubject());
        assertEquals("Your device is ready.", message.getContent());
        assertEquals("smtp.gmail.com", message.getSession().getProperty("mail.smtp.host"));
        assertEquals("587", message.getSession().getProperty("mail.smtp.port"));
        assertEquals("true", message.getSession().getProperty("mail.smtp.auth"));
        assertEquals("true", message.getSession().getProperty("mail.smtp.starttls.required"));
        assertEquals("true", message.getSession().getProperty("mail.smtp.ssl.checkserveridentity"));
    }

    @Test
    void usesConfiguredServer() throws Exception {
        SmtpMailSender sender = new SmtpMailSender(Map.of(
                "POS_SMTP_USERNAME", SENDER,
                "POS_SMTP_PASSWORD", "test-only-value",
                "POS_SMTP_HOST", "smtp.example.test",
                "POS_SMTP_PORT", "2525"));

        MimeMessage message = sender.createMessage(RECIPIENT, "Subject", "Body");

        assertEquals("smtp.example.test", message.getSession().getProperty("mail.smtp.host"));
        assertEquals("2525", message.getSession().getProperty("mail.smtp.port"));
    }

    @Test
    void returnsFailureWhenCredentialsAreMissing() {
        SmtpMailSender sender = new SmtpMailSender(Map.of("POS_SMTP_USERNAME", SENDER));

        assertFalse(sender.send(RECIPIENT, "Subject", "Body"));
    }

    @Test
    void returnsFailureWhenServerPortIsInvalid() {
        SmtpMailSender sender = new SmtpMailSender(Map.of(
                "POS_SMTP_USERNAME", SENDER,
                "POS_SMTP_PASSWORD", "test-only-value",
                "POS_SMTP_PORT", "70000"));

        assertFalse(sender.send(RECIPIENT, "Subject", "Body"));
    }

    @Test
    void returnsFailureWhenRecipientIsMissingOrInvalid() {
        SmtpMailSender sender = new SmtpMailSender(CREDENTIALS);

        assertFalse(sender.send(null, "Subject", "Body"));
        assertFalse(sender.send("not an email address", "Subject", "Body"));
    }
}
