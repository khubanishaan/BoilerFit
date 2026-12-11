
package com.boilerfit;

import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "workout_sessions")
public class WorkoutSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The student who owns this workout
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentUser student;

    // The scheduled workout day
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    // Scheduled start and end times
    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    // Example: Upper Body A, Lower Body B, Full Body
    @Column(nullable = false)
    private String workoutName;

    public WorkoutSession() {
    }

    public WorkoutSession(
            StudentUser student,
            DayOfWeek dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            String workoutName) {

        this.student = student;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.workoutName = workoutName;
    }

    public Long getId() {
        return id;
    }

    public StudentUser getStudent() {
        return student;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public void setWorkoutName(String workoutName) {
        this.workoutName = workoutName;
    }
}
