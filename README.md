# AmneziaWG Android

**AmneziaWG Android** is an Android VPN client based on the upstream [AmneziaWG Android](https://github.com/amnezia-vpn/amneziawg-android) project. It uses the actual AmneziaWG tunnel implementation rather than a mock VPN engine.

## Features

- AmneziaWG userspace tunnel engine.
- Import and manage `.conf` VPN profiles.
- IPv4 and IPv6 routing, according to the imported configuration and server support.
- Android `VpnService` integration.
- Android Always-on VPN and **Block connections without VPN** support through system VPN settings, where supported by the device.
- QR-code import and tunnel status, inherited from upstream.
- Automatic reconnection attempt for active tunnels after network changes and device unlock, to recover from stalled traffic after Android Doze (device-specific behavior still requires testing).
- Automated debug and signed test-release APK builds with GitHub Actions.

## Download an APK

1. Open the [Actions page](https://github.com/bieskholodov/amneziawg-android/actions/workflows/android-apk.yml).
2. Select a successful **Build Android APK** run.
3. Download the `amneziawg-android-debug-apk` artifact and extract the ZIP.
4. Install the APK on your Android device. You may need to allow installation from your chosen file manager.

The debug APK is for testing. It is not a Play Store release and is not signed with a project-owned release key.

## Build from source

Requirements: Git, JDK 17, Android SDK/NDK components downloaded by Gradle, and network access.

Clone the repository including its submodules:

```sh
git clone --recurse-submodules https://github.com/bieskholodov/amneziawg-android.git
cd amneziawg-android
chmod +x gradlew
./gradlew assembleDebug
```

The APK is generated at:

```
ui/build/outputs/apk/debug/ui-debug.apk
```

For a release build, run `./gradlew assembleRelease`. Distribution-quality release signing requires a private signing key; never commit keystores or passwords to the repository.

## Connection recovery after sleep

The app listens for network changes and device unlock events. When the phone is unlocked and a network is available, it attempts to reconnect active tunnels to help recover from cases where Android still shows the VPN as connected but traffic has stalled after sleep/Doze. This is a recovery attempt, not a guarantee: behavior depends on Android version, device power-management policies, VPN backend, and server availability. Please test on your device.

## IPv4, IPv6, and Kill Switch

**Kill Switch is opt-in and disabled by default.** The app must not silently turn on Android lockdown settings. To enable leak protection, open Android **Settings → Network & Internet → VPN → AmneziaWG Android** and enable **Always-on VPN** and, if available, **Block connections without VPN**. The exact menu names vary by Android vendor and version. These are Android system controls, not a custom firewall implemented by this project; the user must enable them explicitly in Android settings.

IPv4 and IPv6 behavior depends on the imported profile (especially `AllowedIPs`), Android routing, and whether the VPN server has working IPv6 connectivity. Test lockdown on your device before relying on it; emergency access to local networks or captive portals may be affected.

A VPN app cannot guarantee that every device manufacturer implements lockdown behavior identically. Verify that traffic stops when the tunnel is disconnected and that both IPv4 and IPv6 are handled as expected.

## Security notes

- Treat `.conf` files as secrets; they can contain private keys.
- Do not post configurations, private keys, or sensitive logs in public issues.
- Only import configurations from sources you trust.

## Upstream and licensing

This repository is based on [amnezia-vpn/amneziawg-android](https://github.com/amnezia-vpn/amneziawg-android) and retains the upstream tunnel implementation and project structure. See [COPYING](COPYING) and the upstream repository for licensing and attribution details. Keep applicable upstream notices when modifying or redistributing the application.
