package be.pxl.activity.api.dto;
import be.pxl.activity.domain.User;
public class UserDTO {
    private final String username;
    private final String email;
    private final Long userId;
    public UserDTO(User user) {
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.userId = user.getId();
    }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Long getUserId() { return userId; }
}