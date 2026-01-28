package sk.upjs.ics.yearenrollments;

import java.time.LocalDate;

public class YearEnrollmentConst {
    public static final LocalDate CUR_DATE = LocalDate.now();

    public static final int CUR_YEAR = CUR_DATE.getYear();

    public static final LocalDate NEW_YEAR = LocalDate.of(CUR_YEAR, 1, 1);
    public static final LocalDate SUMMER = LocalDate.of(CUR_YEAR, 6, 1);
}
