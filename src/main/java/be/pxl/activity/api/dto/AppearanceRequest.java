package be.pxl.activity.api.dto;
import jakarta.validation.constraints.NotBlank;
public class AppearanceRequest {
    @NotBlank(message = "Figure is required")
    private String figure;
    @NotBlank(message = "Latitude is required")
    private String latitude;
    @NotBlank(message = "Longitude is required")
    private String longitude;
    private String dateTime;
    private String notes;
    public AppearanceRequest() {}
    public AppearanceRequest(String figure, String latitude, String longitude, String
            dateTime, String notes) {
        this.figure = figure;
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateTime = dateTime;
        this.notes = notes;
    }
    public String getFigure() { return figure; }
    public void setFigure(String figure) { this.figure = figure; }
    public String getLatitude() { return latitude; }
    public void setLatitude(String latitude) { this.latitude = latitude; }
    public String getLongitude() { return longitude; }
    public void setLongitude(String longitude) { this.longitude = longitude; }
    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}