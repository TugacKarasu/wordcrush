# Wordcrush

Android word puzzle game written in Java. Includes a game board, new-game setup, score table, in-game market and player profiles.

## Structure

- `app/src/main/java/com/kou/wordcrush/game/` — game model and rules
- `app/src/main/java/com/kou/wordcrush/ui/` — activities (game, main menu, market, score table, username)
- `app/src/test/` — JUnit smoke tests for the game model

## Stack

Java · Android SDK · Gradle (Kotlin DSL)

## Build

Open in Android Studio and run, or:

```bash
./gradlew assembleDebug
```
