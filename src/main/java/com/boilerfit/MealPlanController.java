package com.boilerfit;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

@Controller
public class MealPlanController {

    public record DayPlan(LocalDate date,
                          List<MealRecommendationService.MealView> meals) {}

    private static final ZoneId PURDUE = ZoneId.of("America/Indiana/Indianapolis");
    private static final List<String> TYPES = List.of("Breakfast", "Lunch", "Dinner");

    private final StudentUserRepository studentRepository;
    private final PurdueDiningService dining;
    private final MealRecommendationService recommendations;
    private final AiMealService ai;

    public MealPlanController(StudentUserRepository studentRepository,
                              PurdueDiningService dining,
                              MealRecommendationService recommendations,
                              AiMealService ai) {
        this.studentRepository = studentRepository;
        this.dining = dining;
        this.recommendations = recommendations;
        this.ai = ai;
    }

    @GetMapping("/meal-plan")
    public String weeklyPlan(
            Authentication authentication,
            @RequestParam(defaultValue = "Windsor") String court,
            @RequestParam(defaultValue = "ANY") String diet,
            Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        StudentUser student = studentRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student profile not found"));

        try {
            court = dining.validateCourt(court);
            diet = recommendations.validateDiet(diet);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        String goal = student.getFitnessGoal();
        if (goal == null || goal.isBlank()) goal = "GENERAL";
        LocalDate today = LocalDate.now(PURDUE);
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<MealRecommendationService.MealSlot> slots = new ArrayList<>();

        // Seven date requests in parallel, then process all 21 meal periods.
        // Virtual threads are supported by BoilerFit's Java 21 runtime.
        List<PurdueDiningService.DayMenu> menus = new ArrayList<>();
        final String selected = court;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<PurdueDiningService.DayMenu>> futures = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                LocalDate date = monday.plusDays(i);
                futures.add(CompletableFuture.supplyAsync(
                        () -> dining.getDay(selected, date), executor));
            }
            for (var future : futures) menus.add(future.join());
        }
        for (var day : menus) {
            for (String type : TYPES) {
                slots.add(recommendations.prepare(day, type, goal, diet));
            }
        }
        // At most one AI API call for all 21 meals. No AI key => goal-based fallback.
        Map<String, AiMealService.AiPick> picks = ai.choose(slots, goal, diet);
        List<DayPlan> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            List<MealRecommendationService.MealView> meals = new ArrayList<>();
            for (int j = 0; j < 3; j++) {
                var slot = slots.get(i * 3 + j);
                meals.add(recommendations.recommend(slot, goal, picks.get(slot.key())));
            }
            days.add(new DayPlan(date, List.copyOf(meals)));
        }
        model.addAttribute("today", today);
        model.addAttribute("weekStart", monday);
        model.addAttribute("weekEnd", monday.plusDays(6));
        model.addAttribute("days", days);
        model.addAttribute("courts", PurdueDiningService.COURTS);
        model.addAttribute("selectedCourt", court);
        model.addAttribute("diet", diet);
        model.addAttribute("goal", goal.replace('_', ' '));
        model.addAttribute("aiConfigured", ai.configured());
        return "meal-plan";
    }

    /** Fetch just ONE meal when its dining court changes, without refreshing the whole week. */
    @ResponseBody
    @GetMapping("/meal-plan/meal")
    public MealRecommendationService.MealView replaceMeal(
            Authentication authentication,
            @RequestParam String court,
            @RequestParam String date,
            @RequestParam String type,
            @RequestParam(defaultValue = "ANY") String diet) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        StudentUser student = studentRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDate parsed;
        try {
            parsed = LocalDate.parse(date);
            court = dining.validateCourt(court);
            diet = recommendations.validateDiet(diet);
            if (!TYPES.contains(type)) throw new IllegalArgumentException("Invalid meal period");
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid meal selection");
        }
        LocalDate monday = LocalDate.now(PURDUE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (parsed.isBefore(monday) || parsed.isAfter(monday.plusDays(6))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a date in the current week");
        }
        String goal = student.getFitnessGoal();
        if (goal == null || goal.isBlank()) goal = "GENERAL";
        var slot = recommendations.prepare(dining.getDay(court, parsed), type, goal, diet);
        Map<String, AiMealService.AiPick> picks = ai.choose(List.of(slot), goal, diet);
        return recommendations.recommend(slot, goal, picks.get(slot.key()));
    }
}
