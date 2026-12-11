
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkoutTemplateService {

    // ==========================================
    // ORIGINAL WORKOUT TEMPLATES
    // ==========================================
    // Kept for compatibility with existing code
    // and tests.

    public List<String> getMovements(String workoutName) {

        return switch (workoutName) {

            // FULL BODY WORKOUTS
            case "Full Body A" -> List.of(
                    "SQUAT",
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "HIP_HINGE",
                    "CORE"
            );

            case "Full Body B" -> List.of(
                    "HIP_HINGE",
                    "VERTICAL_PUSH",
                    "VERTICAL_PULL",
                    "SQUAT",
                    "CORE"
            );

            case "Full Body C", "Full Body" -> List.of(
                    "SQUAT",
                    "HORIZONTAL_PULL",
                    "HORIZONTAL_PUSH",
                    "HIP_HINGE",
                    "CORE"
            );

            // UPPER BODY WORKOUTS
            case "Upper Body A" -> List.of(
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "VERTICAL_PUSH",
                    "VERTICAL_PULL"
            );

            case "Upper Body B" -> List.of(
                    "VERTICAL_PULL",
                    "VERTICAL_PUSH",
                    "HORIZONTAL_PULL",
                    "HORIZONTAL_PUSH"
            );

            // LOWER BODY WORKOUTS
            case "Lower Body A" -> List.of(
                    "SQUAT",
                    "HIP_HINGE",
                    "CORE"
            );

            case "Lower Body B" -> List.of(
                    "HIP_HINGE",
                    "SQUAT",
                    "CORE"
            );

            // PUSH / PULL / LEGS
            case "Push A", "Push B" -> List.of(
                    "HORIZONTAL_PUSH",
                    "VERTICAL_PUSH"
            );

            case "Pull A", "Pull B" -> List.of(
                    "HORIZONTAL_PULL",
                    "VERTICAL_PULL"
            );

            case "Legs A", "Legs B" -> List.of(
                    "SQUAT",
                    "HIP_HINGE",
                    "CORE"
            );

            default -> throw new IllegalArgumentException(
                    "Unknown workout template: " + workoutName
            );
        };
    }

    // ==========================================
    // GOAL-AWARE WORKOUT TEMPLATES
    // ==========================================

    public List<String> getMovementsForGoal(
            String workoutName,
            String goal) {

        // Validate the workout name first
        List<String> standardMovements =
                getMovements(workoutName);

        if (goal == null) {
            throw new IllegalArgumentException(
                    "Please select a fitness goal."
            );
        }

        return switch (goal) {

            case "MUSCLE" ->
                    getMuscleMovements(
                            workoutName,
                            standardMovements
                    );

            case "STRENGTH" ->
                    getStrengthMovements(
                            workoutName,
                            standardMovements
                    );

            case "FAT_LOSS" ->
                    getFatLossMovements(
                            workoutName,
                            standardMovements
                    );

            case "ENDURANCE" ->
                    getEnduranceMovements(
                            workoutName,
                            standardMovements
                    );

            case "GENERAL" -> standardMovements;

            default -> throw new IllegalArgumentException(
                    "Unknown fitness goal: " + goal
            );
        };
    }

    // ==========================================
    // MUSCLE BUILDING
    // ==========================================
    // Balance pushing, pulling, and leg training.
    // More complete hypertrophy volume programming
    // will be added separately.

    private List<String> getMuscleMovements(
            String workoutName,
            List<String> fallback) {

        return switch (workoutName) {

            case "Full Body A" -> List.of(
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "SQUAT",
                    "HIP_HINGE",
                    "CORE"
            );

            case "Full Body B" -> List.of(
                    "VERTICAL_PULL",
                    "VERTICAL_PUSH",
                    "HIP_HINGE",
                    "SQUAT",
                    "CORE"
            );

            case "Full Body C", "Full Body" -> List.of(
                    "HORIZONTAL_PULL",
                    "HORIZONTAL_PUSH",
                    "SQUAT",
                    "HIP_HINGE",
                    "CORE"
            );

            case "Upper Body A" -> List.of(
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "VERTICAL_PUSH",
                    "VERTICAL_PULL"
            );

            case "Upper Body B" -> List.of(
                    "VERTICAL_PULL",
                    "VERTICAL_PUSH",
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL"
            );

            default -> fallback;
        };
    }

    // ==========================================
    // STRENGTH
    // ==========================================
    // Prioritize major resistance movements.
    // Exercise loading and progressive overload
    // will be implemented in later steps.

    private List<String> getStrengthMovements(
            String workoutName,
            List<String> fallback) {

        return switch (workoutName) {

            case "Full Body A" -> List.of(
                    "SQUAT",
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "HIP_HINGE",
                    "CORE"
            );

            case "Full Body B" -> List.of(
                    "HIP_HINGE",
                    "VERTICAL_PUSH",
                    "VERTICAL_PULL",
                    "SQUAT",
                    "CORE"
            );

            case "Full Body C", "Full Body" -> List.of(
                    "SQUAT",
                    "HIP_HINGE",
                    "HORIZONTAL_PUSH",
                    "HORIZONTAL_PULL",
                    "CORE"
            );

            default -> fallback;
        };
    }

    // ==========================================
    // FAT LOSS
    // ==========================================
    // Balanced resistance training helps preserve
    // muscle while losing body fat.
    // Cardiovascular activity is not yet generated.

    private List<String> getFatLossMovements(
            String workoutName,
            List<String> fallback) {

        return fallback;
    }

    // ==========================================
    // ENDURANCE
    // ==========================================
    // These are complementary resistance exercises.
    // Actual cardiovascular endurance sessions
    // will require a separate workout system.

    private List<String> getEnduranceMovements(
            String workoutName,
            List<String> fallback) {

        return fallback;
    }

    // ==========================================
    // ORIGINAL EQUIPMENT METHOD
    // ==========================================
    // Preserved for backwards compatibility.

    public List<String> getMovementsForEquipment(
            String workoutName,
            String equipment) {

        return applyEquipmentRules(
                getMovements(workoutName),
                equipment
        );
    }

    // ==========================================
    // NEW GOAL + EQUIPMENT METHOD
    // ==========================================

    public List<String> getMovementsForEquipment(
            String workoutName,
            String equipment,
            String goal) {

        // First choose the goal-aware template
        List<String> movements =
                getMovementsForGoal(
                        workoutName,
                        goal
                );

        // Then apply equipment restrictions
        return applyEquipmentRules(
                movements,
                equipment
        );
    }

    // ==========================================
    // EQUIPMENT COMPATIBILITY
    // ==========================================

    private List<String> applyEquipmentRules(
            List<String> movements,
            String equipment) {

        if ("FULL_GYM".equals(equipment)) {
            return movements;
        }

        if ("DUMBBELLS".equals(equipment)
                || "BODYWEIGHT".equals(equipment)) {

            // Vertical pulling needs equipment that
            // these categories do not guarantee.
            // Upper-back accessories are not equivalent,
            // but are an available limited alternative.
            return movements.stream()
                    .map(movement ->
                            "VERTICAL_PULL".equals(movement)
                                    ? "UPPER_BACK_ACCESSORY"
                                    : movement
                    )
                    .toList();
        }

        throw new IllegalArgumentException(
                "Unknown equipment category: " + equipment
        );
    }
}
