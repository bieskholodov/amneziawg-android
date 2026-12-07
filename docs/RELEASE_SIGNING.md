# Signing Android releases

The release workflow uses one permanent Android signing key. Keep the keystore and passwords backed up securely; every update distributed under the same application ID must use the same signing identity.

## 1. Generate the keystore locally

Run on a trusted computer with Java 17 or newer. Do not commit the keystore or put passwords in source control.

```bash
umask 077
keytool -genkeypair -v \
  -keystore vpn-amnezia-wg-release.jks \
  -storetype JKS \
  -alias vpn-amnezia-wg \
  -keyalg RSA -keysize 2048 -validity 10000
```

Choose strong passwords when prompted and store them in a password manager. Make at least one encrypted backup of the `.jks` file.

## 2. Encode the keystore

Linux:

```bash
base64 -w 0 vpn-amnezia-wg-release.jks > keystore.base64.txt
```

macOS:

```bash
base64 < vpn-amnezia-wg-release.jks | tr -d '\\n' > keystore.base64.txt
```

## 3. Add GitHub Actions secrets

Open **Settings → Secrets and variables → Actions → New repository secret** in this repository and add:

- `RELEASE_KEYSTORE_BASE64`: the complete one-line contents of `keystore.base64.txt`
- `RELEASE_KEYSTORE_PASSWORD`: the keystore password
- `RELEASE_KEY_ALIAS`: `vpn-amnezia-wg`
- `RELEASE_KEY_PASSWORD`: the key password (same as keystore password if you chose the same one)

Do not paste the keystore, base64 data, or passwords into issues, pull requests, or chat. After verifying the secrets are saved, securely delete the temporary base64 text file.

## 4. Publish a release

After the release workflow has been merged to the default branch and the catalog metadata/build has been reviewed, create a version tag such as `v3.1.5`. The workflow builds `:ui:assembleRelease`, verifies the APK signature, and attaches the APK to the GitHub Release.

Do not create a public release until the package ID, version code, version name, icon, screenshots, license notices, and installation/upgrade behavior have been checked. Never generate a new signing key for a later update.
