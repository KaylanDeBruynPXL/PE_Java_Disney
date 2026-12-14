package be.pxl.activity.api;

import be.pxl.activity.api.dto.AppearanceDTO;
import be.pxl.activity.api.dto.FigureAppearancesDTO;
import be.pxl.activity.config.GlobalExceptionHandler;
import be.pxl.activity.domain.Appearance;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.ResourceNotFoundException;
import be.pxl.activity.service.AppearanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class AppearanceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AppearanceService appearanceService;

    @InjectMocks
    private AppearanceController appearanceController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(appearanceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    public void testRegisterAppearanceReturns201() throws Exception {
        Appearance appearance = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 33), "Wave!");
        ReflectionTestUtils.setField(appearance, "id", 1L);
        when(appearanceService.registerAppearance(any(), eq("fan1@test.be")))
                .thenReturn(new AppearanceDTO(appearance));

        Principal principal = () -> "fan1@test.be";

        mockMvc.perform(post("/disney/appearance")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "figure": "Mickey Mouse",
                                  "latitude": "50.95",
                                  "longitude": "5.35",
                                  "dateTime": "2026-10-01T10:33:00",
                                  "notes": "Wave!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appearanceId").value(1))
                .andExpect(jsonPath("$.disneyId").value(4703));
    }

    @Test
    public void testRegisterAppearanceMissingRequiredFieldsReturns400() throws Exception {
        Principal principal = () -> "fan1@test.be";

        mockMvc.perform(post("/disney/appearance")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "figure": "",
                                  "latitude": "",
                                  "longitude": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetAllAppearancesReturns200() throws Exception {
        Appearance appearance = new Appearance("Mickey Mouse", 4703L, List.of("Fantasmic!"),
                "50.95", "5.35", LocalDateTime.of(2026, 10, 1, 10, 33), "Wave!");
        ReflectionTestUtils.setField(appearance, "id", 1L);
        FigureAppearancesDTO group = new FigureAppearancesDTO("Mickey Mouse", 4703L,
                List.of(new AppearanceDTO(appearance, true)));
        when(appearanceService.getAllAppearancesGroupedByFigure()).thenReturn(List.of(group));

        mockMvc.perform(get("/disney/appearance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].figure").value("Mickey Mouse"))
                .andExpect(jsonPath("$[0].disneyId").value(4703))
                .andExpect(jsonPath("$[0].appearances[0].appearanceId").value(1));
    }

    @Test
    public void testDeleteAppearanceReturns200() throws Exception {
        Principal principal = () -> "fan1@test.be";

        mockMvc.perform(delete("/disney/appearance/1").principal(principal))
                .andExpect(status().isOk());

        verify(appearanceService).deleteAppearance(1L, "fan1@test.be");
    }

    @Test
    public void testDeleteAppearanceNotFoundReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("Appearance", "id", 99L))
                .when(appearanceService).deleteAppearance(99L, "fan1@test.be");
        Principal principal = () -> "fan1@test.be";

        mockMvc.perform(delete("/disney/appearance/99").principal(principal))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteAppearanceForbiddenReturns403() throws Exception {
        doThrow(new ForbiddenActionException("Forbidden"))
                .when(appearanceService).deleteAppearance(1L, "fan1@test.be");
        Principal principal = () -> "fan1@test.be";

        mockMvc.perform(delete("/disney/appearance/1").principal(principal))
                .andExpect(status().isForbidden());
    }
}
