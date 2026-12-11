
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(
            ProgressService progressService) {

        this.progressService = progressService;
    }

    @GetMapping("/progress")
    public String showProgress(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        ProgressService.ProgressData progress =
                progressService.getProgress(
                        authentication.getName()
                );

        model.addAttribute("progress", progress);

        return "progress";
    }
}
