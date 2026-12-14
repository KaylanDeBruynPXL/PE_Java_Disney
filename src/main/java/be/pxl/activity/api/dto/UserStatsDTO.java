package be.pxl.activity.api.dto;
public class UserStatsDTO {
    private final long totalDisneyFiguresSpotted;
    private final long uniqueSpottings;
    private final String averageTimeBetweenSpottings;
    private final MostFoundFigureDTO mostFoundFgures;
    public UserStatsDTO(long totalDisneyFiguresSpotted, long uniqueSpottings,
                        String averageTimeBetweenSpottings, MostFoundFigureDTO
                                mostFoundFgures) {
        this.totalDisneyFiguresSpotted = totalDisneyFiguresSpotted;
        this.uniqueSpottings = uniqueSpottings;
        this.averageTimeBetweenSpottings = averageTimeBetweenSpottings;
        this.mostFoundFgures = mostFoundFgures;
    }
    public long getTotalDisneyFiguresSpotted() { return totalDisneyFiguresSpotted; }
    public long getUniqueSpottings() { return uniqueSpottings; }
    public String getAverageTimeBetweenSpottings() { return averageTimeBetweenSpottings; }
    public MostFoundFigureDTO getMostFoundFgures() { return mostFoundFgures; }
}