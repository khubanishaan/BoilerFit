
package com.boilerfit;

import jakarta.transaction.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class WorkoutAvailabilityController {

    private final StudentUserRepository studentRepository;
    private final WorkoutAvailabilityRepository availabilityRepository;

    public WorkoutAvailabilityController(
            StudentUserRepository studentRepository,
            WorkoutAvailabilityRepository availabilityRepository) {

        this.studentRepository = studentRepository;
        this.availabilityRepository = availabilityRepository;
    }

    // Display the Workout Availability page
    @GetMapping("/workout-availability")
    public String showAvailability(
            Authentication authentication,
            Model model) {

        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Student not found"));

        // Get previously saved availability
        List<WorkoutAvailability> savedSlots =
                availabilityRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId()
                        );

        model.addAttribute("savedSlots", savedSlots);

        return "workout-availability";
    }

    // Save available times to the database
    @PostMapping("/workout-availability")
    @Transactional
    public String saveAvailability(
            @RequestParam List<String> dayOfWeek,
            @RequestParam List<String> startTime,
            @RequestParam List<String> endTime,
            Authentication authentication,
            Model model) {

        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Student not found"));

        // All three lists must have matching lengths
        if (dayOfWeek.isEmpty()
                || dayOfWeek.size() != startTime.size()
                || dayOfWeek.size() != endTime.size()) {

            model.addAttribute("error",
                    "Please add at least one valid available time.");

            return showAvailability(authentication, model);
        }

        List<WorkoutAvailability> newSlots = new ArrayList<>();

        try {
            for (int i = 0; i < dayOfWeek.size(); i++) {

                DayOfWeek day =
                        DayOfWeek.valueOf(dayOfWeek.get(i));

                LocalTime start =
                        LocalTime.parse(startTime.get(i));

                LocalTime end =
                        LocalTime.parse(endTime.get(i));

                // End time must be later than start time
                if (!start.isBefore(end)) {
                    model.addAttribute("error",
                            "End time must be later than start time.");

                    return showAvailability(authentication, model);
                }

                // Check for overlapping availability windows
                for (WorkoutAvailability existing : newSlots) {

                    boolean sameDay =
                            existing.getDayOfWeek() == day;

                    boolean overlaps =
                            start.isBefore(existing.getEndTime())
                                    && end.isAfter(existing.getStartTime());

                    if (sameDay && overlaps) {
                        model.addAttribute("error",
                                "Available times cannot overlap.");

                        return showAvailability(authentication, model);
                    }
                }

                newSlots.add(new WorkoutAvailability(
                        student,
                        day,
                        start,
                        end
                ));
            }

        } catch (IllegalArgumentException ex) {
            model.addAttribute("error",
                    "One of the selected days or times is invalid.");

            return showAvailability(authentication, model);
        }

        // Replace the student's old availability
        availabilityRepository.deleteByStudentId(student.getId());

        // Save the updated availability permanently
        availabilityRepository.saveAll(newSlots);

        // Temporary destination until we build the workout generator
        return "redirect:/workout-plan";
    }
}
