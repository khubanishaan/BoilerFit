
package com.boilerfit;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workout_logs")
public class WorkoutLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentUser student;

    // Stored as an ID, not a foreign key.
    // Old logs survive when workout sessions are regenerated.
    private Long sourceSessionId;

    @Column(nullable = false)
    private String workoutName;

    @Column(nullable = false)
    private LocalDate workoutDate;

    @Column(nullable = false)
    private String status = "IN_PROGRESS";

    private LocalDateTime completedAt;

    @OneToMany(
            mappedBy = "workoutLog",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("exerciseOrder ASC, setNumber ASC")
    private List<WorkoutSetLog> sets = new ArrayList<>();

    public WorkoutLog() {
    }

    public WorkoutLog(
            StudentUser student,
            Long sourceSessionId,
            String workoutName,
            LocalDate workoutDate) {

        this.student = student;
        this.sourceSessionId = sourceSessionId;
        this.workoutName = workoutName;
        this.workoutDate = workoutDate;
        this.status = "IN_PROGRESS";
    }

    public void addSet(WorkoutSetLog set) {
        sets.add(set);
        set.setWorkoutLog(this);
    }

    public void finish(LocalDateTime completedAt) {
        this.status = "COMPLETED";
        this.completedAt = completedAt;
    }

    public Long getId() {
        return id;
    }

    public StudentUser getStudent() {
        return student;
    }

    public Long getSourceSessionId() {
        return sourceSessionId;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public List<WorkoutSetLog> getSets() {
        return sets;
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
}
