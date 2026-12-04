# 📦 OhMyZip

> *Give every file a home.* / *给每一个文件一个家。*

[English](#-english) | [简体中文](#-简体中文)

---

## 🇬🇧 English

**OhMyZip** is a modern, lightweight, and efficient Java desktop application built with Java Swing. It is designed to recursively scan a directory, convert every individual file into a `.zip` archive, and pack them all into a single, well-structured final ZIP file—while preserving the original folder hierarchy.

### ✨ Features

- **🌳 Recursive Scanning**: Automatically scans all files in the `input` directory, no matter how deep the folder structure goes.
- **📦 Nested Packing**: Converts every single file (e.g., `.txt`, `.xlsx`) into a `.zip` file directly (e.g., `document.txt` -> `document.zip`) without appending double extensions.
- **🗂️ Structure Preserved**: The generated `output.zip` maintains the exact same folder hierarchy as your original `input` directory. When extracted, you'll find the same folders, but with zipped files inside.
- **🌍 UTF-8 Compatibility**: Fully supports Chinese file names and paths. Avoids garbled text (乱码) across Windows, macOS, and Linux extraction tools (WinRAR, 7-Zip, etc.).
- **🎨 Modern UI**: Built-in "Minecraft Server Console" style real-time logging (color-coded INFO, WARN, ERROR), custom-painted buttons, and smart font detection.
- **⚡ Multi-threading**: File packing runs on a background thread, ensuring the UI never freezes. Progress bar updates in real-time.
- **🧹 Optional Cleanup**: Option to automatically clear the `input` directory after a successful pack.

### 🚀 Getting Started

**Prerequisites:**
- Java JDK 17 or higher.
- Maven (if building from source).

**Option 1: Run from Source (IntelliJ IDEA)**
1. Clone the repository: `git clone https://github.com/your-username/ohmyshitzip.git`
2. Open the project in IDEA.
3. Locate `src/main/java/io/github/ohmyshitzip/Main.java`, right-click and select **Run 'Main.main()'**.

**Option 2: Build the Runnable JAR**
1. Open the terminal in the project root.
2. Run: `mvn clean package`
3. Find the executable JAR in `target/zip-packager.jar`.
4. Run: `java -jar target/zip-packager.jar`

### 📖 How to Use

1. **Prepare Directories**: Ensure you have `input` and `output` folders in the same directory as the executable JAR.
2. **Add Files**: Place any files or folders (with nested subfolders) into the `input` folder.
3. **Run the App**: Launch the application.
4. **Click "开始嵌套打包"**: Watch the console logs and wait for the progress bar to finish.
5. **Check Output**: Go to the `output` folder and find your `output.zip`!

### 📂 Example Structure

**Before (input directory):**
```text
input/
├── Folder_A/
│   ├── document.txt
│   └── SubFolder_B/
│       └── data.xlsx
└── Folder_C/
    └── image.png
