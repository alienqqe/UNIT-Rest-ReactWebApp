package sk.upjs.ics.majors;

import java.util.List;

public interface MajorDao {
    Major create(Major major);

    List<Major> findAll();

    Major findById(long id);

    Major update(Major major);

    void delete(long id);
}
