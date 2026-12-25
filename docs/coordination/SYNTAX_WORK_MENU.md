# SYNTAX Work Menu

**Status:** Permanently approved menu specification.
**Authority:** This file records the approved SYNTAX Work Menu. Preserve all nine buttons and their order unless the user explicitly requests a change.

## Button order

1. CONTINUE SYNTAX
2. RECOMMENDED NEXT STEP
3. UPDATE
4. REVIEW & IMPROVE
5. IMPLEMENT RECOMMENDATIONS
6. OPTIMISE & CLEAN
7. RECOVER LAST CHAT
8. PROGRESS
9. DEVICE 2 CHECK & RECALIBRATE

## Behaviour

- Show the Work Menu whenever the SYNTAX workflow needs user input, a decision, clarification or approval.
- Keep the nine existing buttons and their order. Do not silently remove, rename, reorder or replace a button.
- CONTINUE SYNTAX continues the currently authorised active SYNTAX goal.
- RECOMMENDED NEXT STEP selects and explains the best next action.
- UPDATE reports the latest verified project state.
- REVIEW & IMPROVE produces prioritised recommendations; it does not silently implement them.
- IMPLEMENT RECOMMENDATIONS implements recommendations that are already approved and within existing approval boundaries.
- OPTIMISE & CLEAN performs safe, bounded improvements within existing approval boundaries.
- RECOVER LAST CHAT restores the latest relevant SYNTAX project context.
- PROGRESS reports evidence-backed progress, including actual GitHub Actions/build-step results where applicable. Never infer completion from plans or code presence.
- DEVICE 2 CHECK & RECALIBRATE checks the Device 2 repository and setup against the approved two-device coordination plan, identifies drift, and may correct safe documentation/configuration drift within existing permissions. It does not silently start Device 2 implementation or change the active SYNTAX goal.

## Development notification

Explicitly notify the user when Device 2 transitions from setup/readiness into its first actual implementation change, so the user can inspect the start of development. Do not describe planning, inspection or setup as implementation.

## Governance

All existing approval boundaries remain in force. This menu does not authorise merges to main/shared/protected branches, APK builds, signing, installation/testing on Android devices or emulators, public release, publishing, deployment, spending, credential-sensitive access or irreversible external actions.
