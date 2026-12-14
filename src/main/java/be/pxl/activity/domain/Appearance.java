package be.pxl.activity.domain;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "appearances")
public class Appearance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String figure;
    @Column(nullable = false)
    private Long disneyId;
    @ElementCollection
    @CollectionTable(name = "appearance_park_attractions", joinColumns = @JoinColumn(name = "appearance_id"))
    @Column(name = "attraction")
    private List<String> parkAttractions = new ArrayList<>();
    @Column(nullable = false)
    private String latitude;
    @Column(nullable = false)
    private String longitude;
    @Column(nullable = false)
    private LocalDateTime dateTime;
    @Column(nullable = false)
    private String notes;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    public Appearance() {}
    public Appearance(String figure, Long disneyId, List<String> parkAttractions, String latitude, String longitude, LocalDateTime dateTime, String notes) {
        this.figure = figure;
        this.disneyId = disneyId;
        this.parkAttractions = parkAttractions != null ? parkAttractions : new ArrayList<>();
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateTime = dateTime;
        this.notes = notes;
    }
    public void setUser(User user) {
        if (this.user != null) {
            if (this.user.equals(user)) {
                return;
            }
            this.user.removeAppearance(this);
        }
        this.user = user;
        if (user != null) {
            user.addAppearance(this);
        }
    }

    public Long getId() { return id; }
    public String getFigure() { return figure; }
    public void setFigure(String figure) { this.figure = figure; }
    public Long getDisneyId() { return disneyId; }
    public void setDisneyId(Long disneyId) { this.disneyId = disneyId; }
    public List<String> getParkAttractions() { return parkAttractions; }
    public void setParkAttractions(List<String> parkAttractions) {
        this.parkAttractions = parkAttractions != null ? parkAttractions : new ArrayList<>();
    }
    public String getLatitude() { return latitude; }
    public void setLatitude(String latitude) { this.latitude = latitude; }
    public String getLongitude() { return longitude; }
    public void setLongitude(String longitude) { this.longitude = longitude; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public User getUser() { return user; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appearance that = (Appearance) o;
        return id != null ? id.equals(that.id) : that.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}