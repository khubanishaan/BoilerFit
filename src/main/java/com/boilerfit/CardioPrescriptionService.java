
package com.boilerfit;

import org.springframework.stereotype.Service;

@Service
public class CardioPrescriptionService {

    // A proposed cardio recommendation.
    // Not yet scheduled or saved to the database.
    public record CardioPrescription(
            String activity,
            int durationMinutes,
            String intensity,
            String guidance
    ) {}

    public CardioPrescription prescribe(
            String goal,
            String experience) {

        boolean beginner = "BEGINNER".equals(experience);

        if (!beginner
                && !"INTERMEDIATE".equals(experience)
                && !"ADVANCED".equals(experience)) {

            throw new IllegalArgumentException(
                    "Unknown training experience."
            );
        }

        if (goal == null) {
            throw new IllegalArgumentException(
                    "Fitness goal is required."
            );
        }

        return switch (goal) {

            case "MUSCLE" -> new CardioPrescription(
                    "Walking or Easy Cycling",
                    beginner ? 10 : 15,
                    "LIGHT",
                    "Optional easy aerobic activity."
            );

            case "STRENGTH" -> new CardioPrescription(
                    "Walking or Easy Cycling",
                    10,
                    "LIGHT",
                    "Easy aerobic activity that does not "
                            + "interfere with strength training."
            );

            case "FAT_LOSS" -> new CardioPrescription(
                    "Brisk Walking or Cycling",
                    beginner ? 15 : 20,
                    "MODERATE",
                    "Build aerobic activity gradually "
                            + "alongside resistance training."
            );

            case "ENDURANCE" -> new CardioPrescription(
                    "Cycling, Jogging or Elliptical",
                    beginner ? 15 : 25,
                    "MODERATE",
                    "Build cardiovascular endurance "
                            + "with gradual progression."
            );

            case "GENERAL" -> new CardioPrescription(
                    "Brisk Walking or Cycling",
                    beginner ? 10 : 15,
                    "MODERATE",
                    "Combine cardiovascular fitness "
                            + "with resistance training."
            );

            default -> throw new IllegalArgumentException(
                    "Unknown fitness goal."
            );
        };
    }
}
