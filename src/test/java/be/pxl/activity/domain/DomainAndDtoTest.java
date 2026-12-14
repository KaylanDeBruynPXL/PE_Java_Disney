package be.pxl.activity.domain;

import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.AppearanceRequest;
import be.pxl.activity.api.dto.UserRequest;
import be.pxl.activity.api.dto.UserUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DomainAndDtoTest {

    @Test
    public void testUserAndAppearanceRelationshipAndEquality() {
        User user1 = new User("fan1", "fan1@test.be", "pw");
        ReflectionTestUtils.setField(user1, "id", 1L);
        User user2 = new User("fan2", "fan2@test.be", "pw");
        ReflectionTestUtils.setField(user2, "id", 2L);

        Appearance appearance = new Appearance("Mickey Mouse", 4703L, null,
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 0), "Note");
        ReflectionTestUtils.setField(appearance, "id", 10L);

        appearance.setUser(user1);
        assertEquals(user1, appearance.getUser());
        assertTrue(user1.getAppearances().contains(appearance));

        appearance.setUser(user1);
        assertEquals(1, user1.getAppearances().size());

        appearance.setUser(user2);
        assertFalse(user1.getAppearances().contains(appearance));
        assertTrue(user2.getAppearances().contains(appearance));

        assertEquals(user1, user1);
        assertNotEquals(user1, user2);
        assertEquals(appearance, appearance);
        assertNotEquals(appearance, null);
        assertEquals(10L, appearance.getId());
    }

    @Test
    public void testDtoAccessors() {
        UserRequest userReq = new UserRequest();
        userReq.setUsername("u");
        userReq.setEmail("e@test.be");
        userReq.setPassword("p");
        assertEquals("u", userReq.getUsername());
        assertEquals("e@test.be", userReq.getEmail());
        assertEquals("p", userReq.getPassword());

        UserUpdateRequest updateReq = new UserUpdateRequest();
        updateReq.setEmail("e2@test.be");
        updateReq.setPassword("p2");
        assertEquals("e2@test.be", updateReq.getEmail());
        assertEquals("p2", updateReq.getPassword());

        AppearanceRequest appReq = new AppearanceRequest();
        appReq.setFigure("Goofy");
        appReq.setLatitude("50.0");
        appReq.setLongitude("5.0");
        appReq.setDateTime("2026-10-01T10:00:00");
        appReq.setNotes("Hi");
        assertEquals("Goofy", appReq.getFigure());
        assertEquals("50.0", appReq.getLatitude());
        assertEquals("5.0", appReq.getLongitude());
        assertEquals("2026-10-01T10:00:00", appReq.getDateTime());
        assertEquals("Hi", appReq.getNotes());

        Appearance a = new Appearance("Goofy", 2000L, List.of("Ride"),
                "50.0", "5.0", LocalDateTime.of(2026, 10, 1, 10, 0), "Hi");
        AppearanceDTO dto = new AppearanceDTO(a);
        assertEquals(List.of("Ride"), dto.getParkAttractions());
        assertEquals("50.0", dto.getLatitude());
        assertEquals("5.0", dto.getLongitude());
        assertEquals("2026-10-01T10:00:00", dto.getDateTime());
    }
}
