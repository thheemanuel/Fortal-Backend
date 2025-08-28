package com.pvt.authentication;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class SessionManager {
    private final Map<String, Integer> sessions = new HashMap<>();

    // create a session and return the token 
    public String createSession(Integer userId, String username) {
        String sessionToken = username + ":" + UUID.randomUUID().toString();
        sessions.put(sessionToken, userId);
        return sessionToken;
    }

    //invalidate session when user wants to logout
    public void invalidateSession(String sessionToken) {
        sessions.remove(sessionToken);
    }

    public Integer getUserId(String sessionToken) {
        return sessions.get(sessionToken);
    }
}
