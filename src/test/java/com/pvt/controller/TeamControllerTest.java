package com.pvt.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.test.web.servlet.MockMvc;

import com.pvt.entity.CharityOrganization;
import com.pvt.entity.Company;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.CharityRepository;
import com.pvt.repository.CompanyRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

@WebMvcTest(TeamController.class)
public class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeamRepository teamRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CharityRepository charityRepository;

    private Team team;
    private String teamName;
    private Company company;
    private User user;

    @BeforeEach
    public void setup() {
        teamName = "Developers";

        company = new Company();
        company.setName("Techy");

        team = new Team();
        team.setTeamName(teamName);
        team.setDonationGoal(1000);
        team.setFundraiserBox(500);
        team.setCompany(company);

        user = new User();
        user.setUsername("alice@test.com");
        user.setTeam(team);

        Mockito.when(teamRepository.findByTeamName(teamName)).thenReturn(team);
        Mockito.when(teamRepository.findAll()).thenReturn(Arrays.asList(team));
        Mockito.when(teamRepository.existsByTeamName(teamName)).thenReturn(true);
        Mockito.when(companyRepository.findByName("Techy")).thenReturn(company);
        Mockito.when(teamRepository.findByCompany(company)).thenReturn(Arrays.asList(team));
        Mockito.when(userRepository.findByUsername("alice@test.com")).thenReturn(user);
        Mockito.when(teamRepository.findChallengeableTeams()).thenReturn(Arrays.asList(team));
    }

    @Test
    public void testGetCharityNames() throws Exception {
        CharityOrganization charity = new CharityOrganization();
        charity.setCharityName("Charity1");
        Mockito.when(charityRepository.findAll()).thenReturn(Arrays.asList(charity));

        mockMvc.perform(get("/app/all/charities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Charity1"));
    }

    @Test
    public void testGetTeamNames() throws Exception {
        mockMvc.perform(get("/app/all/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(teamName));
    }

    @Test
    public void testDoesTeamExist() throws Exception {
        mockMvc.perform(get(String.format("/app/teamExists/%s", teamName)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testGetTeamNamesByCompany() throws Exception {
        String companyName = "Techy";

        mockMvc.perform(get(String.format("/app/all/teams/%s", companyName)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(teamName));
    }

    @Test
    public void testGetTeamsWithBox() throws Exception {
        mockMvc.perform(get("/app/all/teamswithbox"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value(teamName))
                .andExpect(jsonPath("$[0].fundraiserBox").value(500.0));
    }

    @Test
    public void testCheckIfGoalReached() throws Exception {
        mockMvc.perform(get(String.format("/app/team/%s/checkGoal", "alice@test.com")))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    public void testGetDonatedAmount() throws Exception {
        mockMvc.perform(get(String.format("/app/team/%s/donatedAmount", "alice@test.com")))
                .andExpect(status().isOk())
                .andExpect(content().string("500.0"));
    }

    @Test
    public void testGetDonationGoal() throws Exception {
        mockMvc.perform(get(String.format("/app/team/%s/donationGoal", "alice@test.com")))
                .andExpect(status().isOk())
                .andExpect(content().string("1000.0"));
    }

    @Test
    public void testGetTeam() throws Exception {
        mockMvc.perform(get(String.format("/app/team/%s", "alice@test.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(teamName))
                .andExpect(jsonPath("$.fundraiserBox").value(500.0));
    }

    @Test
    public void testGetTeamByName() throws Exception {
        mockMvc.perform(get(String.format("/app/team/byTeamName/%s", teamName)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(teamName))
                .andExpect(jsonPath("$.fundraiserBox").value(500.0));
    }

    @Test
    public void testDeleteUserByUsername() throws Exception {
        mockMvc.perform(delete(String.format("/app/team/%s", "alice@test.com")))
                .andExpect(status().isOk())
                .andExpect(content().string("Team deleted successfully"));
    }

    @Test
    public void testDeleteTeamsWithNullTeamNames() throws Exception {
        Team nullNameTeam = new Team();
        nullNameTeam.setTeamName(null);
        Mockito.when(teamRepository.findByTeamNameIsNull()).thenReturn(Arrays.asList(nullNameTeam));

        mockMvc.perform(delete("/app/team/nullteamnames"))
                .andExpect(status().isOk())
                .andExpect(content().string("Teams with null names deleted successfully"));
    }

    @Test
    public void testUpdateFundraiserBox() throws Exception {
        mockMvc.perform(patch(String.format("/app/team/%s", "alice@test.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fundraiserBox\": 700.0}"))
                .andExpect(status().isOk())
                .andExpect(content().string("FundraiserBox updated successfully"));
    }
}
