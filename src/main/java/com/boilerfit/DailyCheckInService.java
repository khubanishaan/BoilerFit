
package com.boilerfit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class DailyCheckInService {

    private static final ZoneId PURDUE_TIMEZONE =
            ZoneId.of("America/Indiana/Indianapolis");

    private static final Set<String> VALID_MOODS =
            Set.of(
                    "GREAT",
                    "GOOD",
                    "OKAY",
                    "TIRED",
                    "STRESSED"
            );

    private final StudentUserRepository studentRepository;
    private final DailyCheckInRepository checkInRepository;

    public DailyCheckInService(
            StudentUserRepository studentRepository,
            DailyCheckInRepository checkInRepository) {

        this.studentRepository = studentRepository;
        this.checkInRepository = checkInRepository;
    }

    private StudentUser findStudent(String username) {

        return studentRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Student account not found."
                        )
                );
    }

    // ==========================================
    // GET TODAY'S DATE IN PURDUE TIME
    // ==========================================

    public LocalDate getTodayDate() {
        return LocalDate.now(PURDUE_TIMEZONE);
    }

    // ==========================================
    // GET TODAY'S SAVED CHECK-IN
    // ==========================================

    @Transactional(readOnly = true)
    public Optional<DailyCheckIn> getToday(String username) {

        StudentUser student = findStudent(username);

        return checkInRepository
                .findByStudentIdAndCheckInDate(
                        student.getId(),
                        getTodayDate()
                );
    }

    // ==========================================
    // GET RECENT CHECK-IN HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<DailyCheckIn> getHistory(String username) {

        StudentUser student = findStudent(username);

        return checkInRepository
                .findTop14ByStudentIdOrderByCheckInDateDesc(
                        student.getId()
                );
    }

    // ==========================================
    // COUNT CHECK-IN DAYS
    // ==========================================

    @Transactional(readOnly = true)
    public long countCheckIns(String username) {

        StudentUser student = findStudent(username);

        return checkInRepository.countByStudentId(
                student.getId()
        );
    }

    // ==========================================
    // SAVE OR UPDATE TODAY'S CHECK-IN
    // ==========================================

    @Transactional
    public DailyCheckIn saveToday(
            String username,
            Integer energyLevel,
            Integer sorenessLevel,
            String mood,
            String bodyWeightText,
            String notes) {

        StudentUser student = findStudent(username);

        // STEP 1: VALIDATE ENERGY

        if (energyLevel == null
                || energyLevel < 1
                || energyLevel > 5) {

            throw new IllegalArgumentException(
                    "Select an energy level between 1 and 5."
            );
        }

        // STEP 2: VALIDATE SORENESS

        if (sorenessLevel == null
                || sorenessLevel < 1
                || sorenessLevel > 5) {

            throw new IllegalArgumentException(
                    "Select a soreness level between 1 and 5."
            );
        }

        // STEP 3: VALIDATE MOOD

        String cleanMood =
                mood == null
                        ? ""
                        : mood.trim().toUpperCase(Locale.ROOT);

        if (!VALID_MOODS.contains(cleanMood)) {

            throw new IllegalArgumentException(
                    "Please select a valid mood."
            );
        }

        // STEP 4: VALIDATE OPTIONAL BODY WEIGHT

        BigDecimal bodyWeightKg = null;

        if (bodyWeightText != null
                && !bodyWeightText.isBlank()) {

            try {

                bodyWeightKg = new BigDecimal(
                        bodyWeightText.trim()
                );

            } catch (NumberFormatException ex) {

                throw new IllegalArgumentException(
                        "Please enter a valid body weight."
                );
            }

            if (bodyWeightKg.compareTo(
                    new BigDecimal("20")) < 0
                    || bodyWeightKg.compareTo(
                    new BigDecimal("400")) > 0
                    || bodyWeightKg.scale() > 2) {

                throw new IllegalArgumentException(
                        "Body weight must be between 20 and 400 kg "
                                + "with at most two decimal places."
                );
            }
        }

        // STEP 5: VALIDATE OPTIONAL NOTES

        String cleanNotes =
                notes == null ? "" : notes.trim();

        if (cleanNotes.length() > 500) {

            throw new IllegalArgumentException(
                    "Notes cannot exceed 500 characters."
            );
        }

        // STEP 6: GET EXISTING RECORD OR CREATE ONE

        LocalDate today = getTodayDate();

        DailyCheckIn checkIn =
                checkInRepository
                        .findByStudentIdAndCheckInDate(
                                student.getId(),
                                today
                        )
                        .orElseGet(() ->
                                new DailyCheckIn(student, today)
                        );

        // STEP 7: UPDATE THE RECORD

        checkIn.update(
                energyLevel,
                sorenessLevel,
                cleanMood,
                bodyWeightKg,
                cleanNotes,
                LocalDateTime.now(PURDUE_TIMEZONE)
        );

        // STEP 8: SAVE TO H2

        return checkInRepository.saveAndFlush(checkIn);
    }
}
