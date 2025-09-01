# Camera Application with Photo Frame Overlays

A feature-rich Android camera application that provides on-screen photo frame overlays to help users capture perfectly aligned photos for different purposes such as ID photos, member photos, and combination layouts.

## Features

- **Multiple Photo Types**: Choose from three preset photo types:
  - **ID Photo** (3:2 aspect ratio) - Headshot-style ID images
  - **Member Photo** (4:3 aspect ratio) - Full-face member photos
  - **ID + Member Combo** (16:9 aspect ratio) - Combined dual frame layout

- **On-Screen Frame Overlay**: Semi-transparent guides that help align subjects properly
- **Dynamic Aspect Ratios**: Frame overlays automatically adjust based on selected photo type
- **Visual Feedback**: Frame color changes to indicate proper alignment
- **High-Resolution Capture**: Photos are saved in high quality to device storage
- **Material Design UI**: Clean, modern interface with intuitive controls

## Requirements

- Android 5.0 (API level 21) or higher
- Device with camera
- Camera and storage permissions

## Installation

1. Clone this repository
2. Open the project in Android Studio
3. Build and run on your Android device or emulator

## User Guide

### Getting Started

1. **Launch the App**: Open the Camera Application on your device
2. **Grant Permissions**: Allow camera and storage permissions when prompted

### Taking Photos

1. **Select Photo Type**:
   - Tap the menu icon (three dots) in the toolbar
   - Select "Change Type" to open the photo type selector
   - Choose from ID Photo, Member Photo, or ID + Member Combo
   - The frame overlay will update automatically

2. **Align Your Subject**:
   - Position your subject within the on-screen frame guide
   - The frame shows the exact area that will be captured
   - Guide text at the bottom provides alignment tips
   - For combo mode, place ID card on the left and face on the right

3. **Capture the Photo**:
   - Tap the blue circular capture button at the bottom
   - The photo will be saved automatically to your device
   - A toast message confirms successful capture

### Photo Storage

- Photos are saved to: `Pictures/CameraApplication/`
- File naming format: `[PhotoType]_yyyy-MM-dd-HHmmss-SSS.jpg`
- All photos are stored in high resolution JPEG format

### Understanding the Interface

- **Toolbar**: Shows current photo type and aspect ratio
- **Frame Overlay**: White border indicating capture area
- **Photo Type Badge**: Displays current mode and aspect ratio (e.g., "ID Photo 3:2")
- **Guide Text**: Helpful tips below the frame (e.g., "Ensure face is centered")
- **Capture Button**: Blue circular button to take photos

### Tips for Best Results

1. **Lighting**: Ensure good, even lighting on the subject
2. **Distance**: Maintain appropriate distance based on photo type
3. **Alignment**: Use the corner markers for precise positioning
4. **Stability**: Hold the device steady when capturing
5. **Background**: Choose a plain, contrasting background

### Troubleshooting

**Camera not working?**
- Ensure camera permissions are granted in Settings > Apps > Camera Application
- Restart the app after granting permissions

**Photos not saving?**
- Check storage permissions are enabled
- Ensure sufficient storage space is available
- For Android 10+, the app uses scoped storage automatically

**Frame overlay not visible?**
- Adjust screen brightness
- Ensure the camera preview is active
- Try changing photo types to refresh the overlay

## Technical Details

- Built with Kotlin and XML layouts
- Uses CameraX for camera functionality
- Implements Android scoped storage for Android 10+
- Material Design 3 components
- Custom overlay view with dynamic aspect ratio calculations

## License

This project is available for use under standard open-source licensing terms.

## Support

For issues or feature requests, please create an issue in the project repository.