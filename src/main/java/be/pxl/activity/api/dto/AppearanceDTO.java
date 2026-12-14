package be.pxl.activity.api.dto;
import be.pxl.activity.domain.Appearance;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.format.DateTimeFormatter;
import java.util.List;
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppearanceDTO {
    private final String figure;
    private final Long appearanceId;
    private final Long disneyId;
    private final List<String> parkAttractions;
    private final String latitude;
    private final String longitude;
    private final String dateTime;
    private final String notes;
    public AppearanceDTO(Appearance appearance) {
        this.figure = appearance.getFigure();
        this.appearanceId = appearance.getId();
        this.disneyId = appearance.getDisneyId();
        this.parkAttractions = appearance.getParkAttractions();
        this.latitude = appearance.getLatitude();
        this.longitude = appearance.getLongitude();
        this.dateTime =
                appearance.getDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.notes = appearance.getNotes();
    }
    public AppearanceDTO(Appearance appearance, boolean groupedItem) {
        this.figure = null;
        this.appearanceId = appearance.getId();
        this.disneyId = null;
        this.parkAttractions = null;
        this.latitude = appearance.getLatitude();
        this.longitude = appearance.getLongitude();
        this.dateTime =
                appearance.getDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.notes = appearance.getNotes();
    }
    public String getFigure() { return figure; }
    public Long getAppearanceId() { return appearanceId; }
    public Long getDisneyId() { return disneyId; }
    public List<String> getParkAttractions() { return parkAttractions; }
    public String getLatitude() { return latitude; }
    public String getLongitude() { return longitude; }
    public String getDateTime() { return dateTime; }
    public String getNotes() { return notes; }
}