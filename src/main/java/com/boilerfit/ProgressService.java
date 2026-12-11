
package com.boilerfit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressService {

    private static final ZoneId PURDUE_TIMEZONE =
            ZoneId.of("America/Indiana/Indianapolis");

    private final StudentUserRepository studentRepository;
    private final WorkoutLogRepository workoutLogRepository;

    public ProgressService(
            StudentUserRepository studentRepository,
            WorkoutLogRepository workoutLogRepository) {

        this.studentRepository = studentRepository;
        this.workoutLogRepository = workoutLogRepository;
    }

    // Information displayed in the recent history section
    public record RecentWorkout(
            Long id,
            String workoutName,
            LocalDate workoutDate,
            String status,
            int completedSets
    ) {}

    // Heaviest successfully completed set per exercise
    public record ExerciseWeight(
            String exerciseName,
            BigDecimal weightKg,
            Integer reps
    ) {}

    // Information for the entire progress dashboard
    public record ProgressData(
            int completedWorkouts,
            int workoutsThisWeek,
            int weeklyTarget,
            int weeklyPercentage,
            int completedSets,
            String totalVolumeKg,
            LocalDate weekStart,
            LocalDate weekEnd,
            List<RecentWorkout> recentWorkouts,
            List<ExerciseWeight> topWeights
    ) {}

    @Transactional(readOnly = true)
    public ProgressData getProgress(String username) {

        // ==========================================
        // STEP 1: FIND THE STUDENT
        // ==========================================

        StudentUser student = studentRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student account not found."
                        )
                );

        List<WorkoutLog> logs = workoutLogRepository
                .findByStudentIdOrderByWorkoutDateDescIdDesc(
                        student.getId()
                );

        // ==========================================
        // STEP 2: DEFINE THE CURRENT WEEK
        // ==========================================

        LocalDate today =
                LocalDate.now(PURDUE_TIMEZONE);

        LocalDate weekStart = today.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY
                )
        );

        LocalDate weekEnd = weekStart.plusDays(6);

        Integer savedTarget = student.getWorkoutDays();

        int weeklyTarget =
                savedTarget == null ? 0 : savedTarget;

        // ==========================================
        // STEP 3: PREPARE STATISTICS
        // ==========================================

        int completedWorkouts = 0;
        int workoutsThisWeek = 0;
        int completedSets = 0;

        BigDecimal totalVolume = BigDecimal.ZERO;

        Map<String, ExerciseWeight> bestWeights =
                new HashMap<>();

        List<RecentWorkout> recentWorkouts =
                new ArrayList<>();

        // ==========================================
        // STEP 4: ANALYZE WORKOUT LOGS
        // ==========================================

        for (WorkoutLog log : logs) {

            boolean workoutCompleted = log.isCompleted();

            int completedSetsInWorkout = 0;

            for (WorkoutSetLog set : log.getSets()) {

                if (!set.isCompleted()) {
                    continue;
                }

                completedSetsInWorkout++;

                // In-progress sets shouldn't contribute
                // to completed workout statistics.
                if (!workoutCompleted) {
                    continue;
                }

                completedSets++;

                if (set.isCardio()) {
                    continue;
                }

                BigDecimal weight = set.getWeightKg();
                Integer reps = set.getActualReps();

                if (weight == null
                        || reps == null
                        || reps <= 0) {
                    continue;
                }

                // Volume = completed reps x weight.
                totalVolume = totalVolume.add(
                        weight.multiply(
                                BigDecimal.valueOf(reps)
                        )
                );

                // Store the heaviest completed set
                // for each exercise.
                String exerciseName =
                        set.getExerciseName();

                ExerciseWeight previous =
                        bestWeights.get(exerciseName);

                if (previous == null
                        || weight.compareTo(
                        previous.weightKg()
                ) > 0) {

                    bestWeights.put(
                            exerciseName,
                            new ExerciseWeight(
                                    exerciseName,
                                    weight,
                                    reps
                            )
                    );
                }
            }

            // Add the log to recent history,
            // including unfinished workouts.
            if (recentWorkouts.size() < 10) {

                recentWorkouts.add(
                        new RecentWorkout(
                                log.getId(),
                                log.getWorkoutName(),
                                log.getWorkoutDate(),
                                log.getStatus(),
                                completedSetsInWorkout
                        )
                );
            }

            if (!workoutCompleted) {
                continue;
            }

            completedWorkouts++;

            if (!log.getWorkoutDate().isBefore(weekStart)
                    && !log.getWorkoutDate()
                    .isAfter(weekEnd)) {

                workoutsThisWeek++;
            }
        }

        // ==========================================
        // STEP 5: WEEKLY GOAL PROGRESS
        // ==========================================

        int weeklyPercentage = 0;

        if (weeklyTarget > 0) {

            weeklyPercentage = (int) Math.min(
                    100L,
                    Math.round(
                            workoutsThisWeek * 100.0
                                    / weeklyTarget
                    )
            );
        }

        // ==========================================
        // STEP 6: HEAVIEST RECORDED WEIGHTS
        // ==========================================

        List<ExerciseWeight> topWeights =
                bestWeights.values()
                        .stream()
                        .sorted(
                                Comparator.comparing(
                                        ExerciseWeight::weightKg
                                ).reversed()
                        )
                        .limit(8)
                        .toList();

        // ==========================================
        // STEP 7: RETURN DASHBOARD DATA
        // ==========================================

        String volumeText = totalVolume
                .stripTrailingZeros()
                .toPlainString();

        return new ProgressData(
                completedWorkouts,
                workoutsThisWeek,
                weeklyTarget,
                weeklyPercentage,
                completedSets,
                volumeText,
                weekStart,
                weekEnd,
                List.copyOf(recentWorkouts),
                List.copyOf(topWeights)
        );
    }
}
