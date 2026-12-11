
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkoutSplitService {

    public List<String> chooseSplit(StudentUser student) {

        // ==========================================
        // STEP 1: VALIDATE STUDENT
        // ==========================================

        if (student == null) {
            throw new IllegalArgumentException(
                    "Student profile is required."
            );
        }

        Integer days = student.getWorkoutDays();

        if (days == null || days < 2 || days > 6) {
            throw new IllegalArgumentException(
                    "Workout days must be between 2 and 6."
            );
        }

        String experience = student.getExperience();

        if (experience == null
                || (!"BEGINNER".equals(experience)
                && !"INTERMEDIATE".equals(experience)
                && !"ADVANCED".equals(experience))) {

            throw new IllegalArgumentException(
                    "Please select a valid training experience."
            );
        }

        // ==========================================
        // STEP 2: BEGINNER WORKOUT SPLITS
        // ==========================================
        // Beginners currently receive 2 or 3
        // full-body resistance workouts per week.
        //
        // We do not automatically assign 4-6
        // resistance sessions without suitable
        // beginner-specific programming.

        if ("BEGINNER".equals(experience)) {

            return switch (days) {

                case 2 -> List.of(
                        "Full Body A",
                        "Full Body B"
                );

                case 3 -> List.of(
                        "Full Body A",
                        "Full Body B",
                        "Full Body C"
                );

                default -> throw new IllegalArgumentException(
                        "Beginner workout plans currently support "
                                + "2 or 3 resistance-training days "
                                + "per week. Please choose 2 or 3 "
                                + "days in Fitness Preferences. "
                                + "Additional cardio days are not "
                                + "yet supported in the scheduler."
                );
            };
        }

        // ==========================================
        // STEP 3: INTERMEDIATE AND ADVANCED
        // ==========================================

        return switch (days) {

            case 2 -> List.of(
                    "Full Body A",
                    "Full Body B"
            );

            case 3 -> List.of(
                    "Full Body A",
                    "Full Body B",
                    "Full Body C"
            );

            case 4 -> List.of(
                    "Upper Body A",
                    "Lower Body A",
                    "Upper Body B",
                    "Lower Body B"
            );

            case 5 -> List.of(
                    "Upper Body A",
                    "Lower Body A",
                    "Full Body",
                    "Upper Body B",
                    "Lower Body B"
            );

            case 6 -> List.of(
                    "Push A",
                    "Pull A",
                    "Legs A",
                    "Push B",
                    "Pull B",
                    "Legs B"
            );

            default -> throw new IllegalArgumentException(
                    "Unsupported workout frequency."
            );
        };
    }
}
