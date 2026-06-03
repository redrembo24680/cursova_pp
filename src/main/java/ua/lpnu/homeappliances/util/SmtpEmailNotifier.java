package ua.lpnu.homeappliances.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Utility for sending email notifications on critical application errors.
 * Configure SMTP credentials via system properties before use:
 * <pre>
 *   -Dmail.smtp.host=smtp.gmail.com
 *   -Dmail.smtp.port=587
 *   -Dmail.smtp.user=your@email.com
 *   -Dmail.smtp.password=yourpassword
 *   -Dmail.to=admin@email.com
 * </pre>
 */
public class SmtpEmailNotifier {

    private static final Logger logger = LogManager.getLogger(SmtpEmailNotifier.class);

    private static final String SMTP_HOST = System.getProperty("mail.smtp.host", "smtp.gmail.com");
    private static final String SMTP_PORT = System.getProperty("mail.smtp.port", "587");
    private static final String SMTP_USER = System.getProperty("mail.smtp.user", "homeappliances@example.com");
    private static final String SMTP_PASS = System.getProperty("mail.smtp.password", "");
    private static final String MAIL_TO   = System.getProperty("mail.to", "admin@example.com");

    private SmtpEmailNotifier() {
    }

    /**
     * Sends a critical alert email.
     * No-op (logs a warning) if SMTP credentials are not configured.
     *
     * @param subject email subject
     * @param body    email body text
     */
    public static void sendCriticalAlert(String subject, String body) {
        if (SMTP_PASS.isEmpty()) {
            logger.warn("SMTP password not configured — skipping email alert for: {}", subject);
            System.err.println("SMTP alert skipped: mail.smtp.password is not configured.");
            return;
        }

        System.err.println("SMTP debug: sending critical alert to " + MAIL_TO + " via " + SMTP_HOST + ":" + SMTP_PORT);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.trust", SMTP_HOST);
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.debug", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USER, SMTP_PASS);
            }
        });
        session.setDebug(true);

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SMTP_USER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(MAIL_TO));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            logger.info("Critical alert email sent: {}", subject);
        } catch (MessagingException e) {
            System.err.println("SMTP failure: " + e.getMessage());
            e.printStackTrace(System.err);
            logger.error("Failed to send critical alert email: {}", subject, e);
        }
    }
}
