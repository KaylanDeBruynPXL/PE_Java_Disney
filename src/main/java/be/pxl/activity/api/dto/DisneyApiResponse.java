package be.pxl.activity.api.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
public class DisneyApiResponse {
    private List<DisneyCharacterData> data;
    public List<DisneyCharacterData> getData() { return data; }
    public void setData(List<DisneyCharacterData> data) { this.data = data; }
    public static class DisneyCharacterData {
        @JsonProperty("_id")
        private Long id;
        private String name;
        private List<String> parkAttractions;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<String> getParkAttractions() { return parkAttractions; }
        public void setParkAttractions(List<String> parkAttractions) { this.parkAttractions =
                parkAttractions; }
    }
}