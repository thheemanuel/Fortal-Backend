package com.pvt.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pvt.dto.RegistrationRequestDTO;
import com.pvt.entity.CharityOrganization;
import com.pvt.entity.Company;
import com.pvt.repository.CharityRepository;
import com.pvt.repository.CompanyRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistrationController.class)
public class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private CharityRepository charityRepository;

    @MockBean
    private TeamRepository teamRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private RegistrationRequestDTO validRequest;

    @BeforeEach
    public void setup() {
        validRequest = new RegistrationRequestDTO();
        validRequest.setUsername("testuser");
        validRequest.setPassword("password");
        validRequest.setName("Test User");
        validRequest.setVoucherCode("VALID_VOUCHER");
        validRequest.setCreateNewTeam(true);
        validRequest.setTeamName("New Team");
        validRequest.setCharityName("Charity Name");
        validRequest.setDonationGoal("1000");

        Mockito.when(companyRepository.existsByVoucherCode("VALID_VOUCHER")).thenReturn(true);
        Mockito.when(companyRepository.findByVoucherCode("VALID_VOUCHER")).thenReturn(new Company());
        Mockito.when(charityRepository.findByCharityName("Charity Name")).thenReturn(new CharityOrganization());
    }

    @Test
    public void whenValidRequest_thenReturns201() throws Exception {
        Mockito.when(userRepository.existsByUsername("testuser")).thenReturn(false);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    public void whenUsernameExists_thenReturns409() throws Exception {
        Mockito.when(userRepository.existsByUsername("testuser")).thenReturn(true);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Username already exists"));
    }

    @Test
    public void whenInvalidVoucherCode_thenReturns400() throws Exception {
        Mockito.when(companyRepository.existsByVoucherCode("VALID_VOUCHER")).thenReturn(false);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Not a valid voucher code"));
    }

    @Test
    public void whenTeamNameExists_thenReturns400() throws Exception {
        validRequest.setCreateNewTeam(true);
        Mockito.when(teamRepository.existsByTeamName("New Team")).thenReturn(true);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Team name already exists"));
    }

    @Test
    public void whenCharityNotFound_thenReturns400() throws Exception {
        validRequest.setCreateNewTeam(true);
        Mockito.when(charityRepository.findByCharityName("Charity Name")).thenReturn(null);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Charity organization not found"));
    }

    @Test
    public void whenInvalidDonationGoal_thenReturns400() throws Exception {
        validRequest.setDonationGoal("invalid");

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid donation goal format"));
    }

    @Test
    public void whenTeamNotFound_thenReturns400() throws Exception {
        validRequest.setCreateNewTeam(false);
        Mockito.when(teamRepository.findByTeamName("New Team")).thenReturn(null);

        mockMvc.perform(post("/app/registerUser")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Team not found"));
    }
}
