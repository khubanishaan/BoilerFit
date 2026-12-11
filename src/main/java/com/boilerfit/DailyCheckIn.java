
package com.boilerfit;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "daily_check_ins",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"student_id", "check_in_date"}
        )
)
public class DailyCheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentUser student;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    // 1 = very low, 5 = excellent
    @Column(nullable = false)
    private int energyLevel;

    // 1 = no soreness, 5 = very sore
    @Column(nullable = false)
    private int sorenessLevel;

    @Column(nullable = false, length = 20)
    private String mood;

    @Column(precision = 5, scale = 2)
    private BigDecimal bodyWeightKg;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public DailyCheckIn() {
    }

    public DailyCheckIn(
            StudentUser student,
            LocalDate checkInDate) {

        this.student = student;
        this.checkInDate = checkInDate;
    }

    public void update(
            int energyLevel,
            int sorenessLevel,
            String mood,
            BigDecimal bodyWeightKg,
            String notes,
            LocalDateTime updatedAt) {

        this.energyLevel = energyLevel;
        this.sorenessLevel = sorenessLevel;
        this.mood = mood;
        this.bodyWeightKg = bodyWeightKg;
        this.notes = notes;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public StudentUser getStudent() {
        return student;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public int getEnergyLevel() {
        return energyLevel;
    }

    public int getSorenessLevel() {
        return sorenessLevel;
    }

    public String getMood() {
        return mood;
    }

    public BigDecimal getBodyWeightKg() {
        return bodyWeightKg;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
