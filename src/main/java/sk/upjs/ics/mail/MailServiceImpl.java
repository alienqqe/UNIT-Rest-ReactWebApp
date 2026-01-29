package sk.upjs.ics.mail;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class MailServiceImpl implements MailService {
    private static final String EMAIL_FROM = "unit.app.noreply@gmail.com";
    private static final String APP_PASSWORD = "xxxx xxxx xxxx xxxx";

    @Override
    public void sendNewUserEmail(String email, String password) throws MessagingException {
        Message message = new MimeMessage(getEmailSession());
        message.setFrom(new InternetAddress(EMAIL_FROM));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
        message.setSubject("UNIT Registration");
        message.setText("Your account has been registered to UNIT. Your password for signing in is:" + password);
        Transport.send(message);
    }

    private Session getEmailSession() {
        return Session.getInstance(getGmailProperties(), new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM, APP_PASSWORD);
            }
        });
    }

    private Properties getGmailProperties() {
        Properties prop = new Properties();
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        return prop;
    }
}
