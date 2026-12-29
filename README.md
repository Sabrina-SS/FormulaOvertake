# Formula Overtake

Formula Overtake is an Android racing game built with Kotlin and XML layouts.
Switch lanes on a five-lane track to overtake rival race cars and collect coins.
You start with three lives and lose one per collision.

## Race modes

- **Slow race** and **Fast race** use left and right buttons to steer.
- **Tilt race** uses the accelerometer. Tilt left or right to steer and tilt forward or backward to change speed.

The odometer tracks distance in meters (each update adds 10 meters to the odometer).
Crashes and coin pickups have distinct sound effects.

**Score = distance in meters + 50 × coins collected** (a race of 1,580 meters with 20 coins earns 2,580 points)


## Leaderboard and map

Open the leaderboard from the menu or finish a race.
The game saves your top 10 scores locally using SharedPreferences and Gson.
Each row shows rank, distance, coins and points.

Tap a row to highlight it and center the map on the yellow location marker.
Other recorded locations appear in red.
Scores recorded at the same location can overlap.
Location permission is optional.
A qualifying score is saved even if the device cannot provide a location.

## Setup

Use an Android device or emulator with API 37 or higher and Google Play services. For the map, add your own Maps SDK for Android key to `secrets.properties` in the project root.

```properties
MAPS_API_KEY=YOUR_API_KEY
```

Git ignores `secrets.properties`. Sync Gradle and run the app.

## Implementation
- MenuActivity handles mode selection and the location permission request.
- MainActivity runs the game loop.
- GameManager handles traffic, movement, collisions, coins and distance.
- TiltController reads the accelerometer for steering and speed. SoundManager plays effects with SoundPool.
- ScoreManager ranks results and saves the top ten.
- LocationHelper requests a location for a qualifying result and the result is updated by ID.
- LeaderboardActivity connects ScoresFragment and MapFragment through Callback_ScoreClicked.
- The map uses the Google Maps SDK for Android.
- The interface supports English and Hebrew.