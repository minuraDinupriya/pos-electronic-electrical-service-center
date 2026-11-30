package edu.icet.crm.mail;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

public final class SmtpMailSender {
    private static final Logger LOGGER = Logger.getLogger(SmtpMailSender.class.getName());

    private final String username;
    private final String password;
    private final Session session;

    public SmtpMailSender() {
        this(System.getenv());
    }

    SmtpMailSender(Map<String, String> environment) {
        username = environment.getOrDefault("POS_SMTP_USERNAME", "").trim();
        password = environment.getOrDefault("POS_SMTP_PASSWORD", "");
        String host = environment.getOrDefault("POS_SMTP_HOST", "smtp.gmail.com").trim();
        String port = environment.getOrDefault("POS_SMTP_PORT", "587").trim();

        Properties properties = new Properties();
        properties.setProperty("mail.smtp.host", host);
        properties.setProperty("mail.smtp.port", port);
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.smtp.starttls.required", "true");
        properties.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        properties.setProperty("mail.smtp.connectiontimeout", "5000");
        properties.setProperty("mail.smtp.timeout", "5000");
        properties.setProperty("mail.smtp.writetimeout", "5000");
        session = Session.getInstance(properties);
    }

    public boolean send(String recipient, String subject, String body) {
        if (username.isEmpty() || password.isBlank()) {
            LOGGER.warning("Email delivery requires POS_SMTP_USERNAME and POS_SMTP_PASSWORD.");
            return false;
        }
        if (!hasValidServer()) {
            LOGGER.warning("Email delivery requires a valid SMTP host and port.");
            return false;
        }
        if (recipient == null || recipient.isBlank()) {
            LOGGER.warning("Email delivery requires a recipient address.");
            return false;
        }

        try {
            Transport.send(createMessage(recipient, subject, body), username, password);
            return true;
        } catch (MessagingException e) {
            LOGGER.warning("Email delivery failed. Check the recipient and SMTP configuration.");
            return false;
        }
    }

    private boolean hasValidServer() {
        try {
            int port = Integer.parseInt(session.getProperty("mail.smtp.port"));
            return !session.getProperty("mail.smtp.host").isEmpty() && port > 0 && port <= 65535;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    MimeMessage createMessage(String recipient, String subject, String body) throws MessagingException {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username, true));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipient.trim(), true));
        message.setSubject(subject, StandardCharsets.UTF_8.name());
        message.setText(body, StandardCharsets.UTF_8.name());
        return message;
    }
}
