package sk.upjs.ics.calendar;

import sk.upjs.ics.courses.Semester;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumMap;

public class CalendarServiceImpl implements CalendarService {

    // Anchors:
    // - Winter: Monday of the week that contains 19 September
    // - Summer: Monday of the week that contains 12 February
    private static final int WINTER_ANCHOR_DAY = 19;       // 19.09
    private static final Month WINTER_ANCHOR_MONTH = Month.SEPTEMBER;

    private static final int SUMMER_ANCHOR_DAY = 12;       // 12.02
    private static final Month SUMMER_ANCHOR_MONTH = Month.FEBRUARY;

    // Each semester is exactly 14 weeks long
    private static final int SEMESTER_WEEKS = 14;

    private final Clock clock;

    public CalendarServiceImpl(Clock clock) {
        this.clock = clock;
    }

    public CalendarServiceImpl() {
        this(Clock.systemDefaultZone());
    }

    @Override
    public LocalDate getSemesterStart(Semester semester) {
        LocalDate today = LocalDate.now(clock);
        return resolveSemesterStartAround(semester, today);
    }

    @Override
    public LocalDate getSemesterEnd(Semester semester) {
        LocalDate start = getSemesterStart(semester);
        return getSemesterEndForStart(start);
    }

    @Override
    public Semester getCurrentSemester() {
        LocalDate today = LocalDate.now(clock);
        SemesterInfo info = resolveSemesterForDate(today);
        return (info != null) ? info.semester : null;
    }

    @Override
    public Integer getAcademicWeek(LocalDate date) {
        SemesterInfo info = resolveSemesterForDate(date);
        if (info == null) {
            // Date is not inside any 14-week semester
            return null;
        }

        long daysFromStart = ChronoUnit.DAYS.between(info.start, date);
        int week = (int) (daysFromStart / 7) + 1; // 1..14

        // Safety check (should always be 1..14 if resolveSemesterForDate is correct)
        if (week < 1 || week > SEMESTER_WEEKS) {
            return null;
        }

        return week;
    }

    @Override
    public Integer getCurrentAcademicWeek() {
        return getAcademicWeek(LocalDate.now(clock));
    }

    @Override
    public short getCurrentAcademicYear() {
        LocalDate today = LocalDate.now(clock);
        int year = today.getYear();
        LocalDate boundary = LocalDate.of(year, Month.AUGUST, 1);

        // Academic year is the calendar year of its Aug 1 start
        return (short) (today.isBefore(boundary) ? year - 1 : year);
    }

    @Override
    public EnumMap<Semester, Boolean> canEditEnrollment() {
        // for testing
        EnumMap<Semester, Boolean> mock = new EnumMap<>(Semester.class);
        mock.put(Semester.WINTER, true);
        mock.put(Semester.SUMMER, true); // winter window permits both

        LocalDate today = LocalDate.now(clock);
        boolean winterWindow = false;
        boolean summerWindow = false;

        for (int y = today.getYear() - 1; y <= today.getYear() + 1; y++) {
            LocalDate winterStart = getWinterStartForYear(y);
            if (isWithinEnrollmentWindow(today, winterStart)) {
                winterWindow = true;
            }

            LocalDate summerStart = getSummerStartForYear(y);
            if (isWithinEnrollmentWindow(today, summerStart)) {
                summerWindow = true;
            }
        }

        EnumMap<Semester, Boolean> editable = new EnumMap<>(Semester.class);
        editable.put(Semester.WINTER, winterWindow);
        editable.put(Semester.SUMMER, winterWindow || summerWindow); // winter window permits both
        return mock;
    }

    private boolean isWithinEnrollmentWindow(LocalDate today, LocalDate semesterStart) {
        LocalDate windowStart = semesterStart.minusDays(21);
        LocalDate windowEnd = semesterStart.plusDays(7);
        return !today.isBefore(windowStart) && !today.isAfter(windowEnd);
    }

    // ------------------------------------------------------
    // Core logic: find which semester a date belongs to
    // ------------------------------------------------------

    /**
     * Returns SemesterInfo for the given date, or null if the date is
     * outside the 14-week window of any semester.
     */
    private SemesterInfo resolveSemesterForDate(LocalDate date) {
        int year = date.getYear();

        // Check winters and summers around the date's year
        for (int y = year - 1; y <= year + 1; y++) {
            // Winter of year y
            LocalDate winterStart = getWinterStartForYear(y);
            LocalDate winterEnd = getSemesterEndForStart(winterStart);
            if (!date.isBefore(winterStart) && !date.isAfter(winterEnd)) {
                return new SemesterInfo(Semester.WINTER, winterStart, winterEnd);
            }

            // Summer of year y
            LocalDate summerStart = getSummerStartForYear(y);
            LocalDate summerEnd = getSemesterEndForStart(summerStart);
            if (!date.isBefore(summerStart) && !date.isAfter(summerEnd)) {
                return new SemesterInfo(Semester.SUMMER, summerStart, summerEnd);
            }
        }

        // Not within any 14-week semester
        return null;
    }

    /**
     * For a given semester type and reference date:
     * - If "today" is inside a semester -> return start of that semester.
     * - Otherwise -> return the start of the next upcoming semester of that type.
     */
    private LocalDate resolveSemesterStartAround(Semester semester, LocalDate referenceDate) {
        int year = referenceDate.getYear();
        LocalDate bestFuture = null;

        for (int y = year - 1; y <= year + 1; y++) {
            LocalDate start = (semester == Semester.WINTER)
                    ? getWinterStartForYear(y)
                    : getSummerStartForYear(y);

            LocalDate end = getSemesterEndForStart(start);

            // Inside this semester? -> this is the current one
            if (!referenceDate.isBefore(start) && !referenceDate.isAfter(end)) {
                return start;
            }

            // Future semester start? keep the earliest one
            if (referenceDate.isBefore(start)) {
                if (bestFuture == null || start.isBefore(bestFuture)) {
                    bestFuture = start;
                }
            }
        }

        // There is always at least one future semester (in practice),
        // so bestFuture should not be null.
        return bestFuture;
    }

    // ------------------------------------------------------
    // Helpers for start/end calculation
    // ------------------------------------------------------

    private LocalDate getWinterStartForYear(int year) {
        LocalDate anchor = LocalDate.of(year, WINTER_ANCHOR_MONTH, WINTER_ANCHOR_DAY);
        // Monday of the week containing 19.09.Y
        return anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private LocalDate getSummerStartForYear(int year) {
        LocalDate anchor = LocalDate.of(year, SUMMER_ANCHOR_MONTH, SUMMER_ANCHOR_DAY);
        // Monday of the week containing 12.02.Y
        return anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private LocalDate getSemesterEndForStart(LocalDate start) {
        // 14 weeks = 98 days; end is the Sunday of week 14
        return start.plusWeeks(SEMESTER_WEEKS).minusDays(1);
    }

    // ------------------------------------------------------
    // Internal holder
    // ------------------------------------------------------

    private record SemesterInfo(Semester semester, LocalDate start, LocalDate end) {
    }
}
