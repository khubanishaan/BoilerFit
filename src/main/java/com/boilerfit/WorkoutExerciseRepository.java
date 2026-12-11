
package com.boilerfit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutExerciseRepository
        extends JpaRepository<WorkoutExercise, Long> {

    // Get exercises for one workout, in the correct order
    List<WorkoutExercise> findBySessionIdOrderByExerciseOrderAsc(
            Long sessionId
    );

    // Remove exercises when a workout is regenerated
    void deleteBySessionId(Long sessionId);
}
