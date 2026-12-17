# Changelog

## 7.6.2 (MicroG Lite 7 initial)

Base: MicroG-RE `7.6.2`.

### Added

- Core-only build for MicroG Lite 7: only login/auth, account management, GCM push, FIDO/SafetyNet, IID, GMS compliance, Conscrypt provider, and basic settings are built.
- FIDO/passkey support: full `FidoHandler`, FIDO modules (`play-services-fido`, `play-services-fido:core`, `play-services-safetynet`), manifest permissions/components, and translucent themes.
- Restored upstream auth screens and classes (`LoginActivity`, `AuthSignInActivity`, `AssistedSignInActivity`, `SignInCredential`, `BeginSignInRequest`).
- Functional `AccountActionActivity` with plain Android UI (no Compose).
- GCM pieces restored: `UnregisterReceiver` and `GoogleHttpService` service entry.
- Auth service actions added to `DummyService`; auth/FIDO permissions added to the manifest (`auth.api.phone.permission.SEND`, `GOOGLE_ACCOUNT_CHANGE`, `QUERY_ALL_PACKAGES`).
- `scripts/audit_apk.py` static APK audit (package, version, ABIs, dex strings/classes, manifest components, signature).
- Public `NOTICE` with MicroG-RE and microG GmsCore attribution.

### Fixed

- Restored upstream 7.6.2 `ask_permission` layouts and drawables so the permission/consent screen does not crash during sign-in.
- Login: hardened `LoginActivity` cookie/token parsing (values containing `=`), moved WebView/JSBridge and finish actions to the UI thread, and guarded empty auth responses and missing account email.
- Auth/account services: guarded null extras, account, scope, and features in `TokenActivity`, `AuthManagerServiceImpl`, `AccountAuthenticator`, `AccountContentProvider`, and `FidoHandler`; skipped malformed lines in `HttpFormClient`/`AuthResponse` parsing; defaulted `getAccounts` account type when omitted.
- Check-in: `CheckinService` accepts both package-scoped and legacy `com.google.android.gms.checkin.BIND_TO_SERVICE` bind actions; manifest declares both.
- GCM: send required `X-subtype` fallback during `/c2dm/register3`, accept only String extra params, fix check-in freshness check, guard null receiver extras, return after closing on negative heartbeat, and remove obsolete overlay-permission gate from `Confirm new apps` advanced setting.
- IID: implemented `InstanceID.requestToken` instead of throwing `UnsupportedOperationException`.
- FIDO: request legacy Bluetooth/location permissions on Android 11 and older and modern Bluetooth permissions on Android 12+, add `BLUETOOTH_SCAN` with `neverForLocation` and location permissions capped at API 30, and handle invalid hybrid URLs without crashing.
- Theme fix: `colorSettingsPage` and `colorSettingsCard` added to all six `AppTheme.Base` variants.

### Changed

- Core-only module selection in `settings.gradle` and `includeProjects` in root `build.gradle`.
- Non-core feature code removed from `play-services-core` and `play-services-api`; non-core module directories removed from the tree.
- `minSdk` 24, `targetSdk` 29, release signing from local `keystore.properties`, `localeFilters` limited to `en` and `in`.
- Compose plugin removed from the core build.
- App name/branding set to MicroG Lite.
- DroidGuard replaced by core-only fallback that calls `window.setDgResult('null')`.
- Removed unused upstream build and release files: `Android.mk`, `jitpack.yml`, maps-only `artwork/`, and the `huawei` product flavor.
- Removed Git-derived version logic from root `build.gradle`; builds no longer depend on Git tags.

### Repository

- Removed upstream Morphe release, dev, back-merge, PR, Crowdin, and dependency-submission automation, plus stale release metadata.
- Updated issue templates and Dependabot target to `main`.
- `.gitignore` excludes local secrets and artifacts (`keystore/`, `keystore.properties`, `*.jks`, `*.keystore`, `dist/`, `CLAUDE.md`).
- Added `scripts/build_release.sh`: builds universal and arm64-v8a APKs, runs the APK audit, and writes `dist/SHA256SUMS.txt`.
- `.github/workflows/build.yml` is a manual workflow with actions pinned to full commit SHAs and no required secrets.
