
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/workout-tracking")
public class WorkoutTrackingController {

    private final WorkoutTrackingService trackingService;
    private final WorkoutSessionRepository sessionRepository;
    private final StudentUserRepository studentRepository;

    public WorkoutTrackingController(
            WorkoutTrackingService trackingService,
            WorkoutSessionRepository sessionRepository,
            StudentUserRepository studentRepository) {

        this.trackingService = trackingService;
        this.sessionRepository = sessionRepository;
        this.studentRepository = studentRepository;
    }

    // ==========================================
    // WORKOUT TRACKING HOME
    // ==========================================

    @GetMapping
    public String trackingHome(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        model.addAttribute(
                "sessions",
                sessionRepository
                        .findByStudentIdOrderByDayOfWeekAscStartTimeAsc(
                                student.getId()
                        )
        );

        model.addAttribute(
                "logs",
                trackingService.getHistory(
                        authentication.getName()
                )
        );

        return "workout-tracking";
    }

    // ==========================================
    // START WORKOUT
    // ==========================================

    @PostMapping("/start/{sessionId}")
    public String startWorkout(
            @PathVariable Long sessionId,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            WorkoutLog log =
                    trackingService.startWorkout(
                            authentication.getName(),
                            sessionId
                    );

            return "redirect:/workout-tracking/"
                    + log.getId();

        } catch (IllegalArgumentException ex) {

            redirect.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );

            return "redirect:/workout-tracking";
        }
    }

    // ==========================================
    // OPEN A WORKOUT LOG
    // ==========================================

    @GetMapping("/{logId}")
    public String viewWorkout(
            @PathVariable Long logId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {

        try {

            model.addAttribute(
                    "log",
                    trackingService.getLog(
                            authentication.getName(),
                            logId
                    )
            );

            return "workout-tracking";

        } catch (IllegalArgumentException ex) {

            redirect.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );

            return "redirect:/workout-tracking";
        }
    }

    // ==========================================
    // SAVE WORKOUT PROGRESS
    // ==========================================

    @PostMapping("/{logId}/save")
    public String saveWorkout(
            @PathVariable Long logId,
            @RequestParam Map<String, String> fields,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            trackingService.saveWorkout(
                    authentication.getName(),
                    logId,
                    fields,
                    false
            );

            redirect.addFlashAttribute(
                    "success",
                    "Workout progress saved!"
            );

        } catch (IllegalArgumentException ex) {

            redirect.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );
        }

        return "redirect:/workout-tracking/" + logId;
    }

    // ==========================================
    // FINISH WORKOUT
    // ==========================================

    @PostMapping("/{logId}/finish")
    public String finishWorkout(
            @PathVariable Long logId,
            @RequestParam Map<String, String> fields,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {

            trackingService.saveWorkout(
                    authentication.getName(),
                    logId,
                    fields,
                    true
            );

            redirect.addFlashAttribute(
                    "success",
                    "Workout completed! Great work!"
            );

        } catch (IllegalArgumentException ex) {

            redirect.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );

            return "redirect:/workout-tracking/" + logId;
        }

        return "redirect:/workout-tracking";
    }
}
