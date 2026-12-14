package be.pxl.activity.api;

import be.pxl.activity.api.dto.MostFoundFigureDTO;
import be.pxl.activity.api.dto.UserDTO;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.config.GlobalExceptionHandler;
import be.pxl.activity.domain.User;
import be.pxl.activity.exception.ForbiddenActionException;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.service.UserService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    public void testRegisterUserReturns201() throws Exception {
        User user = new User("disneyfan1", "disney@test.be", "secret");
        ReflectionTestUtils.setField(user, "id", 123L);
        when(userService.registerUser(any())).thenReturn(new UserDTO(user));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "disneyfan1",
                                  "email": "disney@test.be",
                                  "password": "secret"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(123))
                .andExpect(jsonPath("$.username").value("disneyfan1"))
                .andExpect(jsonPath("$.email").value("disney@test.be"));
    }

    @Test
    public void testRegisterUserInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "",
                                  "email": "not-an-email",
                                  "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testRegisterUserDuplicateEmailReturns400() throws Exception {
        when(userService.registerUser(any())).thenThrow(new InvalidInputException("Email is already in use"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "disneyfan1",
                                  "email": "disney@test.be",
                                  "password": "secret"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testUpdateUserReturns200() throws Exception {
        User user = new User("disneyfan1", "new@test.be", "secret");
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userService.updateUser(eq(1L), any(), eq("disney@test.be"))).thenReturn(new UserDTO(user));

        Principal principal = () -> "disney@test.be";

        mockMvc.perform(put("/users/1")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "new@test.be"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@test.be"));
    }

    @Test
    public void testUpdateOtherUserReturns403() throws Exception {
        when(userService.updateUser(eq(99L), any(), eq("disney@test.be")))
                .thenThrow(new ForbiddenActionException("Forbidden"));

        Principal principal = () -> "disney@test.be";

        mockMvc.perform(put("/users/99")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "password": "newpassword"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetUserStatsReturns200() throws Exception {
        MostFoundFigureDTO mostFound = new MostFoundFigureDTO(4703L, "Mickey Mouse", 2, "2026-10-01T10:33:00");
        UserStatsDTO stats = new UserStatsDTO(3, 2, "1 day 3 hours 17 minutes", mostFound);
        when(userService.getUserStatistics("disney@test.be")).thenReturn(stats);

        Principal principal = () -> "disney@test.be";

        mockMvc.perform(get("/users/stats").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisneyFiguresSpotted").value(3))
                .andExpect(jsonPath("$.uniqueSpottings").value(2))
                .andExpect(jsonPath("$.mostFoundFgures.disneyId").value(4703));
    }
}
