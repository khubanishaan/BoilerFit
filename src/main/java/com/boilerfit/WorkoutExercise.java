
package com.boilerfit;

import jakarta.persistence.*;

@Entity
@Table(name = "workout_exercises")
public class WorkoutExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The workout session containing this exercise
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private WorkoutSession session;

    // Example: Bench Press
    @Column(nullable = false)
    private String exerciseName;

    // Number of working sets
    @Column(nullable = false)
    private int sets;

    // Example: "8-12" or "5"
    @Column(nullable = false)
    private String reps;

    // Rest between sets, in seconds
    @Column(nullable = false)
    private int restSeconds;

    // Position of exercise within the workout
    @Column(nullable = false)
    private int exerciseOrder;

    public WorkoutExercise() {
    }

    public WorkoutExercise(
            WorkoutSession session,
            String exerciseName,
            int sets,
            String reps,
            int restSeconds,
            int exerciseOrder) {

        this.session = session;
        this.exerciseName = exerciseName;
        this.sets = sets;
        this.reps = reps;
        this.restSeconds = restSeconds;
        this.exerciseOrder = exerciseOrder;
    }

    public Long getId() {
        return id;
    }

    public WorkoutSession getSession() {
        return session;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public int getSets() {
        return sets;
    }

    public String getReps() {
        return reps;
    }

    public int getRestSeconds() {
        return restSeconds;
    }

    public int getExerciseOrder() {
        return exerciseOrder;
    }
}
