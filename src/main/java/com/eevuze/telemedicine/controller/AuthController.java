package com.eevuze.telemedicine.controller;

import com.eevuze.telemedicine.dao.UserDao;
import com.eevuze.telemedicine.model.Role;
import com.eevuze.telemedicine.model.User;

import java.util.Optional;

public class AuthController {
    private final UserDao userDao = new UserDao();

    public Optional<User> login(String username, String password, Role role) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }
        return userDao.authenticate(username.trim(), password, role);
    }
}
