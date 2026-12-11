
package com.boilerfit;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "workout_set_logs")
public class WorkoutSetLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_log_id", nullable = false)
    private WorkoutLog workoutLog;

    @Column(nullable = false)
    private String exerciseName;

    private int exerciseOrder;

    private int setNumber;

    @Column(nullable = false)
    private String targetReps;

    private int restSeconds;

    private boolean cardio;

    // Actual workout results
    private Integer actualReps;

    @Column(precision = 7, scale = 2)
    private BigDecimal weightKg;

    private boolean completed;

    public WorkoutSetLog() {
    }

    public WorkoutSetLog(
            String exerciseName,
            int exerciseOrder,
            int setNumber,
            String targetReps,
            int restSeconds,
            boolean cardio) {

        this.exerciseName = exerciseName;
        this.exerciseOrder = exerciseOrder;
        this.setNumber = setNumber;
        this.targetReps = targetReps;
        this.restSeconds = restSeconds;
        this.cardio = cardio;
    }

    public void setWorkoutLog(WorkoutLog workoutLog) {
        this.workoutLog = workoutLog;
    }

    public void update(
            Integer actualReps,
            BigDecimal weightKg,
            boolean completed) {

        this.actualReps = actualReps;
        this.weightKg = weightKg;
        this.completed = completed;
    }

    public Long getId() {
        return id;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public int getExerciseOrder() {
        return exerciseOrder;
    }

    public int getSetNumber() {
        return setNumber;
    }

    public String getTargetReps() {
        return targetReps;
    }

    public int getRestSeconds() {
        return restSeconds;
    }

    public boolean isCardio() {
        return cardio;
    }

    public Integer getActualReps() {
        return actualReps;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public boolean isCompleted() {
        return completed;
    }
}
