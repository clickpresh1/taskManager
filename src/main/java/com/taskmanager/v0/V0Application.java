package com.taskmanager.v0;

import com.taskmanager.v0.model.User;
import com.taskmanager.v0.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class V0Application {

	public static void main(String[] args) {
		SpringApplication.run(V0Application.class, args);
	}

	@Bean
	public CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (userRepository.findUserbyUsername("admin") == null) {
				User admin = new User(null, "admin", "admin@taskmanager.com", passwordEncoder.encode("admin123"), "ADMIN");

				userRepository.saveUser(admin);
			}

		};
	}

}
