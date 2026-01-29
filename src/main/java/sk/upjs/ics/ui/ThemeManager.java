package sk.upjs.ics.ui;

import javafx.scene.Parent;
import lombok.Getter;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class ThemeManager {
    private static final Set<Parent> ROOTS = Collections.newSetFromMap(new WeakHashMap<>());
    @Getter
    private static boolean darkTheme = false;

    private ThemeManager() {
    }

    public static void registerRoot(Parent root) {
        if (root == null) {
            return;
        }
        ROOTS.add(root);
        applyTheme(root);
    }

    public static void setDarkTheme(boolean dark) {
        darkTheme = dark;
        for (Parent root : ROOTS) {
            applyTheme(root);
        }
    }

    private static void applyTheme(Parent root) {
        if (darkTheme) {
            if (!root.getStyleClass().contains("theme-dark")) {
                root.getStyleClass().add("theme-dark");
            }
        } else {
            root.getStyleClass().remove("theme-dark");
        }
    }
}
