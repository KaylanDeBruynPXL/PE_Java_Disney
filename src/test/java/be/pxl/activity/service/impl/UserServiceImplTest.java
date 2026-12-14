package be.pxl.activity.service.impl;

import be.pxl.activity.api.dto.UserDTO;
import be.pxl.activity.api.dto.UserRequest;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.api.dto.UserUpdateRequest;
import be.pxl.activity.domain.Appearance;
import be.pxl.activity.domain.User;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.exception.ResourceNotFoundException;
import be.pxl.activity.repository.AppearanceRepository;
import be.pxl.activity.repository.UserRepository;
import be.pxl.activity.service.AppearanceStatisticsCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AppearanceRepository appearanceRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AppearanceStatisticsCalculator statisticsCalculator;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    public void testRegisterUserSuccess() {
        UserRequest req = new UserRequest("fan1", "fan1@test.be", "secret");
        when(userRepository.existsByEmail("fan1@test.be")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("hashed");

        User saved = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(saved, "id", 1L);
        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDTO result = userService.registerUser(req);

        assertEquals(1L, result.getUserId());
        assertEquals("fan1", result.getUsername());
        assertEquals("fan1@test.be", result.getEmail());
    }

    @Test
    public void testRegisterUserDuplicateEmailThrowsException() {
        UserRequest req = new UserRequest("fan1", "fan1@test.be", "secret");
        when(userRepository.existsByEmail("fan1@test.be")).thenReturn(true);

        assertThrows(InvalidInputException.class, () -> userService.registerUser(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testUpdateUserSuccessEmailAndPassword() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));
        when(userRepository.existsByEmail("new@test.be")).thenReturn(false);
        when(passwordEncoder.encode("newpass")).thenReturn("newhashed");
        when(userRepository.save(loggedIn)).thenReturn(loggedIn);

        UserUpdateRequest req = new UserUpdateRequest("new@test.be", "newpass");
        UserDTO updated = userService.updateUser(1L, req, "fan1@test.be");

        assertEquals("new@test.be", updated.getEmail());
        assertEquals("newhashed", loggedIn.getPassword());
    }

    @Test
    public void testUpdateUserOnlyPasswordSuccess() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));
        when(passwordEncoder.encode("newpass")).thenReturn("newhashed");
        when(userRepository.save(loggedIn)).thenReturn(loggedIn);

        UserUpdateRequest req = new UserUpdateRequest(null, "newpass");
        UserDTO updated = userService.updateUser(1L, req, "fan1@test.be");

        assertEquals("fan1@test.be", updated.getEmail());
        assertEquals("newhashed", loggedIn.getPassword());
    }

    @Test
    public void testUpdateOtherUserThrowsForbiddenException() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));

        UserUpdateRequest req = new UserUpdateRequest(null, "newpass");
        assertThrows(ForbiddenActionException.class, () -> userService.updateUser(99L, req, "fan1@test.be"));
    }

    @Test
    public void testUpdateUserNotFoundThrowsException() {
        when(userRepository.findByEmail("unknown@test.be")).thenReturn(Optional.empty());
        UserUpdateRequest req = new UserUpdateRequest("a@b.be", null);

        assertThrows(ResourceNotFoundException.class, () -> userService.updateUser(1L, req, "unknown@test.be"));
    }

    @Test
    public void testUpdateUserWithNoFieldsThrowsInvalidInputException() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));

        UserUpdateRequest req = new UserUpdateRequest(null, null);
        assertThrows(InvalidInputException.class, () -> userService.updateUser(1L, req, "fan1@test.be"));
    }

    @Test
    public void testUpdateUserWithBlankEmailThrowsInvalidInputException() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));

        UserUpdateRequest req = new UserUpdateRequest("   ", null);
        assertThrows(InvalidInputException.class, () -> userService.updateUser(1L, req, "fan1@test.be"));
    }

    @Test
    public void testUpdateUserWithDuplicateEmailThrowsInvalidInputException() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));
        when(userRepository.existsByEmail("taken@test.be")).thenReturn(true);

        UserUpdateRequest req = new UserUpdateRequest("taken@test.be", null);
        assertThrows(InvalidInputException.class, () -> userService.updateUser(1L, req, "fan1@test.be"));
    }

    @Test
    public void testUpdateUserWithBlankPasswordThrowsInvalidInputException() {
        User loggedIn = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(loggedIn, "id", 1L);
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(loggedIn));

        UserUpdateRequest req = new UserUpdateRequest(null, "   ");
        assertThrows(InvalidInputException.class, () -> userService.updateUser(1L, req, "fan1@test.be"));
    }

    @Test
    public void testGetUserStatisticsSuccess() {
        User user = new User("fan1", "fan1@test.be", "hashed");
        ReflectionTestUtils.setField(user, "id", 1L);
        List<Appearance> appearances = List.of(
                new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"), "50.95", "5.35",
                        LocalDateTime.of(2026, 10, 1, 10, 0), "")
        );
        UserStatsDTO expected = new UserStatsDTO(1, 1, "0 minutes", null);

        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(user));
        when(appearanceRepository.findByUserId(1L)).thenReturn(appearances);
        when(statisticsCalculator.calculateStats(appearances)).thenReturn(expected);

        UserStatsDTO result = userService.getUserStatistics("fan1@test.be");

        assertSame(expected, result);
    }

    @Test
    public void testGetUserStatisticsUserNotFoundThrowsException() {
        when(userRepository.findByEmail("missing@test.be")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserStatistics("missing@test.be"));
    }
}
