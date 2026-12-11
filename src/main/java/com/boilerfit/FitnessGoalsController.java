
package com.boilerfit;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
public class FitnessGoalsController {

    private final StudentUserRepository repository;

    private static final Set<String> VALID_GOALS = Set.of(
            "MUSCLE",
            "FAT_LOSS",
            "STRENGTH",
            "ENDURANCE",
            "GENERAL"
    );

    public FitnessGoalsController(
            StudentUserRepository repository) {
        this.repository = repository;
    }

    // Display the Fitness Goals page
    @GetMapping("/fitness-goals")
    public String showFitnessGoals(
            Authentication authentication,
            HttpSession session,
            Model model) {

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        // Get the goal previously saved in the database
        String savedGoal = student.getFitnessGoal();

        // Send the saved goal to the HTML page
        model.addAttribute("savedGoal", savedGoal);

        // Keep the existing Fitness Preferences page working
        if (savedGoal != null) {
            session.setAttribute("fitnessGoal", savedGoal);
        } else {
            session.removeAttribute("fitnessGoal");
        }

        return "fitness-goals";
    }

    // Save the student's selected fitness goal
    @PostMapping("/fitness-goals")
    public String saveFitnessGoal(
            @RequestParam String goal,
            Authentication authentication,
            HttpSession session) {

        // Make sure the submitted goal is valid
        if (!VALID_GOALS.contains(goal)) {
            return "redirect:/fitness-goals";
        }

        // Find the currently logged-in student
        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        // Save the goal permanently to H2
        student.setFitnessGoal(goal);
        repository.save(student);

        // Temporarily keep it in the session too,
        // for compatibility with FitnessPreferencesController
        session.setAttribute("fitnessGoal", goal);

        // Continue onboarding
        return "redirect:/fitness-preferences";
    }
}
