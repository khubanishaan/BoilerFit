
package com.boilerfit;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

@Entity
@Table(name = "student_users")
public class StudentUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ACCOUNT INFORMATION

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    // STUDENT PROFILE

    private String preferredName;

    @Column(name = "study_year")
    private String year;

    private String major;

    // FITNESS GOAL

    private String fitnessGoal;

    // FITNESS PREFERENCES

    private String experience;

    private Integer workoutDays;

    private Integer workoutDuration;

    private String preferredTime;

    private String gymAccess;

    private String equipment;

    // NUTRITION PREFERENCES

    private String diet;

    @Column(length = 500)
    private String dietDetails;

    @Column(length = 500)
    private String allergies;

    // PHYSICAL LIMITATIONS

    @Column(length = 1000)
    private String limitations;

    // ONBOARDING STATUS

    private boolean onboardingComplete = false;

    // CONSTRUCTOR

    public StudentUser() {
    }

    // ACCOUNT GETTERS AND SETTERS

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // STUDENT PROFILE GETTERS AND SETTERS

    public String getPreferredName() {
        return preferredName;
    }

    public void setPreferredName(String preferredName) {
        this.preferredName = preferredName;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    // FITNESS GOAL GETTERS AND SETTERS

    public String getFitnessGoal() {
        return fitnessGoal;
    }

    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }

    // FITNESS PREFERENCES GETTERS AND SETTERS

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public Integer getWorkoutDays() {
        return workoutDays;
    }

    public void setWorkoutDays(Integer workoutDays) {
        this.workoutDays = workoutDays;
    }

    public Integer getWorkoutDuration() {
        return workoutDuration;
    }

    public void setWorkoutDuration(Integer workoutDuration) {
        this.workoutDuration = workoutDuration;
    }

    public String getPreferredTime() {
        return preferredTime;
    }

    public void setPreferredTime(String preferredTime) {
        this.preferredTime = preferredTime;
    }

    public String getGymAccess() {
        return gymAccess;
    }

    public void setGymAccess(String gymAccess) {
        this.gymAccess = gymAccess;
    }

    public String getEquipment() {
        return equipment;
    }

    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }

    // NUTRITION GETTERS AND SETTERS

    public String getDiet() {
        return diet;
    }

    public void setDiet(String diet) {
        this.diet = diet;
    }

    public String getDietDetails() {
        return dietDetails;
    }

    public void setDietDetails(String dietDetails) {
        this.dietDetails = dietDetails;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    // PHYSICAL LIMITATIONS GETTERS AND SETTERS

    public String getLimitations() {
        return limitations;
    }

    public void setLimitations(String limitations) {
        this.limitations = limitations;
    }

    // ONBOARDING GETTERS AND SETTERS

    public boolean isOnboardingComplete() {
        return onboardingComplete;
    }

    public void setOnboardingComplete(boolean onboardingComplete) {
        this.onboardingComplete = onboardingComplete;
    }
}
