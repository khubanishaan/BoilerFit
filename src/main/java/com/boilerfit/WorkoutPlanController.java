
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.HashMap;

@Controller
public class WorkoutPlanController {

    private final StudentUserRepository studentRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutExerciseRepository exerciseRepository;
    private final WorkoutSchedulingService schedulingService;

    public WorkoutPlanController(
            StudentUserRepository studentRepository,
            WorkoutSessionRepository sessionRepository,
            WorkoutExerciseRepository exerciseRepository,
            WorkoutSchedulingService schedulingService) {

        this.studentRepository = studentRepository;
        this.sessionRepository = sessionRepository;
        this.exerciseRepository = exerciseRepository;
        this.schedulingService = schedulingService;
    }

    // Display the student's workout plan
    @GetMapping("/workout-plan")
    public String showWorkoutPlan(
            Authentication authentication,
            Model model) {

        // Find the currently logged-in student
        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Student not found"));

        // Retrieve saved workout sessions
        List<WorkoutSession> sessions =
                sessionRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId());

        // Display workouts from Monday to Sunday
        sessions.sort(
                Comparator
                        .comparingInt((WorkoutSession workout) ->
                                workout.getDayOfWeek().getValue())
                        .thenComparing(WorkoutSession::getStartTime)
        );

        // Retrieve the exercises belonging to each workout
        Map<Long, List<WorkoutExercise>> exercisesBySession =
                new HashMap<>();

        for (WorkoutSession workout : sessions) {

            List<WorkoutExercise> exercises =
                    exerciseRepository
                            .findBySessionIdOrderByExerciseOrderAsc(
                                    workout.getId()
                            );

            exercisesBySession.put(
                    workout.getId(),
                    exercises
            );
        }

        // Send saved workout sessions to Thymeleaf
        model.addAttribute("sessions", sessions);

        // Send each workout's exercises to Thymeleaf
        model.addAttribute(
                "exercisesBySession",
                exercisesBySession
        );

        // Send the student's saved fitness preferences
        model.addAttribute("fitnessGoal", student.getFitnessGoal());
        model.addAttribute("workoutDays", student.getWorkoutDays());
        model.addAttribute("workoutDuration", student.getWorkoutDuration());

        return "workout-plan";
    }

    // Generate a new personalized workout schedule
    @PostMapping("/workout-plan/generate")
    public String generateWorkoutPlan(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Student not found"));

        try {

            // Generate and save workout sessions and exercises
            schedulingService.generateSchedule(student);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your personalized workout plan has been generated!"
            );

        } catch (IllegalStateException exception) {

            // Display validation errors without crashing
            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/workout-plan";
    }
}
