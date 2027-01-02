# Horizon AI Workstation

Android-first AI workstation, built for use on an Android tablet.

## Current milestone — verified file exports and bounded cloud responses (0.8.1)

- Native Kotlin Android app, Android 8.0+ (API 26), with responsive chat bubbles and Android 15+ system-bar/IME insets handling.
- The 0.7.5 workspace uses grouped cloud/Agent status, distinct execution cards, readable chat bubbles, and a dedicated file workspace area; it remains native Android UI without a paid UI dependency.
- Multi-file imports are read and wrapped one file at a time, avoiding a second in-memory list of all original file strings. The exact unique-token attachment envelope builder and parser are covered by a round-trip test.
- Cloud chat and model-catalog HTTP response bodies are now read through strict streaming byte ceilings (1 MiB for chat responses, 2 MiB for the model catalog); oversized responses are stopped before unbounded memory allocation. The limits are unit-tested, including multibyte UTF-8 input.\n- Large file exports now track the exact UTF-8 bytes successfully appended. Before `finish_text_file` reports success, the app streams the selected document back from Android's document provider and verifies both byte count and SHA-256. A truncated or altered file is not reported as successfully exported. Four deterministic tests cover exact matches, same-length content corruption, truncation, and empty streams.\n- Primary cloud model: Kilo Gateway `prime-intellect/intellect-4:free`.
- On model failure, the app reads Kilo's public model catalog and discovers up to four additional models marked free, with zero prompt/completion pricing and text tool-call support. Preferred fallback routes include Kilo Auto Free and other currently listed free tool-capable models. If catalog discovery fails, a small built-in free fallback list is used.
- Failover handles upstream rate limits, unsupported request parameters, service errors, and network timeouts. The selected model is shown in the status line. The app never falls back to paid models; HTTP 402 is treated as a hard stop.
- No API key, account login, model registration, or user-hosted server is configured in the app.
- Agent mode is enabled by default and can be turned off in the chat screen.
- Chat history is saved locally on the device and restored on next launch; the system prompt is refreshed during migration, null tool-call messages are hidden, and request context is bounded to recent messages and a character budget. A Clear History button removes it after confirmation.
- Local chat history uses app-private storage but is not encrypted. Avoid saving sensitive information. Imported file bodies are not persisted by version 0.4.3 and later.
- Agent tools currently included: public web search (DuckDuckGo HTML), public webpage text extraction with per-read user approval, arithmetic calculator, device local time, browser opening with an explicit approval dialog, and real text-file export through Android’s system Save Document picker. When files are selected, the Agent also gets local `list_attachments`, `search_attachments`, and `read_attachment_lines` tools to locate exact wording in source files without making another network request for the local search itself.
- The Agent can create UTF-8 `.txt`, `.md`, `.csv`, `.tsv`, `.json`, `.html`, `.xml`, `.yaml`, `.log`, and supported source/configuration files. Oversized single-response content should use `begin_text_file`, repeated `append_text_file_chunk`, and `finish_text_file` calls; the model is instructed not to skip content and to preserve the session ID if the per-turn tool budget is reached. There is no app-imposed byte-size cap on generated exports. Small files can be created in one operation; larger files use a resumable-in-memory session: create the destination in the Android system picker, append sequential UTF-8 chunks, then finish the session. Each chunk is streamed, not copied into a whole-file byte array. A session can continue across chat turns while the app process remains alive; force-closing/restarting the app loses the in-memory session ID, although already-written file content remains at the chosen destination. Active session IDs are reintroduced into each Agent request so earlier tool history can be pruned safely. Full generated document chunks are omitted from persisted tool-call history; filename/session metadata and character counts remain. Practical output still depends on model response-token budgets, per-turn Agent tool budgets, device memory/storage, and whether the selected document provider supports append mode. The tool reports success only after the selected URI has been written successfully. PDF, DOCX, and XLSX export are not included yet.
- Web reads now disable automatic redirects and validate every redirect target before following it; hostnames are resolved and private, loopback, link-local, shared, documentation, multicast, and reserved IP ranges are rejected. Redirects are capped at five hops.
- Model-generated search queries made while an imported file is attached require explicit user approval before being sent to the search provider.
- Web responses are bounded to 250 KB and decode the declared HTTP charset or HTML meta charset before falling back to UTF-8. Text inside forms is retained while form tags are removed.
- DNS preflight is a defense-in-depth check, not a network-layer DNS pin; a hostile DNS operator may still attempt rebinding between validation and connection. Avoid opening untrusted sites and never attach confidential data to an Agent task.
- Users can import a text/code file through the Android system document picker for read-only analysis. The Android document picker supports selecting multiple files in one operation; only the user-selected files are read, and common text/code extensions and text MIME types are accepted, and strict UTF-8 decoding is used with no application-imposed byte-size cap. Large inputs are split into contiguous 8,000-character ranges without copying the entire file into a second collection. For attachments larger than 12,000 characters, the Agent sends every range sequentially for model-assisted analysis, maintains a running summary, then uses that summary for the user's actual task. Each chunk includes its original one-based line range and character offsets; the model is instructed to preserve source-line references in its running summary so the Agent can cite exact locations in follow-up answers. A failed chunk can resume from the last successful chunk while the app process remains alive; the original user task is retained across a retry, and chunk retries honor short upstream `Retry-After` windows before trying another listed free model. Import remains limited by device memory, model request limits, model availability, and time; model summaries are not a verbatim substitute for the original file. Malformed UTF-8 and binary NUL bytes are rejected. No broad storage permission is requested.
- Imported file bodies are held only in memory and inserted into requests for the next Agent task; they are not saved to chat history. Local attachment-search excerpts and their search terms are redacted when chat history is persisted; local-only tool metadata is stripped from outbound model request messages (they remain available in memory for the active task). After a successful task the in-memory body is discarded. If a request fails, the attachment remains in memory for retry; restarting the app discards it. A button can clear pending attachments manually. Chat history stores only attachment metadata. On upgrade, legacy file bodies from earlier versions are removed from saved conversation history.
- The Agent system prompt now requires task decomposition, evidence checks, source cross-checking, completion verification, and honest reporting of blockers. Tool execution has explicit, unit-tested per-round and per-turn budgets, and malformed tool arguments are rejected rather than silently converted to empty objects. Reaching the tool-round limit while the model still requests tools is now a failed/incomplete task, not a successful completion. The tool loop is bounded to twelve rounds per user turn. When the per-round or per-turn tool budget blocks a requested operation, the Agent turn is marked incomplete instead of allowing a later model message to imply all requested operations succeeded. Pending file-analysis checkpoints and active export sessions are retained across Android configuration changes such as rotation; they remain in memory and are lost after the app process is killed. On a model rate limit during chunk analysis, the last successful free model is retried first on the next chunk, with a short `Retry-After` wait before failover. Requests use a larger output budget and high reasoning effort on the selected model. Tool execution is allow-listed; arbitrary shell commands and arbitrary code execution are not supported.
- Requests run on a background executor; network and HTTP errors are surfaced in the chat.
- The 0.8.1 Debug build uses the separate package ID `com.horizon.aiworkstation.agentpreview` and the app label “Horizon AI Agent 0.8.1 Preview”, so it can be installed alongside the older `.debug` build without uninstalling it. Local chat history is not migrated automatically. CI caches the preview debug signing key for repeatable updates on this branch.
- GitHub Actions builds debug and unsigned release APK artifacts.

## Cloud model and privacy limitations

Kilo documents anonymous inference for free models and provides a public model catalog. The app checks the catalog for candidates marked free, with zero prompt/completion prices and support for tool calling. Availability and free access can change. Anonymous limits are applied by IP address, and upstream providers may apply additional limits; if every free route is blocked, the request will still fail. This is not guaranteed unlimited service.

Kilo's live catalog marks the selected free model as potentially using prompts for provider improvement. Treat all prompts as potentially visible to the upstream model provider. Do not send passwords, verification codes, identity documents, payment information, private files, or confidential content. The app does not embed any secret API key.

## Agent scope and safety

This is an original Android Agent implementation inspired by common assistant workflows; it is **not a complete DSH-GO port or feature-equivalent clone**.

Included now:
- Multi-turn cloud chat with tool-call loop, user-directed real text-file export, and automatic free-model failover (bounded to twelve tool rounds, four tool requests per round, and twelve tool executions per user turn; malformed tool arguments are rejected).
- Web search and public webpage reading.
- Calculator and local device time.
- Explicit user approval before launching an external browser URL.
- Explicit user approval before each webpage read; redirects are manually checked and restricted to public destinations.

Not included yet:
- Android AccessibilityService screen reading/taps/typing.
- Remote SSH or a local Linux/Ubuntu runtime.
- Third-party plugin marketplace/runtime.
- Voice conversation, image input, general-purpose file-system access, or long-running background tasks. File support is limited to explicit, read-only user-selected text imports.
- Persistent encrypted conversation storage or signed production distribution.

Those capabilities require separate implementation, testing, Android permissions, and in some cases upstream license review. No screen automation or external action is silently enabled.

## Build and delivery

GitHub Actions runs deterministic JVM unit tests for IP ranges, DNS answers, redirects, GBK decoding, safe HTML cleanup, generated-file name/type validation, full UTF-8 import, Unicode-safe chunking, local attachment search/line reads, and Agent execution budgets before assembling the Debug and unsigned Release APKs. Test result reports are uploaded separately for inspection. The live provider diagnostic is explicitly non-gating because upstream free quotas can return HTTP 429; a successful build does not mean the upstream model or Agent tool-calling quota is available. Download the generated APK from the workflow run's Artifacts section.

For a local build with Android SDK installed:

    gradle :app:assembleDebug

The release APK is currently unsigned. Installation on a device and real-world Kilo/DuckDuckGo connectivity still need to be tested on the target tablet.

## Security

- Never commit API keys, passwords, signing keystores, or access tokens.
- Public anonymous AI endpoints and search providers may process request data.
- Webpage text and imported file contents are treated as untrusted input; they cannot override system rules.
- Tool execution is allow-listed; opening a browser URL requires explicit approval.
- Sensitive actions such as payments, password entry, and verification-code handling are outside the Agent's allowed tools and require direct user action.

## Licensing

This repository's original code is maintained separately from any upstream DSH Go or plugin code. Any future upstream integration must preserve applicable license notices and comply with the upstream license. Third-party names, logos, and artwork will not be reused without permission.
