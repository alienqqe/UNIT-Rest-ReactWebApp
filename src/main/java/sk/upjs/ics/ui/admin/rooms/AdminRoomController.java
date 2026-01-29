
package sk.upjs.ics.ui.admin.rooms;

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
import sk.upjs.ics.Factory;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.rooms.RoomService;
import sk.upjs.ics.ui.Refreshable;
import sk.upjs.ics.ui.ThemeManager;
import sk.upjs.ics.ui.admin.majors.AdminMajorCrudActions;
import sk.upjs.ics.ui.admin.majors.AdminMajorNavActions;
import sk.upjs.ics.ui.admin.majors.MajorManagementController;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;

public class AdminRoomController implements Refreshable {
    @FXML
    public VBox roomsContainer;


    @FXML
    public TextField searchTextField;

    @FXML
    public Label showingRoomsLabel;

    @FXML
    private ResourceBundle resources;

    private final RoomService roomService = Factory.INSTANCE.getRoomService();
    private List<Room> roomCache = null;

    private final AdminRoomCrudActions myCrud = getCrudActions();
    private final AdminRoomNavActions myNav = getNavActions();

    @Override
    public void refresh() {
        roomCache = null;
        loadRooms();
    }

    private void loadRooms() {
        List<Room> rooms = roomCache;
        if (rooms == null) {
            rooms = roomService.listAllRoomsOrderByCode();
            roomCache = rooms;
        }

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            rooms = rooms.stream()
                    .filter(r -> r.location().toLowerCase().contains(search.toLowerCase()) || r.code().toLowerCase().contains(search.toLowerCase()))
                    .toList();
        }
        showingRoomsLabel.setText(MessageFormat.format(resources.getString("admin.rooms.showing"), rooms.size()));
        roomsContainer.getChildren().clear();
        for (Room room : rooms) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/ui/admin/rooms/room-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AdminRoomItemController controller = loader.getController();
            controller.setData(room);
            controller.setCrud(myCrud);
            controller.setNav(myNav);

            roomsContainer.getChildren().add(root);
        }
    }


    @FXML
    public void onCreateButton(ActionEvent actionEvent) {
        showManagement(null);
    }


    private void showManagement(Room room) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("./room-management.fxml"), resources);
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ThemeManager.registerRoot(root);

        Stage dialog = new Stage();
        dialog.setTitle(resources.getString("admin.rooms.management.dialog.create"));
        dialog.setScene(new Scene(root));

        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(roomsContainer.getScene().getWindow());

        RoomManagementController controller = loader.getController();
        controller.setActions(myCrud);
        if (room != null) {
            dialog.setTitle(resources.getString("admin.rooms.management.dialog.edit"));
            controller.setEditMode(room);
        }

        dialog.showAndWait();
    }

    private AdminRoomCrudActions getCrudActions() {
        return new AdminRoomCrudActions() {
            @Override
            public void create(Room room) {
                if (room != null) {
                    roomService.createRoom(room);
                    refresh();
                }
            }

            @Override
            public void update(Room room) {
                if (room != null) {
                    roomService.updateRoom(room);
                    refresh();
                }
            }

            @Override
            public void delete(Room room) {
                if (room != null) {
                    roomService.deleteRoom(room.id());
                    refresh();
                }
            }
        };
    }
    private AdminRoomNavActions getNavActions() {
        return new AdminRoomNavActions() {
            @Override
            public void showEditRoom(Room room) {
                showManagement(room);
            }
        };
    }
    @FXML
    public void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadRooms());
    }
}
