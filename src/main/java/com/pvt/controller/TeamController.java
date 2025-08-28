package com.pvt.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.pvt.dto.CharityOrganizationDTO;
import com.pvt.dto.CompanyDTO;
import com.pvt.dto.TeamDTO;
import com.pvt.dto.UserDTO;
import com.pvt.entity.CharityOrganization;
import com.pvt.entity.Company;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.CharityRepository;
import com.pvt.repository.CompanyRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

@RestController
@RequestMapping(path = "/app/")
@CrossOrigin
@ResponseBody
public class TeamController {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CharityRepository charityRepository;

    @GetMapping("/all/charities")
    public List<String> getCharityNames() {
        Iterable<CharityOrganization> charityOrganizations = charityRepository.findAll();
        List<String> charityNames = new ArrayList<>();

        for (CharityOrganization charity : charityOrganizations) {
            charityNames.add(charity.getCharityName());
        }

        return charityNames;
    }

    @GetMapping("/all/teams")
    public List<String> getTeamNames() {
        Iterable<Team> teams = teamRepository.findAll();
        List<String> teamNames = new ArrayList<>();

        for (Team team : teams) {
            teamNames.add(team.getTeamName());
        }

        return teamNames;
    }

    @GetMapping("/teamExists/{teamName}")
    public @ResponseBody boolean doesUserExist(@PathVariable String teamName) {
        return teamRepository.existsByTeamName(teamName);

    }

    @GetMapping("/all/teams/{companyName}")
    public List<String> getTeamNamesByCompany(@PathVariable String companyName) {
        Company company = companyRepository.findByName(companyName);
        if (company == null) {
            return new ArrayList<>();
        }

        Iterable<Team> teams = teamRepository.findByCompany(company);
        List<String> teamNames = new ArrayList<>();
        for (Team team : teams) {
            teamNames.add(team.getTeamName());
        }

        return teamNames;
    }

    @GetMapping("/all/teamswithbox")
    public @ResponseBody List<TeamDTO> getTeamsWithBox() {
        Iterable<Team> teams = teamRepository.findAll();
        List<TeamDTO> teamsWithBox = new ArrayList<>();

        for (Team team : teams) {
            Company company = team.getCompany();
            CompanyDTO companyDTO = null;

            if (company != null) {
                companyDTO = new CompanyDTO();
                companyDTO.setName(company.getName());
            }

            TeamDTO teamDTO = new TeamDTO();
            teamDTO.setFundraiserBox(team.getFundraiserBox());
            teamDTO.setName(team.getTeamName());
            teamDTO.setCompany(companyDTO);

            teamsWithBox.add(teamDTO);
        }

        return teamsWithBox;
    }

    @GetMapping("/all/challengeable-teams/{username}")
    public ResponseEntity<List<String>> getChallengeableTeams(@PathVariable String username) {
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Team userTeam = user.getTeam();
            if (userTeam == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            List<Team> challengeableTeams = teamRepository.findChallengeableTeams();
            List<String> teamNames = challengeableTeams.stream()
                    .filter(team -> !team.getId().equals(userTeam.getId()))
                    .map(Team::getTeamName)
                    .collect(Collectors.toList());

            return new ResponseEntity<>(teamNames, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/team/{username}/checkGoal")
    public ResponseEntity<Boolean> checkIfGoalReached(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Team team = user.getTeam();
        boolean isGoalReached = team.getDonationGoal() <= team.getFundraiserBox();

        return ResponseEntity.ok(isGoalReached);
    }

    @GetMapping("/team/{username}/donatedAmount")
    public ResponseEntity<Double> getDonatedAmount(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Team team = user.getTeam();
        Double donatedAmount = team.getFundraiserBox();

        return ResponseEntity.ok(donatedAmount);
    }

    @GetMapping("team/{username}/donationGoal")
    public ResponseEntity<Double> getDonationGoal(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Team team = user.getTeam();
        Double donationGoal = team.getDonationGoal();

        return ResponseEntity.ok(donationGoal);
    }

    @GetMapping("/team/{username}")
    public ResponseEntity<TeamDTO> getTeam(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Team team = user.getTeam();
        if (team == null) {
            return ResponseEntity.notFound().build();
        }
        TeamDTO teamDTO = new TeamDTO();
        teamDTO.setId(team.getId());
        teamDTO.setName(team.getTeamName());
        teamDTO.setDonationGoal(team.getDonationGoal());
        teamDTO.setFundraiserBox(team.getFundraiserBox());

        Company company = team.getCompany();
        if (company != null) {
            CompanyDTO companyDTO = new CompanyDTO();
            companyDTO.setName(company.getName());
            teamDTO.setCompany(companyDTO);
        }

        CharityOrganization charityOrganization = team.getCharityOrganization();
        if (charityOrganization != null) {
            CharityOrganizationDTO charityOrganizationDTO = new CharityOrganizationDTO();
            charityOrganizationDTO.setName(charityOrganization.getCharityName());
            teamDTO.setCharityOrganization(charityOrganizationDTO);
        }

        List<User> members = team.getMembers();
        List<UserDTO> memberDTOs = members.stream().map(member -> {
            UserDTO memberDTO = new UserDTO();
            memberDTO.setId(member.getId());
            memberDTO.setUsername(member.getUsername());
            memberDTO.setName(member.getName());

            return memberDTO;
        }).collect(Collectors.toList());
        teamDTO.setMembers(memberDTOs);

        return ResponseEntity.ok(teamDTO);
    }

    @GetMapping("/team/byTeamName/{teamname}")
    public ResponseEntity<TeamDTO> getTeamByName(@PathVariable String teamname) {

        Team team = teamRepository.findByTeamName(teamname);
        if (team == null) {
            return ResponseEntity.notFound().build();
        }
        TeamDTO teamDTO = new TeamDTO();
        teamDTO.setId(team.getId());
        teamDTO.setName(team.getTeamName());
        teamDTO.setDonationGoal(team.getDonationGoal());
        teamDTO.setFundraiserBox(team.getFundraiserBox());

        Company company = team.getCompany();
        if (company != null) {
            CompanyDTO companyDTO = new CompanyDTO();
            companyDTO.setName(company.getName());
            teamDTO.setCompany(companyDTO);
        }

        CharityOrganization charityOrganization = team.getCharityOrganization();
        if (charityOrganization != null) {
            CharityOrganizationDTO charityOrganizationDTO = new CharityOrganizationDTO();
            charityOrganizationDTO.setName(charityOrganization.getCharityName());
            teamDTO.setCharityOrganization(charityOrganizationDTO);
        }

        List<User> members = team.getMembers();
        List<UserDTO> memberDTOs = members.stream().map(member -> {
            UserDTO memberDTO = new UserDTO();
            memberDTO.setId(member.getId());
            memberDTO.setUsername(member.getUsername());
            memberDTO.setName(member.getName());

            return memberDTO;
        }).collect(Collectors.toList());
        teamDTO.setMembers(memberDTOs);

        return ResponseEntity.ok(teamDTO);
    }

    @DeleteMapping("/team/{username}")
    public ResponseEntity<String> deleteUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Team team = user.getTeam();
        if (team == null) {
            return ResponseEntity.notFound().build();
        }

        teamRepository.delete(team);

        return ResponseEntity.ok("Team deleted successfully");
    }

    @DeleteMapping("/team/nullteamnames")
    public ResponseEntity<String> deleteTeamsWithNullTeamNames() {
        List<Team> teamsWithNullTeamNames = teamRepository.findByTeamNameIsNull();
        if (teamsWithNullTeamNames.size() == 0) {
            return ResponseEntity.notFound().build();
        }

        for (Team team : teamRepository.findByTeamNameIsNull()) {
            teamRepository.delete(team);
        }

        return ResponseEntity.ok("Teams with null names deleted successfully");
    }

    @PatchMapping("/team/{username}")
    public ResponseEntity<String> updateFundraiserBox(@PathVariable String username,
            @RequestBody Map<String, Double> updates) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        Team team = user.getTeam();
        if (team == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Team not found");
        }

        if (updates.containsKey("fundraiserBox")) {
            Double fundraiserBox = updates.get("fundraiserBox");
            if (fundraiserBox != null) {
                team.setFundraiserBox(fundraiserBox);
                teamRepository.save(team);
                return ResponseEntity.ok("FundraiserBox updated successfully");
            } else {
                return ResponseEntity.badRequest().body("Invalid value for fundraiserBox");
            }
        } else {
            return ResponseEntity.badRequest().body("fundraiserBox key is missing");
        }
    }

}
