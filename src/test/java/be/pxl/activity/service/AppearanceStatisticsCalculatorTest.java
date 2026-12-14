package be.pxl.activity.service;

import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.domain.Appearance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AppearanceStatisticsCalculatorTest {

    private AppearanceStatisticsCalculator calculator;

    @BeforeEach
    public void setup() {
        calculator = new AppearanceStatisticsCalculator(new DurationFormatter());
    }

    @Test
    public void testCalculateStatsWithMultipleAppearances() {
        Appearance a1 = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 0), "");
        Appearance a2 = new Appearance("Donald Duck", 1947L, List.of("PhilharMagic"),
                "50.96", "5.36", LocalDateTime.of(2026, 10, 2, 12, 0), "");
        Appearance a3 = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.97", "5.37", LocalDateTime.of(2026, 10, 3, 14, 0), "");

        UserStatsDTO stats = calculator.calculateStats(List.of(a1, a2, a3));

        assertEquals(3, stats.getTotalDisneyFiguresSpotted());
        assertEquals(2, stats.getUniqueSpottings());
        assertEquals("1 day 2 hours", stats.getAverageTimeBetweenSpottings());
        assertNotNull(stats.getMostFoundFgures());
        assertEquals(4703L, stats.getMostFoundFgures().getDisneyId());
        assertEquals("Mickey Mouse", stats.getMostFoundFgures().getName());
        assertEquals(2, stats.getMostFoundFgures().getAmountOfTimesSpotted());
        assertEquals("2026-10-03T14:00:00", stats.getMostFoundFgures().getLastTimeSpotted());
    }

    @Test
    public void testCalculateStatsSingleAppearance() {
        Appearance a1 = new Appearance("Goofy", 2000L, List.of(),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 33), "Hi");

        UserStatsDTO stats = calculator.calculateStats(List.of(a1));

        assertEquals(1, stats.getTotalDisneyFiguresSpotted());
        assertEquals(1, stats.getUniqueSpottings());
        assertEquals("0 minutes", stats.getAverageTimeBetweenSpottings());
        assertEquals("Goofy", stats.getMostFoundFgures().getName());
        assertEquals(1, stats.getMostFoundFgures().getAmountOfTimesSpotted());
    }

    @Test
    public void testCalculateStatsEmptyListEdgeCase() {
        UserStatsDTO stats = calculator.calculateStats(Collections.emptyList());

        assertEquals(0, stats.getTotalDisneyFiguresSpotted());
        assertEquals(0, stats.getUniqueSpottings());
        assertEquals("0 minutes", stats.getAverageTimeBetweenSpottings());
        assertNull(stats.getMostFoundFgures());
    }
}
