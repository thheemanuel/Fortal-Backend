package com.pvt.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pvt.dto.RegistrationRequestDTO;
import com.pvt.entity.CharityOrganization;
import com.pvt.entity.Company;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.CharityRepository;
import com.pvt.repository.CompanyRepository;
import com.pvt.repository.TeamRepository;
import com.pvt.repository.UserRepository;

@RestController
@RequestMapping("/app/")
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CharityRepository charityRepository;

    private static final int MAX_TEAM_SIZE = 5;

    @Autowired
    private TeamRepository teamRepository;

    @PostMapping("/registerUser")
    @Transactional
    public ResponseEntity<String> register(@RequestBody RegistrationRequestDTO request) {
        try {
            // Check if the username already exists
            if (userRepository.existsByUsername(request.getUsername())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
            }

            // Register the user
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String hashedPassword = passwordEncoder.encode(request.getPassword());
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(hashedPassword);

            // Complete profile
            user.setName(request.getName());

            if (!companyRepository.existsByVoucherCode(request.getVoucherCode())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Not a valid voucher code");
            }

            Company company = companyRepository.findByVoucherCode(request.getVoucherCode());
            user.setCompany(company);

            // Handle team registration or joining
            if (request.isCreateNewTeam()) {
                if (teamRepository.existsByTeamName(request.getTeamName())) {
                    return ResponseEntity.badRequest().body("Team name already exists");
                }

                CharityOrganization charityOrganization = charityRepository.findByCharityName(request.getCharityName());
                if (charityOrganization == null) {
                    return ResponseEntity.badRequest().body("Charity organization not found");
                }

                double donation;
                try {
                    donation = Double.parseDouble(request.getDonationGoal());
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body("Invalid donation goal format");
                }

                Team team = new Team(request.getTeamName(), company, charityOrganization, donation);
                team.getMembers().add(user);
                user.setTeam(team);
                teamRepository.save(team);

            } else {
                Team team = teamRepository.findByTeamName(request.getTeamName());
                if (team == null) {
                    return ResponseEntity.badRequest().body("Team not found");
                }

                if (team.getMembers().size() >= MAX_TEAM_SIZE) {
                    return ResponseEntity.badRequest().body("Team is already full");
                }

                team.getMembers().add(user);
                user.setTeam(team);
            }

            userRepository.save(user);
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");

        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

}
