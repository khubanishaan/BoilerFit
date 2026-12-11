
package com.boilerfit;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StudentProfileController {

    private final StudentUserRepository repository;

    public StudentProfileController(
            StudentUserRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/student-profile")
    public String showStudentProfile(
            Authentication authentication,
            Model model) {

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        // Preload saved profile information
        model.addAttribute("preferredName",
                student.getPreferredName());
        model.addAttribute("year", student.getYear());
        model.addAttribute("major", student.getMajor());

        return "student-profile";
    }

    @PostMapping("/student-profile")
    public String saveStudentProfile(
            @RequestParam String name,
            @RequestParam String year,
            @RequestParam(required = false) String major,
            Authentication authentication) {

        StudentUser student = repository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        student.setPreferredName(name);
        student.setYear(year);
        student.setMajor(major);

        // Save changes permanently
        repository.save(student);

        return "redirect:/fitness-goals";
    }
}
