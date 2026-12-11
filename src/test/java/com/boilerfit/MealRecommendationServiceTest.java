package com.boilerfit;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MealRecommendationServiceTest {

    private final MealRecommendationService service = new MealRecommendationService();
    private final LocalDate day = LocalDate.of(2026, 12, 3);

    private PurdueDiningService.DayMenu exampleMenu() {
        // Test fixture: deliberately fictional items, never displayed in the actual app.
        var items = List.of(
                new PurdueDiningService.MenuItem("a", "Tofu", "Protein Station", true, true, true),
                new PurdueDiningService.MenuItem("b", "Chicken", "Grill", false, false, true),
                new PurdueDiningService.MenuItem("c", "Rice", "Grain Station", true, true, true),
                new PurdueDiningService.MenuItem("d", "Greek Yogurt", "Dairy", true, false, true)
        );
        return new PurdueDiningService.DayMenu(day, "Windsor", Map.of(
                "Lunch", new PurdueDiningService.MealMenu("Lunch", "OPEN", "", items)
        ));
    }

    @Test
    void vegetarianDoesNotRecommendChicken() {
        var slot = service.prepare(exampleMenu(), "Lunch", "MUSCLE", "VEGETARIAN");
        var view = service.recommend(slot, "MUSCLE", null);
        assertTrue(view.available());
        assertTrue(view.items().stream().allMatch(PurdueDiningService.MenuItem::vegetarian));
    }

    @Test
    void veganOnlyOffersVeganTaggedItems() {
        var slot = service.prepare(exampleMenu(), "Lunch", "GENERAL", "VEGAN");
        assertTrue(slot.candidates().stream().allMatch(PurdueDiningService.MenuItem::vegan));
    }

    @Test
    void invalidAiItemIdsAreRejectedByServerSelection() {
        var slot = service.prepare(exampleMenu(), "Lunch", "MUSCLE", "VEGETARIAN");
        var fake = new AiMealService.AiPick(List.of("fake-food-id"), "Invented item");
        var view = service.recommend(slot, "MUSCLE", fake);
        assertFalse(view.aiSelected());
        assertTrue(view.items().stream().noneMatch(i -> i.id().equals("fake-food-id")));
    }

    @Test
    void closedMealDoesNotInventFood() {
        var menu = new PurdueDiningService.DayMenu(day, "Windsor", Map.of(
                "Dinner", new PurdueDiningService.MealMenu("Dinner", "CLOSED", "Closed", List.of())
        ));
        var slot = service.prepare(menu, "Dinner", "ENDURANCE", "ANY");
        var view = service.recommend(slot, "ENDURANCE", null);
        assertFalse(view.available());
        assertTrue(view.items().isEmpty());
    }
}
