
package com.boilerfit;

import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class WorkoutDaySelectionService {

    public List<DayOfWeek> chooseDays(
            List<DayOfWeek> availableDays,
            int requestedDays) {

        if (availableDays == null
                || requestedDays < 2
                || requestedDays > 6) {
            throw new IllegalArgumentException(
                    "Workout frequency must be between 2 and 6 days."
            );
        }

        // Remove duplicates and put days in Monday-Sunday order
        List<DayOfWeek> days = availableDays.stream()
                .distinct()
                .sorted(Comparator.comparingInt(
                        DayOfWeek::getValue))
                .toList();

        if (days.size() < requestedDays) {
            throw new IllegalStateException(
                    "Not enough available days for "
                            + requestedDays + " workouts."
            );
        }

        List<DayOfWeek> bestSelection = List.of();
        int bestScore = Integer.MAX_VALUE;

        // There are only seven weekdays, so checking
        // every possible combination is inexpensive.
        int combinations = 1 << days.size();

        for (int mask = 0; mask < combinations; mask++) {

            if (Integer.bitCount(mask) != requestedDays) {
                continue;
            }

            List<DayOfWeek> candidate = new ArrayList<>();

            for (int i = 0; i < days.size(); i++) {
                if ((mask & (1 << i)) != 0) {
                    candidate.add(days.get(i));
                }
            }

            int score = calculateSpacingScore(candidate);

            if (score < bestScore) {
                bestScore = score;
                bestSelection = List.copyOf(candidate);
            }
        }

        return bestSelection;
    }

    // Lower scores mean workout days are more evenly spaced.
    // Include Sunday-to-Monday spacing for recurring weeks.
    private int calculateSpacingScore(
            List<DayOfWeek> selectedDays) {

        int score = 0;

        for (int i = 0; i < selectedDays.size(); i++) {

            int current = selectedDays.get(i).getValue();

            int next = selectedDays.get(
                    (i + 1) % selectedDays.size()
            ).getValue();

            // Wrap around to the following week
            if (next <= current) {
                next += 7;
            }

            int gap = next - current;

            // Penalize uneven spacing
            score += gap * gap;
        }

        return score;
    }
}
