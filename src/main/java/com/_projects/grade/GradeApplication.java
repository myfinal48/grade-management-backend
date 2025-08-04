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
import org.springframework.core.env.Environment;

@SpringBootApplication
@RequiredArgsConstructor
public class GradeApplication {
    private static final Logger logger = LoggerFactory.getLogger(GradeApplication.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment env;

    public static void main(String[] args) {
        SpringApplication.run(GradeApplication.class, args);
    }

    @Bean
    public CommandLineRunner createDefaultUsers() {
        return args -> {
            // Fetch credentials from environment variables with sensible defaults
            String adminEmail = env.getProperty("ADMIN_EMAIL", "admin@admin.com");
            String teacherEmail = env.getProperty("TEACHER_EMAIL", "teacher@teacher.com");
            String studentEmail = env.getProperty("STUDENT_EMAIL", "student@student.com");

            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                User adminUser = User.builder()
                        .firstName(env.getProperty("ADMIN_FIRST_NAME", "Jean"))
                        .lastName(env.getProperty("ADMIN_LAST_NAME", "Ndongo"))
                        .username(env.getProperty("ADMIN_USERNAME", "admin"))
                        .email(adminEmail)
                        .password(passwordEncoder.encode(env.getProperty("ADMIN_PASSWORD", "password")))
                        .registrationNumber(env.getProperty("ADMIN_REGISTRATION_NUMBER", ""))
                        .role(Role.ADMIN)
                        .build();

                User teacherUser = User.builder()
                        .firstName(env.getProperty("TEACHER_FIRST_NAME", "Aminatou"))
                        .lastName(env.getProperty("TEACHER_LAST_NAME", "Bello"))
                        .username(env.getProperty("TEACHER_USERNAME", "teacher"))
                        .email(teacherEmail)
                        .password(passwordEncoder.encode(env.getProperty("TEACHER_PASSWORD", "password")))
                        .registrationNumber(env.getProperty("TEACHER_REGISTRATION_NUMBER", ""))
                        .role(Role.TEACHER)
                        .build();

                User studentUser = User.builder()
                        .firstName(env.getProperty("STUDENT_FIRST_NAME", "Chancelin"))
                        .lastName(env.getProperty("STUDENT_LAST_NAME", "Mbakop"))
                        .username(env.getProperty("STUDENT_USERNAME", "student"))
                        .email(studentEmail)
                        .password(passwordEncoder.encode(env.getProperty("STUDENT_PASSWORD", "password")))
                        .registrationNumber(env.getProperty("STUDENT_REGISTRATION_NUMBER", "K4823M0000"))
                        .role(Role.STUDENT)
                        .build();

                userRepository.save(adminUser);
                userRepository.save(teacherUser);
                userRepository.save(studentUser);

                logger.info(">>> Default users created (Admin, Teacher, Student)");
            } else {
                logger.info(">>> Default users already exist");
            }
        };
    }
}