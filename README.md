# PHANTOM VAULT — Auto-Pull Test

A small two-phone browser experiment.

## What it does
- Phone A opens the page as the receiver and creates an invite link.
- Phone B opens that invite link.
- Phone B chooses a file once; transfer begins automatically (there is no separate Send button).
- Phone A receives the file and calculates its SHA-256 hash.

## Important limits
- This is a browser prototype, not a native Android app.
- Android/browser security does not allow this page to silently scan the gallery or read all phone storage. The user must explicitly choose a file.
- The page uses PeerJS 1.5.4 from unpkg and PeerJS's public signaling service. Internet access is required for signaling.
- WebRTC may fail on some networks without TURN support.
- Keep both pages open during transfer. This prototype has not been validated as a secure vault and should only be used with non-sensitive test files.
- It does not bypass Android permissions or grant itself background access.

## Publish with GitHub Pages
In the repository, open Settings → Pages. Under Build and deployment, choose Deploy from a branch, select main and / (root), then Save. Wait for GitHub Pages to publish the site. The expected project URL is:

`https://msett1523-tech.github.io/-phantom-vault/`

Only use the URL after GitHub Pages shows that the site is published.