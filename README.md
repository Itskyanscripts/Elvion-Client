# Elvion Client

**A standalone Android companion app (APK), not a Minecraft mod or addon.**

By KyanziMC / ItsKyanBence.

## Features
- Select Quick Panel, Session Notes, or Tap Counter in the app.
- Press **LAUNCH** to show the selected draggable purple floating panel.
- Minimize or close the panel.
- Uses Android's official Display over other apps permission.

## Build
Open the **Actions** tab, run **Build Elvion Android APK**, then download the **Elvion-Client-APK** artifact from the successful workflow run. The APK is built at `app/build/outputs/apk/debug/app-debug.apk`.

## Use
Install the APK, open Elvion, choose a module and press LAUNCH. Allow **Display over other apps**, return to Elvion and press LAUNCH again. Open Minecraft Bedrock; the panel floats above it.

## Limits
This is a companion overlay. It does not inject into Minecraft, read protected game memory, automate gameplay, or bypass server rules/anti-cheat. It displays only its own controls and information. Android requires the user to grant overlay permission.
