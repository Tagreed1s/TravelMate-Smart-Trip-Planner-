# TravelMate: Test Report for Milestone 3 Stage 2

CSC 402 Mobile Application Programming (IAU), Section 2, Group 5.
Prepared with Claude Code on 2026-11-19 by running the app on a real phone over `adb`. All screenshots are in `screenshots/`.

## 1. Setup, build and unit tests

| Item | Value |
| --- | --- |
| Date | 2026-11-19 (18:39 to 19:25, PKT) |
| Device | Samsung Galaxy S9 (SM-G960W), Android 10 |
| Display during tests | 1080x2220, density 420 (the phone's own setting). Screen-size tests in section 4. |
| App | `com.example.travelmate` 1.0, launched with `com.travelmate.MainActivity` |
| Installed build | The APK already on the phone was used (team's choice, not reinstalled). It was installed at 18:35, 4 minutes before the build below; `compileDebugKotlin` was UP-TO-DATE, so the Kotlin code was the same. |
| Test account | "Test Traveler", `testtraveler.m3s2@example.com`, created in the Sign Up screen during this test. The password is not written in any file. |
| `./gradlew assembleDebug` | **BUILD SUCCESSFUL in 11 s** (37 tasks). |
| `./gradlew testDebugUnitTest` | **BUILD SUCCESSFUL in 16 s. 50 tests, 50 passed, 0 failed, 0 skipped.** HTML report: [unit-tests/index.html](unit-tests/index.html) |

Note on the build: `./gradlew` failed with `bad interpreter: Operation not permitted` because the file carries a macOS quarantine flag (`com.apple.quarantine ... WhatsApp`), meaning the project was copied from WhatsApp. Both commands were run as `sh ./gradlew ...`. A fresh `git clone` does not have this problem.

| Test class | Tests | Passed | Failed | Skipped |
| --- | --- | --- | --- | --- |
| com.travelmate.core.FormattersTest | 9 | 9 | 0 | 0 |
| com.travelmate.domain.BudgetLevelTest | 3 | 3 | 0 | 0 |
| com.travelmate.domain.CalculateTripCostUseCaseTest | 5 | 5 | 0 | 0 |
| com.travelmate.domain.DistanceTest | 2 | 2 | 0 | 0 |
| com.travelmate.domain.EditItineraryUseCaseTest | 4 | 4 | 0 | 0 |
| com.travelmate.domain.GenerateItineraryUseCaseTest | 10 | 10 | 0 | 0 |
| com.travelmate.domain.ScheduleDayUseCaseTest | 4 | 4 | 0 | 0 |
| com.travelmate.domain.SuggestBudgetUseCaseTest | 2 | 2 | 0 | 0 |
| com.travelmate.domain.ValidateTripInputUseCaseTest | 7 | 7 | 0 | 0 |
| com.travelmate.ui.FilterDestinationsTest | 4 | 4 | 0 | 0 |
| **Total** | **50** | **50** | **0** | **0** |

## 2. Screens

Status: Pass, Fail, Partial (works but differs from what was expected), Not verified.

### 2.1 Login (`login`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Empty form | Open the app while logged out | "Your journey starts here", Email, Password, "Forgot password?", "Log in", "Sign up" | All shown | Pass | [01_login_empty](screenshots/01_login_empty.png) |
| Empty submit | Tap "Log in" with empty fields | "Enter a valid email", "At least 6 characters" | Both errors shown under the fields | Pass | [01_login_empty_submit_errors](screenshots/01_login_empty_submit_errors.png) |
| Successful login | Enter the test email and password, tap "Log in" | Explore opens | Explore opens with "Hi, Test" | Pass | [01_login_success_explore](screenshots/01_login_success_explore.png), video |

### 2.2 Sign Up (`sign_up`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Empty form | Login, tap "Sign up" | "Create your account", Full name, Email, Password, Confirm password, "Create account", "Log in" | All shown | Pass | [02_signup_empty](screenshots/02_signup_empty.png) |
| Empty submit | Tap "Create account" | Field errors | "Enter your name", "Enter a valid email", "At least 6 characters" | Pass | [02_signup_empty_submit_errors](screenshots/02_signup_empty_submit_errors.png) |
| Passwords differ | Password `abcdef`, Confirm `abcdeg`, submit | "Passwords do not match" | Shown (it also appears live while typing) | Pass | [02_signup_password_mismatch](screenshots/02_signup_password_mismatch.png) |
| "Log in" link | Tap "Log in" | Back to Login | Login shown (it still shows the earlier Login errors, see B10) | Pass | [02_signup_login_link_back_to_login](screenshots/02_signup_login_link_back_to_login.png) |
| Create account | Name "Test Traveler", email, password twice, "Create account" | Account created, Explore opens | Explore with "Hi, Test" | Pass | [02_signup_filled](screenshots/02_signup_filled.png), [02_signup_success_explore](screenshots/02_signup_success_explore.png) |

### 2.3 Forgot Password (`forgot_password`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Form | Login, "Forgot password?" | "Reset password", Email, "Send link" | Shown | Pass | [03_forgot_password_empty](screenshots/03_forgot_password_empty.png) |
| Invalid email | Type `notanemail`, "Send link" | "Enter a valid email" | Shown | Pass | [03_forgot_password_invalid_email](screenshots/03_forgot_password_invalid_email.png) |
| Link sent | Type the test email, "Send link" | "Check your email" card, "Back to log in", "Use another email" | Card: "If an account exists for testtraveler.m3s2@example.com, a reset link is on its way." with both buttons | Pass | [03_forgot_password_check_email](screenshots/03_forgot_password_check_email.png) |
| Use another email | Tap "Use another email" | Form again | Form shown, email kept for editing | Pass | [03_forgot_password_use_another_email](screenshots/03_forgot_password_use_another_email.png) |
| Back to log in | Send again, tap "Back to log in" | Login | Login shown | Pass | UI dump |
| Top bar Back | Tap the back arrow | Login | Login shown | Pass | UI dump |

### 2.4 Explore (`explore`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| List | Log in | "Hi, <first name>", "Where to?", cards with "Plan" and heart, avatar | "Hi, Test", avatar "TT", Riyadh, Jeddah, ... with "Plan" and heart | Pass | [04_explore_list](screenshots/04_explore_list.png) |
| Live search | Type "Al" | Matching cards only | AlUla, Al Khobar | Pass | [04_explore_search_Al](screenshots/04_explore_search_Al.png) |
| No results | Type "zzz" | "No destinations match", "Clear search" | Shown, with "Try another name or country." | Pass | [04_explore_no_results](screenshots/04_explore_no_results.png) |
| Clear search | Tap "Clear search" | Full list from the top | Full list, but it stays scrolled at AlUla instead of Riyadh (B3) | Partial | [04_explore_heart_filled](screenshots/04_explore_heart_filled.png) |
| Heart | Tap the heart on AlUla | Filled heart, "Remove from favorites" | Filled, description changes | Pass | [04_explore_heart_filled](screenshots/04_explore_heart_filled.png) |
| Avatar | Tap "Profile" avatar | Profile | Profile opens | Pass | UI dump |
| Plan pill | Tap "Plan" on Riyadh | Create Trip for Riyadh | Opens, pre-filled | Pass | [small/create_trip](screenshots/small/create_trip.png) |

### 2.5 Destination Details (`destination/{destinationId}`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Top of page | Tap the Riyadh card | Gallery, rating, stats, About with "More", Highlights, "Save", "Plan a trip" | Gallery, 4.6, Best time / Daily spend / Weather, About, chips All / Attractions / Food / Activities / Events, Save, Plan a trip | Pass | [05_details_top](screenshots/05_details_top.png) |
| Gallery | Swipe the photo left | Next photo | Screenshot taken after the swipe; the photo change was not checked | Not verified | [05_details_gallery_swiped](screenshots/05_details_gallery_swiped.png) |
| More | Tap "More" | Full About text | Full text, button becomes "Less" | Pass | [05_details_highlights_food_tips_expanded](screenshots/05_details_highlights_food_tips_expanded.png) |
| Filter chip + Tips | Tap "Food", then "Show tips" | Only restaurants; 4 tips | Mama Noura, Bujairi Terrace, Najd Village; "Tips (4)" expanded | Pass | [05_details_highlights_food_tips_expanded](screenshots/05_details_highlights_food_tips_expanded.png) |
| Place sheet | Tap Mama Noura | Sheet with details and heart | Photo, Restaurant, 4.4, description, opening hours, typical visit 45 min, SAR 25 per person, heart | Pass | [05_details_place_sheet](screenshots/05_details_place_sheet.png) |
| Heart in sheet | Tap the heart | Place saved | "Remove from favorites" | Pass | [05_details_place_sheet_hearted](screenshots/05_details_place_sheet_hearted.png) |
| Save | Tap "Save" | Button becomes "Saved" | "Saved"; the Riyadh heart on Explore is filled too | Pass | [05_details_saved_button](screenshots/05_details_saved_button.png) |
| Back | System Back | Explore | Explore | Pass | [05_details_back_to_explore](screenshots/05_details_back_to_explore.png) |

### 2.6 Create Trip (`create_trip/{destinationId}`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Pre-filled form | Details, "Plan a trip" | Destination with "Change", Start, days, travelers, budget with suggestion, interests, "Create plan" | Riyadh, Thu 26 Nov, 3 days, 2 travelers / 1 room, SAR 3000, "Suggested: SAR 3,000", "Stay and transport: SAR 1,350", Attractions and Activities selected | Pass | [06_create_trip_prefilled](screenshots/06_create_trip_prefilled.png) |
| Budget too low | Budget 100, "Create plan" | "Too low for stay and transport. Minimum SAR ..." | "Too low for stay and transport. Minimum SAR 1,350." and a "Use" button | Pass | [06_create_trip_budget_too_low](screenshots/06_create_trip_budget_too_low.png) |
| Use suggestion | Tap "Use" | Budget becomes 3000 | 3000 | Pass | [06_create_trip_use_suggested](screenshots/06_create_trip_use_suggested.png) |
| Create plan | Add Restaurants, "Create plan" | Itinerary opens | "Riyadh Getaway", Day 1 | Pass | [07_itinerary_day1](screenshots/07_itinerary_day1.png) |
| Back | System Back on the form | Previous screen | Explore (when opened from the Plan pill) | Pass | UI dump |

### 2.7 Daily Itinerary (`daily_itinerary/{tripId}`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Day 1 | After "Create plan" | Day pills, "Day N · ..." with cost, timeline, delete icons, "Add activity", budget bar, "View map", "Cost summary", "Trip options" | All shown; Day 1 SAR 658, 4 places, budget bar SAR 2,778 of SAR 3,000 | Pass | [07_itinerary_day1](screenshots/07_itinerary_day1.png) |
| Another day | Tap "Day 2" | Day 2 plan | SAR 700, 4 places | Pass | [07_itinerary_day2](screenshots/07_itinerary_day2.png) |
| Remove a place | Day 2, remove Najd Village | Later times move up, costs update | Wadi Hanifa 15:00 to 12:30, Mama Noura 17:30 to 15:00; day SAR 700 to 400; total 2,778 to 2,478 | Pass | [07_itinerary_day2_after_remove](screenshots/07_itinerary_day2_after_remove.png) |
| Empty day | Day 3, remove all 4 places | "Nothing planned for this day" with "Add activity" | Shown, with "Add a place from this destination." (the day still shows SAR 150, the daily transport) | Pass | [07_itinerary_day3](screenshots/07_itinerary_day3.png), [07_itinerary_day3_empty](screenshots/07_itinerary_day3_empty.png) |
| Rename | "Trip options", "Rename trip", type "Riyadh Test Trip", "Save" | New title | Menu shows "Rename trip" and "Delete trip"; title becomes "Riyadh Test Trip" | Pass | [07_itinerary_trip_options_menu](screenshots/07_itinerary_trip_options_menu.png), [07_itinerary_rename_dialog](screenshots/07_itinerary_rename_dialog.png), [07_itinerary_rename_dialog_typed](screenshots/07_itinerary_rename_dialog_typed.png), [07_itinerary_renamed_title](screenshots/07_itinerary_renamed_title.png) |
| Back after creating | System Back from the new plan | Where planning started, not the form | Destination Details (Riyadh) | Pass | [07_itinerary_back_returns_to_details](screenshots/07_itinerary_back_returns_to_details.png) |
| Budget bar | Tap the budget bar | Trip Cost Summary | Opens | Pass | UI dump |
| Day with one place | Day 2, remove 2 more places | One place left | At-Turaif only, SAR 350 | Pass | [07_itinerary_day2_one_place](screenshots/07_itinerary_day2_one_place.png) |

### 2.8 Add Activity sheet (from "Add activity")

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| List | Empty Day 3, "Add activity" | "Add activity · Day N", "Search places", type chips, rows with "Add <place>" | Shown | Pass | [08_add_activity_list](screenshots/08_add_activity_list.png) |
| Add two | Add Masmak Fortress and Murabba Historical Palace | "2 added", sheet stays open | "2 added", sheet open, added places leave the list | Pass | [08_add_activity_2_added](screenshots/08_add_activity_2_added.png) |
| Filter chip | Tap "Events" | Only events | Riyadh Season only | Pass | [08_add_activity_filter_events](screenshots/08_add_activity_filter_events.png) |
| Day full | Add Riyadh Season and Edge of the World (day now 09:00 to 21:00), then Najd Village | "Day N is full ..." | "Day 3 is full: Najd Village would end after 22:00." | Pass | [08_add_activity_after_edge](screenshots/08_add_activity_after_edge.png), [08_add_activity_day_full](screenshots/08_add_activity_day_full.png), [07_itinerary_day3_after_adding](screenshots/07_itinerary_day3_after_adding.png) |

### 2.9 Map (`trip_map/{tripId}`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Day with 4 places | "View map" | Map with numbered markers, line, "Distances · Day N" | Map loaded (so `MAPS_API_KEY` is set), red markers, teal line; 1 to 2 0.3 km, 2 to 3 8.2 km, 3 to 4 16.7 km, Day total 25.1 km | Pass | [09_map_day1](screenshots/09_map_day1.png) |
| Numbered markers | Look at the markers, tap one | Numbers on the markers | Standard red pins without numbers; the number only shows after a tap ("4. Bujairi Terrace, 15:45"). Pins 1 and 2 overlap (0.3 km apart). See B4. | Partial | [09_map_day1_marker_info](screenshots/09_map_day1_marker_info.png) |
| Another day | Tap "Day 3" | Day 3 route | 4 stops, Day total 84.3 km | Pass | [09_map_day3](screenshots/09_map_day3.png) |
| Day with 1 place | Day 2 with only At-Turaif | One marker, no legs | One marker, "Add another place to see distances." | Pass | [09_map_day2_one_place](screenshots/09_map_day2_one_place.png) |

### 2.10 Trip Cost Summary (`trip_cost_summary/{tripId}`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Before expense | "Cost summary" | Rows, savings or over budget, total, "Edit expenses" | Flights 0 ("Add flights in Edit expenses"), Accommodation 900, Food 350, Transportation 450, Activities 398, Estimated savings 902, Estimated total SAR 2,098. The sum and the savings (3,000 minus 2,098) are correct. | Pass | [10_cost_summary_before](screenshots/10_cost_summary_before.png) |
| After expense | Add a Flights expense of 1200 | Total changes | Flights 1,200, "Over budget by SAR 298", total SAR 3,298 | Pass | [10_cost_summary_after_flight](screenshots/10_cost_summary_after_flight.png) |
| After delete | Delete the expense | Back to before | SAR 2,098, savings SAR 902 | Pass | [10_cost_summary_after_delete](screenshots/10_cost_summary_after_delete.png) |

### 2.11 Edit Expenses sheet (from "Edit expenses")

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Empty sheet | "Edit expenses" | Category chips, "What is it? (optional)", "Amount for the group (SAR)", "Add expense" | Shown, with "No expenses added yet." | Pass | [11_edit_expenses_empty](screenshots/11_edit_expenses_empty.png) |
| No amount | "Add expense" with no amount | "Enter an amount in SAR" | Shown | Pass | [11_edit_expenses_no_amount_error](screenshots/11_edit_expenses_no_amount_error.png) |
| Add Flights 1200 | Flights, "Return flights", 1200, "Add expense" | Row added | "Return flights · Flights · SAR 1,200" with "Delete Return flights" | Pass | [11_edit_expenses_flights_filled](screenshots/11_edit_expenses_flights_filled.png), [11_edit_expenses_flights_added](screenshots/11_edit_expenses_flights_added.png) |
| Edit | Tap the row, change to 1000, "Save changes" | Edit mode, then updated row | "Edit expense" with "Save changes" and "Cancel editing"; row shows SAR 1,000 | Pass | [11_edit_expenses_editing](screenshots/11_edit_expenses_editing.png), [11_edit_expenses_edited_1000](screenshots/11_edit_expenses_edited_1000.png) |
| Delete | Tap "Delete Return flights" | Row removed | Removed at once (no confirmation) | Pass | [11_edit_expenses_deleted](screenshots/11_edit_expenses_deleted.png) |

### 2.12 Saved (`saved`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Trips tab | Bottom bar "Saved" | Trips list | "Riyadh Test Trip · 26 - 28 Nov · 3 days · SAR 2,098 · 9 places"; tapping it opens the plan | Pass | [12_saved_trips_tab](screenshots/12_saved_trips_tab.png), [12_saved_trips_two_trips](screenshots/12_saved_trips_two_trips.png) |
| Delete a trip | Tap the delete icon, then "Delete" | "Delete <name>?" dialog, trip removed | "Delete Riyadh Getaway?" with "The plan and its expenses will be removed from all your devices."; trip removed | Pass | [12_saved_delete_trip_dialog](screenshots/12_saved_delete_trip_dialog.png), [12_saved_after_delete_trip](screenshots/12_saved_after_delete_trip.png) |
| Destinations tab | Tap "Destinations" | Saved destination and saved place | Destinations: Riyadh, AlUla; Places: Mama Noura | Pass | [12_saved_destinations_tab](screenshots/12_saved_destinations_tab.png) |
| Remove with heart | Tap the heart on AlUla | Removed | Removed | Pass | [12_saved_destination_removed](screenshots/12_saved_destination_removed.png) |
| Empty states | Delete all test trips and saved items | "No trips yet", "Nothing saved yet" | Both shown, with "Explore destinations" | Pass | [12_saved_trips_empty](screenshots/12_saved_trips_empty.png), [12_saved_destinations_empty](screenshots/12_saved_destinations_empty.png) |

### 2.13 Profile (`profile`)

| Test case | Steps | Expected | Actual | Result | Screenshot |
| --- | --- | --- | --- | --- | --- |
| Counts | Bottom bar "Profile" | Avatar, name, email, "Trips", "Saved", "Log out" | "TT", Test Traveler, email, Trips 1, Saved 2; after cleanup 0 and 0 | Pass | [13_profile_counts](screenshots/13_profile_counts.png), [13_profile_counts_zero](screenshots/13_profile_counts_zero.png) |
| Log out dialog | Tap "Log out" | "Log out of TravelMate?" | Shown with "Cancel" and "Log out" | Pass | [13_profile_logout_dialog](screenshots/13_profile_logout_dialog.png) |
| Log out | Confirm | Login; Back does not return to the app | Login; Back leaves the app to the home screen; opening the app again shows Login | Pass | [13_profile_logout_lands_on_login](screenshots/13_profile_logout_lands_on_login.png) |

## 3. Navigation, Back, bottom bar and rotation

| Check | Result | Evidence |
| --- | --- | --- |
| Bottom bar only on Explore, Saved, Profile | Pass. The UI dumps of the auth screens, Details, Create Trip, Itinerary, Map and Cost Summary have no bottom bar. | screenshots 01 to 13 |
| Switching tabs keeps scroll position | Pass. Explore scrolled to Abha and Taif, switched to Saved and back: still at Abha and Taif. | [14_bottom_bar_explore_scrolled](screenshots/14_bottom_bar_explore_scrolled.png), [14_bottom_bar_explore_scroll_kept](screenshots/14_bottom_bar_explore_scroll_kept.png) |
| Back: Sign Up to Login, Forgot Password to Login | Pass | section 2.2, 2.3 |
| Back: Details to Explore, Create Trip to previous screen | Pass | section 2.5, 2.6 |
| Back: new plan to Details (form skipped) | Pass | [07_itinerary_back_returns_to_details](screenshots/07_itinerary_back_returns_to_details.png) |
| Back: Map to Itinerary, Cost Summary to Itinerary, sheets close on Back | Pass | UI dumps |
| Back: Profile or Saved to Explore; Explore leaves the app | Pass | UI dumps |
| Back after log out does not return to the app | Pass | section 2.13 |
| Logged-in session survives closing and reopening the app | Pass | UI dump |
| Rotation on Daily Itinerary (auto-rotate off, `user_rotation 1`, then 0) keeps the selected day | Pass. Day 3 stayed selected both ways. Rotation restored to auto. In landscape only about one timeline item is visible (B7). | [07_itinerary_rotated_landscape](screenshots/07_itinerary_rotated_landscape.png), [07_itinerary_rotated_back_portrait](screenshots/07_itinerary_rotated_back_portrait.png) |
| Arguments | Pass. `destinationId` and `tripId` routes open the right destination and trip each time (Riyadh, Riyadh Test Trip). | section 2 |

## 4. Screen sizes and dark mode

Six screens (Explore, Destination Details, Create Trip, Daily Itinerary, Trip Cost Summary, Saved) in each folder.

| Setting | Folder | Result |
| --- | --- | --- |
| Small phone: `wm size 720x1280`, `wm density 280` | [screenshots/small/](screenshots/small/) | All six open and work. Create Trip fits on one screen with nothing cut off. Itinerary: long place names wrap correctly; same red tint and time-label issue as on the normal size (B1, B2). Explore, Details, Saved and Cost Summary were captured but not reviewed one by one: please look at them before using them. |
| Large screen: `wm size 1600x2560`, `wm density 320` (800 dp wide) | [screenshots/large/](screenshots/large/) | Nothing is broken, but the layout does not adapt. Explore stays a single column of very tall cards with a bottom bar (no grid, no navigation rail), and Cost Summary rows stretch across the whole width. This is a weak point for "adapts to different screen sizes". |
| Dark mode | [screenshots/dark/](screenshots/dark/) | The theme follows the system (`isSystemInDarkTheme()` in `Theme.kt`). Samsung locks night mode against `adb shell cmd uimode night yes`, so the user switched Dark mode on and off from Quick Settings. Create Trip and Cost Summary were reviewed: readable, same colours and shapes as the light theme. |

Restored afterwards: size 1080x2220 and density 420 (the phone's own values; `wm size reset` would have set 1440x2960 instead), dark mode off, auto-rotate on, demo status bar off, test videos deleted from the phone.

## 5. Bugs and things not tested

### Bugs found

| # | Severity | Screen | Problem | Steps to reproduce |
| --- | --- | --- | --- | --- |
| B1 | Medium (visual) | Daily Itinerary | Every timeline row shows the pink "delete" tint all the time, not only while swiping. In `ItineraryComponents.kt` (lines 83 to 97) the `SwipeToDismissBox` `backgroundContent` is always drawn. | Open any trip. See [07_itinerary_day1](screenshots/07_itinerary_day1.png). |
| B2 | Low (visual) | Daily Itinerary | The time column sits on the left edge of that tint, and the first digit of the end times ("10:00", "11:45") looks partly cut off. Please check this by eye. | Same screen, [small/daily_itinerary](screenshots/small/daily_itinerary.png) |
| B3 | Low | Explore | After a search, "Clear search" brings the full list back but keeps it scrolled to the first search result (AlUla) instead of the top. | Type "Al", type "zzz", tap "Clear search". |
| B4 | Low | Map | Markers are not numbered (only the info window after a tap shows "N. Place"). Close places (1 and 2 on Day 1, 0.3 km) look like one pin. | View map on Day 1. |
| B5 | Low | Map | The map always opens on Day 1, even when another day is selected in the itinerary. | Select Day 2, tap "View map". |
| B6 | Low (visual) | Explore | The bottom bar is see-through, so cards scroll under it; the white heart button of the next card can appear right next to the "Profile" tab. | Scroll Explore so a card's heart reaches the bottom bar. |
| B7 | Low | Daily Itinerary (landscape) | The header, budget bar and buttons take most of the height; only about one place is visible (the list scrolls). | Rotate the phone on the itinerary. |
| B8 | Low | Destination Details | The back arrow is part of the photo and scrolls away; after scrolling down, the only way back is system Back or scrolling up. | Scroll Details down. |
| B9 | Low, seen once | Add Activity sheet | One tap on an add button closed the sheet without adding the place. It did not happen again in 6 more taps. | Not reproducible on demand. |
| B10 | Low (UX) | Login | Validation errors from an earlier empty submit are still shown when you come back from Sign Up. | Empty submit on Login, open Sign Up, tap "Log in". |

Other observations (may be intended): the same restaurant is scheduled on several days (Mama Noura on all 3 days of the generated plan); "N places" on Saved counts different places, not stops (10 places for 11 stops); an empty day still costs SAR 150 for transport; removing a place or an expense has no confirmation or undo.

### Not tested, and why

- Loading and error states (no network, Firebase errors such as a wrong password or an email already in use): these need the network to be off or a failing backend, which was not done on this shared phone. Compose previews cover some states, but **Explore, Destination Details, Create Trip and Daily Itinerary have no `@Preview` at all** (see section 6), so for those four there is no preview evidence either.
- "Change" destination, the start date picker, the days and travelers steppers, "Search places" in the Add Activity sheet, "Delete trip" from the itinerary menu (trip deletion was tested from Saved), swipe-to-remove, and the "Cancel" buttons of the dialogs.
- Build from a clean clone with a commit tag: this folder is not a git repository (no `.git`), so this cannot be checked here.
- The app on the phone was not reinstalled from the new build (team's choice).
- The screen recording is in two files. [travelmate_flow.mp4](travelmate_flow.mp4) (about 134 s): Login, Explore search, Destination Details, Plan a trip, Create plan, Daily Itinerary, Add activity, View map, Cost summary, Edit expenses. [travelmate_flow_part2.mp4](travelmate_flow_part2.mp4): Saved, Profile, Log out. The first single-take attempt was aborted (a Back press left the app), and the end of the main take went wrong (Details had been scrolled, so its back arrow was off screen). The videos were not reviewed frame by frame because no video tool is installed.

## 6. Evidence index (rubric)

| Rubric row | Evidence | Notes for the team |
| --- | --- | --- |
| Folder structure and naming (10) | [folder_tree.txt](folder_tree.txt) (same as the tree in `M3S2_prep_draft.md`), README table | One file per screen: 13 screen files in `ui/screens/<feature>/`, each with its own ViewModel. |
| Repository cleanliness and build (10) | Section 1 (build and 50/50 tests), [unit-tests/index.html](unit-tests/index.html) | **Not a git repository here, so no commit or tag can be checked.** `.gitignore` covers `local.properties`, `build`, `.idea`, `.gradle`, `.DS_Store`, `*.iml`, `CLAUDE.md`. It does **not** cover `.kotlin/` or `.claude/` (both exist in the folder). `docs/m3s2/travelmate_flow.mp4` is 69 MB: better not to commit it (GitHub warns above 50 MB). `app/google-services.json` is committed on purpose (README). One leftover template comment: `res/xml/data_extraction_rules.xml` line 8 `<!-- TODO: Use <include> and <exclude> ...`. No other TODO, commented-out code or unused component was found. |
| Completeness of screens (15) | Section 2, screenshots 01 to 13 | All 13 screens open and their main states work on a real device. |
| Fidelity to the design and style guide (10) | Screenshots 01 to 13, [dark/](screenshots/dark/) | One consistent Material 3 theme in light and dark. The Milestone 2 mockups were not available to compare; the planned differences are listed in the prep draft. |
| Layout quality and code structure (10) | [small/](screenshots/small/), [large/](screenshots/large/), 18 shared components in `ui/components/` (all used) | Weak points: no `@Preview` in `ExploreScreen.kt`, `DestinationDetailsScreen.kt`/`DestinationComponents.kt`, `CreateTripScreen.kt`, `DailyItineraryScreen.kt`/`ItineraryComponents.kt` (the other screens use `@ThemePreviews`, 37 in total); large screens keep the phone layout; all UI text is in Kotlin (`strings.xml` only has the app name). |
| Routes and screen connectivity (10) | Section 3, the two videos | Every screen is reachable; `destinationId` and `tripId` arguments work; Back works everywhere. |
| Route organization (5) | `ui/navigation/Routes.kt` (one `sealed class Screen`), `ui/navigation/TravelMateNavHost.kt` (the only `NavHost`) | Matches the route table in the README and the prep draft. |
| Screen distribution table (15) | Not covered by this report | Team to fill in owners. |
| AI use statement (15) | [AI_USE_NOTE.md](AI_USE_NOTE.md) | Team to fill "what the team checked". |

### Screenshots suggested for the template

Login [01_login_empty_submit_errors](screenshots/01_login_empty_submit_errors.png), Sign Up [02_signup_password_mismatch](screenshots/02_signup_password_mismatch.png), Forgot Password [03_forgot_password_check_email](screenshots/03_forgot_password_check_email.png), Explore [04_explore_list](screenshots/04_explore_list.png), Destination Details [05_details_top](screenshots/05_details_top.png), Create Trip [06_create_trip_prefilled](screenshots/06_create_trip_prefilled.png), Daily Itinerary [07_itinerary_day1](screenshots/07_itinerary_day1.png), Add Activity [08_add_activity_2_added](screenshots/08_add_activity_2_added.png), Map [09_map_day1](screenshots/09_map_day1.png), Trip Cost Summary [10_cost_summary_before](screenshots/10_cost_summary_before.png), Edit Expenses [11_edit_expenses_flights_added](screenshots/11_edit_expenses_flights_added.png), Saved [12_saved_destinations_tab](screenshots/12_saved_destinations_tab.png), Profile [13_profile_counts](screenshots/13_profile_counts.png).
