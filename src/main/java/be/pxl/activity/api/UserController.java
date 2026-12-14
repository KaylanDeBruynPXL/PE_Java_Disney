package be.pxl.activity.api;
import be.pxl.activity.api.dto.UserDTO;
import be.pxl.activity.api.dto.UserRequest;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.api.dto.UserUpdateRequest;
import be.pxl.activity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping
    public ResponseEntity<UserDTO> registerUser(@RequestBody @Valid UserRequest userRequest)
    {
        UserDTO createdUser = userService.registerUser(userRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id,
                                              @RequestBody @Valid UserUpdateRequest
                                                      updateRequest,
                                              Principal principal) {
        UserDTO updatedUser = userService.updateUser(id, updateRequest, principal.getName());
        return ResponseEntity.ok(updatedUser);
    }
    @GetMapping("/stats")
    public ResponseEntity<UserStatsDTO> getUserStats(Principal principal) {
        UserStatsDTO stats = userService.getUserStatistics(principal.getName());
        return ResponseEntity.ok(stats);
    }
}