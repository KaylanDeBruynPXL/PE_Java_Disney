package be.pxl.activity.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class DurationFormatterTest {

    private DurationFormatter formatter;

    @BeforeEach
    public void setup() {
        formatter = new DurationFormatter();
    }

    @Test
    public void testFormatDaysHoursAndMinutes() {
        Duration duration = Duration.ofDays(1).plusHours(3).plusMinutes(17);
        assertEquals("1 day 3 hours 17 minutes", formatter.format(duration));
    }

    @Test
    public void testFormatPluralDaysAndSingularHourMinute() {
        Duration duration = Duration.ofDays(4).plusHours(1).plusMinutes(1);
        assertEquals("4 days 1 hour 1 minute", formatter.format(duration));
    }

    @Test
    public void testFormatZeroDurationEdgeCase() {
        assertEquals("0 minutes", formatter.format(Duration.ZERO));
    }

    @Test
    public void testFormatSubMinuteDurationReturnsZeroMinutes() {
        assertEquals("0 minutes", formatter.format(Duration.ofSeconds(45)));
    }

    @Test
    public void testFormatOnlyHoursAndMinutes() {
        Duration duration = Duration.ofHours(2).plusMinutes(30);
        assertEquals("2 hours 30 minutes", formatter.format(duration));
    }

    @Test
    public void testFormatNegativeDurationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> formatter.format(Duration.ofMinutes(-5)));
    }

    @Test
    public void testFormatNullDurationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> formatter.format(null));
    }
}
