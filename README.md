# Horizon AI Workstation

An Android-first AI workstation project, developed with a tablet-friendly workflow.

## Current status

**Milestone 1 — Anonymous public-cloud chat integration**

- Native Kotlin Android application, minimum Android 8.0 (API 26).
- Includes a working chat UI wired to the Pollinations Classic text endpoint at `https://text.pollinations.ai/openai`.
- Uses the currently listed anonymous model alias `openai-fast`; no API key, account sign-in, or user-hosted server is configured in the app.
- Network calls run off the UI thread and report HTTP/network failures in the chat.
- GitHub Actions builds debug and unsigned release APK artifacts.
- No API keys, signing keys, or private credentials are stored in this repository.

## Important service limitations

This is a third-party public service, not a model running on the device. Anonymous access is subject to the provider's availability, acceptable-use rules, rate limits, model changes, and possible service shutdown. It is not guaranteed unlimited or permanently free. The newer Pollinations generation API uses authentication; this app deliberately targets the separately documented Classic text endpoint. The app does not promise that this endpoint will always remain available.

Do not send passwords, verification codes, payment details, private documents, or other sensitive information to a public anonymous endpoint.

## Planned milestones

1. Stabilize the Android shell and build pipeline.
2. Add clear provider status, retry handling, and model selection where supported.
3. Add local conversation history with user-controlled deletion.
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
- Public anonymous services may process prompts on third-party infrastructure.
- Tool execution must be explicit and auditable.
- Sensitive actions such as payments, password entry, and verification-code handling require direct user confirmation.
- Do not fabricate tool results or bypass host security controls.

## Licensing

This repository's original code is maintained separately from any upstream DSH Go or plugin code. Any future upstream integration must preserve the applicable license notices and comply with the upstream license. Third-party names, logos, and artwork will not be reused without permission.

CI workflow uses explicit Android SDK packages to avoid the deprecated `tools` package.
