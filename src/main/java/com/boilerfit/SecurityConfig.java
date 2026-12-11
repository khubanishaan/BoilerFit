
package com.boilerfit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            StudentUserRepository repository,
            WorkoutAvailabilityRepository availabilityRepository)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/signup",
                                "/css/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")

                        // Decide where each student should go
                        .successHandler((request, response, authentication) -> {

                            StudentUser student = repository
                                    .findByUsername(authentication.getName())
                                    .orElseThrow(() ->
                                            new IllegalStateException(
                                                    "User not found"
                                            ));

                            String destination;

                            // Step 1: Student Profile
                            if (student.getPreferredName() == null
                                    || student.getPreferredName().isBlank()
                                    || student.getYear() == null
                                    || student.getYear().isBlank()) {

                                destination = "/student-profile";

                                // Step 2: Fitness Goals
                            } else if (student.getFitnessGoal() == null) {

                                destination = "/fitness-goals";

                                // Step 3: Fitness Preferences
                            } else if (student.getExperience() == null
                                    || student.getWorkoutDays() == null
                                    || student.getWorkoutDuration() == null
                                    || student.getDiet() == null) {

                                destination = "/fitness-preferences";

                            } else if (!availabilityRepository.existsByStudentId(
                                    student.getId())) {

                                // Student still needs to enter workout availability
                                destination = "/workout-availability";

                            } else {

                                // Availability saved; workout generation comes next
                                destination = "/dashboard";
                            }

                            response.sendRedirect(
                                    request.getContextPath() + destination
                            );
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
