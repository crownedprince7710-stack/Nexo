# Architecture (planned)
- Desktop UI: web app (React + TypeScript planned; prototype is dependency-free HTML/JS). Runs in the TV receiver's WebView.
- Android companion (Kotlin): host service, file access via Storage Access Framework with user consent, local WebSocket server.
- TV receivers: native shells per platform (Android TV, Tizen, webOS) embedding the desktop UI. Browser app uses each platform's real engine.
- Transport: WebSocket over TLS on the local network; QR code carries device ID, address and one-time pairing secret; mutual authentication after pairing.
- No cloud servers; no data leaves the local network without consent.
- Phones without video output: do not assume wired output; detect capability and explain. TVs that cannot run the receiver need a future HDMI receiver device.
