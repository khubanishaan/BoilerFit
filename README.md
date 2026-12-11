
# BoilerFit

### Personalized Fitness & Purdue Dining Planner

BoilerFit is a full-stack web application designed to help Purdue University students maintain a consistent fitness routine while balancing their academic schedules.

The application generates personalized workout plans based on students' fitness goals, experience levels, equipment preferences, and weekly availability. It also provides meal recommendations based on actual Purdue dining court menus.

## Features

### 1. Personalized Workout Generation
- Choose fitness goals: Build Muscle, Build Strength, Fat Loss, Endurance, or General Fitness.
- Customize workout frequency, duration, experience level, and available equipment.
- Generate weekly workout splits and exercise recommendations.
- Receive personalized sets, repetitions, rest periods, and cardio suggestions.

### 2. Smart Workout Scheduling
- Enter weekly workout availability.
- Automatically select suitable workout days and times.
- Generate schedules around students' available time windows.
- Regenerate workouts when preferences change.

### 3. Workout Tracking
- Start workouts from the generated weekly schedule.
- Record actual repetitions and weights.
- Mark completed sets.
- Save unfinished workouts and resume later.
- Review completed workout history.

### 4. Progress Dashboard
- Track completed workouts and weekly training consistency.
- View total completed sets and training volume.
- Monitor personal weightlifting records.
- Review recent workout history.

### 5. Daily Wellness Check-In
- Record daily energy levels, muscle soreness, and mood.
- Optionally log body weight and personal notes.
- Save and update daily entries.
- Review previous check-ins.

### 6. Purdue Dining Meal Planner
- Browse published Purdue dining menus.
- Explore breakfast, lunch, and dinner across seven days.
- Choose between Purdue dining courts.
- Receive goal-based food recommendations.
- Filter suggestions based on dietary preferences.
- Optional AI-powered recommendation integration.

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Backend programming |
| Spring Boot | Web application framework |
| Spring MVC | Controllers and routing |
| Spring Security | Authentication and user accounts |
| Spring Data JPA | Database persistence |
| H2 Database | Local data storage |
| Thymeleaf | Dynamic HTML templates |
| HTML & CSS | User interface |
| Maven | Dependency management and builds |
| JUnit | Automated testing |
| Purdue Dining API | Published campus dining menus |

## How It Works

1. Create an account and log in.
2. Complete your student profile.
3. Select your fitness goal and training preferences.
4. Enter your weekly workout availability.
5. Generate a personalized workout plan.
6. Track completed workouts, sets, and weights.
7. Monitor your training progress.
8. Record daily wellness check-ins.
9. Explore personalized weekly Purdue dining recommendations.

## Running BoilerFit Locally

### Prerequisites
- Java 21
- Git
- An internet connection for retrieving Purdue dining menus

### Installation

Clone the repository:

```bash
git clone https://github.com/khubanishaan/BoilerFit.git
```

Navigate into the project directory:

```bash
cd BoilerFit
```

Run the application using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

Open your browser at:

http://localhost:8081

### Run Tests

```bash
./mvnw test
```

## Future Improvements

- **Purdue Timetable Integration:** Automatically schedule workouts around students' classes.
- **Exercise Tutorials:** Provide exercise demonstration videos and technique guidance.
- **Adaptive Workout Plans:** Adjust workouts based on training history and performance.
- **Smart Recovery Recommendations:** Recommend rest days using energy and soreness records.
- **Wearable Device Integration:** Connect fitness trackers and smartwatches.
- **Fitness Streaks and Achievements:** Encourage consistency through milestones and rewards.

## Project Information

Developed by Shaan Khubani.

Built as part of Purdue University's LaunchPad program.

## Notes

BoilerFit is a student project intended for general fitness planning. Workout and nutrition recommendations are informational and are not a substitute for professional medical or dietary advice.

Purdue dining recommendations depend on published menu availability and may not reflect last-minute changes. Users with food allergies should independently verify ingredients and cross-contact information.

Local database files, credentials, and API keys are excluded from version control.
