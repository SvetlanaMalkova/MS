package com.itm.space.backendresources;

import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class UserControllerIntegrationTest extends BaseIntegrationTest {

    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "MODERATOR")
    void shouldCreateUserSuccessfully() throws Exception {
        UserRequest userRequest = new UserRequest(
                "testuser",
                "test@test.com",
                "password123",
                "Test",
                "User"
        );
        doNothing().when(userService).createUser(any(UserRequest.class));
        mvc.perform(requestWithContent(post("/api/users"), userRequest))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void shouldReturnBadRequestOnInvalidUserRequest() throws Exception {
        UserRequest invalidRequest = new UserRequest(
                "",
                "not-an-email",
                "123",
                "",
                ""
        );
        mvc.perform(requestWithContent(post("/api/users"), invalidRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void shouldGetUserByIdSuccessfully() throws Exception {
        UUID userId = UUID.randomUUID();
        UserResponse userResponse = new UserResponse(
                "Test",
                "User",
                "test@test.com",
                List.of("ROLE_MODERATOR"),
                List.of("Moderator")
        );
        when(userService.getUserById(userId)).thenReturn(userResponse);
        mvc.perform(requestToJson(get("/api/users/{id}", userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"))
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_MODERATOR"))
                .andExpect(jsonPath("$.groups[0]").value("Moderator"));
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void shouldReturnHelloWithUsername() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnUnauthorizedWhenNotAuthenticated() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturnForbiddenWhenNotModerator() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello")))
                .andExpect(status().isForbidden());
    }
}


