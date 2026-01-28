package sk.upjs.ics.ui.admin.majors;

import sk.upjs.ics.majors.Major;

public interface AdminMajorCrudActions {
    void create(Major major);

    void update(Major major);

    void delete(Major major);
}
