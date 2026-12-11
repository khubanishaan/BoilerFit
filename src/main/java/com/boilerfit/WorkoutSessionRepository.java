
package com.boilerfit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutSessionRepository
        extends JpaRepository<WorkoutSession, Long> {

    // Get a student's scheduled workouts
    List<WorkoutSession> findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
            Long studentId
    );

    // Check whether a student already has a workout plan
    boolean existsByStudentId(Long studentId);

    // Remove a student's old plan before regenerating it
    void deleteByStudentId(Long studentId);
}
