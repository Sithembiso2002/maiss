# Interactive Digital Whiteboard - JavaFX (JDK 24 / JavaFX 24)

## What this contains
A modular JavaFX project compatible with **JDK 24** and **JavaFX SDK 24**.  
Features:
- Freehand drawing (Canvas) with color picker and brush size
- Add editable text nodes
- Insert images (via FileChooser) and play audio/video inside the app (via FileChooser + MediaPlayer)
- Undo (removes last node), Clear, Save canvas as PNG
- CSS-based styling and responsive layout (within desktop constraints)

## How to run in IntelliJ (recommended)
1. Install **JDK 24** and **JavaFX SDK 24** on your machine (JavaFX SDK from https://gluonhq.com/products/javafx/).
2. Open IntelliJ and **Import Project** -> choose this folder `InteractiveWhiteboard`.
3. Mark the project as a **Maven/Gradle** project is not necessary; it's a plain modular Java project.
4. Add JavaFX SDK as a library in IntelliJ:
   - File > Project Structure > Libraries > + > Java
   - Select the `lib` folder of your JavaFX SDK (the folder containing `javafx.controls.jar`, `javafx.media.jar`, etc.)
5. Run configuration:
   - Edit Configurations -> Application -> Main class: `com.whiteboard.Main`
   - Add VM options (adjust path to your JavaFX SDK):
     `--module-path /path/to/javafx-sdk-24/lib --add-modules javafx.controls,javafx.fxml,javafx.media`
6. Run the application.

## Notes
- Media playback requires JavaFX `javafx.media` module and a working OS media backend.
- The app uses a FileChooser to load images and media from your computer — sample media files are **not** included to keep the zip small, but the app will run without them.
- If you encounter "JavaFX runtime components are missing", ensure step 4-5 are followed.

Enjoy! If you want, I can also create a guided video of usage.

