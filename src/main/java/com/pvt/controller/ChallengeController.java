package com.pvt.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.pvt.dto.ChallengeDTO;
import com.pvt.entity.Challenge;
import com.pvt.entity.Challenge.ChallengeStatus;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.ChallengeRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping(path = "/app/")
@CrossOrigin
@ResponseBody
public class ChallengeController {

    @Autowired
    ChallengeRepository challengeRepository;

    @Autowired
    TeamRepository teamRepository;

    @Autowired
    UserRepository userRepository;

    @GetMapping("/{username}/challenge")
    public ResponseEntity<List<ChallengeDTO>> getChallenges(@PathVariable String username) {
        System.out.println("Received request to get challenges for user: " + username);

        try {
            // Fetch the user
            User user = userRepository.findByUsername(username);
            if (user == null) {
                System.out.println("User not found: " + username);
                return ResponseEntity.notFound().build();
            }
            System.out.println("Found user: " + user.getUsername() + ", Team: " + user.getTeam().getTeamName());

            // Fetch the team
            Team team = user.getTeam();
            if (team == null) {
                System.out.println("User's team not found for user: " + username);
                return ResponseEntity.notFound().build();
            }
            System.out.println("Found team: " + team.getTeamName());

            // Prepare a list to hold challenge DTOs
            List<ChallengeDTO> challengeDTOs = new ArrayList<>();

            // Fetch the outgoing challenge if it exists
            Challenge challengeAsChallenger = team.getChallengeAsChallenger();
            if (challengeAsChallenger != null) {
                System.out.println("Found outgoing challenge: " + challengeAsChallenger.getDescription());
                ChallengeDTO challengeDTO = new ChallengeDTO(
                        challengeAsChallenger.getName(),
                        challengeAsChallenger.getDescription(),
                        challengeAsChallenger.getChallenger().getTeamName(),
                        challengeAsChallenger.getChallenged().getTeamName(),
                        challengeAsChallenger.getStatus());
                challengeDTOs.add(challengeDTO);
            }

            // Fetch all incoming challenges
            List<Challenge> challengesAsChallenged = team.getChallengesAsChallenged();
            if (challengesAsChallenged != null && !challengesAsChallenged.isEmpty()) {
                for (Challenge challenge : challengesAsChallenged) {
                    System.out.println("Found incoming challenge: " + challenge.getDescription());
                    ChallengeDTO challengeDTO = new ChallengeDTO(
                            challenge.getName(),
                            challenge.getDescription(),
                            challenge.getChallenger().getTeamName(),
                            challenge.getChallenged().getTeamName(),
                            challenge.getStatus());
                    challengeDTOs.add(challengeDTO);
                }
            }

            if (challengeDTOs.isEmpty()) {
                System.out.println("No challenges found for team: " + team.getTeamName());
                return ResponseEntity.ok(new ArrayList<>());
            }

            System.out.println("Returning challenges: " + challengeDTOs.size());
            return ResponseEntity.ok(challengeDTOs);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/{username}/createchallenge")
    public ResponseEntity<?> postCreateChallenge(@PathVariable String username,
            @RequestBody Map<String, String> request) {
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                System.out.println("User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + username);
            }

            String name = request.get("name");
            String description = request.get("description");
            String teamToChallenge = request.get("teamtochallenge");

            if (name == null || description == null) {
                System.out.println("Name or description missing in the request");
                return ResponseEntity.badRequest().body("Name and description are required");
            }

            if (teamToChallenge == null) {
                System.out.println("teamtochallenge missing in the request");
                return ResponseEntity.badRequest().body("Team to challenge is required");
            }

            System.out.println("Request parameters - Name: " + name + ", Description: " + description
                    + ", Team to challenge: " + teamToChallenge);

            Team challenger = user.getTeam();
            if (challenger == null) {
                System.out.println("Challenger team is null or not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Challenger team not found for user: " + username);
            }

            // Check if the challenger team already has an outgoing challenge
            if (challenger.getChallengeAsChallenger() != null) {
                System.out.println("Challenger team already has an outgoing challenge");
                return ResponseEntity.badRequest().body("Challenger team already has an outgoing challenge");
            }

            Team challenged = teamRepository.findByTeamName(teamToChallenge);
            if (challenged == null) {
                System.out.println("Challenged team not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Challenged team not found: " + teamToChallenge);
            }

            Challenge challenge = new Challenge();
            challenge.setName(name);
            challenge.setDescription(description);
            challenge.setChallenger(challenger);
            challenge.setChallenged(challenged);
            challenge.setStatus(ChallengeStatus.PENDING);

            // Set the bidirectional relationship
            challenger.setChallengeAsChallenger(challenge);
            challenged.getChallengesAsChallenged().add(challenge);

            challenge = challengeRepository.save(challenge);

            ChallengeDTO challengeDTO = new ChallengeDTO(
                    challenge.getName(),
                    challenge.getDescription(),
                    challenge.getChallenger().getTeamName(),
                    challenge.getChallenged().getTeamName(),
                    challenge.getStatus());

            System.out.println("Challenge created successfully: " + challenge.getId());
            return ResponseEntity.ok(challengeDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating challenge: " + e.getMessage());
        }
    }

    @PostMapping("/{username}/acceptchallenge")
    public ResponseEntity<?> acceptChallenge(@PathVariable String username,
            @RequestBody Map<String, String> requestBody) {
        System.out.println("Received request to accept challenge for user: " + username);

        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                System.out.println("User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + username);
            }

            Team team = user.getTeam();
            if (team == null) {
                System.out.println("User's team not found for user: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User's team not found for user: " + username);
            }

            String challengingTeamName = requestBody.get("challengingTeamName");
            Team challengingTeam = teamRepository.findByTeamName(challengingTeamName);
            if (challengingTeam == null) {
                System.out.println("Challenging Team not found: " + challengingTeamName);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Challenging Team not found: " + challengingTeamName);
            }

            // Retrieve the challenge from the challenging team's field
            Challenge challenge = challengingTeam.getChallengeAsChallenger();
            if (challenge == null || !challenge.getChallenged().equals(team)) {
                System.out.println(
                        "No valid challenge found issued by " + challengingTeamName + " to " + team.getTeamName());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No valid challenge found");
            }

            if (challenge.getStatus() != ChallengeStatus.PENDING) {
                System.out.println("Challenge is not in a pending state: " + challenge.getStatus());
                return ResponseEntity.badRequest()
                        .body("Challenge is not in a pending state: " + challenge.getStatus());
            }

            challenge.setStatus(ChallengeStatus.ACCEPTED);

            challengeRepository.save(challenge);

            // Delete other challenges involving this team
            List<Challenge> challengesToDelete = new ArrayList<>();

            // Challenges where the team is the challenger
            Challenge teamChallengeAsChallenger = team.getChallengeAsChallenger();
            if (teamChallengeAsChallenger != null && !teamChallengeAsChallenger.equals(challenge)) {
                challengesToDelete.add(teamChallengeAsChallenger);
            }

            // Challenges where the team is the challenged
            List<Challenge> teamChallengesAsChallenged = team.getChallengesAsChallenged();
            for (Challenge ch : teamChallengesAsChallenged) {
                if (!ch.equals(challenge)) {
                    challengesToDelete.add(ch);
                }
            }

            // Delete the challenges
            challengeRepository.deleteAll(challengesToDelete);

            System.out.println("Challenge status updated successfully to ACCEPTED");
            return ResponseEntity.ok("Challenge status updated successfully to ACCEPTED");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating challenge status: " + e.getMessage());
        }
    }

    @DeleteMapping("/challenges")
    public ResponseEntity<?> deleteAllChallenges() {
        try {
            // Fetch all teams
            Iterable<Team> allTeams = teamRepository.findAll();

            // Remove references to challenges in all teams
            for (Team team : allTeams) {
                team.setChallengeAsChallenger(null);
                team.setChallengesAsChallenged(Collections.emptyList());
                teamRepository.save(team);
            }

            challengeRepository.deleteAll();

            return ResponseEntity.ok("All challenges have been deleted successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting challenges: " + e.getMessage());
        }
    }

    @DeleteMapping("/{username}/declinechallenge")
    public ResponseEntity<?> declineChallenge(@PathVariable String username,
            @RequestBody Map<String, String> requestBody) {
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                System.out.println("User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + username);
            }

            String challengingTeamName = requestBody.get("challengingTeamName");

            Team team = user.getTeam();
            if (team == null) {
                System.out.println("User's team not found for user: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User's team not found for user: " + username);
            }

            Team challengingTeam = teamRepository.findByTeamName(challengingTeamName);
            if (challengingTeam == null) {
                System.out.println("Challenging Team not found: " + challengingTeamName);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Challenging Team not found: " + challengingTeamName);
            }

            // Retrieve the challenge from the challenging team's field
            Challenge challenge = challengingTeam.getChallengeAsChallenger();
            if (challenge == null || !challenge.getChallenged().equals(team)) {
                System.out.println(
                        "No valid challenge found issued by " + challengingTeamName + " to " + team.getTeamName());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No valid challenge found");
            }

            handleChallengeDeclined(challenge, team);
            challengeRepository.delete(challenge);

            return ResponseEntity.ok("Challenge declined and deleted successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error declining and deleting challenge: " + e.getMessage());
        }
    }

    @DeleteMapping("{username}/take-back-challenge")
    public ResponseEntity<?> deleteTakeBackChallenge(@PathVariable String username) {
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + username);
            }

            Team team = user.getTeam();
            if (team == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User's team not found for user: " + username);
            }

            Challenge challenge = team.getChallengeAsChallenger();
            if (challenge == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No valid challenge found");
            }

            handleChallengeDeclined(challenge, team);
            challengeRepository.delete(challenge);

            return ResponseEntity.ok("Challenge taken back and deleted successfully");

        } catch (DataAccessException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Data Access Exception " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error taking back and deleting challenge: " + e.getMessage());
        }
    }

    @PatchMapping("/{username}/challenge/update-description")
    public ResponseEntity<?> updateChallengeDescription(@PathVariable String username,
            @RequestBody Map<String, String> requestBody) {
        System.out.println("Received request to update description of challenge with teammember: " + username);

        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found with username: " + username);
            }
            Team team = user.getTeam();

            // Fetch the outgoing challenge if it exists
            Challenge challengeAsChallenger = team.getChallengeAsChallenger();
            if (challengeAsChallenger != null) {
                return updateDescription(challengeAsChallenger, requestBody);
            }

            // Fetch all incoming challenges
            List<Challenge> challengesAsChallenged = team.getChallengesAsChallenged();
            if (challengesAsChallenged != null && !challengesAsChallenged.isEmpty()) {
                for (Challenge challenge : challengesAsChallenged) {
                    if (challenge.getStatus().equals(ChallengeStatus.ACCEPTED)) {
                        return updateDescription(challenge, requestBody);
                    }
                }
            }

            // Should be method with return type ResponseEntity
            String newDescription = requestBody.get("description");
            if (newDescription == null || newDescription.isEmpty()) {
                System.out.println("New description is missing in the request");
                return ResponseEntity.badRequest().body("New description is required");
            }

            System.out.println("Challenge not successfully updated");
            return ResponseEntity.ok("Challenge not successfully updated");

        } catch (DataAccessException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Data Access Exception " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating challenge description: " + e.getMessage());
        }
    }

    private ResponseEntity<?> updateDescription(Challenge challenge, Map<String, String> requestBody) {
        String newDescription = requestBody.get("description");
        if (newDescription == null || newDescription.isEmpty()) {
            System.out.println("New description is missing in the request");
            return ResponseEntity.badRequest().body("New description is required");
        }

        challenge.setDescription(newDescription);
        challengeRepository.save(challenge);
        System.out.println("Challenge description successfully updated");
        return ResponseEntity.ok("Challenge description successfully updated");
    }

    private void handleChallengeDeclined(Challenge challenge, Team team) {
        Team challenger = challenge.getChallenger();
        if (challenger != null) {
            challenger.setChallengeAsChallenger(null);
            teamRepository.save(challenger);
        }
        team.getChallengesAsChallenged().remove(challenge);
        teamRepository.save(team);
    }

}
