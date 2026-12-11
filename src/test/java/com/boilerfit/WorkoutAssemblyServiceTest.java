
package com.boilerfit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkoutAssemblyServiceTest {

    private WorkoutAssemblyService assemblyService;
    private StudentUser student;

    @BeforeEach
    void setUp() {

        ExerciseLibraryService library =
                new ExerciseLibraryService();

        WorkoutExerciseSelectionService selector =
                new WorkoutExerciseSelectionService(library);

        TrainingPrescriptionService prescription =
                new TrainingPrescriptionService();

        WorkoutTemplateService templates =
                new WorkoutTemplateService();

        assemblyService = new WorkoutAssemblyService(
                templates,
                selector,
                prescription
        );

        student = new StudentUser();
        student.setFitnessGoal("MUSCLE");
        student.setExperience("INTERMEDIATE");
    }

    @Test
    void fullGymWorkoutUsesCompatibleExercises() {

        student.setEquipment("FULL_GYM");

        var exercises =
                assemblyService.buildWorkout("Upper Body A", student);

        assertEquals(4, exercises.size());

        assertEquals("Barbell Bench Press",
                exercises.get(0).name());

        assertEquals("Lat Pulldown",
                exercises.get(3).name());
    }

    @Test
    void dumbbellWorkoutUsesDumbbellAlternatives() {

        student.setEquipment("DUMBBELLS");

        var exercises =
                assemblyService.buildWorkout("Upper Body A", student);

        assertEquals(4, exercises.size());

        assertEquals("Dumbbell Bench Press",
                exercises.get(0).name());

        assertEquals("Dumbbell Reverse Fly",
                exercises.get(3).name());

        assertTrue(
                exercises.stream().noneMatch(exercise ->
                        exercise.name().equals("Lat Pulldown"))
        );
    }

    @Test
    void bodyweightWorkoutRejectsMissingMovements() {

        student.setEquipment("BODYWEIGHT");

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> assemblyService.buildWorkout(
                                "Upper Body A",
                                student
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("No compatible exercise")
        );
    }

    @Test
    void workoutIncludesCorrectTrainingPrescription() {

        student.setEquipment("FULL_GYM");

        List<WorkoutAssemblyService.PlannedExercise> exercises =
                assemblyService.buildWorkout("Upper Body A", student);

        var first = exercises.get(0);

        assertEquals(3, first.sets());
        assertEquals("8-12", first.reps());
        assertEquals(120, first.restSeconds());
        assertEquals(1, first.exerciseOrder());
    }

    @Test
    void workoutRejectsRecordedExerciseLimitations() {

        student.setEquipment("FULL_GYM");
        student.setLimitations("Shoulder pain");

        assertThrows(
                IllegalStateException.class,
                () -> assemblyService.buildWorkout(
                        "Upper Body A",
                        student
                )
        );
    }
}
