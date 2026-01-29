package sk.upjs.ics.ui.admin.users;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import sk.upjs.ics.mail.MailUtil;
import sk.upjs.ics.ui.FeedbackActions;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.ResourceBundle;

@Getter
public class UserModel {
    private Long id = null;

    private final StringProperty nameProperty = new SimpleStringProperty();
    private final StringProperty surnameProperty = new SimpleStringProperty();
    private final StringProperty emailProperty = new SimpleStringProperty();
    private final StringProperty passwordProperty = new SimpleStringProperty();
    private final ObjectProperty<Gender> genderProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> birthdateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Boolean> activeProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Role> roleProperty = new SimpleObjectProperty<>();

    private final FeedbackActions feedback;
    private final ResourceBundle resources;

    public UserModel(FeedbackActions feedback, ResourceBundle resources) {
        this.feedback = feedback;
        this.resources = resources;
    }

    public User getUser() {
        String name = nameProperty.getValue();
        if (name == null || name.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.users.error.name.required"));
            return null;
        }

        if (name.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.users.error.name.length"));
            return null;
        }

        String surname = surnameProperty.getValue();
        if (surname == null || surname.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.users.error.surname.required"));
            return null;
        }

        if (surname.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.users.error.surname.length"));
            return null;
        }

        String email = emailProperty.getValue();
        if (email == null || email.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.users.error.email.required"));
            return null;
        }

        if (email.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.users.error.email.length"));
            return null;
        }

        if (!MailUtil.isValid(email)) {
            feedback.setErrorMessage("Email is not valid");
            return null;
        }

        Gender gender = genderProperty.getValue();
        if (gender == null) {
            feedback.setErrorMessage(resources.getString("admin.users.error.gender.required"));
            return null;
        }

        LocalDate birthdate = birthdateProperty.getValue();
        if (birthdate == null) {
            feedback.setErrorMessage(resources.getString("admin.users.error.birthdate.required"));
            return null;
        }

        if (birthdate.isAfter(LocalDate.now())) {
            feedback.setErrorMessage(resources.getString("admin.users.error.birthdate.future"));
            return null;
        }

        Role role = roleProperty.getValue();
        if (role == null) {
            feedback.setErrorMessage(resources.getString("admin.users.error.role.required"));
            return null;
        }

        Boolean active = activeProperty.getValue();
        if (active == null) {
            active = false;
        }

        return new User(
                id,
                name,
                surname,
                email,
                gender,
                birthdate,
                active,
                role
        );
    }

    public void setEditMode(User user) {
        id = user.id();
        nameProperty.set(user.name());
        surnameProperty.set(user.surname());
        emailProperty.set(user.email());
        genderProperty.set(user.gender());
        birthdateProperty.set(user.birthdate());
        activeProperty.set(user.active());
        roleProperty.set(user.role());
    }
}
