package be.kdg.int5.banditbackend.adapters.in.controllers;

import be.kdg.int5.banditbackend.platform.adapters.in.controllers.user.UserQueryController;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByEmailOrUserNameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByUsernameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserQueryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("User Controller Tests")
class UserControllerTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    LoadUserByIdUseCase loadUserByIdUseCase;

    @MockitoBean
    LoadAllUsersUseCase loadAllUsersUseCase;

    @MockitoBean
    LoadUserByUsernameUseCase loadUserByUsernameUseCase;

    @MockitoBean
    LoadUserByEmailUseCase loadUserByEmailUseCase;

    @MockitoBean
    LoadAllUsersByEmailUseCase loadAllUsersByEmailUseCase;

    @MockitoBean
    LoadAllMatchingUsersByUsernameUseCase loadAllMatchingUsersByUsernameUseCase;

    @MockitoBean
    LoadAllMatchingUsersByEmailOrUserNameUseCase loadAllMatchingUsersByEmailOrUserNameUseCase;

    @Test
    void getAllUsers_returnsListOfUsers() throws Exception {
        User user1 = new User(UserId.create(), "john", "john@test.com", "John", "Doe", Role.USER, "kc-1");
        User user2 = new User(UserId.create(), "jane", "jane@test.com", "Jane", "Doe", Role.USER, "kc-2");

        when(loadAllUsersUseCase.loadAllUsers()).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].username").value("john"))
                .andExpect(jsonPath("$[1].username").value("jane"));
    }

    @Test
    void getUserById_returnsUser() throws Exception {
        UserId userId = UserId.create();
        User user = new User(userId, "testuser", "test@example.com", "Test", "User", Role.USER, "kc-test");

        when(loadUserByIdUseCase.loadUserById(any())).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/" + userId.uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void getUserById_returnsNotFoundWhenUserDoesNotExist() throws Exception {
        when(loadUserByIdUseCase.loadUserById(any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/" + UserId.create().uuid()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUserByUsername_returnsUser() throws Exception {
        User user = new User(UserId.create(), "uniqueuser", "unique@test.com", "Unique", "User", Role.USER, "kc-unique");

        when(loadUserByUsernameUseCase.loadUserByUsername(any())).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/username/uniqueuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("uniqueuser"));
    }

    @Test
    void getUserByEmail_returnsUser() throws Exception {
        User user = new User(UserId.create(), "emailuser", "email@test.com", "Email", "User", Role.USER, "kc-email");

        when(loadUserByEmailUseCase.loadUserByEmail(any())).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/email/email@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("email@test.com"));
    }

    @Test
    void searchUsersByUsername_returnsMatchingUsers() throws Exception {
        User user1 = new User(UserId.create(), "searchuser1", "s1@test.com", "Search", "One", Role.USER, "kc-s1");
        User user2 = new User(UserId.create(), "searchuser2", "s2@test.com", "Search", "Two", Role.USER, "kc-s2");

        when(loadAllMatchingUsersByUsernameUseCase.loadAllMatchingUsersUserName(any())).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/users/search/username").param("username", "search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAllUsers_returnsEmptyListWhenNoUsers() throws Exception {
        when(loadAllUsersUseCase.loadAllUsers()).thenReturn(List.of());

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
