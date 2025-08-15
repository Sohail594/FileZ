# FileZ – Android File Manager App

FileZ is a modern Android file manager application developed in Java. It provides a clean and user-friendly interface for browsing, searching, and managing files stored on a device. It supports internal storage navigation, media categorization, file operations, and contextual search.

---

## 📁 Features

- Browse internal storage with folder navigation
- View files by categories: Images, Videos, Audio, and Documents
- Context-aware search functionality
- Create, rename, delete files and folders
- Sort files by name, size, type, or date
- Multi-select files using ActionMode
- Custom dialogs for file operations
- Lightweight and responsive UI

---

## 🧱 Project Structure

```
.
├── adapters
│   ├── CategoryAdapter.java
│   ├── FileAdapter.java
│   └── SearchResultAdapter.java
├── dialogs
│   ├── CreateFileDialog.java
│   ├── CreateFolderDialog.java
│   ├── InternalFabController.java
│   ├── RenameDialog.java
│   └── SortDialog.java
├── fragments
│   ├── CategoryFragment.java
│   ├── HomeFragment.java
│   ├── InternalStorageFragment.java
│   └── SearchResultsFragment.java
├── MainActivity.java
├── managers
│   ├── ActionModeManager.java
│   ├── DialogManager.java
│   └── FileClipboardManager.java
├── model
│   ├── ClipboardAction.java
│   └── SearchResult.java
└── utils
    ├── DialogInputHelper.java
    ├── FabMenuAnimator.java
    ├── FileLister.java
    ├── FileMimeTypeUtils.java
    ├── FileOpener.java
    ├── FileUtils.java
    ├── InternalNavigator.java
    ├── InternalToolbarUpdater.java
    ├── MediaStoreUtils.java
    ├── PathUtils.java
    └── PermissionUtils.java
```

---

## 🖼 UI Screens

- Splash screen
- Home screen with category cards
- Internal Storage view
- Category view (Images, Videos, Audio, Documents)
- Search result view
- Dialogs for create, rename, and sort

---

## 🛠 Requirements

- Android Studio Arctic Fox or later
- Android SDK 30 or higher
- Java 8
- Gradle 7+

---

## 🔐 Permissions Used

- `READ_EXTERNAL_STORAGE`
- `WRITE_EXTERNAL_STORAGE` _(optional, for Android < 10)_
- Storage Access Framework (for scoped storage)

---

## 🚀 Getting Started

1. Clone the repository or download the ZIP.
2. Open the project in Android Studio.
3. Connect an Android device or use an emulator.
4. Build and run the project.

---

## 📄 License

This project is developed for academic purposes. All icons are from the Android Vector Assets or open-source sets.
