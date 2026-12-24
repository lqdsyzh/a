# Horizon AI Workstation

An Android-first AI workstation project, developed with a tablet-friendly workflow.

## Current status

**Milestone 0 — Android build scaffold**

- Native Kotlin Android application shell.
- Minimum Android version: Android 8.0 (API 26).
- Compile / target SDK: 35.
- Java 17, Kotlin 2.0.21, Android Gradle Plugin 8.7.3.
- GitHub Actions builds debug and unsigned release APK artifacts.
- No API keys, signing keys, or private credentials are stored in this repository.

The current APK is only a buildable UI scaffold. It is **not yet a functioning multi-model AI client**.

## Planned milestones

1. Stabilize the Android shell and build pipeline.
2. Add secure, user-managed model-provider configuration.
3. Add model routing and conversation history.
4. Add optional local inference sized for devices with 6 GB RAM.
5. Add web search, file tools, and approval-based agent actions.
6. Evaluate DSH Go runtime integration and compatible plugin import.
7. Test on the target Xiaomi tablet and produce a signed release APK.

## Build

GitHub Actions runs on pushes to main and develop branches, pull requests to main, and manual dispatches. Download the generated APK from the workflow run's Artifacts section.

For a local build with Android SDK installed:

    gradle :app:assembleDebug

## Security

- Never commit API keys, passwords, signing keystores, or access tokens.
- Tool execution must be explicit and auditable.
- Sensitive actions such as payments, password entry, and verification-code handling require direct user confirmation.
- Do not fabricate tool results or bypass host security controls.

## Licensing

This repository's original code is maintained separately from any upstream DSH Go or plugin code. Any future upstream integration must preserve the applicable license notices and comply with the upstream license. Third-party names, logos, and artwork will not be reused without permission.

CI workflow uses explicit Android SDK packages to avoid the deprecated `tools` package.
