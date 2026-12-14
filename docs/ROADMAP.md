# Development roadmap

## Phase 1 — Foundation
- [x] Android Gradle project and application ID
- [x] Compose starter UI with Parent and Participant roles
- [x] Privacy-first product boundaries
- [ ] Navigation, ViewModels, and local Room database

## Phase 2 — Pairing and consent
- [ ] Secure account/device identity
- [ ] QR pairing with short-lived codes
- [ ] Approval on both devices
- [ ] Per-category consent, pause, revoke, and delete controls

## Phase 3 — App usage and inventory
- [ ] Usage Access explanation and Settings handoff
- [ ] Daily app usage and screen-time summaries
- [ ] Participant-approved installed-app inventory
- [ ] Local reports and offline persistence

## Phase 4 — Website safety
- [ ] Supported browser integration
- [ ] Participant-approved domain reports
- [ ] Website category rules and transparent controls
- [ ] Document browser/private-mode limitations

## Phase 5 — Location sharing
- [ ] Runtime permission flow
- [ ] Visible sharing state and pause control
- [ ] Time-limited location history and deletion
- [ ] Offline cache labels

## Phase 6 — Check-ins
- [ ] Participant-initiated check-in requests
- [ ] CameraX foreground preview
- [ ] WebRTC session with visible indicators and end control
- [ ] No background capture

## Phase 7 — Reports and agreed restrictions
- [ ] Daily digest
- [ ] Participant review of report contents
- [ ] Mutually agreed app/site rules
- [ ] Managed-device option only where legitimately provisioned

## Phase 8 — Release readiness
- [ ] Security and privacy review
- [ ] Samsung device testing
- [ ] Permission-denial and offline testing
- [ ] Signed release configuration
- [ ] Play Store disclosures and policy review

CI currently builds a debug APK and unsigned release AAB. Configure signing secrets only after creating and securely backing up a release keystore.
