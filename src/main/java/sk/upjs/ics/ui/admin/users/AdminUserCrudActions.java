package sk.upjs.ics.ui.admin.users;

import sk.upjs.ics.users.User;

public interface AdminUserCrudActions {
    void create(User user);

    void update(User user);

    void delete(User user);
}
