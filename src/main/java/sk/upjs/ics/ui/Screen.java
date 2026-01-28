package sk.upjs.ics.ui;

import javafx.scene.Parent;

public record Screen (
        Parent root,
        Object controller
) {
}
