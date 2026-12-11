
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseLibraryService {

    // An exercise and its equipment requirements
    public record ExerciseOption(
            String name,
            String movement,
            String equipment
    ) {}

    private final List<ExerciseOption> exercises = List.of(

            // =====================================
            // HORIZONTAL PUSH
            // Chest-focused pushing movements
            // =====================================

            new ExerciseOption(
                    "Barbell Bench Press",
                    "HORIZONTAL_PUSH",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Machine Chest Press",
                    "HORIZONTAL_PUSH",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Incline Dumbbell Bench Press",
                    "HORIZONTAL_PUSH",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Dumbbell Bench Press",
                    "HORIZONTAL_PUSH",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Dumbbell Floor Press",
                    "HORIZONTAL_PUSH",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Push-Up",
                    "HORIZONTAL_PUSH",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Close-Grip Push-Up",
                    "HORIZONTAL_PUSH",
                    "BODYWEIGHT"
            ),


            // =====================================
            // HORIZONTAL PULL
            // Back-focused rowing movements
            // =====================================

            new ExerciseOption(
                    "Seated Cable Row",
                    "HORIZONTAL_PULL",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Chest-Supported Row Machine",
                    "HORIZONTAL_PULL",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "One-Arm Dumbbell Row",
                    "HORIZONTAL_PULL",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Bent-Over Dumbbell Row",
                    "HORIZONTAL_PULL",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Dumbbell Reverse-Grip Row",
                    "HORIZONTAL_PULL",
                    "DUMBBELLS"
            ),


            // =====================================
            // VERTICAL PUSH
            // Shoulder-focused pressing movements
            // =====================================

            new ExerciseOption(
                    "Machine Shoulder Press",
                    "VERTICAL_PUSH",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Seated Dumbbell Shoulder Press",
                    "VERTICAL_PUSH",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Dumbbell Shoulder Press",
                    "VERTICAL_PUSH",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Neutral-Grip Dumbbell Shoulder Press",
                    "VERTICAL_PUSH",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Pike Push-Up",
                    "VERTICAL_PUSH",
                    "BODYWEIGHT"
            ),


            // =====================================
            // VERTICAL PULL
            // Pulling from above
            // =====================================

            new ExerciseOption(
                    "Lat Pulldown",
                    "VERTICAL_PULL",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Neutral-Grip Lat Pulldown",
                    "VERTICAL_PULL",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Assisted Pull-Up",
                    "VERTICAL_PULL",
                    "FULL_GYM"
            ),


            // =====================================
            // UPPER BACK ACCESSORIES
            // Not direct substitutes for vertical pulls
            // =====================================

            new ExerciseOption(
                    "Dumbbell Reverse Fly",
                    "UPPER_BACK_ACCESSORY",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Dumbbell Rear Delt Row",
                    "UPPER_BACK_ACCESSORY",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Prone Reverse Snow Angel",
                    "UPPER_BACK_ACCESSORY",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Prone T Raise",
                    "UPPER_BACK_ACCESSORY",
                    "BODYWEIGHT"
            ),


            // =====================================
            // SQUAT
            // Knee-dominant lower-body exercises
            // =====================================

            new ExerciseOption(
                    "Leg Press",
                    "SQUAT",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Hack Squat Machine",
                    "SQUAT",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Goblet Squat",
                    "SQUAT",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Dumbbell Reverse Lunge",
                    "SQUAT",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Bodyweight Squat",
                    "SQUAT",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Bodyweight Reverse Lunge",
                    "SQUAT",
                    "BODYWEIGHT"
            ),


            // =====================================
            // HIP HINGE
            // Hip-dominant lower-body exercises
            // =====================================

            new ExerciseOption(
                    "Romanian Deadlift",
                    "HIP_HINGE",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Hip Thrust Machine",
                    "HIP_HINGE",
                    "FULL_GYM"
            ),

            new ExerciseOption(
                    "Dumbbell Romanian Deadlift",
                    "HIP_HINGE",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Dumbbell Hip Thrust",
                    "HIP_HINGE",
                    "DUMBBELLS"
            ),

            new ExerciseOption(
                    "Glute Bridge",
                    "HIP_HINGE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Single-Leg Glute Bridge",
                    "HIP_HINGE",
                    "BODYWEIGHT"
            ),


            // =====================================
            // CORE
            // Trunk stability and control
            // =====================================

            new ExerciseOption(
                    "Plank",
                    "CORE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Dead Bug",
                    "CORE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Bird Dog",
                    "CORE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Side Plank",
                    "CORE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Reverse Crunch",
                    "CORE",
                    "BODYWEIGHT"
            ),

            new ExerciseOption(
                    "Hollow Body Hold",
                    "CORE",
                    "BODYWEIGHT"
            )
    );


    // Return the complete exercise library
    public List<ExerciseOption> getAllExercises() {
        return exercises;
    }


    // Find exercises belonging to a movement category
    public List<ExerciseOption> getExercisesByMovement(
            String movement) {

        return exercises.stream()
                .filter(exercise ->
                        exercise.movement().equals(movement))
                .toList();
    }


    // Find exercises compatible with the student's equipment
    public List<ExerciseOption> getCompatibleExercises(
            String movement,
            String studentEquipment) {

        return exercises.stream()

                // Match the movement pattern
                .filter(exercise ->
                        exercise.movement().equals(movement))

                // Check equipment availability
                .filter(exercise -> {

                    String required = exercise.equipment();

                    // Full gym includes all equipment categories
                    if ("FULL_GYM".equals(studentEquipment)) {
                        return true;
                    }

                    // Dumbbells plus bodyweight exercises
                    if ("DUMBBELLS".equals(studentEquipment)) {

                        return required.equals("DUMBBELLS")
                                || required.equals("BODYWEIGHT");
                    }

                    // Bodyweight exercises only
                    if ("BODYWEIGHT".equals(studentEquipment)) {

                        return required.equals("BODYWEIGHT");
                    }

                    // Reject unknown equipment categories
                    return false;
                })

                .toList();
    }
}
