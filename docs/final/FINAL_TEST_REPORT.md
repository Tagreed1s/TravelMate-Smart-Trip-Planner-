# TravelMate: Final Test Report

CSC 402 Mobile Application Programming (IAU), Section 2, Group 5 ("Team 05").
Final build, test run and ZIP done with Claude Code in Android Studio on 2026-12-09 (03:20 to 05:50, PKT), following `CLAUDE.md`.
Screenshots are in `screenshots/`, the build fixes in [BUILD_FIXES.md](BUILD_FIXES.md), the unit-test report in [unit-tests/index.html](unit-tests/index.html) and the lint report in [lint-results-debug.html](lint-results-debug.html).

## 1. Setup, build and lint

| Item | Value |
| --- | --- |
| Date | 2026-12-09 |
| Device | Samsung Galaxy S9 (SM-G960W), Android 10 |
| Device settings before the run (restored at the end) | `wm size` 1080x2220 (physical 1440x2960), `wm density` 420 (physical 480), night mode off, auto-rotate off (`user_rotation` 0), airplane mode off, demo mode not allowed (`sysui_demo_allowed` null) |
| Android Studio | Android Studio Preview 2026.2.2 (build AI-262.10968.63.2622.16488178), read from the app bundle |
| Toolchain | Gradle 9.6.0, AGP 9.5.0-alpha08, Kotlin 2.4.21, KSP 2.3.4, Room 2.8.4 (KSP and Room worked; no version change) |
| `sh ./gradlew clean assembleDebug` | First run: **4 compile errors**, all in the debug-only preview file (fix 1 in BUILD_FIXES.md). After the fix: **BUILD SUCCESSFUL in 35 s** (39 tasks). |
| Room schema | `app/schemas/com.travelmate.data.local.TravelMateDatabase/1.json` generated (26 KB) and included in the ZIP |
| `sh ./gradlew lintDebug` | **0 errors, 21 warnings.** `HardcodedText` 0, `ContentDescription` 0, `SetTextI18n` 0. Warnings: 12 newer-version notices (`GradleDependency` 8, `NewerVersionAvailable` 2, `AndroidGradlePluginVersion` 2), `PluralsCandidate` 4, `ConfigurationScreenWidthHeight` 3, `LocalContextResourcesRead` 1, `ObsoleteSdkInt` 1. None is a real issue in `src/main` (reasons in BUILD_FIXES.md). |
| Test accounts | Main: "Test Traveler", `testtraveler.final@example.com` (created in T-01). Second: "Second Tester", `secondtester.final@example.com` (T-22). T-02 and T-04 used the existing M3S2 account `testtraveler.m3s2@example.com`. No password is written in any file. |
| App on the phone | Installed with `sh ./gradlew installDebug`, then `adb shell pm clear com.example.travelmate` so the first run started with an empty Room database. Reinstalled once more after fix 3 (data kept). |

## 2. Unit tests

`sh ./gradlew testDebugUnitTest`: first run 56 tests, **3 failed** (all of `LoginViewModelTest`: `android.util.Patterns.EMAIL_ADDRESS` is null in JVM tests). The cause was in the app code and was fixed there (fix 2), not in the test. Final run: **56 tests, 56 passed, 0 failed, 0 skipped.**

| Test class | Tests | Passed | Failed | Skipped |
| --- | --- | --- | --- | --- |
| com.travelmate.core.FormattersTest | 9 | 9 | 0 | 0 |
| com.travelmate.data.LocalMappersTest (new) | 3 | 3 | 0 | 0 |
| com.travelmate.domain.BudgetLevelTest | 3 | 3 | 0 | 0 |
| com.travelmate.domain.CalculateTripCostUseCaseTest | 5 | 5 | 0 | 0 |
| com.travelmate.domain.DistanceTest | 2 | 2 | 0 | 0 |
| com.travelmate.domain.EditItineraryUseCaseTest | 4 | 4 | 0 | 0 |
| com.travelmate.domain.GenerateItineraryUseCaseTest | 10 | 10 | 0 | 0 |
| com.travelmate.domain.ScheduleDayUseCaseTest | 4 | 4 | 0 | 0 |
| com.travelmate.domain.SuggestBudgetUseCaseTest | 2 | 2 | 0 | 0 |
| com.travelmate.domain.ValidateTripInputUseCaseTest | 7 | 7 | 0 | 0 |
| com.travelmate.ui.FilterDestinationsTest | 4 | 4 | 0 | 0 |
| com.travelmate.ui.LoginViewModelTest (new) | 3 | 3 | 0 | 0 |
| **Total** | **56** | **56** | **0** | **0** |

## 3. Device tests T-01 to T-22

| ID | Steps | Expected | Actual | Result | Screenshots |
| --- | --- | --- | --- | --- | --- |
| T-01 | Login, "Sign up", name "Test Traveler", new email, password twice, "Create account" | Explore opens with "Hi, <first name>" | Explore with "Hi, Test"; the catalog (6 destinations) loaded from Firebase into the empty Room database | Pass | [02_signup_filled](screenshots/02_signup_filled.png), [02_signup_success_explore](screenshots/02_signup_success_explore.png) |
| T-02 | Existing email, password "WrongPass999", "Log in" | Snackbar "The email or password is not correct." | That exact snackbar | Pass | [01_login_wrong_password](screenshots/01_login_wrong_password.png) |
| T-03 | Empty "Log in"; open "Sign up"; Back | Field errors; errors gone after coming back (B10) | "Enter a valid email", "At least 6 characters"; after Sign Up and Back the form is clean | Pass | [01_login_empty](screenshots/01_login_empty.png), [01_login_empty_submit_errors](screenshots/01_login_empty_submit_errors.png), [01_login_errors_cleared_after_signup](screenshots/01_login_errors_cleared_after_signup.png) |
| T-04 | "Forgot password?", valid email, "Send link" | "Check your email" card | Card with "Back to log in" and "Use another email" | Pass | [03_forgot_password_check_email](screenshots/03_forgot_password_check_email.png) |
| T-05 | Search "Al", then "zzz", then "Clear search" | Filtered list; "No destinations match"; full list from the top (B3) | AlUla and Al Khobar; "No destinations match"; full list starting at Riyadh | Pass | [04_explore_list](screenshots/04_explore_list.png), [04_explore_search_Al](screenshots/04_explore_search_Al.png), [04_explore_no_results](screenshots/04_explore_no_results.png), [04_explore_cleared_top](screenshots/04_explore_cleared_top.png) |
| T-06 | Tap the heart on Riyadh; open Saved > Destinations | Filled heart; Riyadh in Saved | "Remove from favorites"; Riyadh listed in Saved > Destinations | Pass | [04_explore_heart_filled](screenshots/04_explore_heart_filled.png), [06_saved_destination_from_heart](screenshots/06_saved_destination_from_heart.png) |
| T-07 | AlUla Details: swipe gallery, "Save", "Attractions" chip, Tips, open Hegra, heart it, scroll down | All work; Back stays visible while scrolled (B8) | Gallery changes, "Saved", chip filters, 4 tips, Hegra sheet saved; the Back button stays pinned at the top. New bug N1 found here (text under the status bar) and fixed (fix 3). | Pass | [05_details_top](screenshots/05_details_top.png), [05_details_gallery_swiped](screenshots/05_details_gallery_swiped.png), [05_details_highlights_filter_tips_expanded](screenshots/05_details_highlights_filter_tips_expanded.png), [05_details_place_sheet](screenshots/05_details_place_sheet.png), [05_details_place_sheet_hearted](screenshots/05_details_place_sheet_hearted.png), [05_details_scrolled_back_visible](screenshots/05_details_scrolled_back_visible.png) |
| T-08 | "Plan a trip" on AlUla, budget 100, "Create plan" | "Too low for stay and transport. Minimum SAR ..." | "Too low for stay and transport. Minimum SAR 2,550." and a "Use" button | Pass | [06_create_trip_prefilled](screenshots/06_create_trip_prefilled.png), [06_create_trip_budget_too_low](screenshots/06_create_trip_budget_too_low.png) |
| T-09 | "Use" (SAR 5,400), add Restaurants, "Create plan" | Daily Itinerary with places on every day | "AlUla Getaway", 3 days with 4 places each (SAR 560, 810, 670), total SAR 3,840 of 5,400 | Pass | [06_create_trip_use_suggested](screenshots/06_create_trip_use_suggested.png), [07_itinerary_day1](screenshots/07_itinerary_day1.png), [07_itinerary_day2](screenshots/07_itinerary_day2.png), [07_itinerary_day3](screenshots/07_itinerary_day3.png) |
| T-10 | Day 1: remove AlNakheel Cafe with the icon; remove Dadan with a slow swipe | Times move up, costs update; no red tint at rest (B1); times not cut off (B2) | Icon: Dadan 13:00 to 11:00, day SAR 560 to 430, total 3,840 to 3,710. Swipe: Dadan removed, the cafe moved 13:30 to 11:00 (Dadan was free, so costs stayed). Rows have no tint at rest; time column fully visible. | Pass | [07_itinerary_day1_after_icon_remove](screenshots/07_itinerary_day1_after_icon_remove.png), [07_itinerary_swipe_in_progress](screenshots/07_itinerary_swipe_in_progress.png) (taken mid-swipe, not reviewed by eye), [07_itinerary_day1_after_swipe_remove](screenshots/07_itinerary_day1_after_swipe_remove.png) |
| T-11 | "Add activity" on Day 1: add Dadan and Maraya, then keep adding | "2 added"; "Day N is full: ... would end after 22:00." | "2 added", sheet stays open; after AlUla Arts Festival: "Day 1 is full: AlUla Old Town would end after 22:00." | Pass | [08_add_activity_list](screenshots/08_add_activity_list.png), [08_add_activity_2_added](screenshots/08_add_activity_2_added.png), [08_add_activity_day_full](screenshots/08_add_activity_day_full.png), [07_itinerary_day1_after_adding](screenshots/07_itinerary_day1_after_adding.png) |
| T-12 | "Trip options", "Rename trip", "AlUla Family Trip", "Save" | New title in Daily Itinerary and in Saved | Title changed; Saved > Trips shows "AlUla Family Trip" | Pass | [07_itinerary_trip_options_menu](screenshots/07_itinerary_trip_options_menu.png), [07_itinerary_rename_dialog_typed](screenshots/07_itinerary_rename_dialog_typed.png), [07_itinerary_renamed_title](screenshots/07_itinerary_renamed_title.png), [12_saved_trips_tab](screenshots/12_saved_trips_tab.png) |
| T-13 | Select Day 2, "View map" | Map on Day 2 (B5), numbered markers 1, 2, 3 (B4), distances card | Map opens with Day 2 selected; teal markers numbered 1, 2, 3 (marker 4 is right behind 2: both are in AlUla town); "Distances · Day 2", Day total 29.2 km | Pass | [09_map_day2_numbered](screenshots/09_map_day2_numbered.png) |
| T-14 | Cost summary; "Edit expenses"; "Add expense" with no amount; Flights 1200; edit to 1000; delete | Total changes each time; "Enter an amount in SAR" | Before SAR 3,710 (sum and savings checked); "Enter an amount in SAR"; 1200: SAR 4,910; 1000: SAR 4,710; delete: SAR 3,710. A Flights expense of 1200 was then added again as test data. | Pass | [10_cost_summary_before](screenshots/10_cost_summary_before.png), [11_edit_expenses_empty](screenshots/11_edit_expenses_empty.png), [11_edit_expenses_no_amount_error](screenshots/11_edit_expenses_no_amount_error.png), [11_edit_expenses_flights_filled](screenshots/11_edit_expenses_flights_filled.png), [11_edit_expenses_flights_added](screenshots/11_edit_expenses_flights_added.png), [10_cost_summary_after_flight](screenshots/10_cost_summary_after_flight.png), [11_edit_expenses_editing](screenshots/11_edit_expenses_editing.png), [11_edit_expenses_edited_1000](screenshots/11_edit_expenses_edited_1000.png), [10_cost_summary_after_edit](screenshots/10_cost_summary_after_edit.png), [11_edit_expenses_deleted](screenshots/11_edit_expenses_deleted.png), [10_cost_summary_after_delete](screenshots/10_cost_summary_after_delete.png) |
| T-15 | Saved > Trips, delete icon on a throwaway "Jeddah Getaway", "Delete" | Dialog "Delete <name>?"; trip removed | "Delete Jeddah Getaway?" with "The plan and its expenses will be removed from all your devices."; trip removed | Pass | [12_saved_delete_trip_dialog](screenshots/12_saved_delete_trip_dialog.png), [12_saved_after_delete_trip](screenshots/12_saved_after_delete_trip.png) |
| T-16 | Profile; "Log out"; confirm; system Back | Counts match; Login; Back leaves the app | Trips 2, Saved 3 (Riyadh, AlUla, Hegra); after the demo trip Trips 3, Saved 3. "Log out of TravelMate?" dialog, Login, Back goes to the home screen. Room keeps only the catalog after log out (user rows deleted). | Pass | [13_profile_counts](screenshots/13_profile_counts.png), [13_profile_counts_after_demo](screenshots/13_profile_counts_after_demo.png), [13_profile_logout_dialog](screenshots/13_profile_logout_dialog.png), [13_profile_logout_lands_on_login](screenshots/13_profile_logout_lands_on_login.png) |
| T-17 | After T-09 to T-14: `am force-stop`, reopen | Trips, expenses, renamed title and saved items still there | Both trips ("AlUla Family Trip" SAR 4,910 with the SAR 1,200 flight, "Riyadh Getaway"), and AlUla, Riyadh and Hegra in Saved | Pass | [15_persistence_after_restart_saved](screenshots/15_persistence_after_restart_saved.png), [15_persistence_after_restart_itinerary](screenshots/15_persistence_after_restart_itinerary.png) |
| T-18 | Airplane mode on (`cmd connectivity airplane-mode enable`, ping failed), force-stop, reopen; rename "Riyadh Getaway" to "Riyadh Weekend"; force-stop offline; network on; force-stop and reopen | Everything loads from Room; rename shows at once and is kept after going online | Explore, trips and Saved loaded offline; rename shown at once; kept after the offline restart and after the online restart. Later, after logging out and in again (empty Room), the new name came back from Firebase, so the offline write was synced. | Pass | [16_offline_explore](screenshots/16_offline_explore.png), [16_offline_saved](screenshots/16_offline_saved.png), [16_offline_itinerary](screenshots/16_offline_itinerary.png), [16_offline_rename](screenshots/16_offline_rename.png), [16_offline_rename_kept_after_online_restart](screenshots/16_offline_rename_kept_after_online_restart.png), [19_relogin_data_restored_from_firebase](screenshots/19_relogin_data_restored_from_firebase.png) |
| T-19 | Force-stop; copy `databases/travelmate.db`, `-wal` and `-shm` with `run-as`; `sqlite3` | Row count for each of the 11 tables; `PRAGMA foreign_key_check;` empty | Counts in section 5; `foreign_key_check` returned nothing; `integrity_check` = ok | Pass | section 5 |
| T-20 | Rotate (`user_rotation 1`, then 0) on Create Trip, Map, Daily Itinerary, Cost Summary | State kept; landscape itinerary shows several rows and the actions scroll (B7); map and distances side by side | Create Trip kept budget 100 and its error; Map kept Day 2 with map and distances side by side; Itinerary kept Day 2, shows 2.5 rows at a readable width, and "Add activity", budget bar, "View map", "Cost summary" scroll with the list; Cost Summary kept SAR 4,710 | Pass | [17_landscape_create_trip](screenshots/17_landscape_create_trip.png), [17_landscape_map](screenshots/17_landscape_map.png), [17_landscape_itinerary](screenshots/17_landscape_itinerary.png), [17_landscape_itinerary_scrolled_actions](screenshots/17_landscape_itinerary_scrolled_actions.png), [17_landscape_cost_summary](screenshots/17_landscape_cost_summary.png) |
| T-21 | Same six screens at 720x1280 / 280 dpi, 1600x2560 / 320 dpi, and in dark mode | No cut-off text; Explore 2+ columns on large; dark theme readable | Small: nothing cut off (Cost Summary checked by eye). Large: Explore is a 2-column grid with an opaque bottom bar; Cost Summary centered at a readable width. Dark (switched on by the user, Samsung locks it for adb): readable, same theme. On small and large the status bar turned black, which is a system effect of `wm size`, not the app. | Pass | [small/](screenshots/small/), [large/](screenshots/large/), [dark/](screenshots/dark/) |
| T-22 | Log out; sign up "Second Tester" | No data from the first account | Explore hearts empty, "No trips yet", "Nothing saved yet", Profile 0 and 0 | Pass | [18_second_account_explore](screenshots/18_second_account_explore.png), [18_second_account_saved_trips](screenshots/18_second_account_saved_trips.png), [18_second_account_saved_destinations](screenshots/18_second_account_saved_destinations.png), [18_second_account_profile](screenshots/18_second_account_profile.png) |

Result: **22 of 22 passed.**

Extra check: logging back in as the main account (Room had been emptied by the log out) restored all 3 trips, the expense and the renamed title from Firebase ([19_relogin_data_restored_from_firebase](screenshots/19_relogin_data_restored_from_firebase.png), [01_login_success_explore](screenshots/01_login_success_explore.png)).

### Demo video

[TravelMate_demo.mp4](TravelMate_demo.mp4) (about 144 s, 81 MB, finished MP4): Explore, search "Taif", Destination Details, Plan a trip, Create plan, Daily Itinerary, Add activity ("1 added"), View map on Day 2, Cost summary with a Flights expense of SAR 800, Saved (3 trips), then force-stop and reopen showing the 3 trips still there. Recorded in one take, pulled and deleted from the phone. It was not watched frame by frame (no video tool on this Mac). The demo created a third trip, "Taif Getaway", which is left in the account.

## 4. M3S2 bugs B1 to B10: retest

| Bug | Problem in M3S2 | Status | Evidence |
| --- | --- | --- | --- |
| B1 | Red delete tint on every itinerary row | Fixed: no tint at rest, light and dark | [07_itinerary_day1](screenshots/07_itinerary_day1.png), [dark/daily_itinerary](screenshots/dark/daily_itinerary.png), [07_itinerary_swipe_in_progress](screenshots/07_itinerary_swipe_in_progress.png) |
| B2 | End times cut off on the left | Fixed: wider time column, all times fully visible | [07_itinerary_day1](screenshots/07_itinerary_day1.png), [small/daily_itinerary](screenshots/small/daily_itinerary.png) |
| B3 | Clear search kept the list scrolled | Fixed | [04_explore_cleared_top](screenshots/04_explore_cleared_top.png) |
| B4 | Map markers not numbered | Fixed: numbered teal markers. Note: very close stops still overlap (4 behind 2 on AlUla Day 2). | [09_map_day2_numbered](screenshots/09_map_day2_numbered.png) |
| B5 | Map always opened on Day 1 | Fixed: opens on the selected day | [09_map_day2_numbered](screenshots/09_map_day2_numbered.png) |
| B6 | See-through bottom bar | Fixed: opaque bar | [04_explore_list](screenshots/04_explore_list.png), [large/explore](screenshots/large/explore.png) |
| B7 | Landscape itinerary showed one row | Fixed: several rows, actions scroll with the list | [17_landscape_itinerary](screenshots/17_landscape_itinerary.png), [17_landscape_itinerary_scrolled_actions](screenshots/17_landscape_itinerary_scrolled_actions.png) |
| B8 | Back arrow scrolled away on Details | Fixed: pinned (plus fix 3 for the status bar) | [05_details_scrolled_back_visible](screenshots/05_details_scrolled_back_visible.png) |
| B9 | Add Activity sheet closed once without adding | Not reproduced: 6 add taps (5 in T-11, 1 in the demo) all worked | [08_add_activity_2_added](screenshots/08_add_activity_2_added.png) |
| B10 | Login kept old errors after Sign Up | Fixed | [01_login_errors_cleared_after_signup](screenshots/01_login_errors_cleared_after_signup.png) |

## 5. Room content (T-19)

Taken after T-17, before the offline test: user "Test Traveler" with 2 trips, 1 expense, 2 saved destinations and 1 saved place.

| Table | Rows |
| --- | --- |
| Destination | 6 |
| DestinationImage | 30 |
| DestinationTip | 24 |
| Place | 64 |
| User | 1 |
| Trip | 2 |
| TripInterest | 5 (AlUla 3, Riyadh 2) |
| ItineraryItem | 19 (AlUla 5 + 4 + 4, Riyadh 3 + 3) |
| Expense | 1 |
| FavoriteDestination | 2 |
| FavoritePlace | 1 |

`PRAGMA foreign_key_check;` returned no rows, and `PRAGMA integrity_check;` returned `ok`. After log out (T-16): User, Trip, ItineraryItem, Expense, TripInterest, FavoriteDestination and FavoritePlace were all 0, while Destination (6) and Place (64) stayed, as designed in `FirebaseSync`. The device also keeps Firebase's own offline cache file next to `travelmate.db`.

## 6. Not tested, open bugs and observations

Not tested:

- "Change" destination, the start date picker and the travelers stepper (the days stepper was used), "Search places" in the Add Activity sheet, the "Cancel" buttons of the dialogs.
- Firebase error messages other than the wrong password (for example "email already in use"), and the catalog error state on a first launch with no network and an empty Room database.
- The Map without a Maps key (the key is set in `local.properties`).
- The demo video was not watched frame by frame.

Open bugs and observations (none blocks a feature):

| # | Severity | Screen | Observation |
| --- | --- | --- | --- |
| N1 | Fixed during this run | Destination Details | After scrolling, the text ran under the transparent status bar and over the clock. Fixed with fix 3; retested on the phone. |
| O1 | Low | Map | Stops very close to each other still overlap (marker 4 hidden behind 2 on AlUla Day 2). |
| O2 | Low | Daily Itinerary (portrait, 5 stops) | The last part of the list (the "Add activity" button) sits under the fixed budget panel until the list is scrolled. |
| O3 | Low, design | Destination Details | The floating Back button covers part of the text under it while the page is scrolled. |
| O4 | Design | Itinerary generator | The same restaurant can be scheduled on more than one day (Elephant Rock Cafe on Days 1 and 3, Joontos on Days 2 and 3); Saved shows "N places" as different places (11 places for 13 stops). |
| O5 | System, not the app | Device | Samsung Pass offered to save the password after log in ("Not now" was chosen); the status bar turned black after `wm size` changes until demo mode was left. |

## 7. ZIP and repository

| Item | Value |
| --- | --- |
| ZIP | `CSC402_Team05_TravelMate_Final.zip`, built from a clean `rsync` copy with the excludes in CLAUDE.md: about 86 MB (90.3 million bytes), 506 files, `unzip -t` reports no errors. Copied to `Final_Deliverables/` next to the other final documents. |
| Contents | `app/src` (214 entries), `app/build.gradle.kts`, `app/schemas/.../1.json`, `app/google-services.json`, `gradle/`, `gradlew`, `gradlew.bat`, `settings.gradle.kts`, `build.gradle.kts`, `README.md`, `firebase/`, `docs/`. No `build/`, `.gradle/`, `.idea/`, `.kotlin/`, `.claude/`, `local.properties`, `CLAUDE.md`, `.DS_Store`, `.mp4`, `*.jks` or `*.keystore`. |
| Keys | The Google API key check from CLAUDE.md (`unzip -p` piped to `grep -c` for the key prefix) = **1**: the Firebase Android client key in `app/google-services.json`, kept in the ZIP on the user's decision because the app does not build without it (README: shipped on purpose). It is a different key from the Google Maps key, which is only in `local.properties` and is not in the ZIP. No password is in any file. |
| Size note | About 86 MB, almost all screenshots and the PDF in `docs/final` (47 MB) and `docs/m3s2` (41 MB); the code is about 2 MB. |
| Fresh-unzip test | Unzipped into `/tmp/tm_fresh`, `local.properties` with only `sdk.dir`, `sh ./gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL in 39 s, 56 tests, 0 failures**. `/tmp/tm_fresh` deleted afterwards. |
| `.gitignore` | Covers `local.properties`, `/build`, `/app/build`, `.gradle`, `.idea`, `CLAUDE.md`, `.claude/`, `.kotlin/`, `*.iml`, `.DS_Store`, `*.jks`, `*.keystore`. |
| Git | **This folder is not a git repository** (no `.git`). The repository URL, commits per author (`git shortlog -sne`) and whether tag `v1.0-final` exists could not be recorded here; they must be taken from the team repository on GitHub. Nothing was committed, pushed or tagged. |
