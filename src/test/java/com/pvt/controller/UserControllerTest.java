package com.pvt.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.pvt.authentication.SessionManager;
import com.pvt.entity.Company;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.CompanyRepository;
import com.pvt.repository.UserRepository;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private SessionManager sessionManager;
    
    private User user;
    private String username;
    private String rawPassword;
    private String encodedPassword;

    @BeforeEach
    public void setup() {
        username = "alice@test.com";
        rawPassword = "123";
        encodedPassword = new BCryptPasswordEncoder().encode(rawPassword);

        user = new User();
        user.setUsername(username);
        user.setPassword(encodedPassword); // Store encoded password
        user.setName("Alice");

        Team team = new Team();
        team.setTeamName("Developers");
        user.setTeam(team);

        Company company = new Company();
        company.setName("Techy");
        user.setCompany(company);

        user.setTeam(team);
        team.getMembers().add(user);
        team.setCompany(company);

        Mockito.when(userRepository.findByUsername(username)).thenReturn(user);
        Mockito.when(userRepository.findAll()).thenReturn(Arrays.asList(user));
        Mockito.when(userRepository.existsByUsername(username)).thenReturn(true);
        Mockito.when(userRepository.save(any(User.class))).thenReturn(user);
        Mockito.when(companyRepository.existsByVoucherCode(anyString())).thenReturn(true);
        Mockito.when(companyRepository.findByVoucherCode(anyString())).thenReturn(company);
        Mockito.when(sessionManager.createSession(user.getId(), user.getUsername())).thenReturn("session_token");
    }

    @Test
    public void testGetUsers() throws Exception {
        mockMvc.perform(get("/app/all/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value(username));
    }

    @Test
    public void testGetUserByUsername() throws Exception {
        mockMvc.perform(get(String.format("/app/user/%s", username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    public void testDoesUserExist() throws Exception {
        mockMvc.perform(get(String.format("/app/userExists/%s", username)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testDeleteUserByUsername() throws Exception {
        mockMvc.perform(delete(String.format("/app/user/%s", username)))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted successfully"));
    }

    @Test
    public void testLoginUser() throws Exception {
        mockMvc.perform(post("/app/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("{\"username\": \"%s\", \"password\": \"%s\"}", username, rawPassword)))
                .andExpect(status().isOk())
                .andExpect(content().string("session_token"));
    }

    @Test
    public void testLoginUserInvalidPassword() throws Exception {
        mockMvc.perform(post("/app/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("{\"username\": \"%s\", \"password\": \"%s\"}", username, "wrongpassword")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid username or password"));
    }

    @Test
    public void testLoginUserNotFound() throws Exception {
        mockMvc.perform(post("/app/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"nosuchusername\", \"password\": \"wrongpassword\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("User not found"));
    }

    @Test
    public void testLogoutUser() throws Exception {
        mockMvc.perform(post("/app/logout")
                .header("Authorization", "Bearer session_token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Logout successful"));
    }
}
