# MicroG Lite

MicroG Lite is an independent, lightweight fork of [MicroG-RE](https://github.com/MorpheApp/MicroG-RE), which is based on [microG GmsCore](https://github.com/microg/GmsCore). It is a minimal **core-only** implementation of Google Play Services, focused on Google account sign-in and authentication (for example, YouTube ReVanced login), account management, and Google Cloud Messaging (GCM) push notifications.

## Features

- Google account sign-in
- Account manager and account settings
- OAuth token services
- Device check-in and device registration
- Google Cloud Messaging (GCM) push notifications
- FIDO / passkey sign-in
- Basic settings, self-check, and account action screens

MicroG Lite is intentionally small. These features are not part of this fork:

- Ads, Cast, Wear, Games, Wallet, Pay, Maps, Location, Places, Panorama
- Phenotype, Cronet, Recaptcha, TapAndPay, Thread Network, Nearby, ML Kit, Vision
- DroidGuard, Identity Credentials, Work Account, Blockstore, OSS Licenses
- Play Store / Vending app, Firebase modules, fake-signature

DroidGuard is replaced by a core-only fallback that returns a `null` result to the sign-in page, the same result upstream returns when DroidGuard is unavailable.

## Requirements

- Android 7.0 (API 24) or newer
- A ROM or patcher that allows signature spoofing, or the matching Morphe / ReVanced patches

## Downloads

Download the latest APK from [GitHub Releases](https://github.com/itsanewdawnnn/MicroG-Lite/releases).

| Variant | Description |
| --- | --- |
| `universal` | Contains `armeabi-v7a`, `arm64-v8a`, `x86`, and `x86_64`. Use this if you are unsure which variant fits your device. |
| `arm64-v8a` | For devices with a 64-bit ARM userspace. Smaller file size. |

## Credits

MicroG Lite is built on the work of the [MorpheApp MicroG-RE project](https://github.com/MorpheApp/MicroG-RE), which is based on the [microG Project](https://github.com/microg/GmsCore). See the `LICENSE` and `NOTICE` files for licensing and attribution details.

MicroG Lite is an independent project. It is not affiliated with, endorsed by, or sponsored by Google, MorpheApp, or the microG Project.

## License

Licensed under the Apache License, Version 2.0. See the `LICENSE` file for the full license text.
