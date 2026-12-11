
package com.boilerfit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class WorkoutTrackingService {

    private static final ZoneId PURDUE_TIMEZONE =
            ZoneId.of("America/Indiana/Indianapolis");

    private final StudentUserRepository studentRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutExerciseRepository exerciseRepository;
    private final WorkoutLogRepository logRepository;

    public WorkoutTrackingService(
            StudentUserRepository studentRepository,
            WorkoutSessionRepository sessionRepository,
            WorkoutExerciseRepository exerciseRepository,
            WorkoutLogRepository logRepository) {

        this.studentRepository = studentRepository;
        this.sessionRepository = sessionRepository;
        this.exerciseRepository = exerciseRepository;
        this.logRepository = logRepository;
    }

    // ==========================================
    // LOAD CURRENT STUDENT
    // ==========================================

    private StudentUser findStudent(String username) {

        return studentRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student account not found."
                        )
                );
    }

    // ==========================================
    // START OR RESUME A WORKOUT
    // ==========================================

    @Transactional
    public WorkoutLog startWorkout(
            String username,
            Long sessionId) {

        StudentUser student = findStudent(username);

        WorkoutSession session =
                sessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Workout session not found."
                                )
                        );

        // Prevent access to another student's plan.
        if (!session.getStudent().getId()
                .equals(student.getId())) {

            throw new IllegalArgumentException(
                    "You cannot access this workout."
            );
        }

        LocalDate today =
                LocalDate.now(PURDUE_TIMEZONE);

        // If today's workout was already started,
        // return the same log instead of making a duplicate.
        var existing =
                logRepository
                        .findFirstByStudentIdAndSourceSessionIdAndWorkoutDateOrderByIdDesc(
                                student.getId(),
                                sessionId,
                                today
                        );

        if (existing.isPresent()) {
            return existing.get();
        }

        List<WorkoutExercise> exercises =
                exerciseRepository
                        .findBySessionIdOrderByExerciseOrderAsc(
                                sessionId
                        );

        if (exercises.isEmpty()) {
            throw new IllegalArgumentException(
                    "This workout has no exercises. "
                            + "Generate a workout plan first."
            );
        }

        // Snapshot today's plan.
        WorkoutLog log = new WorkoutLog(
                student,
                session.getId(),
                session.getWorkoutName(),
                today
        );

        for (WorkoutExercise exercise : exercises) {

            boolean cardio =
                    exercise.getRestSeconds() == 0
                            && exercise.getReps()
                            .toLowerCase()
                            .contains("minutes");

            int numberOfSets =
                    Math.max(1, exercise.getSets());

            for (int setNumber = 1;
                 setNumber <= numberOfSets;
                 setNumber++) {

                WorkoutSetLog set = new WorkoutSetLog(
                        exercise.getExerciseName(),
                        exercise.getExerciseOrder(),
                        setNumber,
                        exercise.getReps(),
                        exercise.getRestSeconds(),
                        cardio
                );

                log.addSet(set);
            }
        }

        return logRepository.saveAndFlush(log);
    }

    // ==========================================
    // LOAD A WORKOUT LOG SECURELY
    // ==========================================

    @Transactional(readOnly = true)
    public WorkoutLog getLog(
            String username,
            Long logId) {

        StudentUser student = findStudent(username);

        return logRepository
                .findByIdAndStudentId(
                        logId,
                        student.getId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Workout log not found."
                        )
                );
    }

    // ==========================================
    // LOAD WORKOUT HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<WorkoutLog> getHistory(
            String username) {

        StudentUser student = findStudent(username);

        return logRepository
                .findByStudentIdOrderByWorkoutDateDescIdDesc(
                        student.getId()
                );
    }

    // ==========================================
    // VALIDATE AND SAVE SET RESULTS
    // ==========================================

    private record SetUpdate(
            WorkoutSetLog set,
            Integer reps,
            BigDecimal weight,
            boolean completed
    ) {}

    @Transactional
    public void saveWorkout(
            String username,
            Long logId,
            Map<String, String> fields,
            boolean finish) {

        WorkoutLog log = getLog(username, logId);

        if (log.isCompleted()) {
            throw new IllegalArgumentException(
                    "This workout is already completed."
            );
        }

        // Validate everything before changing any set.
        List<SetUpdate> updates = new ArrayList<>();

        for (WorkoutSetLog set : log.getSets()) {

            Long id = set.getId();

            String repsText =
                    fields.getOrDefault(
                            "reps_" + id, ""
                    ).trim();

            String weightText =
                    fields.getOrDefault(
                            "weight_" + id, ""
                    ).trim();

            boolean done =
                    fields.containsKey("done_" + id);

            Integer reps = null;
            BigDecimal weight = null;

            // Actual reps
            if (!repsText.isEmpty()) {

                try {
                    reps = Integer.parseInt(repsText);

                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(
                            "Enter a valid rep count for "
                                    + set.getExerciseName() + "."
                    );
                }

                if (reps < 0 || reps > 1000) {
                    throw new IllegalArgumentException(
                            "Rep count must be between 0 and 1000."
                    );
                }
            }

            // Actual weight in kilograms
            if (!weightText.isEmpty()) {

                try {
                    weight = new BigDecimal(weightText);

                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(
                            "Enter a valid weight for "
                                    + set.getExerciseName() + "."
                    );
                }

                if (weight.compareTo(BigDecimal.ZERO) < 0
                        || weight.compareTo(
                        new BigDecimal("2000")) > 0
                        || weight.scale() > 2) {

                    throw new IllegalArgumentException(
                            "Weight must be between 0 and 2000 kg "
                                    + "with at most two decimals."
                    );
                }
            }

            // Resistance sets need a rep count
            // before they can be checked off.
            if (done && !set.isCardio() && reps == null) {
                throw new IllegalArgumentException(
                        "Enter your actual reps before completing "
                                + set.getExerciseName()
                                + " set "
                                + set.getSetNumber() + "."
                );
            }

            updates.add(
                    new SetUpdate(set, reps, weight, done)
            );
        }

        // Finish requires at least one completed set.
        if (finish && updates.stream()
                .noneMatch(SetUpdate::completed)) {

            throw new IllegalArgumentException(
                    "Complete at least one set before "
                            + "finishing your workout."
            );
        }

        // Apply only after all validation succeeds.
        for (SetUpdate update : updates) {

            update.set().update(
                    update.reps(),
                    update.weight(),
                    update.completed()
            );
        }

        if (finish) {

            log.finish(
                    LocalDateTime.now(PURDUE_TIMEZONE)
            );
        }

        logRepository.saveAndFlush(log);
    }
}
