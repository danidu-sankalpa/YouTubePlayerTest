# YouTube Player Test

A minimal single-screen Android app written in Kotlin. It embeds a YouTube video using the official YouTube IFrame Player API inside a WebView.

Default test video: https://youtu.be/gRku7AZ63QA

## Build
Push to main or run the **Build Android APK** workflow manually from GitHub Actions. Download the **YouTubePlayerTest-debug** artifact from the completed workflow.

## Notes
The app uses supported YouTube embed parameters including controls=0, disablekb=1, and fs=0. YouTube branding, required player UI, and some navigation affordances may still be shown. This app does not attempt to remove mandatory YouTube elements.
