package be.pxl.activity.service.impl;

import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.AppearanceRequest;
import be.pxl.activity.api.dto.DisneyApiResponse;
import be.pxl.activity.api.dto.FigureAppearancesDTO;
import be.pxl.activity.domain.Appearance;
import be.pxl.activity.domain.User;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.exception.ResourceNotFoundException;
import be.pxl.activity.repository.AppearanceRepository;
import be.pxl.activity.repository.UserRepository;
import be.pxl.activity.service.DisneyApiService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AppearanceServiceImplTest {

    @Mock
    private AppearanceRepository appearanceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DisneyApiService disneyApiService;

    @InjectMocks
    private AppearanceServiceImpl appearanceService;

    @Test
    public void testRegisterAppearanceSuccessWithDefaultNotes() {
        User user = new User("fan1", "fan1@test.be", "pw");
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(user));

        DisneyApiResponse.DisneyCharacterData charData = new DisneyApiResponse.DisneyCharacterData();
        charData.setId(4703L);
        charData.setName("Mickey Mouse");
        charData.setParkAttractions(List.of("Fantasmic!"));
        when(disneyApiService.findExactCharacterByName("Mickey Mouse")).thenReturn(charData);

        Appearance saved = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 33), "");
        ReflectionTestUtils.setField(saved, "id", 10L);
        when(appearanceRepository.save(any(Appearance.class))).thenReturn(saved);

        AppearanceRequest req = new AppearanceRequest("Mickey Mouse", "50.95", "5.35", "2026-10-01T10:33:00", null);
        AppearanceDTO dto = appearanceService.registerAppearance(req, "fan1@test.be");

        assertEquals(10L, dto.getAppearanceId());
        assertEquals(4703L, dto.getDisneyId());
        assertEquals("", dto.getNotes());
        assertEquals("Mickey Mouse", dto.getFigure());
    }

    @Test
    public void testRegisterAppearanceWithNullDateTimeDefaultsToNow() {
        User user = new User("fan1", "fan1@test.be", "pw");
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(user));

        DisneyApiResponse.DisneyCharacterData charData = new DisneyApiResponse.DisneyCharacterData();
        charData.setId(4703L);
        charData.setName("Mickey Mouse");
        charData.setParkAttractions(List.of("Fantasmic!"));
        when(disneyApiService.findExactCharacterByName("Mickey Mouse")).thenReturn(charData);
        when(appearanceRepository.save(any(Appearance.class))).thenAnswer(inv -> {
            Appearance a = inv.getArgument(0);
            ReflectionTestUtils.setField(a, "id", 11L);
            return a;
        });

        AppearanceRequest req = new AppearanceRequest("Mickey Mouse", "50.95", "5.35", null, "Wave!");
        AppearanceDTO dto = appearanceService.registerAppearance(req, "fan1@test.be");

        assertEquals(11L, dto.getAppearanceId());
        assertNotNull(dto.getDateTime());
        assertEquals("Wave!", dto.getNotes());
    }

    @Test
    public void testRegisterAppearanceInvalidDateThrowsException() {
        User user = new User("fan1", "fan1@test.be", "pw");
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(user));

        AppearanceRequest req = new AppearanceRequest("Mickey Mouse", "50.95", "5.35", "not-a-date", "notes");

        assertThrows(InvalidInputException.class, () -> appearanceService.registerAppearance(req, "fan1@test.be"));
        verify(appearanceRepository, never()).save(any());
    }

    @Test
    public void testGetAllAppearancesGroupedByFigure() {
        Appearance a1 = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 0), "One");
        ReflectionTestUtils.setField(a1, "id", 1L);
        Appearance a2 = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.96", "5.36", LocalDateTime.of(2026, 10, 1, 11, 0), "Two");
        ReflectionTestUtils.setField(a2, "id", 2L);
        Appearance a3 = new Appearance("Donald Duck", 1947L, List.of("PhilharMagic"),
                "50.97", "5.37", LocalDateTime.of(2026, 10, 1, 12, 0), "Three");
        ReflectionTestUtils.setField(a3, "id", 3L);

        when(appearanceRepository.findAll()).thenReturn(List.of(a1, a2, a3));

        List<FigureAppearancesDTO> grouped = appearanceService.getAllAppearancesGroupedByFigure();

        assertEquals(2, grouped.size());
        FigureAppearancesDTO mickeyGroup = grouped.stream()
                .filter(g -> g.getDisneyId().equals(4703L))
                .findFirst()
                .orElseThrow();
        assertEquals("Mickey Mouse", mickeyGroup.getFigure());
        assertEquals(2, mickeyGroup.getAppearances().size());
        assertNull(mickeyGroup.getAppearances().get(0).getFigure());
        assertNull(mickeyGroup.getAppearances().get(0).getDisneyId());
        assertNull(mickeyGroup.getAppearances().get(0).getParkAttractions());
    }

    @Test
    public void testDeleteAppearanceSuccess() {
        User owner = new User("fan1", "fan1@test.be", "pw");
        ReflectionTestUtils.setField(owner, "id", 1L);
        Appearance appearance = new Appearance("Mickey Mouse", 4703L, List.of(),
                "50.95", "5.35", LocalDateTime.now(), "");
        ReflectionTestUtils.setField(appearance, "id", 5L);
        appearance.setUser(owner);

        when(appearanceRepository.findById(5L)).thenReturn(Optional.of(appearance));
        when(userRepository.findByEmail("fan1@test.be")).thenReturn(Optional.of(owner));

        appearanceService.deleteAppearance(5L, "fan1@test.be");

        verify(appearanceRepository).delete(appearance);
    }

    @Test
    public void testDeleteAppearanceNotFoundThrowsException() {
        when(appearanceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> appearanceService.deleteAppearance(99L, "fan1@test.be"));
    }

    @Test
    public void testDeleteOtherUserAppearanceThrowsForbiddenException() {
        User owner = new User("owner", "owner@test.be", "pw");
        ReflectionTestUtils.setField(owner, "id", 1L);
        User intruder = new User("intruder", "intruder@test.be", "pw");
        ReflectionTestUtils.setField(intruder, "id", 2L);

        Appearance appearance = new Appearance("Mickey Mouse", 4703L, List.of(),
                "50.95", "5.35", LocalDateTime.now(), "");
        ReflectionTestUtils.setField(appearance, "id", 5L);
        appearance.setUser(owner);

        when(appearanceRepository.findById(5L)).thenReturn(Optional.of(appearance));
        when(userRepository.findByEmail("intruder@test.be")).thenReturn(Optional.of(intruder));

        assertThrows(ForbiddenActionException.class,
                () -> appearanceService.deleteAppearance(5L, "intruder@test.be"));
        verify(appearanceRepository, never()).delete(any());
    }
}
