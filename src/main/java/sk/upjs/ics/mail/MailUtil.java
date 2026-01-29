package sk.upjs.ics.mail;

import java.util.regex.Pattern;

public class MailUtil {
    // https://stackoverflow.com/questions/8204680/java-regex-email
    public static boolean isValid(String email) {
        String regexPattern = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$";
        return Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE)
                .matcher(email)
                .matches();
    }
}
