# Leaf Doctor - Plant Disease Detection App (Android, Kotlin + Jetpack Compose)

## Run
1. Android Studio (Iguana / Koala or newer) > File > Open > select this LeafDoctor folder.
2. Wait for Gradle sync (internet needed the first time).
3. Run on a phone (USB debugging) or an emulator.

If Gradle complains about the wrapper: Settings > Build Tools > Gradle > use "Gradle 8.7" / bundled Gradle.

## Real AI detection (recommended)
1. Open train_model.py in Google Colab, run it (GPU runtime).
2. Download plant_model.tflite and labels.txt.
3. Put both in app/src/main/assets/ and run the app again.
Without them the app runs in demo mode (colour-based estimate).

## Structure
- data/      Room database (history) + disease information
- ml/        TFLite classifier + image helpers
- ui/        Home, Result, History screens + ViewModel

## Build the APK without installing Android Studio
Upload this folder to a GitHub repository. The workflow in .github/workflows/build.yml builds the APK
automatically (Actions tab > latest run > Artifacts > LeafDoctor-APK). Install app-debug.apk on your phone.
