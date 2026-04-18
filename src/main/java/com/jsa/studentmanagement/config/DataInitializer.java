package com.jsa.studentmanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.jsa.studentmanagement.model.Users;
import com.jsa.studentmanagement.repository.UsersRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleData(UsersRepository usersRepository,
                                     PasswordEncoder passwordEncoder) {

        return args -> {

        	if (!usersRepository.existsByUsername("admin")) {

                Users users = new Users();
                users.setUsername("admin");
                users.setPassword(passwordEncoder.encode("admin@123"));
                users.setActive(true);
                usersRepository.save(users);
            }
        };
    }
}
