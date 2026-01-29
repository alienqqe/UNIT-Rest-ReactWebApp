package sk.upjs.ics.ui.admin.majors;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.Factory;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.majors.MajorService;
import sk.upjs.ics.ui.Refreshable;
import sk.upjs.ics.ui.ThemeManager;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;


public class AdminMajorController implements Refreshable {
    @FXML
    public VBox majorsContainer;

    @FXML
    public TextField searchTextField;

    @FXML
    public Label showingMajorsLabel;

    @FXML
    private CheckBox themeToggleCheckBox;

    @FXML
    private ResourceBundle resources;

    private final MajorService majorService = Factory.INSTANCE.getMajorService();

    private List<Major> majorCache = null;

    private final AdminMajorCrudActions myCrud = getCrudActions();
    private final AdminMajorNavActions myNav = getNavActions();

    @Override
    public void refresh() {
        majorCache = null;
        loadMajors();
    }

    private void loadMajors() {
        List<Major> majors = majorCache;

        if (majors == null) {
            majors = majorService.listAllMajorsOrderByName();
            majorCache = majors;
        }

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            majors = majors.stream()
                    .filter(m -> m.name().toLowerCase().contains(search.toLowerCase()) || m.code().toLowerCase().contains(search.toLowerCase()))
                    .toList();
        }
        showingMajorsLabel.setText(MessageFormat.format(resources.getString("admin.majors.showing"), majors.size()));
        majorsContainer.getChildren().clear();

        for (Major major : majors) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/ui/admin/majors/major-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            AdminMajorItemController controller = loader.getController();
            controller.setData(major);
            controller.setCrud(myCrud);
            controller.setNav(myNav);

            majorsContainer.getChildren().add(root);
        }
    }

    @FXML
    public void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadMajors());
    }

    @FXML
    public void onCreateButton(ActionEvent actionEvent) {
        showManagement(null);
    }

    private void showManagement(Major major) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("./major-management.fxml"), resources);
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ThemeManager.registerRoot(root);

        Stage dialog = new Stage();
        dialog.setTitle(resources.getString("admin.majors.management.dialog.create"));
        dialog.setScene(new Scene(root));

        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(majorsContainer.getScene().getWindow());

        MajorManagementController controller = loader.getController();
        controller.setActions(myCrud);
        if (major != null) {
            dialog.setTitle(resources.getString("admin.majors.management.dialog.edit"));
            controller.setEditMode(major);
        }

        dialog.showAndWait();
    }

    private AdminMajorCrudActions getCrudActions() {
        return new AdminMajorCrudActions() {
            @Override
            public void create(Major major) {
                if (major != null) {
                    majorService.createMajor(major);
                    refresh();
                }
            }

            @Override
            public void update(Major major) {
                if (major != null) {
                    majorService.updateMajor(major);
                    refresh();
                }
            }

            @Override
            public void delete(Major major) {
                if (major != null) {
                    majorService.deleteMajor(major.id());
                    refresh();
                }
            }
        };
    }
    private AdminMajorNavActions getNavActions() {
        return new AdminMajorNavActions() {
            @Override
            public void showEditMajor(Major major) {
                showManagement(major);
            }
        };
    }
}
