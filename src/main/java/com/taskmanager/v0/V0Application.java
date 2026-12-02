package com.taskmanager.v0;

import com.taskmanager.v0.model.User;
import com.taskmanager.v0.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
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
	public CommandLineRunner seedAdminUser(UserRepository userRepository,
										   PasswordEncoder passwordEncoder,
										   @Value("${ADMIN_PASSWORD:admin123}") String adminPassword) {
		return args -> {
			if (userRepository.findUserbyUsername("admin") == null) {
				User admin = new User(null, "admin", "admin@taskmanager.com", passwordEncoder.encode(adminPassword), "ADMIN");

				userRepository.saveUser(admin);
			}
		};
	}
}
