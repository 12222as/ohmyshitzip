# 📦 OhMyShitZip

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
```
**After (output.zip contents):**
```text

output.zip
├── Folder_A/
│   ├── document.zip
│   └── SubFolder_B/
│       └── data.zip
└── Folder_C/
    └── image.zip
```

### 🛠️ Tech Stack
**Language: Java 17**
- **GUI Framework**: Java Swing (Custom UI styling)
- **Build Tool**: Maven
- **Core Libraries**: java.nio.file, java.util.zip

### 📄 License
This project is open-source and available under the MIT License.


---

# 📦 OhMyShitZip

> *给每一个文件一个家。*

[English](#-english) | [简体中文](#-简体中文)

---

## 🇨🇳 简体中文

**OhMyZip** 是一款基于 Java Swing 开发的现代化、轻量级且高效的桌面应用程序。它的核心功能是递归扫描指定的目录，将每一个底层文件单独转换为 `.zip` 格式，并将它们保留原有的目录层级结构，统一打包进一个最终的外层 ZIP 压缩包中。

## ✨ 核心特性

- **🌳 递归扫描**：自动扫描 `input` 目录下的所有文件，无论文件夹嵌套有多深。
- **📦 嵌套打包**：直接将每个单一文件（如 `.txt`, `.xlsx`）转换为 `.zip` 文件（如 `document.txt` -> `document.zip`），不会出现双重后缀。
- **🗂️ 保留目录结构**：生成的 `output.zip` 完美保留了原 `input` 目录的层级结构。解压后，你会看到和原来一样的文件夹，只不过里面的文件都变成了压缩包。
- **🌍 UTF-8 完美兼容**：完全支持中文文件名和路径。兼容 Windows、macOS 及各种第三方解压工具（WinRAR, 7-Zip 等），拒绝乱码。
- **🎨 现代化 UI**：内置“Minecraft 服务端控制台”风格的实时彩色日志（区分 INFO、WARN、ERROR），采用自绘按钮防止系统主题覆盖，智能检测系统字体。
- **⚡ 多线程运行**：打包任务在后台线程运行，UI 界面绝对不会卡死，进度条实时更新。
- **🧹 自动清理**：可选在打包成功后自动清空原 `input` 目录。

## 🚀 快速开始

**环境要求：**
- Java JDK 17 或更高版本。
- Maven（如需从源码构建）。

**方式一：从源码运行 (IntelliJ IDEA)**
1. 克隆仓库：`git clone https://github.com/your-username/ohmyshitzip.git`
2. 在 IDEA 中打开项目。
3. 找到 `src/main/java/io/github/ohmyshitzip/Main.java`，右键点击并选择 **Run 'Main.main()'**。

**方式二：构建并运行 JAR 包**
1. 在项目根目录下打开终端。
2. 执行命令：`mvn clean package`
3. 在 `target/` 目录下找到生成的 `zip-packager.jar`。
4. 运行命令：`java -jar target/zip-packager.jar`

**方式三：一键启动 (Windows)**
项目附带了一个 `run.bat` 脚本。
1. 确保已经按照方式二构建了 JAR 包。
2. 直接双击项目根目录下的 `run.bat`。它会静默启动 GUI（不显示黑框），并自动定位当前目录读取 `input`。

## 📖 使用说明

1. **准备目录**：确保在程序同级目录下存在 `input` 和 `output` 文件夹。
2. **放入文件**：将你需要处理的文件或带有子文件夹的目录放入 `input` 中。
3. **启动程序**：运行软件。
4. **点击“开始嵌套打包”**：观察控制台日志，等待进度条完成。
5. **检查输出**：打开 `output` 文件夹，获取最终生成的 `output.zip`！

## 📂 结构示例

**打包前（input 目录）：**
```text
input/
├── 新建文件夹/
│   ├── 文档.txt
│   └── 子文件夹/
│       └── 表格.xlsx
└── 新建文件夹(2)/
    └── 图片.png

```
**打包后（output.zip 内部结构)：**
```text

output.zip
├── 新建文件夹/
│   ├── 文档.zip
│   └── 子文件夹/
│       └── 表格.zip
└── 新建文件夹(2)/
    └── 图片.zip
```

### 🛠️ 技术栈
**开发语言: Java 17**
- **GUI 框架**: Java Swing (Custom UI styling)
- **构建工具**: Maven
- **核心库**: java.nio.file, java.util.zip

### 📄 License
本项目基于 MIT License 开源
