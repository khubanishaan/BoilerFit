
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.Set;

@Controller
public class FitnessPreferencesController {

    private final StudentUserRepository repository;

    private static final Map<String, String> GOAL_LABELS = Map.of(
            "MUSCLE", "Build Muscle",
            "FAT_LOSS", "Lose Body Fat",
            "STRENGTH", "Get Stronger",
            "ENDURANCE", "Build Endurance",
            "GENERAL", "General Fitness"
    );

    public FitnessPreferencesController(
            StudentUserRepository repository) {
        this.repository = repository;
    }

    // Display the Fitness Preferences page
    @GetMapping("/fitness-preferences")
    public String showPreferences(
            Authentication authentication,
            Model model) {

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        String goal = student.getFitnessGoal();

        if (goal == null || !GOAL_LABELS.containsKey(goal)) {
            return "redirect:/fitness-goals";
        }

        // Load the student's fitness goal
        model.addAttribute("fitnessGoal", goal);
        model.addAttribute("goalLabel", GOAL_LABELS.get(goal));

        // Load previously saved preferences
        model.addAttribute("savedExperience",
                student.getExperience());

        model.addAttribute("savedDays",
                student.getWorkoutDays());

        model.addAttribute("savedDuration",
                student.getWorkoutDuration());

        model.addAttribute("savedPreferredTime",
                student.getPreferredTime());

        model.addAttribute("savedGymAccess",
                student.getGymAccess());

        model.addAttribute("savedEquipment",
                student.getEquipment());

        model.addAttribute("savedDiet",
                student.getDiet());

        model.addAttribute("savedDietDetails",
                student.getDietDetails());

        model.addAttribute("savedAllergies",
                student.getAllergies());

        model.addAttribute("savedLimitations",
                student.getLimitations());

        return "fitness-preferences";
    }

    // Save preferences to the database
    @PostMapping("/fitness-preferences")
    public String savePreferences(
            @RequestParam String experience,
            @RequestParam int days,
            @RequestParam int duration,
            @RequestParam String preferredTime,
            @RequestParam String gymAccess,
            @RequestParam String equipment,
            @RequestParam String diet,
            @RequestParam(defaultValue = "") String dietDetails,
            @RequestParam(defaultValue = "") String allergies,
            @RequestParam(defaultValue = "") String limitations,
            Authentication authentication) {

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        // Ensure the student selected a fitness goal
        if (student.getFitnessGoal() == null) {
            return "redirect:/fitness-goals";
        }

        // Validate all submitted preferences
        boolean valid =
                Set.of("BEGINNER", "INTERMEDIATE", "ADVANCED")
                        .contains(experience)
                        && days >= 2 && days <= 6
                        && Set.of(30, 45, 60, 90).contains(duration)
                        && Set.of("MORNING", "AFTERNOON",
                                "EVENING", "FLEXIBLE")
                        .contains(preferredTime)
                        && Set.of("COREC", "OTHER_GYM", "HOME")
                        .contains(gymAccess)
                        && Set.of("FULL_GYM", "DUMBBELLS", "BODYWEIGHT")
                        .contains(equipment)
                        && Set.of("NONE", "VEGETARIAN", "VEGAN",
                        "HALAL", "OTHER").contains(diet)
                        && dietDetails.length() <= 250
                        && allergies.length() <= 250
                        && limitations.length() <= 500;

        if (!valid) {
            return "redirect:/fitness-preferences";
        }

        // Save workout preferences
        student.setExperience(experience);
        student.setWorkoutDays(days);
        student.setWorkoutDuration(duration);
        student.setPreferredTime(preferredTime);
        student.setGymAccess(gymAccess);
        student.setEquipment(equipment);

        // Save nutrition preferences
        student.setDiet(diet);
        student.setDietDetails(dietDetails);
        student.setAllergies(allergies);

        // Save physical limitations
        student.setLimitations(limitations);

        // Permanently save all changes to H2
        repository.save(student);

        return "redirect:/workout-availability";

    }
}
