package be.pxl.activity.api.dto;
public class MostFoundFigureDTO {
    private final Long disneyId;
    private final String name;
    private final long amountOfTimesSpotted;
    private final String lastTimeSpotted;
    public MostFoundFigureDTO(Long disneyId, String name, long amountOfTimesSpotted, String
            lastTimeSpotted) {
        this.disneyId = disneyId;
        this.name = name;
        this.amountOfTimesSpotted = amountOfTimesSpotted;
        this.lastTimeSpotted = lastTimeSpotted;
    }
    public Long getDisneyId() { return disneyId; }
    public String getName() { return name; }
    public long getAmountOfTimesSpotted() { return amountOfTimesSpotted; }
    public String getLastTimeSpotted() { return lastTimeSpotted; }
}