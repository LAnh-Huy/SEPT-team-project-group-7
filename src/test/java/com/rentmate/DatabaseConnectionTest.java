package com.rentmate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.rentmate.repository.UserRepository;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testDatabaseConnection() {
        assertNotNull(userRepository);
        long count = userRepository.count(); //cannot access User class file for com.rentmate.model.User not found
        
        assertTrue(count >= 0);
    }
}
