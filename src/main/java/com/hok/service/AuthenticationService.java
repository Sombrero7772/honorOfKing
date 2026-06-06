package com.hok.service;

import com.hok.model.Person;
import com.hok.util.PasswordHasher;

import java.util.Objects;
import java.util.Optional;

public class AuthenticationService {
    private final GameDataManager dataManager;

    public AuthenticationService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public Optional<Person> authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null) {
            return Optional.empty();
        }

        String normalizedUsername = username.trim();
        return findByUsername(normalizedUsername)
                .filter(person -> PasswordHasher.verify(
                        password, person.getPasswordHash()));
    }

    private Optional<Person> findByUsername(String username) {
        for (Person admin : dataManager.getAllAdmins()) {
            if (username.equalsIgnoreCase(admin.getUsername())) {
                return Optional.of(admin);
            }
        }
        for (Person player : dataManager.getAllPlayers()) {
            if (username.equalsIgnoreCase(player.getUsername())) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }
}
