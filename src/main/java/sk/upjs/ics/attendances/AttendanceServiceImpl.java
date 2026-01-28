package sk.upjs.ics.attendances;

import sk.upjs.ics.Factory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class AttendanceServiceImpl implements AttendanceService {
    AttendanceDao attendanceDao = Factory.INSTANCE.getAttendanceDao();

    @Override
    public Map<Long, Integer> getAbsenceCountByClassForUser(Long userId, Collection<Long> classIds) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is null");
        }
        if (classIds == null) {
            throw new IllegalArgumentException("Classes is null");
        }
        if (classIds.isEmpty()) {
            return new HashMap<>();
        }

        return attendanceDao.countAbsencesByUserIdAndClassIdIn(userId, classIds.toArray(Long[]::new));
    }
}
