package example.library.data;

import java.time.LocalDate;
import java.util.Map;

/** The dates in the fixed data. They move along with today, so that a loan that is late stays late. */
public final class Dates {

    public static final LocalDate TODAY = LocalDate.now();
    public static final LocalDate LAST_MONTH = TODAY.minusDays(30);
    public static final LocalDate YESTERDAY = TODAY.minusDays(1);
    public static final LocalDate NEXT_WEEK = TODAY.plusDays(7);

    /** What a reference file has in the place of these dates. */
    public static final Map<String, String> TOKENS = Map.of(
            "{LAST_MONTH}", LAST_MONTH.toString(),
            "{YESTERDAY}", YESTERDAY.toString(),
            "{NEXT_WEEK}", NEXT_WEEK.toString());

    private Dates() {
    }
}
