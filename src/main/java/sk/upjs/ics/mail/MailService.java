package sk.upjs.ics.mail;

import jakarta.mail.MessagingException;

public interface MailService {
    void sendNewUserEmail(String email, String password) throws MessagingException;
}
