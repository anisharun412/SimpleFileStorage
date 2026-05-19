package com.example.drivestorage.service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.example.drivestorage.model.User;

public class AuthService {

    private final Map<String, User> usersById = new LinkedHashMap<>();
    private final Map<String, User> usersByEmail = new LinkedHashMap<>();

    public User register(String email, long limitBytes) {
        if (usersByEmail.containsKey(email)) {
            return usersByEmail.get(email);
        }

        User user = new User(UUID.randomUUID().toString(), email, limitBytes);
        usersById.put(user.getId(), user);
        usersByEmail.put(email, user);
        return user;
    }

    public User getUser(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Unknown user: " + userId);
        }
        return user;
    }

    public User getUserByEmail(String email) {
        User user = usersByEmail.get(email);
        if (user == null) {
            throw new IllegalArgumentException("Unknown user: " + email);
        }
        return user;
    }

    public Collection<User> allUsers() {
        return usersById.values();
    }
}