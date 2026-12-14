package be.pxl.activity.config;

import be.pxl.activity.domain.User;
import be.pxl.activity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    public void testLoadUserByUsernameSuccess() {
        User user = new User("fan1", "fan1@test.be", "hashedPw");
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("fan1@test.be");

        assertEquals("fan1@test.be", details.getUsername());
        assertEquals("hashedPw", details.getPassword());
    }

    @Test
    public void testLoadUserByUsernameNotFoundThrowsException() {
        when(userRepository.findByEmail("missing@test.be")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@test.be"));
    }
}
