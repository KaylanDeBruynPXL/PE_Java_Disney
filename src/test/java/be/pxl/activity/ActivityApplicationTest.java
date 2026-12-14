package be.pxl.activity;

import be.pxl.activity.config.WebSecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

class ActivityApplicationTest {

    @Test
    void restClientBeanIsCreated() {
        ActivityApplication app = new ActivityApplication();
        RestClient client = app.restClient(RestClient.builder());
        assertNotNull(client);
    }

    @Test
    void passwordEncoderMatchesRawPassword() {
        WebSecurityConfiguration config = new WebSecurityConfiguration();
        PasswordEncoder encoder = config.passwordEncoder();
        String encoded = encoder.encode("secret");
        assertTrue(encoder.matches("secret", encoded));
    }
}
