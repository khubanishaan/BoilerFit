
package com.boilerfit;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkoutDurationServiceTest {

    private final WorkoutDurationService durationService =
            new WorkoutDurationService();

    @Test
    void calculatesWorkoutDurationCorrectly() {

        var exercises = List.of(
                new WorkoutAssemblyService.PlannedExercise(
                        "Bench Press",
                        "HORIZONTAL_PUSH",
                        3,
                        "8-12",
                        120,
                        1
                )
        );

        int minutes =
                durationService.estimateDurationMinutes(exercises);

        // 5 min warm-up + 7 min 45 sec exercise = 13 min
        assertEquals(13, minutes);
    }

    @Test
    void acceptsWorkoutThatFitsTimeLimit() {

        var exercises = List.of(
                new WorkoutAssemblyService.PlannedExercise(
                        "Push-Up",
                        "HORIZONTAL_PUSH",
                        2,
                        "8-12",
                        90,
                        1
                )
        );

        assertTrue(
                durationService.fitsWithinDuration(exercises, 30)
        );
    }

    @Test
    void rejectsWorkoutThatExceedsTimeLimit() {

        var exercises = List.of(
                new WorkoutAssemblyService.PlannedExercise(
                        "Bench Press",
                        "HORIZONTAL_PUSH",
                        5,
                        "8-12",
                        180,
                        1
                ),
                new WorkoutAssemblyService.PlannedExercise(
                        "Cable Row",
                        "HORIZONTAL_PULL",
                        5,
                        "8-12",
                        180,
                        2
                )
        );

        assertFalse(
                durationService.fitsWithinDuration(exercises, 15)
        );
    }

    @Test
    void rejectsEmptyWorkout() {

        assertThrows(
                IllegalArgumentException.class,
                () -> durationService.estimateDurationMinutes(
                        List.of()
                )
        );
    }
}
