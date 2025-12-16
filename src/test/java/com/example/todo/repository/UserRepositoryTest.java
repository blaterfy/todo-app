package com.example.todo.repository;

import com.example.todo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsername_ExistingUser_ReturnsUser() {
        User user = new User("testuser", "password123");
        userRepository.save(user);

        var found = userRepository.findByUsername("testuser");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void findByUsernameAndPassword_ValidCredentials_ReturnsUser() {
        User user = new User("testuser", "password123");
        userRepository.save(user);

        var found = userRepository.findByUsernameAndPassword("testuser", "password123");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void findByUsernameAndPassword_WrongPassword_ReturnsEmpty() {
        User user = new User("testuser", "password123");
        userRepository.save(user);

        var found = userRepository.findByUsernameAndPassword("testuser", "wrongpass");

        assertThat(found).isEmpty();
    }
}