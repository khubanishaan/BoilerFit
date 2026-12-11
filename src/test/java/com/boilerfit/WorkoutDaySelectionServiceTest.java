
package com.boilerfit;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkoutDaySelectionServiceTest {

    private final WorkoutDaySelectionService service =
            new WorkoutDaySelectionService();

    @Test
    void spreadsThreeWorkoutsAcrossTheWeek() {

        List<DayOfWeek> available = List.of(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
        );

        List<DayOfWeek> selected =
                service.chooseDays(available, 3);

        assertEquals(
                List.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.FRIDAY
                ),
                selected
        );
    }

    @Test
    void onlySelectsAvailableDays() {

        List<DayOfWeek> available = List.of(
                DayOfWeek.TUESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.SATURDAY
        );

        List<DayOfWeek> selected =
                service.chooseDays(available, 2);

        assertEquals(2, selected.size());
        assertTrue(available.containsAll(selected));
    }

    @Test
    void rejectsInsufficientAvailability() {

        List<DayOfWeek> available = List.of(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.chooseDays(available, 4)
        );
    }

    @Test
    void ignoresDuplicateAvailableDays() {

        List<DayOfWeek> available = List.of(
                DayOfWeek.MONDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
        );

        List<DayOfWeek> selected =
                service.chooseDays(available, 3);

        assertEquals(3, selected.size());
        assertEquals(3, selected.stream().distinct().count());
    }

    @Test
    void rejectsInvalidWorkoutFrequency() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.chooseDays(
                        List.of(DayOfWeek.MONDAY),
                        0
                )
        );
    }
}
