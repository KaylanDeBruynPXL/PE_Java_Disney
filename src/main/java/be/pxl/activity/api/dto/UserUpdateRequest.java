package be.pxl.activity.api.dto;
import jakarta.validation.constraints.Email;
public class UserUpdateRequest {
    @Email(message = "Invalid email format")
    private String email;
    private String password;
    public UserUpdateRequest() {}
    public UserUpdateRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}