# NOVA Launcher Lite — Authentication Setup

This document records the safe implementation requirements for the login providers.

## Current status

- **Local profile:** Implemented in `index.html`. The player name is stored in browser `localStorage`. This is a local display profile only; it does not authenticate a Minecraft account or grant access to online-mode servers.
- **Microsoft:** UI placeholder only. No OAuth flow is connected.
- **Ely.by:** UI placeholder only. No OAuth flow is connected.
- **Minecraft Java launch:** Not implemented. The current repository page is a web UI, not an Android launcher/runtime.

## Microsoft sign-in

For a browser-based single-page app, use Microsoft identity platform's **OAuth 2.0 authorization-code flow with PKCE** and OpenID Connect. Prefer Microsoft's supported MSAL library rather than hand-writing the protocol.

Before enabling the button:
1. Register a Microsoft identity platform application.
2. Configure the correct platform type and exact redirect URI for the deployed app.
3. Use the public-client / SPA configuration appropriate to the eventual app packaging.
4. Validate the returned state and nonce through the authentication library.
5. Never put a client secret in browser JavaScript, HTML, or this repository.

Official guidance:
- https://learn.microsoft.com/en-in/entra/identity-platform/v2-oauth2-auth-code-flow
- https://learn.microsoft.com/en-in/entra/msal/msal-authentication-flows

## Ely.by sign-in

Ely.by documents an OAuth 2.0 authorization-code flow. Its documented token exchange requires a `client_secret`, so the exchange must be performed by a trusted backend service; do not expose that secret in a static web page or commit it to Git.

Before enabling the button:
1. Register the application with Ely.by and set an exact HTTPS redirect URI.
2. Request only the scopes the launcher actually needs.
3. Generate and verify a cryptographically random `state` value.
4. Send the authorization code to a trusted backend for token exchange.
5. Keep the client secret and tokens out of source control and browser-visible logs.
6. Validate the account response before showing the signed-in state.

Official guidance:
- https://docs.ely.by/en/oauth.html
- https://account.ely.by/dev

## Important implementation boundary

Do not label a profile as Microsoft/Ely.by authenticated until the provider flow has completed and the account has been validated. Do not store provider credentials or long-lived tokens in plain `localStorage`.

A real Android Java launcher will also need a native Android application layer, a compatible Java runtime, game/library downloads, version metadata handling, and secure account-token storage. A static HTML page alone cannot launch Minecraft Java.
