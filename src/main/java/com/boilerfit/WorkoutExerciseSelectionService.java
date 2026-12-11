
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkoutExerciseSelectionService {

    private final ExerciseLibraryService exerciseLibrary;

    public WorkoutExerciseSelectionService(
            ExerciseLibraryService exerciseLibrary) {

        this.exerciseLibrary = exerciseLibrary;
    }

    // Original method, kept for compatibility
    public Optional<ExerciseLibraryService.ExerciseOption>
    selectExercise(
            String movement,
            String equipment) {

        return selectExercise(
                movement,
                equipment,
                "DEFAULT"
        );
    }

    // Select an exercise based on the workout name
    public Optional<ExerciseLibraryService.ExerciseOption>
    selectExercise(
            String movement,
            String equipment,
            String workoutName) {

        // Retrieve exercises compatible with the student's equipment
        List<ExerciseLibraryService.ExerciseOption> options =
                exerciseLibrary.getCompatibleExercises(
                        movement,
                        equipment
                );

        // Never recommend unavailable equipment
        if (options.isEmpty()) {
            return Optional.empty();
        }

        // If only one exercise exists, use that exercise
        if (options.size() == 1) {
            return Optional.of(options.get(0));
        }

        // Choose a consistent exercise variation
        int variationIndex = getVariationIndex(workoutName);

        // Keep the index within the available exercise list
        int selectedIndex = variationIndex % options.size();

        return Optional.of(options.get(selectedIndex));
    }

    // Determine exercise variation from the workout name
    private int getVariationIndex(String workoutName) {

        if (workoutName == null) {
            return 0;
        }

        String name = workoutName.trim().toUpperCase();

        // First variation
        if (name.endsWith(" A")) {
            return 0;
        }

        // Second variation
        if (name.endsWith(" B")) {
            return 1;
        }

        // Third workout uses another variation when available
        if (name.endsWith(" C")) {
            return 2;
        }

        // Default selection for unnamed workouts
        return 0;
    }
}
