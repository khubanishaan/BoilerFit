
package com.boilerfit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final StudentUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final WorkoutSessionRepository sessionRepository;

    public AuthController(
            StudentUserRepository repository,
            PasswordEncoder passwordEncoder,
            WorkoutSessionRepository sessionRepository) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRepository = sessionRepository;
    }

    // ==========================================
    // SIGNUP PAGE
    // ==========================================

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    // ==========================================
    // CREATE ACCOUNT
    // ==========================================

    @PostMapping("/signup")
    public String signup(
            @RequestParam String username,
            @RequestParam String password,
            Model model) {

        String name = username.trim()
                .toLowerCase(Locale.ROOT);

        if (!name.matches("[a-z0-9._-]{3,20}")) {

            model.addAttribute(
                    "error",
                    "Use 3-20 letters, numbers, periods, "
                            + "underscores, or hyphens."
            );

            return "signup";
        }

        if (password.length() < 8
                || password.length() > 72) {

            model.addAttribute(
                    "error",
                    "Choose a password between 8 "
                            + "and 72 characters."
            );

            return "signup";
        }

        if (repository.existsByUsername(name)) {

            model.addAttribute(
                    "error",
                    "That username is already taken. "
                            + "Try another."
            );

            return "signup";
        }

        StudentUser student = new StudentUser();

        student.setUsername(name);

        student.setPasswordHash(
                passwordEncoder.encode(password)
        );

        student.setOnboardingComplete(false);

        try {

            repository.saveAndFlush(student);

        } catch (DataIntegrityViolationException ex) {

            model.addAttribute(
                    "error",
                    "That username is unavailable. "
                            + "Try another."
            );

            return "signup";
        }

        return "redirect:/login?registered";
    }

    // ==========================================
    // LOGIN PAGE
    // ==========================================

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ==========================================
    // DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(
            Model model,
            Authentication authentication,
            HttpSession session) {

        // STEP 1: CHECK AUTHENTICATION

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        // STEP 2: LOAD CURRENT STUDENT

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        // STEP 3: DISPLAY STUDENT NAME

        String preferredName =
                (String) session.getAttribute(
                        "preferredName"
                );

        if (preferredName == null
                || preferredName.isBlank()) {

            preferredName = student.getUsername();
        }

        model.addAttribute(
                "username",
                preferredName
        );

        // STEP 4: LOAD FITNESS GOAL

        model.addAttribute(
                "fitnessGoal",
                formatFitnessGoal(
                        student.getFitnessGoal()
                )
        );

        // STEP 5: LOAD WORKOUT PREFERENCES

        model.addAttribute(
                "workoutDays",
                student.getWorkoutDays()
        );

        model.addAttribute(
                "workoutDuration",
                student.getWorkoutDuration()
        );

        // STEP 6: LOAD SAVED WORKOUT SESSIONS

        List<WorkoutSession> sessions =
                sessionRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId()
                        );

        // Ensure chronological weekday order:
        // Monday through Sunday.

        sessions.sort(
                Comparator.comparingInt(
                        (WorkoutSession workout) ->
                                workout.getDayOfWeek().getValue()
                ).thenComparing(
                        WorkoutSession::getStartTime
                )
        );

        model.addAttribute(
                "sessions",
                sessions
        );

        // STEP 7: FIND TODAY'S WORKOUT

        // Use Purdue / West Lafayette timezone.

        ZoneId purdueTimezone =
                ZoneId.of("America/Indiana/Indianapolis");

        DayOfWeek today =
                LocalDate.now(purdueTimezone)
                        .getDayOfWeek();

        WorkoutSession todayWorkout =
                sessions.stream()
                        .filter(workout ->
                                workout.getDayOfWeek()
                                        == today
                        )
                        .findFirst()
                        .orElse(null);

        model.addAttribute(
                "todayWorkout",
                todayWorkout
        );

        // STEP 8: LOAD DASHBOARD

        return "dashboard";
    }

    // ==========================================
    // FORMAT FITNESS GOAL FOR DISPLAY
    // ==========================================

    private String formatFitnessGoal(String goal) {

        if (goal == null || goal.isBlank()) {
            return null;
        }

        return switch (goal) {

            case "MUSCLE" -> "Build Muscle";

            case "STRENGTH" -> "Build Strength";

            case "FAT_LOSS" -> "Fat Loss";

            case "ENDURANCE" -> "Endurance";

            case "GENERAL" -> "General Fitness";

            default -> goal.replace("_", " ");
        };
    }
}
