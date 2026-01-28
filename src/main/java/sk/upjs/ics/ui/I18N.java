package sk.upjs.ics.ui;

import lombok.Getter;

import java.util.Locale;
import java.util.ResourceBundle;

public final class I18N {

    private static final String BASE_NAME = "sk.upjs.ics.i18n.messages";
    @Getter
    private static Locale locale = Locale.ENGLISH;
    @Getter
    private static ResourceBundle bundle = ResourceBundle.getBundle(BASE_NAME, locale);

    private I18N() {}

    public static void setLocale(Locale newLocale) {
        locale = newLocale;
        bundle = ResourceBundle.getBundle(BASE_NAME, locale);
    }

    public static String get(String key) {
        return bundle.getString(key);
    }

}
