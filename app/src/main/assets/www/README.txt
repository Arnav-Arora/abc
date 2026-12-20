STUDYHQ – INSTALLABLE TABLET APP (PWA)
======================================

What this is
------------
STUDYHQ is now packaged as a Progressive Web App (PWA). On a supported tablet,
it can be added to the Home Screen and opened in its own app window. The app
shell and icons are cached so the previously opened app can work offline.

Files to publish together
-------------------------
- index.html
- manifest.webmanifest
- sw.js
- icons/ (all four PNG icons)

IMPORTANT: HTTPS HOSTING IS REQUIRED
------------------------------------
A PWA cannot be installed from a local file:// link or directly from a ZIP.
Publish the whole STUDYHQ folder to a website with an HTTPS address. Keep the
folder structure unchanged. The install button inside STUDYHQ explains the
steps for the device being used.

Install on an Android tablet
----------------------------
1. Publish STUDYHQ at its HTTPS web address and open that address in Chrome.
2. Tap the STUDYHQ "Install app" button (or Chrome's three-dot menu).
3. Choose "Install app" or "Add to Home screen" and confirm.
4. Open STUDYHQ from the new Home Screen icon.

Install on an iPad
------------------
1. Publish STUDYHQ at its HTTPS web address and open it in Safari.
2. Tap the Share icon.
3. Choose "Add to Home Screen".
4. If offered, enable "Open as Web App", then tap "Add".
5. Open STUDYHQ using the new Home Screen icon.

Install on other supported tablets
----------------------------------
Open the HTTPS address in a browser that supports web app installation and use
its menu item "Install app" or "Add to Home screen".

Offline use and saving progress
-------------------------------
- Open the hosted app online at least once so the service worker can cache it.
- After that, the app shell can open offline on that device.
- Checklist progress is saved in browser storage on that device. It does not
  automatically sync between a tablet and another computer or tablet.
- Before moving from the earlier downloaded HTML version, use "Save backup"
  in that version. Then open the installed/hosted STUDYHQ and use "Restore" to
  import that JSON backup. Browser storage from a file:// page does not move
  automatically to the hosted HTTPS website.
- Keep using Save backup periodically as an extra safety copy.

Publishing
----------
Upload the complete contents of this folder to any static web host that serves
files over HTTPS (for example, a static site host or a configured web root on
PythonAnywhere). The app must be served from the same folder as manifest.webmanifest
and sw.js so their relative paths and service-worker scope work correctly.

After publishing an update
--------------------------
The service worker uses cache version "studyhq-shell-v1". If you make a change
that should force all installed copies to replace their cached app shell, change
the CACHE_NAME in sw.js (for example to studyhq-shell-v2) before publishing.
