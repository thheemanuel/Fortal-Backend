package com.pvt.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.pvt.entity.Challenge;
import com.pvt.entity.Challenge.ChallengeStatus;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.ChallengeRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

import java.util.Collections;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(ChallengeController.class)
public class ChallengeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChallengeRepository challengeRepository;

    @MockBean
    private TeamRepository teamRepository;

    @MockBean
    private UserRepository userRepository;

    private User user1;
    private User user2;
    private Team team1;
    private Team team2;
    private Challenge challenge;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setUsername("alice@test.com");
        user1.setId(1);

        user2 = new User();
        user2.setUsername("bob@test.com");
        user2.setId(2);

        team1 = new Team();
        team1.setId(1);
        team1.setTeamName("Team Alice");
        team1.setMembers(Collections.singletonList(user1));

        team2 = new Team();
        team2.setId(2);
        team2.setTeamName("Team Bob");
        team2.setMembers(Collections.singletonList(user2));

        user1.setTeam(team1);
        user2.setTeam(team2);

        challenge = new Challenge(team1.getTeamName() + " vs " + team2.getTeamName(), "Challenge Description", team1,
                team2);
    }

    @Test
    void testGetChallenge() throws Exception {
        when(userRepository.findByUsername("alice@test.com")).thenReturn(user1);

        team1.setChallengeAsChallenger(challenge);
        team2.setChallengesAsChallenged(Collections.singletonList(challenge));

        mockMvc.perform(get("/app/alice@test.com/challenge"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value(team1.getTeamName() + " vs " + team2.getTeamName()))
                .andExpect(jsonPath("$[0].description").value("Challenge Description"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void testPostCreateChallenge() throws Exception {
        when(userRepository.findByUsername("alice@test.com")).thenReturn(user1);
        when(teamRepository.findByTeamName("Team Bob")).thenReturn(team2);
        when(challengeRepository.save(any(Challenge.class))).thenReturn(challenge);

        String requestBody = "{\"name\": \"Team Alice vs Team Bob\", \"description\": \"Challenge Description\", \"teamtochallenge\": \"Team Bob\"}";

        mockMvc.perform(post("/app/alice@test.com/createchallenge")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Team Alice vs Team Bob"))
                .andExpect(jsonPath("$.description").value("Challenge Description"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testAcceptChallenge() throws Exception {
        when(userRepository.findByUsername("bob@test.com")).thenReturn(user2);
        when(teamRepository.findByTeamName("Team Alice")).thenReturn(team1);

        challenge.setStatus(ChallengeStatus.PENDING);
        team1.setChallengeAsChallenger(challenge);

        String requestBody = "{\"challengingTeamName\": \"Team Alice\"}";

        mockMvc.perform(post("/app/bob@test.com/acceptchallenge")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("Challenge status updated successfully to ACCEPTED"));
    }

    @Test
    void testDeleteAllChallenges() throws Exception {
        mockMvc.perform(delete("/app/challenges"))
                .andExpect(status().isOk())
                .andExpect(content().string("All challenges have been deleted successfully."));
    }

    @Test
    void testDeleteTakeBackChallenge() throws Exception {
        when(userRepository.findByUsername("alice@test.com")).thenReturn(user1);

        team1.setChallengeAsChallenger(challenge);

        mockMvc.perform(delete("/app/alice@test.com/take-back-challenge"))
                .andExpect(status().isOk())
                .andExpect(content().string("Challenge taken back and deleted successfully"));
    }

    @Test
    void testUpdateChallengeDescription() throws Exception {
        when(userRepository.findByUsername("alice@test.com")).thenReturn(user1);

        challenge.setStatus(ChallengeStatus.ACCEPTED);
        team1.setChallengeAsChallenger(challenge);

        String requestBody = "{\"description\": \"Updated Description\"}";

        mockMvc.perform(patch("/app/alice@test.com/challenge/update-description")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("Challenge description successfully updated"));
    }
}
