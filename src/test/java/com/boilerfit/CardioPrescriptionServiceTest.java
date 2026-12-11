
package com.boilerfit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CardioPrescriptionServiceTest {

    private final CardioPrescriptionService cardioService =
            new CardioPrescriptionService();

    @Test
    void allFiveGoalsGenerateCardio() {

        String[] goals = {
                "MUSCLE",
                "STRENGTH",
                "FAT_LOSS",
                "ENDURANCE",
                "GENERAL"
        };

        for (String goal : goals) {

            var cardio = cardioService.prescribe(
                    goal,
                    "INTERMEDIATE"
            );

            assertNotNull(cardio);
            assertNotNull(cardio.activity());
            assertTrue(cardio.durationMinutes() > 0);
            assertNotNull(cardio.intensity());
        }
    }

    @Test
    void beginnerEnduranceStartsWithFifteenMinutes() {

        var cardio = cardioService.prescribe(
                "ENDURANCE",
                "BEGINNER"
        );

        assertEquals(15, cardio.durationMinutes());
        assertEquals("MODERATE", cardio.intensity());
    }

    @Test
    void fatLossCardioUsesModerateIntensity() {

        var cardio = cardioService.prescribe(
                "FAT_LOSS",
                "INTERMEDIATE"
        );

        assertEquals(20, cardio.durationMinutes());
        assertEquals("MODERATE", cardio.intensity());
    }

    @Test
    void invalidGoalIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cardioService.prescribe(
                        "UNKNOWN",
                        "BEGINNER"
                )
        );
    }

    @Test
    void invalidExperienceIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cardioService.prescribe(
                        "MUSCLE",
                        "UNKNOWN"
                )
        );
    }
}
