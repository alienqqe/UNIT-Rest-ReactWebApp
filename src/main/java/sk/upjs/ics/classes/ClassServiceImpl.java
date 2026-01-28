package sk.upjs.ics.classes;

import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.calendar.CalendarUtil;
import sk.upjs.ics.calendar.Interval;
import sk.upjs.ics.classesmemberships.ClassMembershipDao;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventCategory;
import sk.upjs.ics.events.EventDao;
import sk.upjs.ics.events.EventType;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class ClassServiceImpl implements ClassService {
    private final ClassDao classDao = Factory.INSTANCE.getClassDao();
    private final ClassMembershipDao classMembershipDao = Factory.INSTANCE.getClassMembershipDao();
    private final CalendarService calendarService = Factory.INSTANCE.getCalendarService();
    private final EventDao eventDao = Factory.INSTANCE.getEventDao();

    @Override
    public Class createClass(Class cls) {
        if (cls.id() != null) {
            throw new IllegalArgumentException("Class id must be null");
        }
        validate(cls);
        createClassEvents(cls);
        return classDao.create(cls);
    }

    @Override
    public void enrollUserToClass(long userId, long classId) {
        classMembershipDao.enroll(userId, classId);
    }

    @Override
    public List<Class> listAllClasses() {
        return classDao.findAll();
    }

    @Override
    public List<Class> listClassesForCourseOrderByDate(long courseId) {
        return classDao.findByCourseId(courseId).stream()
                .sorted(Comparator.comparing(Class::validFrom).reversed())
                .toList();
    }

    @Override
    public List<Class> listAllClassesOrderByDate() {
        return listAllClasses().stream()
                .sorted(Comparator.comparing(Class::validFrom).reversed())
                .toList();
    }

    public Map<Long, List<User>> getUsersByClassForRole(Collection<Long> classIds, Role role) {
        if (classIds == null) {
            throw new IllegalArgumentException("Classes is null");
        }
        if (classIds.isEmpty()) {
            return new HashMap<>();
        }

        return classMembershipDao.findUsersByClassIdInAndRole(classIds.toArray(Long[]::new), role);
    }

    @Override
    public Map<Long, List<Class>> listActiveClassesByCourseIdIn(Collection<Long> courseIds) {
        if (courseIds == null) {
            throw new IllegalArgumentException("Course ids is null");
        }
        if (courseIds.isEmpty()) {
            return new HashMap<>();
        }

        short year = calendarService.getCurrentAcademicYear();
        Interval interval = CalendarUtil.getAcademicYearInterval(year);
        return classDao.findClassesByCourseIdInAndInterval(courseIds.toArray(Long[]::new), interval.from(), interval.to());
    }

    @Override
    public Map<Long, Integer> getTakenSpotsByClassIn(Collection<Long> classIds) {
        if (classIds == null) {
            throw new IllegalArgumentException("Class ids is null");
        }
        if (classIds.isEmpty()) {
            return new HashMap<>();
        }

        return classMembershipDao.countTakenSpotsByClassIdIn(classIds.toArray(Long[]::new));
    }

    @Override
    public Map<Long, Boolean> isEnrolledByClassInForUser(Collection<Long> classIds, long userId) {
        if (classIds == null) {
            throw new IllegalArgumentException("Class ids is null");
        }
        if (classIds.isEmpty()) {
            return new HashMap<>();
        }

        return classMembershipDao.findEnrollmentByClassIdInAndUserId(classIds.toArray(Long[]::new), userId);
    }

    @Override
    public Class updateClass(Class cls) {
        if (cls.id() == null) {
            throw new IllegalArgumentException("Class id is null");
        }
        validate(cls);
        eventDao.deleteByClassId(cls.id());
        createClassEvents(cls);
        return classDao.update(cls);
    }

    @Override
    public void deleteClass(long classId) {
        eventDao.deleteByClassId(classId);
        classDao.delete(classId);
    }

    @Override
    public void unenrollUserFromClass(long userId, long classId) {
        classMembershipDao.unenroll(userId, classId);
    }

    private void validate(Class cls) {
        if (cls.course() == null) {
            throw new IllegalArgumentException("Class course is null");
        }

        if (cls.type() == null) {
            throw new IllegalArgumentException("Class type is null");
        }

        if (cls.dayOfWeek() == null) {
            throw new IllegalArgumentException("Class day of week is null");
        }

        if (cls.startsAt() == null) {
            throw new IllegalArgumentException("Class starts at is null");
        }

        if (cls.endsAt() == null) {
            throw new IllegalArgumentException("Class ends at is null");
        }

        if (!cls.endsAt().isAfter(cls.startsAt())) {
            throw new IllegalArgumentException("Class ends before starting");
        }

        if (cls.validFrom() == null) {
            throw new IllegalArgumentException("Class valid from is null");
        }

        if (cls.validTo() == null) {
            throw new IllegalArgumentException("Class valid to is null");
        }

        if (cls.validTo().isBefore(cls.validFrom())) {
            throw new IllegalArgumentException("Class is invalid before it is valid");
        }

        if (cls.capacity() != null && cls.capacity() <= 0) {
            throw new IllegalArgumentException("Class capacity is less or equal to 0");
        }
    }

    private void createClassEvents(Class cls) {
        List<Event> events = new ArrayList<>();
        LocalDate date = cls.validFrom().with(TemporalAdjusters.nextOrSame(cls.dayOfWeek()));
        while (!date.isAfter(cls.validTo())) {
            Event event = new Event(
                    null,
                    cls.course(),
                    cls,
                    cls.room(),
                    date,
                    cls.startsAt(),
                    cls.endsAt(),
                    EventCategory.CLASS,
                    EventType.valueOf(cls.type().name()),
                    false,
                    cls.description(),
                    null
            );
            events.add(event);
            date = date.plusWeeks(1);
        }

        eventDao.createAll(events);
    }
}
