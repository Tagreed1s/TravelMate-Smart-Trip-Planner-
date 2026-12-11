# Build and test fixes (final milestone)

Fixes made by Claude Code on 2026-12-09 so the final code builds and its tests pass.
Each fix is the smallest change that keeps the intended behaviour. No feature, public class or screen was renamed or redesigned.

| # | File | Error | Fix |
| --- | --- | --- | --- |
| 1 | `app/src/debug/java/com/travelmate/ui/preview/ScreenPreviews.kt` (4 Explore previews, lines 54, 68, 82, 96) | Compile error: `Argument type mismatch: actual type is 'LazyListState', but 'LazyGridState' was expected.` Explore became a grid (`LazyVerticalGrid`), but its previews still passed a list state. | Import `androidx.compose.foundation.lazy.grid.rememberLazyGridState` instead of `rememberLazyListState`, and pass `rememberLazyGridState()` in the 4 Explore previews. Debug source set only. |
| 3 | `app/src/main/java/com/travelmate/ui/screens/destination/DestinationDetailsScreen.kt` (`DestinationDetailsContent`) | Bug found on the device (N1 in the test report): after scrolling Destination Details, the page text ran under the transparent status bar and overlapped the clock and status icons (the gallery is edge-to-edge, and B8 pinned the Back button but nothing protected the status bar). | Hoisted the scroll state (`val scrollState = rememberScrollState()`) and, only while the page is scrolled (`derivedStateOf { scrollState.value > 0 }`), draw a `Box` with the height of `WindowInsets.statusBars` and the theme's `bgTop` colour behind the status bar. At the top of the page the photo still runs under the status bar as before. Rebuilt, 56/56 tests pass, checked on the phone (`05_details_scrolled_back_visible.png`). |
| 2 | `app/src/main/java/com/travelmate/ui/screens/auth/AuthValidation.kt` | The 3 new `LoginViewModelTest` tests failed with `NullPointerException: ... because "android.util.Patterns.EMAIL_ADDRESS" is null`. `Patterns` is part of the Android framework, which is only stubbed in JVM unit tests, so the cause was the app code, not the tests. | Replaced `Patterns.EMAIL_ADDRESS` with a Kotlin `Regex` that has the same pattern as Android's `EMAIL_ADDRESS`, so the app accepts and rejects exactly the same emails. |

Not changed:

- KSP 2.3.4 and Room 2.8.4 resolved and worked with Kotlin 2.4.21 and AGP 9.5.0-alpha08; no version change was needed.
- Compiler warnings (8 "Unnecessary safe call on a non-null receiver of type 'UiText'" and 1 "Expression is unused" for the explicit `Unit` at the end of `FirebaseSync.syncSignedIn`) do not change behaviour and were left as they are.
- Lint: 0 errors, 21 warnings. None is a real issue in `src/main`: 12 are newer-version notices, 4 `PluralsCandidate` are ranges or counts that read correctly ("1 to 10 days", "At least 6 characters", "2 added"), 3 `ConfigurationScreenWidthHeight` and 1 `LocalContextResourcesRead` are API-style suggestions, 1 `ObsoleteSdkInt` is a leftover resource folder qualifier.
