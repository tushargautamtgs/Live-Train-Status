# Train Status App

Spring Boot (Kotlin) app that shows live running status for an Indian Railways
train, given a train number and date. Uses the RapidAPI "Indian Railway IRCTC"
endpoint under the hood.

## Setup

1. **Set your RapidAPI key as an environment variable** — never put it directly
   in `application.yml` or commit it to git:

   ```bash
   export RAPIDAPI_KEY=your-rapidapi-key-here
   ```

   On Windows (PowerShell):
   ```powershell
   $env:RAPIDAPI_KEY="your-rapidapi-key-here"
   ```

2. **Run the app:**

   ```bash
   ./gradlew bootRun
   ```

   (If you don't have the gradle wrapper jar yet, run `gradle wrapper` once
   with a local Gradle install, or open the project in IntelliJ and it will
   generate it for you.)

3. Open **http://localhost:8080** in your browser. Enter a train number and
   pick a date, then hit "Track".

## API

`GET /api/train-status?trainNumber=12191&date=20260707`

Returns a cleaned-up JSON response:

```json
{
  "trainNumber": "12191",
  "date": "20260707",
  "currentStationCode": "AGC",
  "currentStationName": "Agra Cantt",
  "statusMessage": "Train has crossed Agra Cantt at 17:00",
  "delayMinutes": 20,
  "terminated": false,
  "nextStation": { "...": "..." },
  "route": [ "...": "..." ]
}
```

## Project structure

```
src/main/kotlin/com/trainstatus/app/
  TrainStatusApplication.kt      # entry point
  config/
    TrainApiProperties.kt        # binds train-api.* from application.yml
    RestTemplateConfig.kt        # RestTemplate bean with timeouts
  dto/
    TrainStatusResponse.kt       # raw external API shape
    TrainStatusUiResponse.kt     # clean shape returned to the frontend
  service/
    TrainStatusService.kt        # calls external API, computes delay/next stop
  controller/
    TrainStatusController.kt     # exposes /api/train-status
src/main/resources/
  application.yml
  static/index.html              # single-page frontend (train number + date picker)
```

## Notes / next steps

- Delay is currently estimated by comparing scheduled vs actual arrival time
  at the current station — good enough for a first version, but the API may
  have day-rollover edge cases (multi-day journeys) worth double-checking.
- No database yet — add one if you want saved searches, favorites, or alerts.
- Consider adding a simple response cache (even an in-memory `ConcurrentHashMap`
  keyed by `trainNumber+date` with a short TTL) so repeated searches for the
  same train/date don't burn RapidAPI quota.
# Live-Train-Status
# Live-Train-Status
