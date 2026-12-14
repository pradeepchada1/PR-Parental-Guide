# Architecture

One Android app supports Parent and Participant roles. A participant is an adult (18+) who voluntarily opts in. Role selection is local onboarding and does not grant access to another device.

## Layers
- Presentation: Jetpack Compose screens, navigation, ViewModels, UI state.
- Domain: pairing, consent, sharing-policy, reporting, and restriction use cases.
- Data: Room repositories, encrypted local preferences, remote sync adapters.
- Platform: UsageStatsManager, Android location APIs, CameraX, notifications.
- Sync: WorkManager queue with retry and conflict handling.

## Feature packages
core/common, core/database, core/security, core/permissions, core/sync, and feature packages for onboarding, pairing, consent, parent, participant, appusage, website, installedapps, location, checkin, reports, and restrictions.

## Consent and pairing
1. Participant starts pairing and displays a short-lived QR/pairing code.
2. Parent scans or enters the code.
3. Both devices display identity and requested sharing categories.
4. Participant explicitly approves each category; parent confirms pairing.
5. Store device IDs, selected scopes, timestamp, policy version, and revocation status.
6. Participant can pause or revoke sharing at any time. Revocation stops future uploads and invalidates remote access.

## Data boundaries
- App usage is queried on the participant device only after Android Usage Access is granted.
- Installed-app reporting follows Android package visibility rules and shares only an approved inventory.
- Website reports use supported browser integrations or participant-approved exports. Android apps cannot universally read another browser's private/incognito history.
- Location sharing requires runtime permission and a visible in-app toggle.
- Camera/microphone check-ins are foreground, time-bounded, visible sessions. No background or hidden recording.
- Never collect passwords, keystrokes, private messages, call contents, or unrelated personal content.

## Offline behavior
Room stores local preferences, consent history, and participant-approved activity summaries. WorkManager queues approved sync records while offline. Remote dashboards, remote location updates, and live check-ins require connectivity. UI distinguishes cached data from current data.

## Android enforcement limits
An ordinary app cannot silently block arbitrary apps or websites on a personal Android device. Restrictions must use participant-agreed settings and supported APIs. Strong device-wide enforcement requires appropriately provisioned managed devices and explicit owner authorization.
