# BIGO public integration review

## Selected product behavior

- No BIGO account login, password, OAuth flow, cookies imported from another app, or user credentials.
- Search public BIGO IDs and room/invitation links.
- Display only public profile-page metadata that BIGO actually returns (title, description, preview image, canonical URL).
- Open the official BIGO public page inside the app's read-only WebView so the site's own player can play a public live broadcast when BIGO makes it available to an unauthenticated browser.
- Keep camera, microphone, contacts, location, and storage permissions absent.

## Open-source options checked

### 1. BIGO Open Platform examples: not compatible with the no-login requirement

Repository: https://github.com/yothen/Bigo-Open-Api

The repository documents BIGO OAuth 2.0 and server-side signing. Its user-information API requires a Bearer access token obtained after the BIGO user authorizes the third-party app. BIGO also allocates an AppID/business key. This is not an anonymous public profile or stream API, so it is deliberately not added to this app.

### 2. Streamlink BIGO plugin: not selected for the Android app

Repository: https://github.com/streamlink/streamlink

Streamlink is open source and has a BIGO plugin, but the plugin relies on BIGO's undocumented website/player endpoints and stream-token behavior. These are not a stable public API. In November 2026, Streamlink issue #7198 reported BIGO token requests returning `invalid!` and the plugin failing for all channels at that time: https://github.com/streamlink/streamlink/issues/7198

Embedding that implementation would add a fragile dependency on internal endpoints and could stop working whenever BIGO changes its web player. This app therefore does not extract HLS URLs, reproduce private token/fingerprint logic, decrypt streams, or bypass login/anti-bot checks.

## Implemented approach

1. `BigoPublicResolver` requests the public HTTPS profile page and parses standard Open Graph metadata only.
2. `InAppRoomScreen` loads the resolved BIGO HTTPS page in Android WebView. BIGO's own web player controls whether the public broadcast can play.
3. The app remains read-only: it does not send chat, gifts, reactions, follow actions, or guest-seat requests.
4. If BIGO asks the viewer to log in, blocks playback, or does not expose a public live page, the app must show that limitation rather than fabricate a stream or viewer data.

## Honest capability matrix

| Capability | No-login status |
| --- | --- |
| Public profile title/description/avatar preview | Available when present in the public page metadata |
| Open a public BIGO profile or room page | Available |
| Watch public live video | Conditional on BIGO's public website allowing playback in WebView |
| Hear live audio | Conditional on the same public web player; no separate audio API |
| Live status, viewer count, comments, guest seats | Not guaranteed by public Open Graph metadata; do not invent values |
| Private rooms or login-only broadcasts | Not supported |

## Validation note

The repository can be source-reviewed here, but an Android Gradle build and on-device playback test must still be run in Android Studio/GitHub Actions and on a device. WebView playback can vary by BIGO region, account wall, browser checks, and the broadcast itself.
