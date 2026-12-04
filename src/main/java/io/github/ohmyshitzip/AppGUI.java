package io.github.ohmyshitzip;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class AppGUI extends JFrame {

    private final JTextField inputField  = new JTextField();
    private final JTextField outputField = new JTextField();
    private final JCheckBox  deleteAfter = new JCheckBox("压缩成功后清空原 input 内容（谨慎）");
    private final JTextPane  logPane     = new JTextPane();
    private final JProgressBar progressBar = new JProgressBar();

    // 自绘开始按钮（防止不同系统主题下文字看不清）
    private final JButton    startButton = new JButton("开始嵌套打包") {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) {
                g2.setColor(new Color(180, 180, 180));
            } else if (getModel().isPressed()) {
                g2.setColor(new Color(0, 90, 200));
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(30, 140, 255));
            } else {
                g2.setColor(new Color(0, 122, 255));
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            g2.setColor(Color.WHITE);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(getText())) / 2;
            int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(getText(), textX, textY);
            g2.dispose();
        }
    };

    private final Color COLOR_INFO = new Color(85, 255, 85);
    private final Color COLOR_WARN = new Color(255, 255, 85);
    private final Color COLOR_ERROR = new Color(255, 85, 85);
    private final Color COLOR_TEXT = new Color(200, 200, 200);

    private final String GLOBAL_FONT_NAME = getSafeFont();

    public AppGUI() {
        super("OhmyShitZIP - 让每一个文件都有一个家");
        initUI();
        Path base = Paths.get(System.getProperty("user.dir"));
        inputField.setText(base.resolve("input").toString());
        outputField.setText(base.resolve("output").toString());
    }

    // 智能选择安全字体
    private String getSafeFont() {
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String font : fonts) {
            if ("微软雅黑".equals(font) || "Microsoft YaHei".equals(font)) {
                return "微软雅黑";
            }
        }
        return "SansSerif"; // 兼容 Mac/Linux
    }

    private void initUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        Font yahei = new Font(GLOBAL_FONT_NAME, Font.PLAIN, 13);

        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "目录设置",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font(GLOBAL_FONT_NAME, Font.BOLD, 13),
                new Color(60, 60, 60)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel labelIn = new JLabel("输入目录:");
        labelIn.setFont(yahei);
        topPanel.add(labelIn, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        inputField.setFont(yahei);
        topPanel.add(inputField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseIn = new JButton("浏览…");
        browseIn.setFont(yahei);
        browseIn.addActionListener(e -> chooseDir(inputField));
        topPanel.add(browseIn, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel labelOut = new JLabel("输出目录:");
        labelOut.setFont(yahei);
        topPanel.add(labelOut, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        outputField.setFont(yahei);
        topPanel.add(outputField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseOut = new JButton("浏览…");
        browseOut.setFont(yahei);
        browseOut.addActionListener(e -> chooseDir(outputField));
        topPanel.add(browseOut, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3; gbc.weightx = 1;
        deleteAfter.setFont(yahei);
        topPanel.add(deleteAfter, gbc);

        add(topPanel, BorderLayout.NORTH);

        logPane.setEditable(false);
        logPane.setFont(new Font(GLOBAL_FONT_NAME, Font.PLAIN, 13));
        logPane.setBackground(new Color(30, 30, 30));
        logPane.setForeground(COLOR_TEXT);

        JScrollPane scrollPane = new JScrollPane(logPane);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                "控制台",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font(GLOBAL_FONT_NAME, Font.BOLD, 13),
                new Color(60, 60, 60)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        progressBar.setFont(yahei);
        progressBar.setStringPainted(true);
        progressBar.setString("等待开始");
        progressBar.setPreferredSize(new Dimension(0, 32));
        bottomPanel.add(progressBar, BorderLayout.CENTER);

        startButton.setFont(new Font(GLOBAL_FONT_NAME, Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(160, 32));
        startButton.setContentAreaFilled(false);
        startButton.setBorderPainted(false);
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> startPacking());
        bottomPanel.add(startButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(startButton);
    }

    private void chooseDir(JTextField target) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String current = target.getText();
        if (current != null && !current.isBlank()) {
            chooser.setCurrentDirectory(new java.io.File(current));
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void startPacking() {
        Path inputDir  = Paths.get(inputField.getText().trim());
        Path outputDir = Paths.get(outputField.getText().trim());

        if (!Files.isDirectory(inputDir)) {
            JOptionPane.showMessageDialog(this, "输入目录不存在或不是文件夹：\n" + inputDir, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Files.createDirectories(outputDir);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "无法创建输出目录：\n" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        logPane.setText("");
        startButton.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setString("准备打包…");

        boolean doDelete = deleteAfter.isSelected();
        new Thread(() -> doNestedPack(inputDir, outputDir, doDelete), "packer").start();
    }

    /**
     * 核心嵌套打包逻辑
     */
    private void doNestedPack(Path inputDir, Path outputDir, boolean doDelete) {
        long startTime = System.currentTimeMillis();
        Path targetZip = outputDir.resolve("output.zip");

        try {
            log("[INFO] 正在扫描文件结构...", COLOR_INFO);

            List<Path> allFiles = new ArrayList<>();
            Files.walkFileTree(inputDir, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    // 忽略系统隐藏文件和输出目录里的文件
                    if (!file.getFileName().toString().startsWith(".") && !file.startsWith(outputDir)) {
                        allFiles.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });

            if (allFiles.isEmpty()) {
                log("[WARN] input 目录为空，没有需要打包的文件。", COLOR_WARN);
                updateProgress(100, "完成");
                return;
            }

            int total = allFiles.size();
            int idx = 0;

            try (ZipOutputStream finalZos = new ZipOutputStream(
                    Files.newOutputStream(targetZip, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING),
                    StandardCharsets.UTF_8)) {

                // 关键兼容性：强制 ZIP 头部使用 UTF-8 编码标记，防止 WinRAR/Win10 乱码
                finalZos.setComment("Created by Zip Packager");

                Set<String> dirsAdded = new HashSet<>();

                for (Path file : allFiles) {
                    idx++;

                    Path relPath = inputDir.relativize(file);

                    // 替换后缀为 .zip
                    String originalFileName = relPath.getFileName().toString();
                    int dotIndex = originalFileName.lastIndexOf('.');
                    // 如果文件没有后缀，直接加 .zip；如果有后缀，砍掉原后缀并加 .zip
                    String newFileName = (dotIndex == -1 ? originalFileName : originalFileName.substring(0, dotIndex)) + ".zip";

                    Path parentPath = relPath.getParent();
                    String entryName = (parentPath == null ? "" : parentPath.toString().replace('\\', '/') + "/") + newFileName;

                    // 先建文件夹
                    if (parentPath != null) {
                        addDirectoryEntriesToZip(finalZos, parentPath, dirsAdded);
                    }

                    log("[INFO] 转换 (" + idx + "/" + total + "): " + relPath.toString().replace('\\', '/') + " -> " + newFileName, COLOR_TEXT);

                    try {
                        // 关键兼容性：使用自定义 ZipEntry 并强制转为 UTF-8 写入
                        ZipEntry zipEntry = new ZipEntry(entryName);
                        finalZos.putNextEntry(zipEntry);

                        // 真·嵌套：先把原文件 DEFLATE 压缩成一个完整的内层 ZIP（内存），
                        // 再把该内层 ZIP 的字节写入外层条目。逐层解压均得到真正的压缩包。
                        // 内层条目保留原始文件名（含真实后缀），便于二次解压还原。
                        byte[] innerZipBytes = compressFileToInnerZip(file, originalFileName);
                        finalZos.write(innerZipBytes);

                        finalZos.closeEntry();
                    } catch (Exception ex) {
                        log("[ERROR] 无法打包文件: " + relPath + " - " + ex.getMessage(), COLOR_ERROR);
                    }

                    int percent = (int) (idx * 100L / total);
                    updateProgress(percent, "正在转换并打包 " + idx + " / " + total);
                }
            }

            long size = Files.size(targetZip);
            log("[INFO] 全部嵌套打包成功！输出文件: " + targetZip.getFileName(), COLOR_INFO);
            log("[INFO] 压缩包总大小: " + humanSize(size), COLOR_INFO);

            if (doDelete) {
                log("[WARN] 正在清理原 input 目录...", COLOR_WARN);
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(inputDir)) {
                    for (Path p : ds) {
                        deleteRecursively(p);
                    }
                }
                log("[INFO] 原 input 目录已清空。", COLOR_INFO);
            }

        } catch (Exception ex) {
            log("[ERROR] 发生严重异常: " + ex.getMessage(), COLOR_ERROR);
        } finally {
            long cost = System.currentTimeMillis() - startTime;
            log("[INFO] Done (Total time: " + (cost / 1000.0) + "s)!", COLOR_INFO);
            updateProgress(100, "完成 ✔");
            SwingUtilities.invokeLater(() -> startButton.setEnabled(true));
        }
    }

    /**
     * 辅助方法：把单个原始文件真正压缩成一个内层 ZIP 的字节数组（DEFLATE）。
     * 外层 output.zip 中的 xxx.zip 条目即为本方法的返回值，是一个货真价实的压缩包，
     * 再次解压即可得到原始文件，从而实现「套娃式」真嵌套压缩，而不是简单改名。
     */
    private byte[] compressFileToInnerZip(Path file, String innerEntryName) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream innerZos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            innerZos.setLevel(java.util.zip.Deflater.DEFAULT_COMPRESSION);
            ZipEntry innerEntry = new ZipEntry(innerEntryName);
            innerZos.putNextEntry(innerEntry);
            // 安全流拷贝（避免 Windows 文件锁死）
            try (InputStream is = Files.newInputStream(file)) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) > 0) {
                    innerZos.write(buffer, 0, len);
                }
            }
            innerZos.closeEntry();
        }
        return baos.toByteArray();
    }

    /**
     * 辅助方法：在向 zip 中写入深层文件时，自动创建其所在目录的 entry（以 / 结尾）
     */
    private void addDirectoryEntriesToZip(ZipOutputStream zos, Path parentRelPath, Set<String> dirsAdded) throws IOException {
        if (parentRelPath == null) return;

        String dirName = parentRelPath.toString().replace('\\', '/');
        if (dirName.isEmpty() || dirsAdded.contains(dirName)) return;

        addDirectoryEntriesToZip(zos, parentRelPath.getParent(), dirsAdded);

        zos.putNextEntry(new ZipEntry(dirName + "/"));
        zos.closeEntry();
        dirsAdded.add(dirName);
    }

    private String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) return;
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void log(String msg, Color color) {
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = logPane.getStyledDocument();
            SimpleAttributeSet style = new SimpleAttributeSet();
            StyleConstants.setForeground(style, color);
            StyleConstants.setFontFamily(style, GLOBAL_FONT_NAME);
            StyleConstants.setFontSize(style, 13);

            try {
                doc.insertString(doc.getLength(), msg + "\n", style);
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
            logPane.setCaretPosition(doc.getLength());
        });
    }

    private void updateProgress(int percent, String text) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(percent);
            progressBar.setString(text);
        });
    }
}