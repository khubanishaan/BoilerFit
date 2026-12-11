
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DailyCheckInController {

    private final DailyCheckInService checkInService;

    public DailyCheckInController(
            DailyCheckInService checkInService) {

        this.checkInService = checkInService;
    }

    // ==========================================
    // DISPLAY DAILY CHECK-IN PAGE
    // ==========================================

    @GetMapping("/daily-check-in")
    public String showCheckIn(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        String username = authentication.getName();

        model.addAttribute(
                "today",
                checkInService.getTodayDate()
        );

        model.addAttribute(
                "checkIn",
                checkInService.getToday(username)
                        .orElse(null)
        );

        model.addAttribute(
                "history",
                checkInService.getHistory(username)
        );

        model.addAttribute(
                "totalCheckIns",
                checkInService.countCheckIns(username)
        );

        return "daily-check-in";
    }

    // ==========================================
    // SAVE TODAY'S CHECK-IN
    // ==========================================

    @PostMapping("/daily-check-in")
    public String saveCheckIn(
            Authentication authentication,
            @RequestParam(required = false)
            Integer energyLevel,
            @RequestParam(required = false)
            Integer sorenessLevel,
            @RequestParam(required = false)
            String mood,
            @RequestParam(required = false)
            String bodyWeightKg,
            @RequestParam(required = false)
            String notes,
            RedirectAttributes redirect) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        try {

            checkInService.saveToday(
                    authentication.getName(),
                    energyLevel,
                    sorenessLevel,
                    mood,
                    bodyWeightKg,
                    notes
            );

            redirect.addFlashAttribute(
                    "success",
                    "Today's check-in has been saved!"
            );

        } catch (IllegalArgumentException ex) {

            redirect.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );
        }

        return "redirect:/daily-check-in";
    }
}
