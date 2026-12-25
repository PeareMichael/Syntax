# SYNTAX — Development Signing Keys and GitHub Actions

**Status:** Consolidated index; 25 December 2026.

This file is retained as a compatibility pointer to the canonical development-identity record. Its earlier detailed provisioning checklist is historical and is not the current status source.

Use [Development Signing and Actions Secrets](../DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md) for:
- The approved separation between the Android development APK identity and development Ed25519 publisher identity.
- The exact required Actions secret names (never the values).
- The successful read-only verification evidence.
- The current status and remaining approval boundaries.

**Current verified state:** Development identities were validated by Actions run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), exact commit `a2048666622faca350bfbce7822745f835f12553`, job `159760552258`, success. Do not ask the owner to recreate or re-enter these development secrets.

That verification did not sign or build an APK, create a production/release key, enroll a production plugin publisher, publish a release or authorize any signing operation.

Do not duplicate provisioning instructions, record secret values, or maintain a second checklist here. Update the canonical development-signing record if the status changes.
