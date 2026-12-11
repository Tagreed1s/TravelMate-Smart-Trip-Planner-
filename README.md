# TravelMate

TravelMate is an Android app for planning trips around Saudi Arabia. You pick a destination, choose your dates, how many people are going, your budget and what you like doing, and the app puts together a day-by-day plan for you. It keeps an eye on the total cost so you always know how much of your budget is left.

## Running the app

You'll need Android Studio and an Android phone or emulator running Android 8.0 or newer. For the Map screen, use an emulator image with Google Play (Google APIs).

1. Open Android Studio and go to File > Open.
2. Select this TravelMate folder.
3. Wait for Gradle to finish syncing (the first time can take a few minutes).
4. Press Run.

Once the app opens, sign up with an email and password and you're in.

### Google Maps key (Map screen)

The Map screen uses Google Maps. The key is never committed to Git:

1. In the Google Cloud console (same project as Firebase), enable "Maps SDK for Android" and create an API key restricted to this app.
2. Open `local.properties` in this folder and add a line: `MAPS_API_KEY=your-key`.
3. Sync Gradle and run.

Without a key the app still works: the Map screen shows "Map unavailable" and still lists the distance between the day's places.

## Firebase

The app uses Firebase for accounts and as the online copy of destinations, trips, expenses and saved items (the phone keeps its own copy in Room). It's already connected through `app/google-services.json`, and the destination data is already in the database, so you don't need to set anything up.

If you want to move it to your own Firebase project:

1. Create a project in the Firebase console and add an Android app with the package name `com.example.travelmate`.
2. Turn on Email/Password sign-in under Authentication.
3. Create a Realtime Database, then copy the contents of `firebase/database.rules.json` into its Rules tab and publish.
4. In the Data tab, add a node called `catalog`, select it, and import `firebase/catalog.json`. Make sure you import it into `catalog` and not the root, otherwise it will wipe everything else.
5. Download your new `google-services.json` and replace the one in the `app` folder.

## Screens and routes

All routes are defined in one place, `ui/navigation/Routes.kt` (`Screen` sealed class), and connected in `ui/navigation/TravelMateNavHost.kt`.

| Screen | Route | Route function | File |
| --- | --- | --- | --- |
| Login | `login` | `Screen.Login.route` | `ui/screens/auth/LoginScreen.kt` |
| Sign Up | `sign_up` | `Screen.SignUp.route` | `ui/screens/auth/SignUpScreen.kt` |
| Forgot Password | `forgot_password` | `Screen.ForgotPassword.route` | `ui/screens/auth/ForgotPasswordScreen.kt` |
| Explore (home) | `explore` | `Screen.Explore.route` | `ui/screens/explore/ExploreScreen.kt` |
| Destination Details | `destination/{destinationId}` | `Screen.DestinationDetails.createRoute(id)` | `ui/screens/destination/DestinationDetailsScreen.kt` |
| Create Trip | `create_trip/{destinationId}` | `Screen.CreateTrip.createRoute(id)` | `ui/screens/createtrip/CreateTripScreen.kt` |
| Daily Itinerary | `daily_itinerary/{tripId}` | `Screen.DailyItinerary.createRoute(id)` | `ui/screens/itinerary/DailyItineraryScreen.kt` |
| Add Activity (sheet) | opened from Daily Itinerary | none | `ui/screens/addactivity/AddActivitySheet.kt` |
| Map | `trip_map/{tripId}` | `Screen.TripMap.createRoute(id)` | `ui/screens/map/MapScreen.kt` |
| Trip Cost Summary | `trip_cost_summary/{tripId}` | `Screen.TripCostSummary.createRoute(id)` | `ui/screens/cost/TripCostSummaryScreen.kt` |
| Edit Expenses (sheet) | opened from Trip Cost Summary | none | `ui/screens/cost/EditExpensesSheet.kt` |
| Saved (Trips, Destinations) | `saved` | `Screen.Saved.route` | `ui/screens/saved/SavedScreen.kt` |
| Profile | `profile` | `Screen.Profile.route` | `ui/screens/profile/ProfileScreen.kt` |

The bottom bar shows Explore, Saved and Profile.

Every screen is split in two: `<Name>Route` gets the ViewModel and collects its state, and `<Name>Screen` is a stateless composable that only draws that state and sends user actions back through `onEvent`. The Map route also takes an optional day, `trip_map/{tripId}?day=2`, so it opens on the day you were looking at.

## How it is built

- One Activity (`MainActivity`) and one `NavHost`; every screen is a composable.
- ViewModels hold a `StateFlow` of the screen state (state goes down) and receive events (events go up).
- **Room** (`data/local/`) is the database on the phone: the 11 tables from our Milestone 3-A design and 7 DAOs. Every screen reads from Room, so your trips and saved items are still there after you close the app, also without internet.
- **Firebase** is the online copy. Changes are written to Firebase first and then to Room; `data/sync/FirebaseSync.kt` copies anything new from Firebase into Room while you are signed in, so the same account works on another phone.
- All text you see in the app is in `res/values/strings.xml`.

The Room schema is exported to `app/schemas/` when you build.

## Tests

```
./gradlew testDebugUnitTest
```

The unit tests cover the trip generator, cost calculation, input checks, scheduling, the Room mappers and the Login ViewModel. If macOS refuses to run `./gradlew` (a quarantine flag from downloading the project), run it as `sh ./gradlew ...`.

## Project documents

- `docs/final/`: final test report, diagrams (draw.io files and PNGs) and the final documents
- `docs/AI_USE_LOG.md`: how we used AI tools (Claude, with the instructor's permission) and how we checked the output
- `docs/m3s2/`: evidence from Milestone 3 Stage 2

## What it does

- Sign up, log in, log out and reset your password
- Browse and search destinations, and save the ones you like
- See photos, tips and the best places to visit for each destination, and save places
- Create a trip plan in two taps, saved automatically
- Go through the plan day by day, add activities, and remove anything you don't want
- See the day's places on a map with the distance between them
- See the total cost and a full breakdown against your budget, and add your own expenses such as flights
- Find all your saved trips, destinations and places in one place

Destination photos come from Wikimedia Commons.
