package sk.upjs.ics.classes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ClassDao {
    Class create(Class cls);

    List<Class> findAll();

    Class findById(long id);

    List<Class> findByCourseId(long courseId);

    Map<Long, List<Class>> findClassesByCourseIdInAndInterval(Long[] courseIds, LocalDate from, LocalDate to);

    Class update(Class cls);

    void delete(long id);
}
