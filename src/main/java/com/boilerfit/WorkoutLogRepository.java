
package com.boilerfit;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutLogRepository
        extends JpaRepository<WorkoutLog, Long> {

    List<WorkoutLog>
    findByStudentIdOrderByWorkoutDateDescIdDesc(
            Long studentId
    );

    @EntityGraph(attributePaths = "sets")
    Optional<WorkoutLog> findByIdAndStudentId(
            Long id,
            Long studentId
    );

    Optional<WorkoutLog>
    findFirstByStudentIdAndSourceSessionIdAndWorkoutDateOrderByIdDesc(
            Long studentId,
            Long sourceSessionId,
            LocalDate workoutDate
    );
}
