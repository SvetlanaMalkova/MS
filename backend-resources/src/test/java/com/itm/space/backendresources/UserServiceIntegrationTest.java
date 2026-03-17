package com.itm.space.backendresources;

import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.mapper.UserMapper;
import com.itm.space.backendresources.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.MappingsRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;

import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class UserServiceIntegrationTest extends BaseIntegrationTest {

    @MockBean
    private Keycloak keycloakClient;

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    private RealmResource realmResource;
    private UsersResource usersResource;
    private UserResource userResource;

    @BeforeEach
    void setUp() {
        realmResource = org.mockito.Mockito.mock(RealmResource.class);
        usersResource = org.mockito.Mockito.mock(UsersResource.class);
        userResource = org.mockito.Mockito.mock(UserResource.class);

        when(keycloakClient.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
    }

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
        Response response = Response.created(new URI("/users/test-id")).build();
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);

        userService.createUser(userRequest);
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void shouldGetUserByIdSuccessfully() {
        UUID userId = UUID.randomUUID();

        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setId(userId.toString());
        userRepresentation.setFirstName("Test");
        userRepresentation.setLastName("User");
        userRepresentation.setEmail("test@test.com");

        RoleRepresentation role = new RoleRepresentation();
        role.setName("ROLE_MODERATOR");

        GroupRepresentation group = new GroupRepresentation();
        group.setName("Moderators");

        MappingsRepresentation mappings = new MappingsRepresentation();
        mappings.setRealmMappings(List.of(role));

        RoleMappingResource roleMappingResource = org.mockito.Mockito.mock(RoleMappingResource.class);

        when(usersResource.get(userId.toString())).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.getAll()).thenReturn(mappings);
        when(userResource.groups()).thenReturn(List.of(group));

        UserResponse result = userService.getUserById(userId);

        assertNotNull(result);
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getLastName());
        assertEquals("test@test.com", result.getEmail());
        assertEquals(List.of("ROLE_MODERATOR"), result.getRoles());
        assertEquals(List.of("Moderators"), result.getGroups());
    }
}

