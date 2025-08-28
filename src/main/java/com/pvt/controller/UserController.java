package com.pvt.controller;

import com.pvt.authentication.SessionManager;
import com.pvt.dto.CompanyDTO;
import com.pvt.dto.TeamDTO;
import com.pvt.dto.UserDTO;
import com.pvt.entity.Company;
import com.pvt.entity.Team;
import com.pvt.entity.User;
import com.pvt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "/app/")
@CrossOrigin
@ResponseBody
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionManager sessionManager;

    @GetMapping("/all/users")
    public Iterable<UserDTO> getUsers() {
        Iterable<User> users = userRepository.findAll();
        List<UserDTO> userDTOs = new ArrayList<>();

        for (User user : users) {
            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(user.getUsername());
            // Other attributes needed

            userDTOs.add(userDTO);
        }

        return userDTOs;
    }

    @GetMapping("/userExists/{username}")
    public @ResponseBody boolean doesUserExist(@PathVariable String username) {
        return userRepository.existsByUsername(username);

    }

    @GetMapping("/user/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setUsername(user.getUsername());

        Team team = user.getTeam();
        if (team != null) {
            TeamDTO teamDTO = new TeamDTO();
            teamDTO.setId(team.getId());
            teamDTO.setName(team.getTeamName());
            userDTO.setTeam(teamDTO);
        }

        Company company = user.getCompany();
        if (company != null) {
            CompanyDTO companyDTO = new CompanyDTO();
            companyDTO.setId(company.getId());
            companyDTO.setName(company.getName());
            userDTO.setCompany(companyDTO);
        }

        return ResponseEntity.ok(userDTO);
    }

    @DeleteMapping("/user/{username}")
    public ResponseEntity<String> deleteUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        userRepository.delete(user);

        return ResponseEntity.ok("User deleted successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody User user) {
        User existingUser = userRepository.findByUsername(user.getUsername());

        if (existingUser == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        // Verify password
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        if (passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
            // Create session token with both userId and username
            String sessionToken = sessionManager.createSession(existingUser.getId(), existingUser.getUsername());
            return ResponseEntity.ok(sessionToken);
        } else {
            return ResponseEntity.badRequest().body("Invalid username or password");

        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logoutUser(@RequestHeader("Authorization") String authToken) {
        // Extract session token from Authorization header
        String sessionToken = authToken.replace("Bearer ", "");

        // Invalidate the session token
        sessionManager.invalidateSession(sessionToken);

        // Return success response
        return ResponseEntity.ok("Logout successful");
    }
    
}