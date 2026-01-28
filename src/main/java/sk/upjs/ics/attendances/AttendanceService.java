package sk.upjs.ics.attendances;

import java.util.Collection;
import java.util.Map;

public interface AttendanceService {
    Map<Long, Integer> getAbsenceCountByClassForUser(Long userId, Collection<Long> classIds);
}
