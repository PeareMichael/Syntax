# SYNTAX development Android signing certificate metadata

**Purpose:** Development-only APK signing identity; not a production/personal-use release key.
**Keystore format:** PKCS12.
**Alias:** `syntax-dev-apk`
**Certificate subject:** `CN=SYNTAX Development, OU=Development, O=SYNTAX, C=GB`
**Public certificate SHA-256 fingerprint:** `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`
**Public key:** RSA 3072-bit.

The keystore and passwords are not stored in this repository. GitHub Actions development-secret provisioning was validated by workflow run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730): the required secrets were present and passed the workflow's format and private-key checks. That validation did not compare this Android certificate fingerprint with the keystore certificate, and it did not build or sign an APK.
