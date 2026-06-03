package ua.lpnu.homeappliances.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.MessagingException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SmtpEmailNotifierTest {

    @BeforeAll
    public static void setUpClass() {
        // Set properties before any test methods run, so SmtpEmailNotifier
        // class loads with non-empty SMTP_PASS
        System.setProperty("mail.smtp.host", "smtp.test.com");
        System.setProperty("mail.smtp.port", "1234");
        System.setProperty("mail.smtp.user", "testuser@test.com");
        System.setProperty("mail.smtp.password", "secretpassword");
        System.setProperty("mail.to", "receiver@test.com");
    }

    @Test
    public void testSendCriticalAlertWithConfiguredPassword() throws Exception {
        // Test private constructor for 100% coverage
        Constructor<SmtpEmailNotifier> constructor = SmtpEmailNotifier.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        SmtpEmailNotifier instance = constructor.newInstance();
        assertNotNull(instance);

// Mock Transport
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {

            // Case 1: Success path
            mockedTransport.when(() -> Transport.send(any())).thenAnswer(invocation -> null);
            SmtpEmailNotifier.sendCriticalAlert("Subject", "Body");

            // Case 2: Exception path
            mockedTransport.when(() -> Transport.send(any())).thenThrow(new MessagingException("Connection failed"));
            SmtpEmailNotifier.sendCriticalAlert("Subject", "Body");
        }
    }
}
