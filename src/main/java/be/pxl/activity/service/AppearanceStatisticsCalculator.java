package be.pxl.activity.service;
import be.pxl.activity.api.dto.MostFoundFigureDTO;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.domain.Appearance;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
@Component
public class AppearanceStatisticsCalculator {
    private final DurationFormatter durationFormatter;
    public AppearanceStatisticsCalculator(DurationFormatter durationFormatter) {
        this.durationFormatter = durationFormatter;
    }
    public UserStatsDTO calculateStats(List<Appearance> appearances) {
        long totalSpotted = appearances.size();
        long uniqueSpottings = appearances.stream()
                .map(Appearance::getDisneyId)
                .distinct()
                .count();
        String averageTime = calculateAverageTimeBetweenSpottings(appearances);
        MostFoundFigureDTO mostFound = findMostFoundFigure(appearances);
        return new UserStatsDTO(totalSpotted, uniqueSpottings, averageTime, mostFound);
    }
    private String calculateAverageTimeBetweenSpottings(List<Appearance> appearances) {
        if (appearances.size() < 2) {
            return durationFormatter.format(Duration.ZERO);
        }
        List<LocalDateTime> sortedTimes = appearances.stream()
                .map(Appearance::getDateTime)
                .sorted()
                .toList();
        double averageSeconds = IntStream.range(0, sortedTimes.size() - 1)
                .mapToLong(i -> Duration.between(sortedTimes.get(i), sortedTimes.get(i + 1)).getSeconds())
                .average()
                .orElse(0.0);
        return durationFormatter.format(Duration.ofSeconds(Math.round(averageSeconds)));
    }
    private MostFoundFigureDTO findMostFoundFigure(List<Appearance> appearances) {
        if (appearances.isEmpty()) {
            return null;
        }

        Map<Long, List<Appearance>> groupedByDisneyId = appearances.stream()
                .collect(Collectors.groupingBy(Appearance::getDisneyId));

        Map.Entry<Long, List<Appearance>> mostFoundEntry = groupedByDisneyId.entrySet().stream()
                .max(Comparator
                        .comparingInt((Map.Entry<Long, List<Appearance>> entry) -> entry.getValue().size())
                        .thenComparing(entry -> findLatestDateTime(entry.getValue())))
                .orElse(null);

        if (mostFoundEntry == null) {
            return null;
        }

        List<Appearance> figureAppearances = mostFoundEntry.getValue();
        String name = figureAppearances.get(0).getFigure();
        long amountOfTimesSpotted = figureAppearances.size();
        String lastTimeSpotted = findLatestDateTime(figureAppearances)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new MostFoundFigureDTO(mostFoundEntry.getKey(), name, amountOfTimesSpotted, lastTimeSpotted);
    }

    private LocalDateTime findLatestDateTime(List<Appearance> appearances) {
        return appearances.stream()
                .map(Appearance::getDateTime)
                .max(LocalDateTime::compareTo)
                .orElse(LocalDateTime.MIN);
    }
}
