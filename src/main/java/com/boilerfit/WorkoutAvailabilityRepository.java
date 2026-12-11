
package com.boilerfit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface WorkoutAvailabilityRepository
        extends JpaRepository<WorkoutAvailability, Long> {

    // Find all availability windows belonging to a student
    List<WorkoutAvailability> findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
            Long studentId
    );

    // Find a student's availability on a particular day
    List<WorkoutAvailability> findByStudentIdAndDayOfWeek(
            Long studentId,
            DayOfWeek dayOfWeek
    );

    // Remove all availability windows belonging to a student
    void deleteByStudentId(Long studentId);

    boolean existsByStudentId(Long studentId);

}
