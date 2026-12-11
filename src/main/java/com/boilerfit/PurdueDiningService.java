package com.boilerfit;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Reads published menus from the public Purdue HFS dining API; never invents menu items. */
@Service
public class PurdueDiningService {

    public record Court(String code, String name) {}

    public static final List<Court> COURTS = List.of(
            new Court("Windsor", "Windsor Dining Court"),
            new Court("Earhart", "Earhart Dining Court"),
            new Court("Ford", "Ford Dining Court"),
            new Court("Wiley", "Wiley Dining Court"),
            new Court("Hillenbrand", "Hillenbrand Dining Court")
    );

    public record MenuItem(
            String id, String name, String station,
            boolean vegetarian, boolean vegan, boolean nutritionReady
    ) {}

    public record MealMenu(
            String type, String status, String message, List<MenuItem> items
    ) {}

    public record DayMenu(LocalDate date, String court, Map<String, MealMenu> meals) {
        public MealMenu meal(String type) {
            return meals.getOrDefault(type, new MealMenu(
                    type, "UNAVAILABLE", "No published " + type.toLowerCase(Locale.ROOT)
                    + " menu for this dining court and date.", List.of()));
        }
    }

    private record CacheEntry(Instant fetchedAt, DayMenu menu) {}

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final RestClient client;

    public PurdueDiningService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(4));
        factory.setReadTimeout(Duration.ofSeconds(7));
        this.client = RestClient.builder()
                .baseUrl("https://api.hfs.purdue.edu/menus/v2")
                .requestFactory(factory)
                .defaultHeader("Accept", "application/json")
                .build();
    }

    public String validateCourt(String court) {
        return COURTS.stream()
                .filter(c -> c.code().equalsIgnoreCase(court == null ? "" : court.trim()))
                .map(Court::code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown dining court."));
    }

    public DayMenu getDay(String requestedCourt, LocalDate date) {
        String court = validateCourt(requestedCourt);
        String key = court + "|" + date;
        CacheEntry saved = cache.get(key);
        if (saved != null && saved.fetchedAt().plus(CACHE_TTL).isAfter(Instant.now())) {
            return saved.menu();
        }
        DayMenu value = fetchDay(court, date);
        // Avoid caching network failures for long periods.
        if (cache.size() > 200) cache.clear();
        cache.put(key, new CacheEntry(Instant.now(), value));
        return value;
    }

    private DayMenu fetchDay(String court, LocalDate date) {
        Map<String, MealMenu> meals = new LinkedHashMap<>();
        for (String type : List.of("Breakfast", "Lunch", "Dinner")) {
            meals.put(type, new MealMenu(type, "UNAVAILABLE",
                    "Purdue has not published a menu for this meal yet.", List.of()));
        }

        Map<?, ?> result;
        try {
            result = client.get()
                    .uri("/locations/{court}/{date}", court, date.toString())
                    .retrieve().body(Map.class);
        } catch (RestClientException exception) {
            return unavailableDay(date, court,
                    "Purdue Dining could not be reached. Try again later.");
        }
        if (result == null) {
            return unavailableDay(date, court, "Purdue returned no menu data.");
        }
        // API examples may include a provenance wrapper; the live response usually does not.
        Map<?, ?> root = asMap(result.get("response"));
        if (root == null) root = result;
        if (!Boolean.TRUE.equals(root.get("IsPublished"))) {
            return unavailableDay(date, court,
                    "Purdue has not published this day's dining menu yet.");
        }

        for (Object mealObj : asList(root.get("Meals"))) {
            Map<?, ?> meal = asMap(mealObj);
            if (meal == null) continue;
            String incoming = str(meal.get("Type"));
            if (incoming.isBlank()) incoming = str(meal.get("Name"));
            String type = normalizeMeal(incoming);
            if (type == null) continue;
            if ("Closed".equalsIgnoreCase(str(meal.get("Status")))) {
                // Don't overwrite an open lunch with a closed late lunch.
                if (!"OPEN".equals(meals.get(type).status())) {
                    meals.put(type, new MealMenu(type, "CLOSED",
                            "This dining court lists " + type.toLowerCase(Locale.ROOT)
                                    + " as closed on this date.", List.of()));
                }
                continue;
            }

            List<MenuItem> items = new ArrayList<>();
            for (Object stationObj : asList(meal.get("Stations"))) {
                Map<?, ?> station = asMap(stationObj);
                if (station == null) continue;
                String stationName = str(station.get("Name"));
                for (Object itemObj : asList(station.get("Items"))) {
                    Map<?, ?> item = asMap(itemObj);
                    if (item == null) continue;
                    String id = str(item.get("ID"));
                    String name = str(item.get("Name"));
                    if (id.isBlank() || name.isBlank()) continue;
                    boolean vegan = false;
                    for (Object tagObj : asList(item.get("Allergens"))) {
                        Map<?, ?> tag = asMap(tagObj);
                        if (tag != null && "Vegan".equalsIgnoreCase(str(tag.get("Name")))
                                && Boolean.TRUE.equals(tag.get("Value"))) {
                            vegan = true;
                        }
                    }
                    items.add(new MenuItem(id, name, stationName,
                            Boolean.TRUE.equals(item.get("IsVegetarian")) || vegan,
                            vegan, Boolean.TRUE.equals(item.get("NutritionReady"))));
                }
            }
            if (!items.isEmpty()) {
                List<MenuItem> combined = new ArrayList<>(meals.get(type).items());
                combined.addAll(items);
                // Dedupe by ID; same item can appear at multiple stations or meal periods.
                Map<String, MenuItem> unique = new LinkedHashMap<>();
                for (MenuItem item : combined) unique.putIfAbsent(item.id(), item);
                meals.put(type, new MealMenu(type, "OPEN", "", List.copyOf(unique.values())));
            } else if (!"OPEN".equals(meals.get(type).status())) {
                meals.put(type, new MealMenu(type, "UNAVAILABLE",
                        "No food items are published for this meal yet.", List.of()));
            }
        }
        return new DayMenu(date, court, Map.copyOf(meals));
    }

    private static DayMenu unavailableDay(LocalDate date, String court, String message) {
        Map<String, MealMenu> meals = new LinkedHashMap<>();
        for (String type : List.of("Breakfast", "Lunch", "Dinner")) {
            meals.put(type, new MealMenu(type, "UNAVAILABLE", message, List.of()));
        }
        return new DayMenu(date, court, Map.copyOf(meals));
    }

    private static String normalizeMeal(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("breakfast")) return "Breakfast";
        if (lower.contains("lunch")) return "Lunch";
        if (lower.contains("dinner")) return "Dinner";
        return null;
    }

    static Map<?, ?> asMap(Object o) {
        return o instanceof Map<?, ?> map ? map : null;
    }

    static List<?> asList(Object o) {
        return o instanceof List<?> list ? list : List.of();
    }

    static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
