package sk.upjs.ics.ui.admin.classes;

import sk.upjs.ics.classes.Class;

public interface AdminClassCrudActions {
    void createClass(Class cls);

    void updateClass(Class cls);

    void deleteClass(Class cls);
}
