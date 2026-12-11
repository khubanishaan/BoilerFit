
package com.boilerfit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WorkoutSchedulingService {

    private final WorkoutAvailabilityRepository availabilityRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutDaySelectionService daySelectionService;
    private final WorkoutExerciseRepository exerciseRepository;
    private final WorkoutSplitService splitService;
    private final WorkoutPlanValidationService validationService;
    private final WorkoutDurationService durationService;
    private final CardioPrescriptionService cardioService;

    public WorkoutSchedulingService(
            WorkoutAvailabilityRepository availabilityRepository,
            WorkoutSessionRepository sessionRepository,
            WorkoutDaySelectionService daySelectionService,
            WorkoutExerciseRepository exerciseRepository,
            WorkoutSplitService splitService,
            WorkoutPlanValidationService validationService,
            WorkoutDurationService durationService,
            CardioPrescriptionService cardioService) {

        this.availabilityRepository = availabilityRepository;
        this.sessionRepository = sessionRepository;
        this.daySelectionService = daySelectionService;
        this.exerciseRepository = exerciseRepository;
        this.splitService = splitService;
        this.validationService = validationService;
        this.durationService = durationService;
        this.cardioService = cardioService;
    }

    // Cardio prepared in memory before saving
    private record PlannedCardio(
            String activity,
            int minutes,
            String intensity,
            int exerciseOrder
    ) {}

    @Transactional
    public List<WorkoutSession> generateSchedule(StudentUser student) {

        // ==========================================
        // STEP 1: VALIDATE STUDENT PREFERENCES
        // ==========================================

        if (student == null) {
            throw new IllegalStateException(
                    "Student profile is required."
            );
        }

        if (student.getWorkoutDays() == null
                || student.getWorkoutDuration() == null) {

            throw new IllegalStateException(
                    "Please complete your fitness preferences first."
            );
        }

        int requestedDays = student.getWorkoutDays();
        int duration = student.getWorkoutDuration();

        if (requestedDays < 2 || requestedDays > 6
                || duration <= 0) {

            throw new IllegalStateException(
                    "Please select valid workout preferences."
            );
        }

        // ==========================================
        // STEP 2: CHOOSE THE WORKOUT SPLIT
        // ==========================================

        List<String> workoutNames;

        try {
            workoutNames = splitService.chooseSplit(student);

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    exception.getMessage(),
                    exception
            );
        }

        if (workoutNames == null
                || workoutNames.size() != requestedDays) {

            throw new IllegalStateException(
                    "The workout split does not match "
                            + "your selected training frequency."
            );
        }

        // ==========================================
        // STEP 3: RETRIEVE SAVED AVAILABILITY
        // ==========================================

        List<WorkoutAvailability> availability =
                availabilityRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId()
                        );

        List<DayOfWeek> suitableDays = availability.stream()

                .filter(window ->
                        window.getStartTime().isBefore(
                                window.getEndTime()
                        )
                )

                .filter(window ->
                        Duration.between(
                                window.getStartTime(),
                                window.getEndTime()
                        ).toMinutes() >= duration
                )

                .map(WorkoutAvailability::getDayOfWeek)
                .distinct()
                .toList();

        // ==========================================
        // STEP 4: CHOOSE WORKOUT DAYS
        // ==========================================

        List<DayOfWeek> selectedDays;

        try {

            selectedDays = daySelectionService.chooseDays(
                    suitableDays,
                    requestedDays
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    exception.getMessage(),
                    exception
            );
        }

        List<WorkoutSession> newSessions = new ArrayList<>();

        // ==========================================
        // STEP 5: FIND THE BEST WORKOUT TIMES
        // ==========================================

        for (DayOfWeek day : selectedDays) {

            LocalTime bestStart = null;
            int bestScore = -1;

            for (WorkoutAvailability window : availability) {

                if (window.getDayOfWeek() != day) {
                    continue;
                }

                if (!window.getStartTime().isBefore(
                        window.getEndTime())) {
                    continue;
                }

                long windowMinutes = Duration.between(
                        window.getStartTime(),
                        window.getEndTime()
                ).toMinutes();

                if (windowMinutes < duration) {
                    continue;
                }

                LocalTime latestStart =
                        window.getEndTime().minusMinutes(duration);

                LocalTime start = window.getStartTime();

                String preference = student.getPreferredTime();

                LocalTime preferredStart = null;

                if ("MORNING".equals(preference)) {
                    preferredStart = LocalTime.of(7, 0);

                } else if ("AFTERNOON".equals(preference)) {
                    preferredStart = LocalTime.of(13, 0);

                } else if ("EVENING".equals(preference)) {
                    preferredStart = LocalTime.of(17, 0);
                }

                if (preferredStart != null
                        && !preferredStart.isBefore(
                        window.getStartTime())
                        && !preferredStart.isAfter(latestStart)) {

                    start = preferredStart;
                }

                int hour = start.getHour();
                int score = 0;

                if ("MORNING".equals(preference)
                        && hour < 12) {

                    score = 1;

                } else if ("AFTERNOON".equals(preference)
                        && hour >= 12 && hour < 17) {

                    score = 1;

                } else if ("EVENING".equals(preference)
                        && hour >= 17) {

                    score = 1;
                }

                if (score > bestScore) {
                    bestScore = score;
                    bestStart = start;
                }
            }

            if (bestStart == null) {

                throw new IllegalStateException(
                        "No suitable workout time found for " + day
                );
            }

            String workoutName =
                    workoutNames.get(newSessions.size());

            newSessions.add(new WorkoutSession(
                    student,
                    day,
                    bestStart,
                    bestStart.plusMinutes(duration),
                    workoutName
            ));
        }

        // ==========================================
        // STEP 6: CHECK COMPLETE SCHEDULE
        // ==========================================

        if (newSessions.size() != requestedDays) {

            throw new IllegalStateException(
                    "Could not schedule all requested workouts."
            );
        }

        // ==========================================
        // STEP 7: VALIDATE WEEKLY RESISTANCE PLAN
        // ==========================================

        WorkoutPlanValidationService.WeeklyPlanSummary weeklySummary;

        try {

            weeklySummary = validationService.validateWeeklyPlan(
                    workoutNames,
                    student
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "Unable to generate your weekly plan: "
                            + exception.getMessage(),
                    exception
            );
        }

        List<List<WorkoutAssemblyService.PlannedExercise>>
                validatedWorkouts =
                weeklySummary.validatedWorkouts();

        if (validatedWorkouts.size() != newSessions.size()) {

            throw new IllegalStateException(
                    "Weekly workout validation is incomplete."
            );
        }

        for (List<WorkoutAssemblyService.PlannedExercise> exercises
                : validatedWorkouts) {

            if (exercises == null || exercises.isEmpty()) {

                throw new IllegalStateException(
                        "A workout contains no exercises."
                );
            }
        }

        // ==========================================
        // STEP 8: PREPARE CARDIO FOR EACH SESSION
        // ==========================================
        // Cardio must fit in the remaining time.
        // We do this BEFORE deleting saved workouts.

        List<PlannedCardio> plannedCardio = new ArrayList<>();

        CardioPrescriptionService.CardioPrescription
                cardioPrescription;

        try {

            cardioPrescription = cardioService.prescribe(
                    student.getFitnessGoal(),
                    student.getExperience()
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "Unable to create cardio recommendation: "
                            + exception.getMessage(),
                    exception
            );
        }

        for (int i = 0; i < validatedWorkouts.size(); i++) {

            List<WorkoutAssemblyService.PlannedExercise> exercises =
                    validatedWorkouts.get(i);

            int resistanceMinutes =
                    durationService.estimateDurationMinutes(
                            exercises
                    );

            int remainingMinutes =
                    duration - resistanceMinutes;

            // Do not exceed the student's selected duration
            int cardioMinutes = Math.min(
                    cardioPrescription.durationMinutes(),
                    Math.max(0, remainingMinutes)
            );

            // Require at least 10 minutes for a meaningful
            // basic cardio block in this MVP.
            // This is a product planning rule.
            if (cardioMinutes < 10) {

                // Endurance needs a cardiovascular component
                // rather than resistance training alone.
                if ("ENDURANCE".equals(
                        student.getFitnessGoal())) {

                    throw new IllegalStateException(
                            workoutNames.get(i)
                                    + " has only "
                                    + Math.max(0, remainingMinutes)
                                    + " minutes remaining for cardio. "
                                    + "Please choose a longer workout "
                                    + "duration or adjust the plan."
                    );
                }

                // Other goals may omit cardio when
                // the available time is too short.
                plannedCardio.add(null);
                continue;
            }

            // Add cardio after resistance exercises
            plannedCardio.add(new PlannedCardio(
                    cardioPrescription.activity(),
                    cardioMinutes,
                    cardioPrescription.intensity(),
                    exercises.size() + 1
            ));
        }

        // ==========================================
        // STEP 9: RETRIEVE THE EXISTING PLAN
        // ==========================================

        List<WorkoutSession> oldSessions =
                sessionRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId()
                        );

        // ==========================================
        // STEP 10: DELETE OLD EXERCISES AND SESSIONS
        // ==========================================

        for (WorkoutSession oldSession : oldSessions) {

            exerciseRepository.deleteBySessionId(
                    oldSession.getId()
            );
        }

        exerciseRepository.flush();

        sessionRepository.deleteByStudentId(student.getId());
        sessionRepository.flush();

        // ==========================================
        // STEP 11: SAVE NEW WORKOUT SESSIONS
        // ==========================================

        List<WorkoutSession> savedSessions =
                sessionRepository.saveAllAndFlush(newSessions);

        // ==========================================
        // STEP 12: SAVE RESISTANCE EXERCISES
        // ==========================================

        List<WorkoutExercise> exerciseRecords =
                new ArrayList<>();

        for (int i = 0; i < savedSessions.size(); i++) {

            WorkoutSession savedSession =
                    savedSessions.get(i);

            List<WorkoutAssemblyService.PlannedExercise> exercises =
                    validatedWorkouts.get(i);

            for (WorkoutAssemblyService.PlannedExercise exercise
                    : exercises) {

                exerciseRecords.add(new WorkoutExercise(
                        savedSession,
                        exercise.name(),
                        exercise.sets(),
                        exercise.reps(),
                        exercise.restSeconds(),
                        exercise.exerciseOrder()
                ));
            }

            // ======================================
            // STEP 13: ADD CARDIO WHEN TIME ALLOWS
            // ======================================

            PlannedCardio cardio = plannedCardio.get(i);

            if (cardio != null) {

                String cardioInstructions =
                        cardio.minutes()
                                + " minutes - "
                                + cardio.intensity().toLowerCase()
                                + " intensity";

                // Reuse the existing WorkoutExercise
                // entity until we introduce a separate
                // cardio model in a later version.
                exerciseRecords.add(new WorkoutExercise(
                        savedSession,
                        cardio.activity(),
                        1,
                        cardioInstructions,
                        0,
                        cardio.exerciseOrder()
                ));
            }
        }

        // ==========================================
        // STEP 14: SAVE EVERYTHING INTO H2
        // ==========================================

        exerciseRepository.saveAllAndFlush(exerciseRecords);

        return savedSessions;
    }
}
