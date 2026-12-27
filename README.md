# Horizon AI Workstation

Android-first AI workstation, built for use on an Android tablet.

## Current milestone — anonymous cloud AI + Agent with local chat history (0.3.0)

- Native Kotlin Android app, Android 8.0+ (API 26).
- Default cloud model: Kilo Gateway `kilo-auto/free`.
- No API key, account login, model registration, or user-hosted server is configured in the app.
- Agent mode is enabled by default and can be turned off in the chat screen.
- Chat history is saved locally on the device and restored on next launch; a Clear History button removes it after confirmation.
- Local chat history uses app-private storage but is not encrypted. Avoid saving sensitive information.
- Agent tools currently included: public web search (DuckDuckGo HTML), public webpage text extraction, arithmetic calculator, device local time, and browser opening with an explicit approval dialog.
- The model can request tools through Kilo's OpenAI-compatible function/tool-calling API. Tool execution is allow-listed; arbitrary shell commands and arbitrary code execution are not supported.
- Requests run on a background executor; network and HTTP errors are surfaced in the chat.
- GitHub Actions builds debug and unsigned release APK artifacts.

## Cloud model and privacy limitations

Kilo documents anonymous inference for free models, and its live model catalog currently lists `kilo-auto/free` as a no-credit free route that supports tool calls. The actual underlying model is selected/rotated by the provider and can change. Anonymous limits are applied by IP address, so availability may be affected by shared Wi-Fi, mobile network changes, provider policy, traffic, or outages. This is not guaranteed unlimited service.

Kilo's documentation warns that Auto Free may route prompts to upstream providers that log prompts and outputs and use them to improve services. Do not send passwords, verification codes, identity documents, payment information, private files, or confidential content. The app does not embed any secret API key.

## Agent scope and safety

This is an original Android Agent implementation inspired by common assistant workflows; it is **not a complete DSH-GO port or feature-equivalent clone**.

Included now:
- Multi-turn cloud chat with tool-call loop (bounded to five tool rounds per user turn).
- Web search and public webpage reading.
- Calculator and local device time.
- Explicit user approval before launching an external browser URL.

Not included yet:
- Android AccessibilityService screen reading/taps/typing.
- Remote SSH or a local Linux/Ubuntu runtime.
- Third-party plugin marketplace/runtime.
- Voice conversation, image input, file attachment ingestion, or long-running background tasks.
- Persistent encrypted conversation storage or signed production distribution.

Those capabilities require separate implementation, testing, Android permissions, and in some cases upstream license review. No screen automation or external action is silently enabled.

## Build and delivery

GitHub Actions runs on pushes to main and develop branches, pull requests to main, and manual dispatches. Download the generated APK from the workflow run's Artifacts section.

For a local build with Android SDK installed:

    gradle :app:assembleDebug

The release APK is currently unsigned. Installation on a device and real-world Kilo/DuckDuckGo connectivity still need to be tested on the target tablet.

## Security

- Never commit API keys, passwords, signing keystores, or access tokens.
- Public anonymous AI endpoints and search providers may process request data.
- Webpage text is treated as untrusted input.
- Tool execution is allow-listed; opening a browser URL requires explicit approval.
- Sensitive actions such as payments, password entry, and verification-code handling are outside the Agent's allowed tools and require direct user action.

## Licensing

This repository's original code is maintained separately from any upstream DSH Go or plugin code. Any future upstream integration must preserve applicable license notices and comply with the upstream license. Third-party names, logos, and artwork will not be reused without permission.
