package utilities;
import java.time.*;
import java.time.format.DateTimeFormatter;
public class GenerateSalaryDate {


    /**
     * Returns the next salary date (28th of current/next month)
     * as Unix timestamp in milliseconds (String format)
     */
    public static String getNextSalaryDateAsTimestampString() {
        LocalDate today = LocalDate.now();
        LocalDate nextSalaryDate;

        // Determine if we use current or next month's 28th
        if (today.getDayOfMonth() < 28) {
            nextSalaryDate = LocalDate.of(today.getYear(), today.getMonth(), 28);
        } else {
            nextSalaryDate = LocalDate.of(today.getYear(), today.getMonth().plus(1), 28);
        }

        // Convert to UTC midnight and get epoch milliseconds
        long timestamp = nextSalaryDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli();

        // Return as String (e.g., "1743379200000")
        return String.valueOf(timestamp);
    }



    /**
     * Generates a too-distant future salary date (28th of a month 4+ months ahead)
     * @return Unix timestamp in milliseconds as String
     */
    public static String getInvalidSalaryDateFourMonthsAfter() {
        LocalDate today = LocalDate.now();
        // Always pick 4 months ahead (minimum invalid future date)
        LocalDate futureDate = LocalDate.of(today.getYear(), today.getMonth().plus(4), 28);

        return String.valueOf(
                futureDate.atStartOfDay(ZoneOffset.UTC)
                        .toInstant()
                        .toEpochMilli()
        );
    }

    /**
     * Generates an expired salary date (28th of a past month)
     * @return Unix timestamp in milliseconds as String
     */
    public static String getExpiredSalaryDate() {
        LocalDate today = LocalDate.now();
        // Always pick last year's same month 28th (guaranteed past date)
        LocalDate expiredDate = LocalDate.of(today.getYear()-1, today.getMonth(), 28);

        return String.valueOf(
                expiredDate.atStartOfDay(ZoneOffset.UTC)
                        .toInstant()
                        .toEpochMilli()
        );
    }


}
