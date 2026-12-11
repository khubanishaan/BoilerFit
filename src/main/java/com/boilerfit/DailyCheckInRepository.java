
package com.boilerfit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyCheckInRepository
        extends JpaRepository<DailyCheckIn, Long> {

    Optional<DailyCheckIn> findByStudentIdAndCheckInDate(
            Long studentId,
            LocalDate checkInDate
    );

    List<DailyCheckIn>
    findTop14ByStudentIdOrderByCheckInDateDesc(
            Long studentId
    );

    long countByStudentId(Long studentId);
}
