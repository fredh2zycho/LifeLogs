# Life Log - Secure Digital Diary 📔

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/redlab/lifelog)
[![Platform](https://img.shields.io/badge/platform-Android-green.svg)](https://www.android.com)
[![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**Life Log** is a secure, all-in-one digital diary application designed for workers and busy individuals to capture and preserve life's precious moments. Whether it's a written thought, voice memo, photo, or video - your memories stay encrypted and protected.

<img width="720" height="1560" alt="com redlab lifelogs (6)" src="https://github.com/user-attachments/assets/cd6b7268-2c94-4397-a0f0-bb807ebf0580" />
<img width="720" height="1560" alt="com redlab lifelogs (5)" src="https://github.com/user-attachments/assets/b6b2649e-35f7-480b-becb-649881913c8f" />
<img width="720" height="1560" alt="com redlab lifelogs (4)" src="https://github.com/user-attachments/assets/57de522c-091e-423d-97e6-9c6932f67523" />
<img width="720" height="1560" alt="com redlab lifelogs (3)" src="https://github.com/user-attachments/assets/6868d7ea-3377-4baf-aeb0-7d6765478f30" />
<img width="720" height="1560" alt="com redlab lifelogs (2)" src="https://github.com/user-attachments/assets/dffffe2e-c776-4291-b1dc-a44e8e1784ca" />
<img width="720" height="1560" alt="com redlab lifelogs (7)" src="https://github.com/user-attachments/assets/f24d840c-27bc-4433-8ee6-bdd8b33e5232" />


## 🌟 Features

### 📝 Multi-Format Logging
- **Text Entries** - Rich text editor with multiple fonts (Default, Serif, Monospace)
- **Voice Recording** - Record audio memos directly in the app
- **Photo Capture** - Take photos or select from gallery (with thumbnail preview)
- **Video Recording** - Capture video moments instantly

### 🔐 Security First
- **AES-256 Encryption** - All media files (images, audio, video) are encrypted
- **Password Protection** - Set a master password for the app
- **Biometric Authentication** - Fingerprint unlock for individual logs
- **Time Lock** - Restrict app access during specific hours

### 📅 Smart Features
- **Daily Reminders** - Get notified at 9 PM (customizable) to write your log
- **Custom Ringtone** - Choose your own notification sound
- **Persistent Storage** - All files saved in app's private encrypted storage
- **Offline First** - Works completely offline, no internet required

### 🎨 Beautiful Interface
- **Professional Maroon Theme** - Elegant, eye-friendly design
- **Animated Splash Screen** - Smooth zoom in/out animation
- **Thumbnail Previews** - Small image previews that expand on click
- **Fullscreen Viewer** - View images, play audio/video seamlessly

## 🚀 Getting Started

### Prerequisites
- Android 5.0 (API 21) or higher
- 50MB free storage space
- Camera & Microphone permissions (for media capture)

### Installation

#### From Source
```bash
# Clone the repository
git clone https://github.com/fredh2zycho/lifelog.git

# Open in Android Studio
cd lifelog

# Build and run
./gradlew build
```

#### Direct APK
Download the latest APK from [Releases]([https://github.com/fredh2zycho/LifeLogs/releases/tag/v1.0.0)

## 📱 Usage Guide

### First Launch
1. App opens directly to Main Screen (no password initially)
2. You'll see a reminder to set up a password
3. Go to Settings (3-dot menu) → Set Password
4. Enable Daily Reminder if desired

### Creating Your First Log
1. Tap the **+** (FAB) button
2. Enter a **Title** for your log
3. Write your content or tap **Open Full Editor** for rich text
4. Add media:
   - 📸 **Image** - Take photo or select from gallery
   - 🎵 **Audio** - Record voice memo or select file
   - 🎥 **Video** - Record video
5. Toggle **Lock with Password** if sensitive
6. Tap **Save Log**

### Browsing Past Logs
- Logs appear in chronological order on Main Screen
- Tap any log to view full details
- Long-press images to replace or delete
- Use the calendar view (coming soon) to browse by date

### Security Features
- **Password Setup**: Settings → Set Password
- **Biometric**: Settings → Enable fingerprint (if available)
- **Time Lock**: Settings → Set lock duration
- **Encryption**: All media automatically encrypted with AES-256

## 🏗️ Architecture

### Tech Stack
- **Language**: Java
- **Minimum SDK**: API 21 (Android 5.0)
- **Target SDK**: API 34 (Android 14)
- **Database**: SQLite
- **Encryption**: AES-256-CBC with random IV
- **UI Components**: Material Design, RecyclerView, CardView
- **Media**: CameraX, MediaRecorder, MediaPlayer, Glide


## 🔒 Security Details

### Encryption Implementation
- **Algorithm**: AES-256-CBC
- **IV**: Random 16-byte initialization vector per file
- **Key**: Derived from app secret + user password
- **Storage**: Encrypted files stored in app's private directory
- **Decryption**: On-the-fly when viewing/playing media

### Why Encryption Matters
- **Anti-Theft**: Even if someone accesses your files, they can't read them
- **Privacy**: Your thoughts, ideas, and memories stay yours alone
- **Compliance**: Meets data protection standards

## 🎯 Future Roadmap

- [ ] Cloud backup (Google Drive/Firebase)
- [ ] Search functionality
- [ ] Calendar view for browsing
- [ ] Tags and categories
- [ ] Export/Import (JSON, PDF)
- [ ] Dark mode
- [ ] Mood tracking
- [ ] Location tagging
- [ ] Weekly digest emails
- [ ] Multiple user profiles

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

Distributed under the MIT License. See `LICENSE` for more information.

## 📧 Contact

**RedLab Studio** - https://github.com/fredh2zycho/LifeLogs

Project Link: https://github.com/fredh2zycho/LifeLogs

## 🙏 Acknowledgments

- Material Design components by Google
- Glide for image loading
- AndroidX libraries
- All contributors and testers

---

## 💡 Tips for Daily Use

1. **Set a daily reminder** - Let the app notify you at night
2. **Use voice memos** - Faster than typing when tired
3. **Take quick photos** - Sometimes one picture tells a thousand words
4. **Lock sensitive entries** - Use password/biometric for important logs
5. **Review weekly** - Browse your week every Sunday
6. **Don't overthink** - Even one sentence is better than nothing

## 🛟 Troubleshooting

**Q: App crashes on launch?**  
A: Clear app data or reinstall. Ensure Android 5.0+.

**Q: Can't save media files?**  
A: Check storage permissions in Settings → Apps → Life Log → Permissions.

**Q: Forgot password?**  
A: Password is stored locally. Clear app data from device settings to reset.

**Q: Biometric not showing?**  
A: Ensure fingerprint is set up in device settings and app has biometric permission.

---

**Remember:** Every day has a story worth keeping. Don't let yours fade away. Start your Life Log today! 📔✨

*Made with ❤️ by RedLab Studio*
