# Changelog

## [Unreleased]

## [0.4.0] - 2026-12-18

- Browsers: send events and pageviews from Kotlin/Wasm web apps, such as Compose Multiplatform ones. The dashboard shows the visitor's browser, as for any website, and time on page pauses while the tab is hidden

## [0.3.0] - 2026-12-18

- Android: send events and pageviews from apps that run on Android 5.0 and newer. Time on page counts only while your app is on screen, and the dashboard tells phones from tablets but never sees the device's model
- Window size: events and pageviews now carry the size of your app's window, besides the screen's, on desktop and Android

## [0.2.0] - 2026-11-07

- **Breaking:** Device settings: the `device` option is gone. Events always carry the computer's timezone, language and screen size, as the browser script does
- **Breaking:** User agent: the dashboard now shows your app as the browser and the operating system it ran on. The user agent is always built from `appName`, `appVersion` and the computer, and `userAgent` can no longer be passed
- **Breaking:** Starting: `SimpleAnalytics()` now only holds your settings and does nothing by itself. Call `start()` for a session that records and sends, and `stop()` to end it. `stop()` doesn't wait for events to be sent; call `flush()` when you need to wait
- Quitting: events recorded right before the app quits, and its last screen's time on view, are sent as it quits, waiting up to 2 seconds
- Time on page: see how long each screen stays on view. Time while all the app's windows are minimised or closed doesn't count. Pass `pings` to keep a lower bound if the app is killed
- Queue storage: keep unsent events anywhere, such as in your app's database, by passing your own `QueueStorage`
- Kotlin Multiplatform: add the library to the common code of Multiplatform projects that target the JVM

## [0.1.0] - 2026-11-06

- First release: send events and pageviews from Kotlin apps to Simple Analytics, with no cookies or user identifiers. Events recorded offline are sent once the app is back online.

