# Security & Privacy Policy

## Offline-First Privacy Posture
- **No Network Data Collection:** Physics Practical operates completely offline. Student names, exam metadata, and practical marks remain exclusively in the device's local Room SQLite database.
- **Zero Sensitive Permissions:** The application does not request internet, storage, location, camera, or microphone permissions. Exported A4 PDFs are shared exclusively via Android's scoped `FileProvider`.
- **APK Verification:** Every GitHub Release includes a `SHA256SUMS.txt` file so users can verify the integrity of downloaded APKs before installation.

## Reporting a Vulnerability
If you discover a security issue or privacy concern, please **do not** open a public issue with sensitive details. Instead, use GitHub's private **Security Advisories** feature under the repository's **Security** tab to report it privately so it can be resolved promptly.
