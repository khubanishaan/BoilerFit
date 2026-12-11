
package com.boilerfit;

import org.springframework.stereotype.Service;

@Service
public class TrainingPrescriptionService {

    // Training instructions for one exercise
    public record Prescription(
            int sets,
            String reps,
            int restSeconds
    ) {}

    // Original method preserved for compatibility
    public Prescription prescribe(
            String goal,
            String experience,
            String movement) {

        return prescribe(
                goal,
                experience,
                movement,
                null
        );
    }

    // New method supports exercise-specific prescriptions
    public Prescription prescribe(
            String goal,
            String experience,
            String movement,
            String exerciseName) {

        // Validate the student's experience
        boolean beginner = "BEGINNER".equals(experience);
        boolean intermediate = "INTERMEDIATE".equals(experience);
        boolean advanced = "ADVANCED".equals(experience);

        if (!beginner && !intermediate && !advanced) {
            throw new IllegalArgumentException(
                    "Unknown training experience."
            );
        }

        // Validate the fitness goal
        if (!"MUSCLE".equals(goal)
                && !"STRENGTH".equals(goal)
                && !"ENDURANCE".equals(goal)
                && !"FAT_LOSS".equals(goal)
                && !"GENERAL".equals(goal)) {

            throw new IllegalArgumentException(
                    "Unknown fitness goal."
            );
        }

        // Identify movement types
        boolean core = "CORE".equals(movement);

        boolean accessory =
                "UPPER_BACK_ACCESSORY".equals(movement);

        boolean upperBody =
                "HORIZONTAL_PUSH".equals(movement)
                        || "HORIZONTAL_PULL".equals(movement)
                        || "VERTICAL_PUSH".equals(movement)
                        || "VERTICAL_PULL".equals(movement);

        boolean lowerBody =
                "SQUAT".equals(movement)
                        || "HIP_HINGE".equals(movement);

        if (!core && !accessory && !upperBody && !lowerBody) {
            throw new IllegalArgumentException(
                    "Unknown movement category."
            );
        }

        // Beginners use fewer working sets
        int baseSets = beginner ? 2 : 3;

        // ==========================================
        // CORE EXERCISES
        // ==========================================

        if (core) {

            // Preserve legacy behavior for old callers
            // that do not provide an exercise name.
            if (exerciseName == null || exerciseName.isBlank()) {

                if ("ENDURANCE".equals(goal)) {
                    return new Prescription(
                            baseSets,
                            "30-45 seconds or 12-15 controlled reps",
                            60
                    );
                }

                return new Prescription(
                        baseSets,
                        "20-40 seconds or 8-12 controlled reps",
                        60
                );
            }

            String name = exerciseName.trim();

            // Timed plank
            if ("Plank".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "30-45 seconds"
                                : "20-40 seconds",
                        60
                );
            }

            // Timed side plank
            if ("Side Plank".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "30-45 seconds per side"
                                : "20-40 seconds per side",
                        60
                );
            }

            // Timed hollow-body hold
            if ("Hollow Body Hold".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "20-40 seconds"
                                : "15-30 seconds",
                        60
                );
            }

            // Repetition-based dead bug
            if ("Dead Bug".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "12-15 reps per side"
                                : "8-12 reps per side",
                        60
                );
            }

            // Repetition-based bird dog
            if ("Bird Dog".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "12-15 reps per side"
                                : "8-12 reps per side",
                        60
                );
            }

            // Repetition-based reverse crunch
            if ("Reverse Crunch".equalsIgnoreCase(name)) {

                return new Prescription(
                        baseSets,
                        "ENDURANCE".equals(goal)
                                ? "12-15 reps"
                                : "8-12 reps",
                        60
                );
            }

            // Reject unrecognized core exercises rather
            // than assigning potentially unsuitable instructions.
            throw new IllegalArgumentException(
                    "No core prescription defined for: "
                            + exerciseName
            );
        }

        // ==========================================
        // UPPER-BACK ACCESSORIES
        // ==========================================

        if (accessory) {

            return switch (goal) {

                case "MUSCLE" ->
                        new Prescription(baseSets, "10-15", 75);

                case "STRENGTH" ->
                        new Prescription(baseSets, "10-15", 90);

                case "ENDURANCE" ->
                        new Prescription(baseSets, "12-20", 60);

                case "FAT_LOSS", "GENERAL" ->
                        new Prescription(baseSets, "12-15", 60);

                default -> throw new IllegalArgumentException(
                        "Unknown fitness goal."
                );
            };
        }

        // ==========================================
        // MUSCLE BUILDING
        // ==========================================

        if ("MUSCLE".equals(goal)) {

            return new Prescription(
                    baseSets,
                    "8-12",
                    120
            );
        }

        // ==========================================
        // STRENGTH
        // ==========================================

        if ("STRENGTH".equals(goal)) {

            // Beginners focus on controlled repetitions
            if (beginner) {

                return new Prescription(
                        2,
                        "6-10",
                        120
                );
            }

            // Intermediate and advanced students
            // use lower reps and longer rest.
            return new Prescription(
                    3,
                    "4-6",
                    180
            );
        }

        // ==========================================
        // MUSCULAR ENDURANCE
        // ==========================================
        // Cardiovascular endurance programming
        // will be implemented separately.

        if ("ENDURANCE".equals(goal)) {

            return new Prescription(
                    baseSets,
                    "12-20",
                    60
            );
        }

        // ==========================================
        // FAT LOSS
        // ==========================================
        // Resistance training supports muscle retention;
        // fat loss itself is not determined by rep ranges.

        if ("FAT_LOSS".equals(goal)) {

            return new Prescription(
                    baseSets,
                    "8-12",
                    90
            );
        }

        // ==========================================
        // GENERAL FITNESS
        // ==========================================

        return new Prescription(
                baseSets,
                "8-12",
                90
        );
    }
}
