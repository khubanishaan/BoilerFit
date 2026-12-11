
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WorkoutDurationService {

    // Planning assumptions, in seconds
    private static final int WARMUP_SECONDS = 300;
    private static final int DEFAULT_SET_SECONDS = 45;
    private static final int TRANSITION_SECONDS = 90;

    // Approximate time for one controlled repetition
    private static final int SECONDS_PER_REP = 3;

    // Recognize ranges such as 8-12 or 20-40
    private static final Pattern RANGE_PATTERN =
            Pattern.compile("(\\d+)\\s*-\\s*(\\d+)");

    // Estimate the time needed for one complete workout
    public int estimateDurationMinutes(
            List<WorkoutAssemblyService.PlannedExercise> exercises) {

        if (exercises == null || exercises.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot estimate an empty workout."
            );
        }

        long totalSeconds = WARMUP_SECONDS;

        for (var exercise : exercises) {

            if (exercise.sets() < 1
                    || exercise.restSeconds() < 0) {

                throw new IllegalArgumentException(
                        "Invalid exercise prescription."
                );
            }

            // Estimate how long one set takes
            int setSeconds = estimateSetSeconds(exercise);

            // Time performing all working sets
            totalSeconds +=
                    (long) exercise.sets() * setSeconds;

            // Rest between sets, not after the final set
            totalSeconds +=
                    (long) (exercise.sets() - 1)
                            * exercise.restSeconds();

            // Equipment setup and transitions
            totalSeconds += TRANSITION_SECONDS;
        }

        // Round up to the next whole minute
        long minutes = (totalSeconds + 59) / 60;

        if (minutes > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Workout duration is too large."
            );
        }

        return (int) minutes;
    }

    // Estimate the duration of one working set
    private int estimateSetSeconds(
            WorkoutAssemblyService.PlannedExercise exercise) {

        String movement = exercise.movement();
        String name = exercise.name();
        String reps = exercise.reps();

        // Keep the existing estimate for non-core exercises
        if (!"CORE".equals(movement)) {
            return DEFAULT_SET_SECONDS;
        }

        // Missing details: use the default estimate
        if (name == null || reps == null) {
            return DEFAULT_SET_SECONDS;
        }

        String exerciseName = name.trim();
        String instructions = reps.toLowerCase();

        // Find the upper end of the prescribed range
        Matcher matcher = RANGE_PATTERN.matcher(instructions);

        if (!matcher.find()) {
            return DEFAULT_SET_SECONDS;
        }

        int upperValue = Integer.parseInt(matcher.group(2));

        if (upperValue <= 0 || upperValue > 1000) {
            throw new IllegalArgumentException(
                    "Invalid repetition or time range."
            );
        }

        // ======================================
        // TIMED CORE EXERCISES
        // ======================================

        if ("Plank".equalsIgnoreCase(exerciseName)
                || "Hollow Body Hold".equalsIgnoreCase(exerciseName)) {

            if (instructions.contains("seconds")
                    && !instructions.contains(" or ")) {

                return upperValue;
            }
        }

        if ("Side Plank".equalsIgnoreCase(exerciseName)) {

            if (instructions.contains("seconds")
                    && instructions.contains("per side")) {

                // Both sides must be completed
                return upperValue * 2;
            }
        }

        // ======================================
        // REP-BASED CORE EXERCISES
        // ======================================

        if ("Dead Bug".equalsIgnoreCase(exerciseName)
                || "Bird Dog".equalsIgnoreCase(exerciseName)) {

            if (instructions.contains("reps")
                    && instructions.contains("per side")) {

                // Approximate 3 seconds per rep on each side
                return upperValue * 2 * SECONDS_PER_REP;
            }
        }

        if ("Reverse Crunch".equalsIgnoreCase(exerciseName)) {

            if (instructions.contains("reps")) {
                return upperValue * SECONDS_PER_REP;
            }
        }

        // Unrecognized prescriptions use the default
        return DEFAULT_SET_SECONDS;
    }

    // Check whether the workout fits the selected duration
    public boolean fitsWithinDuration(
            List<WorkoutAssemblyService.PlannedExercise> exercises,
            int availableMinutes) {

        if (availableMinutes <= 0) {
            return false;
        }

        return estimateDurationMinutes(exercises)
                <= availableMinutes;
    }
}
