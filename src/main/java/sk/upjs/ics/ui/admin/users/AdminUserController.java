package sk.upjs.ics.ui.admin.users;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.ui.MainNavActions;
import sk.upjs.ics.ui.Refreshable;
import sk.upjs.ics.ui.ThemeManager;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserService;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;

public class AdminUserController implements Refreshable {

    @FXML
    public Label showingUsersLabel;

    @FXML
    public VBox userContainer;

    @FXML
    public TextField searchTextField;

    @FXML
    private ResourceBundle resources;

    private final UserService userService = Factory.INSTANCE.getUserService();

    private List<User> userCache = null;

    private final AdminUserCrudActions myCrud = getCrudActions();
    private final AdminUserNavActions myNav = getNavActions();

    @Setter
    private MainNavActions nav;

    @Override
    public void refresh() {
        userCache = null;
        loadUsers();
    }

    private void loadUsers() {
        List<User> users = userCache;
        if (users == null) {
            users = userService.listAllUsersOrderByFirstNameAsc();
            userCache = users;
        }

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            users = users.stream()
                    .filter(u -> u.surname().toLowerCase().contains(search.toLowerCase()) || u.name().toLowerCase().contains(search.toLowerCase()))
                    .toList();
        }
        showingUsersLabel.setText(MessageFormat.format(resources.getString("admin.users.showing"), users.size()));
        userContainer.getChildren().clear();
        for (User user : users) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/ui/admin/users/user-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AdminUserItemController controller = loader.getController();
            controller.setData(user);
            controller.setCrud(myCrud);
            controller.setNav(myNav);

            userContainer.getChildren().add(root);
        }
    }

    private void showManagement(User user) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("./user-management.fxml"), resources);
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ThemeManager.registerRoot(root);

        Stage dialog = new Stage();
        dialog.setTitle(resources.getString("admin.users.management.dialog.create"));
        dialog.setScene(new Scene(root));

        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(userContainer.getScene().getWindow());

        UserManagementController controller = loader.getController();
        controller.setActions(myCrud);
        if (user != null) {
            dialog.setTitle(resources.getString("admin.users.management.dialog.edit"));
            controller.setEditMode(user);
        }

        dialog.showAndWait();
    }

    private AdminUserCrudActions getCrudActions() {
        return new AdminUserCrudActions() {
            @Override
            public void create(User user) {
                if (user != null) {
                    userService.createUser(user);
                    refresh();
                }
            }

            @Override
            public void update(User user) {
                if (user != null) {
                    userService.updateUser(user);
                    refresh();
                }
            }

            @Override
            public void delete(User user) {
                if (user != null) {
                    userService.deleteUser(user.id());
                    refresh();
                }
            }
        };
    }

    private AdminUserNavActions getNavActions() {
        return new AdminUserNavActions() {
            @Override
            public void showEditUser(User user) {
                showManagement(user);
            }

            @Override
            public void showCourses(User user) {
                nav.showCourses(user);
            }

            @Override
            public void showYearRegistration(User user) {
                nav.showYearRegistration(user);
            }

        };
    }

    @FXML
    public void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadUsers());
    }

    @FXML
    public void onCreateButton(ActionEvent actionEvent) {
        showManagement(null);
    }
}
