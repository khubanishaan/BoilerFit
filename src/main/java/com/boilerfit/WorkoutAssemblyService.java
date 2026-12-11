
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkoutAssemblyService {

    private final WorkoutTemplateService templateService;
    private final WorkoutExerciseSelectionService selectionService;
    private final TrainingPrescriptionService prescriptionService;

    public WorkoutAssemblyService(
            WorkoutTemplateService templateService,
            WorkoutExerciseSelectionService selectionService,
            TrainingPrescriptionService prescriptionService) {

        this.templateService = templateService;
        this.selectionService = selectionService;
        this.prescriptionService = prescriptionService;
    }

    // One proposed exercise, before saving to the database
    public record PlannedExercise(
            String name,
            String movement,
            int sets,
            String reps,
            int restSeconds,
            int exerciseOrder
    ) {}

    public List<PlannedExercise> buildWorkout(
            String workoutName,
            StudentUser student) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "Student profile is required."
            );
        }

        // Do not generate workouts when limitations
        // require individual review.
        if (student.getLimitations() != null
                && !student.getLimitations().isBlank()) {

            throw new IllegalStateException(
                    "Exercise limitations need individual review "
                            + "before this workout can be generated."
            );
        }

        // Select movements based on goal and equipment
        List<String> movements =
                templateService.getMovementsForEquipment(
                        workoutName,
                        student.getEquipment(),
                        student.getFitnessGoal()
                );

        List<PlannedExercise> plannedExercises =
                new ArrayList<>();

        int order = 1;

        // Track whether we have already assigned
        // an additional muscle-building set.
        boolean extraMuscleSetAssigned = false;

        for (String movement : movements) {

            // Select a compatible exercise variation
            var selected = selectionService.selectExercise(
                    movement,
                    student.getEquipment(),
                    workoutName
            );

            var exercise = selected.orElseThrow(() ->
                    new IllegalStateException(
                            "No compatible exercise found for "
                                    + movement
                                    + " with equipment "
                                    + student.getEquipment()
                    )
            );

            // Obtain the goal-specific prescription
            var prescription = prescriptionService.prescribe(
                    student.getFitnessGoal(),
                    student.getExperience(),
                    movement,
                    exercise.name()
            );

            int sets = prescription.sets();
            String reps = prescription.reps();
            int restSeconds = prescription.restSeconds();

            // ==========================================
            // MUSCLE-BUILDING VOLUME ADJUSTMENT
            // ==========================================
            // For intermediate/advanced students with
            // at least 60 minutes available, give one
            // additional set to the first major
            // resistance movement in the workout.
            //
            // This is a modest starting rule, not a
            // complete hypertrophy volume optimizer.

            boolean muscleGoal =
                    "MUSCLE".equals(student.getFitnessGoal());

            boolean experienced =
                    "INTERMEDIATE".equals(student.getExperience())
                            || "ADVANCED".equals(student.getExperience());

            boolean enoughTime =
                    student.getWorkoutDuration() != null
                            && student.getWorkoutDuration() >= 60;

            boolean majorMovement =
                    isMajorMovement(movement);

            if (muscleGoal
                    && experienced
                    && enoughTime
                    && majorMovement
                    && !extraMuscleSetAssigned) {

                sets = Math.min(sets + 1, 4);
                extraMuscleSetAssigned = true;
            }

            // ==========================================
            // STRENGTH
            // ==========================================
            // Strength-specific repetitions and longer
            // rest periods are already handled by
            // TrainingPrescriptionService.
            //
            // We preserve those prescriptions here.

            // ==========================================
            // FAT LOSS
            // ==========================================
            // Keep resistance training to support
            // muscle retention.
            //
            // Cardio will be added separately rather
            // than replacing resistance exercises.

            // ==========================================
            // ENDURANCE
            // ==========================================
            // Current resistance prescriptions address
            // muscular endurance only.
            //
            // Dedicated cardiovascular workouts are
            // not yet implemented.

            // ==========================================
            // GENERAL FITNESS
            // ==========================================
            // Use the balanced movement template and
            // prescriptions already selected.

            plannedExercises.add(new PlannedExercise(
                    exercise.name(),
                    movement,
                    sets,
                    reps,
                    restSeconds,
                    order
            ));

            order++;
        }

        return List.copyOf(plannedExercises);
    }

    // Identify major resistance movement patterns
    private boolean isMajorMovement(String movement) {

        return "HORIZONTAL_PUSH".equals(movement)
                || "HORIZONTAL_PULL".equals(movement)
                || "VERTICAL_PUSH".equals(movement)
                || "VERTICAL_PULL".equals(movement)
                || "SQUAT".equals(movement)
                || "HIP_HINGE".equals(movement);
    }
}
