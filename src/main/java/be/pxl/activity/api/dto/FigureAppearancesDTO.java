package be.pxl.activity.api.dto;
import java.util.List;
public class FigureAppearancesDTO {
    private final String figure;
    private final Long disneyId;
    private final List<AppearanceDTO> appearances;
    public FigureAppearancesDTO(String figure, Long disneyId, List<AppearanceDTO>
            appearances) {
        this.figure = figure;
        this.disneyId = disneyId;
        this.appearances = appearances;
    }
    public String getFigure() { return figure; }
    public Long getDisneyId() { return disneyId; }
    public List<AppearanceDTO> getAppearances() { return appearances; }
}