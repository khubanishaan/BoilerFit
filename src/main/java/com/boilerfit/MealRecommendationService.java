package com.boilerfit;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Safe deterministic ranking used as AI fallback and to build AI candidate lists. */
@Service
public class MealRecommendationService {

    public record MealSlot(
            LocalDate date, String type, String court,
            String status, String message,
            List<PurdueDiningService.MenuItem> candidates
    ) {
        public String key() { return date + "|" + type; }
    }

    public record MealView(
            LocalDate date, String type, String court,
            boolean available, String message,
            List<PurdueDiningService.MenuItem> items,
            String explanation, boolean aiSelected
    ) {}

    public String validateDiet(String diet) {
        String value = diet == null ? "ANY" : diet.toUpperCase(Locale.ROOT);
        if (!Set.of("ANY", "VEGETARIAN", "VEGAN").contains(value)) {
            throw new IllegalArgumentException("Invalid dietary preference.");
        }
        return value;
    }

    public MealSlot prepare(PurdueDiningService.DayMenu day,
                            String type, String goal, String requestedDiet) {
        String diet = validateDiet(requestedDiet);
        PurdueDiningService.MealMenu menu = day.meal(type);
        if (!"OPEN".equals(menu.status())) {
            return new MealSlot(day.date(), type, day.court(),
                    menu.status(), menu.message(), List.of());
        }
        List<PurdueDiningService.MenuItem> eligible = menu.items().stream()
                .filter(item -> switch (diet) {
                    case "VEGETARIAN" -> item.vegetarian();
                    case "VEGAN" -> item.vegan();
                    default -> true;
                })
                .distinct()
                .sorted(Comparator.comparingInt(
                        (PurdueDiningService.MenuItem item) -> score(item, goal)).reversed())
                .limit(12).toList();
        if (eligible.isEmpty()) {
            return new MealSlot(day.date(), type, day.court(), "NO_MATCH",
                    "No menu items match your selected dietary preference. Check Purdue Dining directly.",
                    List.of());
        }
        return new MealSlot(day.date(), type, day.court(),
                "OPEN", "", eligible);
    }

    public MealView recommend(MealSlot slot, String goal,
                              AiMealService.AiPick aiPick) {
        if (!"OPEN".equals(slot.status()) || slot.candidates().isEmpty()) {
            return new MealView(slot.date(), slot.type(), slot.court(), false,
                    slot.message(), List.of(), "", false);
        }
        List<PurdueDiningService.MenuItem> selection = new ArrayList<>();
        String explanation = "Selected from Purdue's published items using a "
                + goal.replace('_', ' ').toLowerCase(Locale.ROOT)
                + " goal-based food ranking. Nutrient quantities are not estimated.";
        boolean aiSelected = false;

        if (aiPick != null && !aiPick.ids().isEmpty()) {
            Set<String> ids = new HashSet<>(aiPick.ids());
            for (PurdueDiningService.MenuItem item : slot.candidates()) {
                if (ids.contains(item.id()) && selection.size() < 3) {
                    selection.add(item);
                }
            }
            if (!selection.isEmpty()) {
                aiSelected = true;
                if (aiPick.reason() != null && !aiPick.reason().isBlank()) {
                    explanation = aiPick.reason();
                }
            }
        }
        if (!aiSelected) selection = choosePlate(slot.candidates(), goal);
        return new MealView(slot.date(), slot.type(), slot.court(), true,
                "", List.copyOf(selection), explanation, aiSelected);
    }

    /** Compose a plate with different food roles, using only published eligible items. */
    private List<PurdueDiningService.MenuItem> choosePlate(
            List<PurdueDiningService.MenuItem> candidates, String goal) {
        List<PurdueDiningService.MenuItem> chosen = new ArrayList<>();
        Set<String> names = new HashSet<>();
        List<String> roles = "FAT_LOSS".equals(goal)
                ? List.of("protein", "produce", "starch")
                : "ENDURANCE".equals(goal)
                ? List.of("starch", "protein", "produce")
                : List.of("protein", "starch", "produce");
        for (String role : roles) {
            for (var item : candidates) {
                if (category(item.name()).equals(role)
                        && names.add(item.name().toLowerCase(Locale.ROOT))) {
                    chosen.add(item);
                    break;
                }
            }
        }
        for (var item : candidates) {
            if (chosen.size() >= 3) break;
            if (names.add(item.name().toLowerCase(Locale.ROOT))) chosen.add(item);
        }
        return chosen;
    }

    private int score(PurdueDiningService.MenuItem item, String goal) {
        String role = category(item.name());
        int score = switch (role) {
            case "protein" -> 35;
            case "produce" -> 19;
            case "starch" -> 17;
            default -> 6;
        };
        if ("MUSCLE".equals(goal) || "STRENGTH".equals(goal)) {
            if (role.equals("protein")) score += 26;
            if (role.equals("starch")) score += 7;
        } else if ("ENDURANCE".equals(goal)) {
            if (role.equals("starch")) score += 30;
            if (role.equals("protein")) score += 8;
        } else if ("FAT_LOSS".equals(goal)) {
            if (role.equals("protein")) score += 21;
            if (role.equals("produce")) score += 23;
        }
        if (item.nutritionReady()) score += 4;
        String n = item.name().toLowerCase(Locale.ROOT);
        if (n.contains("candy") || n.contains("frosting") || n.contains("soda")) score -= 25;
        return score;
    }

    private String category(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (contains(n, "tofu", "tempeh", "egg", "bean", "lentil", "chickpea",
                "yogurt", "cottage cheese", "fish", "turkey", "chicken",
                "beef", "pork", "salmon", "tuna", "edamame", "seitan", "paneer")) {
            return "protein";
        }
        if (contains(n, "broccoli", "vegetable", "salad", "carrot", "spinach",
                "kale", "green bean", "fruit", "apple", "banana", "orange",
                "melon", "berry", "berries", "asparagus", "zucchini")) {
            return "produce";
        }
        if (contains(n, "rice", "pasta", "noodle", "oat", "potato", "bread",
                "toast", "bagel", "quinoa", "cereal", "tortilla", "roll", "pancake")) {
            return "starch";
        }
        return "other";
    }

    private boolean contains(String text, String... patterns) {
        for (String pattern : patterns) if (text.contains(pattern)) return true;
        return false;
    }
}
