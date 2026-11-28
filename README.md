# MiraDaily

Daily reward calendar, streaks and milestone integration for the Mira ecosystem.

The sections below cover version-specific downloads, dependencies, commands, permissions and plugin features for the Mira server ecosystem.

## Downloads and compatibility

| Server target | Java | Release artifact | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | No version-named release JAR verified | [Browse 1.18.2 GitHub Actions builds](https://github.com/FiveSOCE/Mira-Daily/actions) |
| **Paper 1.21.11–26.2** | 21 baseline; Paper 26.2 may require Java 25 | No modern release JAR verified | [Browse releases](https://github.com/FiveSOCE/Mira-Daily/releases) |

**Release status:** The direct 1.18.2 download is not currently verified as a published release asset. Check the CI artifact from a successful 1.18.2 run instead of installing a JAR intended for another version. Do not assume successful CI means gameplay support.

[Legacy source](https://github.com/FiveSOCE/Mira-Daily/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Mira-Daily) · [All releases](https://github.com/FiveSOCE/Mira-Daily/releases)

## Download

**Latest compatibility release: v0.1.3**

[**Download MiraDaily-0.1.3.jar**](https://github.com/FiveSOCE/Mira-Daily/releases/download/v0.1.3/MiraDaily-0.1.3.jar)

[View all releases](https://github.com/FiveSOCE/Mira-Daily/releases)

## Requirements / Dependencies

- Paper 1.21.11
- Java 21
- MiraCore 0.2.0 or newer
- PlaceholderAPI optional
- MiraLeaderboards optional for streak/claim ranking mirrors

## How MiraDaily Works

Players open a configurable reward calendar and claim the reward available for the current day. Claims and streak state persist across restarts. Rewards are command-driven, allowing the calendar to grant money, items, crate keys, tags or anything else exposed through server commands.

v0.1.2 makes daily reset behavior timezone-safe with an explicit configurable timezone instead of relying on the host machine timezone. The default is `Australia/Brisbane`. Streak milestones can be configured and are awarded through MiraCore using stable keys such as `miradaily.streak_7`, `miradaily.streak_14` and `miradaily.streak_30`. Claims and administrative state changes are written to the MiraCore audit trail.

The player command surface now matches the documented behavior: `/daily` opens the GUI, `/daily claim` claims directly, and `/daily streak` reports the current streak, best streak, total claims and protection count. Claim history is bounded, configurable streak intervals can award protection charges, reward icons/lore can be previewed in the calendar, and a typed `DailyRewardClaimEvent` exposes reward day, current/best streak, total claims and protection use/earn state.

## Commands

| Command | Permission | What it does |
| --- | --- | --- |
| `/daily` | `miradaily.use` | Opens the daily rewards calendar. |
| `/daily claim` | `miradaily.use` | Claims the currently available daily reward directly. |
| `/daily streak` | `miradaily.use` | Shows the player's current streak and streak protections. |
| `/mdaily protection <player> <amount>` | `miradaily.admin` | Adds/removes streak-protection charges. |
| `/mdaily reset <player>` | `miradaily.admin` | Resets the selected player's daily state. |
| `/mdaily reload` | `miradaily.admin` | Reloads configuration, including the reset timezone. |

## Permissions

| Permission | Default | What it does |
| --- | --- | --- |
| `miradaily.use` | Everyone | Allows normal Daily use. |
| `miradaily.admin` | OP | Allows protection, reset and reload administration. |

## Configuration

Important settings:

- `track-days` - length of the reward calendar.
- `starting-streak-protections` - starting protection charges.
- `timezone` - timezone used to determine a new daily claim day.
- `milestones.enabled` - enables MiraCore streak milestones.
- `milestones.streaks` - streak thresholds to award.
- `streak-protection.award-every` - consecutive-claim interval that awards one protection.
- `claim-history-limit` - maximum persisted per-player claim-history records.
- `leaderboards.*` - board IDs used for current streak, best streak and total claims.
- `rewards.<day>.commands` - command chain for a calendar day.

Absolute player claim state is stored in `plugins/MiraDaily/daily.yml` and survives restart.

## PlaceholderAPI

Player-context placeholders:

- `%miradaily_streak%`
- `%miradaily_best_streak%`
- `%miradaily_total_claims%`
- `%miradaily_protections%`
- `%miradaily_track_day%`
- `%miradaily_next_day%`
- `%miradaily_can_claim%`

Global/reset placeholders:

- `%miradaily_next_reset_seconds%`
- `%miradaily_last_claim_epoch_day%`

## Integration

MiraDaily registers its `MiraDailyApi` through both Bukkit ServicesManager and MiraCore. Integrations can query claim availability, current/best streak, total claims, protections, calendar position, next reward day, last claim, reset time and timezone. When MiraLeaderboards is installed, MiraDaily publishes stable UUID-backed `daily_streak`, `daily_best_streak` and `daily_total_claims` boards.

