
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkoutPlanValidationService {

    private final WorkoutAssemblyService assemblyService;
    private final WorkoutDurationService durationService;

    public WorkoutPlanValidationService(
            WorkoutAssemblyService assemblyService,
            WorkoutDurationService durationService) {

        this.assemblyService = assemblyService;
        this.durationService = durationService;
    }

    // ==========================================
    // VALIDATE ONE WORKOUT
    // ==========================================
    // Original method preserved for compatibility.

    public List<WorkoutAssemblyService.PlannedExercise>
    validateWorkout(String workoutName, StudentUser student) {

        if (student.getWorkoutDuration() == null
                || student.getWorkoutDuration() <= 0) {

            throw new IllegalStateException(
                    "Please select a valid workout duration."
            );
        }

        // Assemble the proposed exercises
        List<WorkoutAssemblyService.PlannedExercise> exercises =
                assemblyService.buildWorkout(
                        workoutName,
                        student
                );

        // Estimate the workout duration
        int estimatedMinutes =
                durationService.estimateDurationMinutes(
                        exercises
                );

        int selectedMinutes = student.getWorkoutDuration();

        // Reject workouts exceeding the time limit
        if (estimatedMinutes > selectedMinutes) {

            throw new IllegalStateException(
                    workoutName + " requires approximately "
                            + estimatedMinutes
                            + " minutes, but you selected "
                            + selectedMinutes + " minutes."
            );
        }

        return exercises;
    }

    // ==========================================
    // WEEKLY TRAINING SUMMARY
    // ==========================================

    public record WeeklyPlanSummary(
            int workoutCount,
            int totalExercises,
            int totalWorkingSets,
            Map<String, Integer> setsByMovement,
            List<List<WorkoutAssemblyService.PlannedExercise>>
            validatedWorkouts
    ) {}

    // ==========================================
    // VALIDATE THE COMPLETE TRAINING WEEK
    // ==========================================

    public WeeklyPlanSummary validateWeeklyPlan(
            List<String> workoutNames,
            StudentUser student) {

        if (workoutNames == null || workoutNames.isEmpty()) {

            throw new IllegalStateException(
                    "No workouts were provided for validation."
            );
        }

        if (student == null) {

            throw new IllegalArgumentException(
                    "Student profile is required."
            );
        }

        if (student.getWorkoutDays() == null
                || workoutNames.size()
                != student.getWorkoutDays()) {

            throw new IllegalStateException(
                    "Workout count does not match "
                            + "the student's weekly preference."
            );
        }

        List<List<WorkoutAssemblyService.PlannedExercise>>
                validatedWorkouts = new ArrayList<>();

        Map<String, Integer> setsByMovement =
                new LinkedHashMap<>();

        int totalExercises = 0;
        int totalWorkingSets = 0;

        // Validate and analyze every workout
        for (String workoutName : workoutNames) {

            List<WorkoutAssemblyService.PlannedExercise> exercises =
                    validateWorkout(
                            workoutName,
                            student
                    );

            // Keep the validated list for later saving
            validatedWorkouts.add(exercises);

            for (WorkoutAssemblyService.PlannedExercise exercise
                    : exercises) {

                totalExercises++;

                totalWorkingSets += exercise.sets();

                // Count working sets by movement category
                setsByMovement.merge(
                        exercise.movement(),
                        exercise.sets(),
                        Integer::sum
                );
            }
        }

        // Return a summary without changing the database
        return new WeeklyPlanSummary(
                workoutNames.size(),
                totalExercises,
                totalWorkingSets,
                Map.copyOf(setsByMovement),
                validatedWorkouts.stream()
                        .map(List::copyOf)
                        .toList()
        );
    }
}
