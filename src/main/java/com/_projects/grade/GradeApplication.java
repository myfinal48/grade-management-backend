package com._projects.grade;

import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;
import com._projects.grade.repository.security.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class GradeApplication {
	private static final Logger logger = LoggerFactory.getLogger(GradeApplication.class);
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public static void main(String[] args) {
		SpringApplication.run(GradeApplication.class, args);
	}

	@Bean
	public CommandLineRunner createDefaultUsers() {
		return args -> {
			String adminEmail = "admin@admin.com";
			if (userRepository.findByEmail(adminEmail).isEmpty()) {
				// Admin user (african name: Jean Ndongo)
				User adminUser = User.builder()
						.firstName("Jean")
						.lastName("Ndongo")
						.username("admin")
						.email(adminEmail)
						.password(passwordEncoder.encode("password"))
						.registrationNumber("")
						.role(Role.ADMIN)
						.build();

				// Teacher user (african name: Aminatou Bello)
				User teacherUser = User.builder()
						.firstName("Aminatou")
						.lastName("Bello")
						.username("teacher")
						.email("teacher@teacher.com")
						.password(passwordEncoder.encode("password"))
						.registrationNumber("")
						.role(Role.TEACHER)
						.build();

				// Student user (african name: Chancelin Mbakop)
				User studentUser = User.builder()
						.firstName("Chancelin")
						.lastName("Mbakop")
						.username("student")
						.email("student@student.com")
						.password(passwordEncoder.encode("password"))
						.registrationNumber("K4823M0000")
						.role(Role.STUDENT)
						.build();

				userRepository.save(adminUser);
				userRepository.save(teacherUser);
				userRepository.save(studentUser);

				logger.info(">>> Default africans users created (Admin, Teacher, Student)");
			} else {
				logger.info(">>> Default users already exist");
			}
		};
	}
}