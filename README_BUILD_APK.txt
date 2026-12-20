STUDYHQ ANDROID APK PROJECT
===========================

WHAT THIS PACKAGE IS
--------------------
This is a native Android application wrapper around the current STUDYHQ Class 10
study planner. The study schedule, checklist, chapter overview and icons are
bundled inside the app, so the core app works offline after installation.

It is an Android Studio project, not a prebuilt APK. This environment does not
have the Android SDK / Android build-tools installed, so it cannot compile and
sign the APK here. Build the APK using Android Studio on a Windows, macOS or
Linux computer by following the steps below.

BUILD A WHATSAPP-SHAREABLE APK
-----------------------------
1. Install Android Studio on a computer.
2. Open Android Studio and choose File > Open.
3. Select this folder (the folder containing settings.gradle and build.gradle).
4. If Android Studio asks to install missing components, install Android SDK
   Platform 35 and Android SDK Build-Tools 35.x.
5. Allow Gradle Sync to finish. On first build, Android Studio downloads the
   Android Gradle Plugin and AndroidX WebKit dependency from Google's/Maven's
   repositories. Internet is needed for this one-time build setup.
6. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).
7. When the build completes, choose 'locate' in the notification. The APK is at:

   app/build/outputs/apk/debug/app-debug.apk

8. Send app-debug.apk to the tablet in WhatsApp using the Document attachment
   option. Download it on the tablet and tap it to install.

The debug APK produced by Android Studio is signed with the local debug key and
can be installed directly for personal/sideload use. It is not a Play Store
release. Keep the same signing key if you later want to update the installed
app without uninstalling it.

INSTALL ON THE ANDROID TABLET
-----------------------------
1. Download the APK from the WhatsApp chat.
2. Open it from Downloads / Files.
3. If Android asks, allow 'Install unknown apps' for WhatsApp or the Files app.
4. Return to the APK and tap Install.
5. Open STUDYHQ from the tablet's app drawer.

MOVE EXISTING CHECKLIST PROGRESS INTO THE APK
---------------------------------------------
If there is progress in the browser/PWA version:
1. Open the old STUDYHQ version on the device where the progress is saved.
2. Tap 'Save backup' and save studyhq-progress-backup.json.
3. Send that JSON file to the tablet (WhatsApp Document is fine).
4. Open the installed STUDYHQ APK on the tablet.
5. Tap 'Restore', choose the JSON backup, and confirm the app shows the progress.

The APK has Android-native backup / restore file pickers. New progress is stored
inside the app on that tablet and stays there between app launches. It does not
synchronize automatically with another device.

IMPORTANT
---------
- APK files install on Android tablets and phones, not on an iPad.
- This project uses package id com.studyhq.class10 and version 1.0.0.
- Do not uninstall the app to update it unless you have saved a backup first.
- The app opens offline because the HTML, schedule and icons are bundled inside.
