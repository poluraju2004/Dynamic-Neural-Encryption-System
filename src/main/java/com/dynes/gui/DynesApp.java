package com.dynes.gui;

import com.dynes.cipher.AesGcmFileCipher;
import com.dynes.cipher.DynesCipher;
import com.dynes.utils.OperationHistory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

public class DynesApp extends JFrame {
    private static final Color BG = Color.BLACK;
    private static final Color PANEL = new Color(7, 12, 9);
    private static final Color GREEN = new Color(0, 255, 85);
    private static final Color DARK_GREEN = new Color(0, 143, 45);
    private static final Color RED = new Color(255, 75, 75);
    private static final Color INPUT_BG = new Color(13, 20, 16);
    private static final String AES = "AES-256-GCM (RECOMMENDED)";
    private static final String STANDARD = "BITWISE_STD (LEGACY / EDUCATIONAL)";
    private static final String CHAOS = "CHAOS_LOGISTIC (LEGACY / EDUCATIONAL)";

    private JTextField fileField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JCheckBox showPassword;
    private JComboBox<String> algorithmBox;
    private JSlider roundsSlider;
    private JLabel roundsValue;
    private JLabel strengthLabel;
    private JProgressBar progressBar;
    private JLabel progressText;
    private JLabel fileInfo;
    private JLabel speedInfo;
    private JLabel elapsedInfo;
    private JLabel statusLabel;
    private JTextArea terminal;
    private JButton encryptButton;
    private JButton decryptButton;
    private JButton cancelButton;
    private SwingWorker<ProcessResult, Void> activeWorker;
    private long operationStart;
    private Timer elapsedTimer;

    public DynesApp() {
        setTitle("DyNES // ADVANCED FILE SECURITY TERMINAL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 720));
        setSize(1160, 820);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));
        createHeader();
        createMainPanel();
        createDashboard();
        installDragAndDrop();
        updateAlgorithmControls();
        log("SYSTEM INITIALIZED // DyNES PROTOCOL READY");
        log("AES-256-GCM is recommended for new files.");
        log("Legacy Feistel modes are retained for educational compatibility only.");
    }

    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 7));
        header.setBackground(BG);
        header.setBorder(new EmptyBorder(17, 20, 13, 20));

        JLabel title = new JLabel("DyNES // PROTOCOL 3.0", SwingConstants.CENTER);
        title.setForeground(GREEN);
        title.setFont(new Font("Consolas", Font.BOLD, 30));
        JLabel subtitle = new JLabel("ADVANCED FILE ENCRYPTION  •  AUTHENTICATED SECURITY CORE", SwingConstants.CENTER);
        subtitle.setForeground(DARK_GREEN);
        subtitle.setFont(new Font("Consolas", Font.PLAIN, 11));
        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBlock.setBackground(BG);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        statusLabel = new JLabel("● SYSTEM ONLINE  //  AES-GCM CORE READY", SwingConstants.CENTER);
        statusLabel.setForeground(GREEN);
        statusLabel.setFont(new Font("Consolas", Font.BOLD, 10));
        Timer pulse = new Timer(650, e -> statusLabel.setForeground(
                statusLabel.getForeground().equals(GREEN) ? DARK_GREEN : GREEN));
        pulse.start();

        header.add(titleBlock, BorderLayout.CENTER);
        header.add(statusLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
    }

    private void createMainPanel() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(8, 18, 12, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 12);
        c.gridx = 0;
        c.weightx = 0.54;
        main.add(createControlPanel(), c);
        c.gridx = 1;
        c.weightx = 0.46;
        c.insets = new Insets(0, 0, 0, 0);
        main.add(createVisualPanel(), c);
        add(main, BorderLayout.CENTER);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(sectionLabel("TARGET_FILE // DROP A FILE OR BROWSE"));
        JPanel fileRow = new JPanel(new BorderLayout(7, 0));
        fileRow.setBackground(BG);
        fileField = new JTextField();
        styleTextField(fileField);
        JButton browse = button("BROWSE", GREEN);
        browse.addActionListener(e -> browseFile());
        fileRow.add(fileField, BorderLayout.CENTER);
        fileRow.add(browse, BorderLayout.EAST);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        panel.add(fileRow);
        panel.add(Box.createVerticalStrut(8));
        fileInfo = smallLabel("No file selected");
        panel.add(fileInfo);

        panel.add(sectionLabel("ACCESS_KEY // PASSWORD"));
        passwordField = new JPasswordField();
        styleTextField(passwordField);
        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePasswordStrength(); }
            public void removeUpdate(DocumentEvent e) { updatePasswordStrength(); }
            public void changedUpdate(DocumentEvent e) { updatePasswordStrength(); }
        });
        panel.add(passwordField);

        JPanel passwordOptions = new JPanel(new BorderLayout());
        passwordOptions.setBackground(BG);
        showPassword = new JCheckBox("SHOW PASSWORD");
        showPassword.setBackground(BG);
        showPassword.setForeground(DARK_GREEN);
        showPassword.setFont(new Font("Consolas", Font.PLAIN, 10));
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char) 0 : '\u2022';
            passwordField.setEchoChar(echo);
            confirmField.setEchoChar(echo);
        });
        strengthLabel = smallLabel("PASSWORD STRENGTH: EMPTY");
        passwordOptions.add(showPassword, BorderLayout.WEST);
        passwordOptions.add(strengthLabel, BorderLayout.EAST);
        panel.add(passwordOptions);

        panel.add(sectionLabel("CONFIRM ACCESS_KEY // ENCRYPTION ONLY"));
        confirmField = new JPasswordField();
        styleTextField(confirmField);
        panel.add(confirmField);
        panel.add(Box.createVerticalStrut(7));

        panel.add(sectionLabel("ENCRYPTION ENGINE //"));
        algorithmBox = new JComboBox<>(new String[]{AES, STANDARD, CHAOS});
        algorithmBox.setBackground(INPUT_BG);
        algorithmBox.setForeground(GREEN);
        algorithmBox.setFont(new Font("Consolas", Font.PLAIN, 11));
        algorithmBox.setFocusable(false);
        algorithmBox.addActionListener(e -> updateAlgorithmControls());
        panel.add(algorithmBox);

        JPanel roundsHeader = new JPanel(new BorderLayout());
        roundsHeader.setBackground(BG);
        roundsHeader.add(sectionLabel("LEGACY ROUNDS //"), BorderLayout.WEST);
        roundsValue = smallLabel("16");
        roundsHeader.add(roundsValue, BorderLayout.EAST);
        panel.add(roundsHeader);
        roundsSlider = new JSlider(8, 32, 16);
        roundsSlider.setBackground(BG);
        roundsSlider.setForeground(GREEN);
        roundsSlider.setMajorTickSpacing(4);
        roundsSlider.setPaintTicks(true);
        roundsSlider.setPaintLabels(true);
        roundsSlider.addChangeListener(e -> roundsValue.setText(String.valueOf(roundsSlider.getValue())));
        panel.add(roundsSlider);

        panel.add(Box.createVerticalStrut(12));
        JPanel actions = new JPanel(new GridLayout(1, 2, 9, 0));
        actions.setBackground(BG);
        encryptButton = button("ENCRYPT FILE", GREEN);
        decryptButton = button("DECRYPT FILE", RED);
        encryptButton.addActionListener(e -> startOperation("encrypt"));
        decryptButton.addActionListener(e -> startOperation("decrypt"));
        actions.add(encryptButton);
        actions.add(decryptButton);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        panel.add(actions);

        JPanel secondary = new JPanel(new GridLayout(1, 2, 9, 0));
        secondary.setBackground(BG);
        cancelButton = button("CANCEL OPERATION", RED);
        cancelButton.setEnabled(false);
        cancelButton.addActionListener(e -> cancelOperation());
        JButton history = button("VIEW HISTORY", GREEN);
        history.addActionListener(e -> showHistory());
        secondary.add(cancelButton);
        secondary.add(history);
        secondary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(Box.createVerticalStrut(8));
        panel.add(secondary);

        panel.add(Box.createVerticalStrut(13));
        panel.add(sectionLabel("SYSTEM_LOG // LIVE ACTIVITY"));
        terminal = new JTextArea(8, 35);
        terminal.setEditable(false);
        terminal.setLineWrap(true);
        terminal.setWrapStyleWord(true);
        terminal.setBackground(INPUT_BG);
        terminal.setForeground(GREEN);
        terminal.setCaretColor(GREEN);
        terminal.setFont(new Font("Consolas", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(terminal);
        scroll.setBorder(BorderFactory.createLineBorder(DARK_GREEN));
        scroll.setPreferredSize(new Dimension(450, 150));
        scroll.setMinimumSize(new Dimension(300, 110));
        panel.add(scroll);
        return panel;
    }

    private JPanel createVisualPanel() {
        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBackground(BG);
        right.setBorder(BorderFactory.createLineBorder(DARK_GREEN));
        JLabel visualTitle = new JLabel("< ENCRYPTION_CORE // LIVE MONITOR />", SwingConstants.CENTER);
        visualTitle.setForeground(GREEN);
        visualTitle.setFont(new Font("Consolas", Font.BOLD, 14));
        visualTitle.setBorder(new EmptyBorder(10, 5, 7, 5));
        right.add(visualTitle, BorderLayout.NORTH);

        MatrixRainPanel matrix = new MatrixRainPanel();
        matrix.setLayout(new BorderLayout());
        NeuralPanel neural = new NeuralPanel();
        neural.setOpaque(false);
        matrix.add(neural, BorderLayout.CENTER);
        right.add(matrix, BorderLayout.CENTER);

        JPanel legend = new JPanel(new GridLayout(3, 1, 2, 2));
        legend.setBackground(BG);
        legend.setBorder(new EmptyBorder(8, 12, 10, 12));
        legend.add(smallLabel("[01] MATRIX STREAM ACTIVE"));
        legend.add(smallLabel("[02] NEURAL NETWORK MONITOR"));
        legend.add(smallLabel("[03] AES-GCM AUTHENTICATION ENABLED"));
        right.add(legend, BorderLayout.SOUTH);
        return right;
    }

    private void createDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout(8, 5));
        dashboard.setBackground(PANEL);
        dashboard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, DARK_GREEN),
                new EmptyBorder(8, 18, 9, 18)));
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("READY");
        progressBar.setForeground(GREEN);
        progressBar.setBackground(INPUT_BG);
        progressBar.setBorder(BorderFactory.createLineBorder(DARK_GREEN));
        progressText = smallLabel("0%  //  WAITING");
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PANEL);
        top.add(sectionLabel("PROCESSING STATUS //"), BorderLayout.WEST);
        top.add(progressText, BorderLayout.EAST);
        dashboard.add(top, BorderLayout.NORTH);
        dashboard.add(progressBar, BorderLayout.CENTER);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.setBackground(PANEL);
        speedInfo = smallLabel("SPEED: --");
        elapsedInfo = smallLabel("ELAPSED: 00:00");
        JLabel integrity = smallLabel("AES-GCM: AUTHENTICATED");
        metrics.add(speedInfo);
        metrics.add(elapsedInfo);
        metrics.add(integrity);
        dashboard.add(metrics, BorderLayout.SOUTH);
        add(dashboard, BorderLayout.SOUTH);
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(GREEN);
        label.setFont(new Font("Consolas", Font.BOLD, 11));
        label.setBorder(new EmptyBorder(7, 0, 5, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel smallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(DARK_GREEN);
        label.setFont(new Font("Consolas", Font.PLAIN, 10));
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(INPUT_BG);
        field.setForeground(GREEN);
        field.setCaretColor(GREEN);
        field.setFont(new Font("Consolas", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_GREEN), new EmptyBorder(7, 8, 7, 8)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
    }

    private JButton button(String text, Color color) {
        return new NeonButton(text, color);
    }

    private void updateAlgorithmControls() {
        if (roundsSlider == null || algorithmBox == null) return;
        boolean legacy = algorithmBox.getSelectedIndex() != 0;
        roundsSlider.setEnabled(legacy);
        roundsValue.setEnabled(legacy);
        confirmField.setEnabled(true);
        confirmField.setToolTipText("Required only when encrypting");
    }

    private void updatePasswordStrength() {
        if (passwordField == null || strengthLabel == null) return;
        char[] chars = passwordField.getPassword();
        int score = 0;
        if (chars.length >= 8) score++;
        if (chars.length >= 12) score++;
        boolean lower = false, upper = false, digit = false, symbol = false;
        for (char ch : chars) {
            lower |= Character.isLowerCase(ch);
            upper |= Character.isUpperCase(ch);
            digit |= Character.isDigit(ch);
            symbol |= !Character.isLetterOrDigit(ch);
        }
        if (lower && upper) score++;
        if (digit) score++;
        if (symbol) score++;
        String level = chars.length == 0 ? "EMPTY" : score <= 2 ? "WEAK" : score <= 4 ? "MODERATE" : "STRONG";
        strengthLabel.setText("PASSWORD STRENGTH: " + level);
        strengthLabel.setForeground(score <= 2 ? RED : score <= 4 ? new Color(230, 190, 40) : GREEN);
        java.util.Arrays.fill(chars, '\0');
    }

    private void browseFile() {
        JFileChooser chooser = new JFileChooser();
        if (!fileField.getText().isBlank()) chooser.setCurrentDirectory(new File(fileField.getText()).getAbsoluteFile().getParentFile());
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) setSelectedFile(chooser.getSelectedFile());
    }

    private void setSelectedFile(File file) {
        fileField.setText(file.getAbsolutePath());
        try {
            fileInfo.setText("SIZE: " + formatBytes(Files.size(file.toPath())) + "   //   " + file.getName());
        } catch (IOException ex) {
            fileInfo.setText(file.getName());
        }
        log("FILE LOADED: " + file.getName());
    }

    private void installDragAndDrop() {
        fileField.setToolTipText("You can drag and drop a file here.");
        fileField.setTransferHandler(new TransferHandler() {
            @Override public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }
            @Override public boolean importData(TransferSupport support) {
                if (!canImport(support)) return false;
                try {
                    @SuppressWarnings("unchecked") List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (!files.isEmpty() && files.get(0).isFile()) {
                        setSelectedFile(files.get(0));
                        return true;
                    }
                } catch (Exception ex) { log("DROP ERROR: " + ex.getMessage()); }
                return false;
            }
        });
    }

    private void startOperation(String mode) {
        if (activeWorker != null && !activeWorker.isDone()) return;
        String inputText = fileField.getText().trim();
        if (inputText.isEmpty()) { showError("Select or drop a file first."); return; }
        Path input = Path.of(inputText);
        if (!Files.isRegularFile(input)) { showError("The selected input file does not exist."); return; }

        char[] password = passwordField.getPassword();
        if (password.length == 0) { showError("Enter your access password."); return; }
        boolean aes = algorithmBox.getSelectedIndex() == 0;
        if (mode.equals("encrypt")) {
            char[] confirmation = confirmField.getPassword();
            boolean matches = java.util.Arrays.equals(password, confirmation);
            java.util.Arrays.fill(confirmation, '\0');
            if (!matches) { java.util.Arrays.fill(password, '\0'); showError("The password and confirmation do not match."); return; }
        }

        String engine = algorithmBox.getSelectedIndex() == 0 ? "AES-256-GCM"
                : algorithmBox.getSelectedIndex() == 1 ? "BITWISE_STD" : "CHAOS_LOGISTIC";
        String defaultName = mode.equals("encrypt")
                ? (aes ? "ENC_" + input.getFileName() + ".dynes" : "ENC_" + input.getFileName())
                : (input.getFileName().toString().startsWith("ENC_")
                    ? "DEC_" + input.getFileName().toString().substring(4).replaceFirst("\\.dynes$", "")
                    : "DEC_" + input.getFileName());
        JFileChooser chooser = new JFileChooser();
        Path parent = input.toAbsolutePath().getParent();
        if (parent != null) chooser.setCurrentDirectory(parent.toFile());
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            java.util.Arrays.fill(password, '\0');
            log("Operation cancelled before processing.");
            return;
        }
        Path output = chooser.getSelectedFile().toPath().toAbsolutePath();
        if (input.toAbsolutePath().normalize().equals(output.normalize())) {
            java.util.Arrays.fill(password, '\0'); showError("Input and output files must be different."); return;
        }
        if (Files.exists(output)) {
            int choice = JOptionPane.showConfirmDialog(this, "Replace existing output file?", "Confirm overwrite", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) { java.util.Arrays.fill(password, '\0'); return; }
        }

        final char[] taskPassword = password.clone();
        java.util.Arrays.fill(password, '\0');
        final long totalBytes;
        try { totalBytes = Files.size(input); }
        catch (IOException ex) { java.util.Arrays.fill(taskPassword, '\0'); showError(ex.getMessage()); return; }

        setBusy(true);
        operationStart = System.nanoTime();
        progressBar.setValue(0);
        progressBar.setString("INITIALIZING...");
        progressText.setText("0%  //  INITIALIZING");
        speedInfo.setText("SPEED: --");
        elapsedInfo.setText("ELAPSED: 00:00");
        statusLabel.setText("● PROCESSING  //  " + mode.toUpperCase());
        log("START " + mode.toUpperCase() + " // " + engine + " // " + input.getFileName());

        elapsedTimer = new Timer(250, e -> updateElapsed(totalBytes));
        elapsedTimer.start();

        activeWorker = new SwingWorker<>() {
            @Override protected ProcessResult doInBackground() throws Exception {
                AesGcmFileCipher.ProgressListener listener = (done, total) -> {
                    int percent = total <= 0 ? 100 : (int) Math.min(100, done * 100 / total);
                    setProgress(percent);
                    long elapsed = Math.max(1, (System.nanoTime() - operationStart) / 1_000_000);
                    double speed = done / 1024.0 / (elapsed / 1000.0);
                    SwingUtilities.invokeLater(() -> speedInfo.setText(String.format("SPEED: %.1f KB/s", speed)));
                };
                if (aes) {
                    if (mode.equals("encrypt")) AesGcmFileCipher.encrypt(input, output, taskPassword, listener, this::isCancelled);
                    else AesGcmFileCipher.decrypt(input, output, taskPassword, listener, this::isCancelled);
                } else {
                    DynesCipher cipher = new DynesCipher(new String(taskPassword), roundsSlider.getValue(),
                            algorithmBox.getSelectedIndex() == 1 ? "standard" : "chaos");
                    DynesCipher.ProgressListener legacyListener = listener::onProgress;
                    cipher.processFile(input, output, mode, legacyListener, this::isCancelled);
                }
                return new ProcessResult(Files.size(output), sha256(output));
            }

            @Override protected void done() {
                if (elapsedTimer != null) elapsedTimer.stop();
                java.util.Arrays.fill(taskPassword, '\0');
                long elapsed = Math.max(0, (System.nanoTime() - operationStart) / 1_000_000);
                try {
                    ProcessResult result = get();
                    progressBar.setValue(100);
                    progressBar.setString("COMPLETE");
                    progressText.setText("100%  //  COMPLETE");
                    statusLabel.setText("● SYSTEM ONLINE  //  OPERATION COMPLETE");
                    speedInfo.setText("OUTPUT: " + formatBytes(result.bytes));
                    elapsedInfo.setText("ELAPSED: " + formatDuration(elapsed));
                    log("SUCCESS // OUTPUT: " + output.getFileName());
                    log("SHA-256: " + result.sha256);
                    if (aes && mode.equals("decrypt")) log("AES-GCM AUTHENTICATION PASSED // FILE INTEGRITY VERIFIED");
                    OperationHistory.record(mode.toUpperCase(), engine, input.getFileName().toString(),
                            output.getFileName().toString(), result.bytes, elapsed, "SUCCESS");
                    JOptionPane.showMessageDialog(DynesApp.this,
                            "Operation completed successfully.\n\nOutput: " + output + "\nSHA-256: " + result.sha256,
                            "DyNES // SUCCESS", JOptionPane.INFORMATION_MESSAGE);
                } catch (CancellationException ex) {
                    progressBar.setString("CANCELLED");
                    statusLabel.setText("● SYSTEM ONLINE  //  OPERATION CANCELLED");
                    log("OPERATION CANCELLED BY USER.");
                    OperationHistory.record(mode.toUpperCase(), engine, input.getFileName().toString(),
                            output.getFileName().toString(), totalBytes, elapsed, "CANCELLED");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt(); finishFailure(ex, mode, engine, input, output, totalBytes, elapsed);
                } catch (ExecutionException ex) {
                    finishFailure(ex.getCause() == null ? ex : ex.getCause(), mode, engine, input, output, totalBytes, elapsed);
                } finally {
                    setBusy(false);
                    activeWorker = null;
                    statusLabel.setText("● SYSTEM ONLINE  //  ENCRYPTION CORE READY");
                }
            }
        };
        activeWorker.addPropertyChangeListener(event -> {
            if ("progress".equals(event.getPropertyName())) {
                int value = (Integer) event.getNewValue();
                progressBar.setValue(value);
                progressBar.setString(value + "%");
                progressText.setText(value + "%  //  PROCESSING");
            }
        });
        activeWorker.execute();
    }

    private void finishFailure(Throwable error, String mode, String engine, Path input,
                               Path output, long bytes, long elapsed) {
        String message = error == null || error.getMessage() == null ? "Unknown error." : error.getMessage();
        progressBar.setString("FAILED");
        statusLabel.setText("● WARNING  //  OPERATION FAILED");
        log("FAILURE // " + message);
        OperationHistory.record(mode.toUpperCase(), engine, input.getFileName().toString(),
                output.getFileName().toString(), bytes, elapsed, "FAILED: " + message);
        JOptionPane.showMessageDialog(this, message, "DyNES // OPERATION FAILED", JOptionPane.ERROR_MESSAGE);
    }

    private void updateElapsed(long totalBytes) {
        long elapsed = Math.max(0, (System.nanoTime() - operationStart) / 1_000_000);
        elapsedInfo.setText("ELAPSED: " + formatDuration(elapsed));
    }

    private void cancelOperation() {
        if (activeWorker != null && !activeWorker.isDone()) {
            log("CANCELLATION REQUESTED...");
            cancelButton.setEnabled(false);
            activeWorker.cancel(true);
        }
    }

    private void setBusy(boolean busy) {
        encryptButton.setEnabled(!busy);
        decryptButton.setEnabled(!busy);
        cancelButton.setEnabled(busy);
        fileField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        confirmField.setEnabled(!busy);
        showPassword.setEnabled(!busy);
        algorithmBox.setEnabled(!busy);
        roundsSlider.setEnabled(!busy && algorithmBox.getSelectedIndex() != 0);
    }

    private void showHistory() {
        try {
            JTextArea area = new JTextArea(String.join("\n", OperationHistory.readAll()), 18, 90);
            area.setEditable(false);
            area.setBackground(INPUT_BG);
            area.setForeground(GREEN);
            area.setFont(new Font("Consolas", Font.PLAIN, 11));
            JScrollPane scroll = new JScrollPane(area);
            JOptionPane.showMessageDialog(this, scroll, "DyNES // OPERATION HISTORY", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) { showError("Unable to read history: " + ex.getMessage()); }
    }

    private void showError(String message) {
        log("ERROR // " + message);
        JOptionPane.showMessageDialog(this, message, "DyNES // INPUT ERROR", JOptionPane.WARNING_MESSAGE);
    }

    private void log(String message) {
        if (terminal == null) return;
        terminal.append("> " + message + System.lineSeparator());
        terminal.setCaretPosition(terminal.getDocument().getLength());
    }

    private static String sha256(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var in = Files.newInputStream(path)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        return java.util.HexFormat.of().formatHex(digest.digest());
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private static String formatDuration(long millis) {
        Duration d = Duration.ofMillis(millis);
        return String.format("%02d:%02d", d.toMinutes(), d.toSecondsPart());
    }

    private record ProcessResult(long bytes, String sha256) { }

    private static class NeuralPanel extends JPanel {
        private final double[][] nodes = new double[34][2];
        private final double[] vx = new double[34];
        private final double[] vy = new double[34];
        private final Timer timer;

        NeuralPanel() {
            setOpaque(false);
            for (int i = 0; i < nodes.length; i++) {
                nodes[i][0] = Math.random();
                nodes[i][1] = Math.random();
                vx[i] = (Math.random() > .5 ? 1 : -1) * (.0008 + Math.random() * .0012);
                vy[i] = (Math.random() > .5 ? 1 : -1) * (.0008 + Math.random() * .0012);
            }
            timer = new Timer(35, e -> { moveNodes(); repaint(); });
            timer.start();
        }

        private void moveNodes() {
            for (int i = 0; i < nodes.length; i++) {
                nodes[i][0] += vx[i]; nodes[i][1] += vy[i];
                if (nodes[i][0] < .02 || nodes[i][0] > .98) vx[i] *= -1;
                if (nodes[i][1] < .02 || nodes[i][1] > .98) vy[i] *= -1;
            }
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < nodes.length; i++) {
                int x1 = (int) (nodes[i][0] * getWidth());
                int y1 = (int) (nodes[i][1] * getHeight());
                for (int j = i + 1; j < nodes.length; j++) {
                    int x2 = (int) (nodes[j][0] * getWidth());
                    int y2 = (int) (nodes[j][1] * getHeight());
                    double distance = Point.distance(x1, y1, x2, y2);
                    if (distance < 105) {
                        int alpha = (int) (70 * (1 - distance / 105));
                        g.setColor(new Color(0, 220, 75, Math.max(0, alpha)));
                        g.drawLine(x1, y1, x2, y2);
                    }
                }
                g.setColor(new Color(90, 255, 130, 210));
                g.fillOval(x1 - 2, y1 - 2, 5, 5);
            }
            g.setFont(new Font("Consolas", Font.BOLD, 10));
            g.setColor(GREEN);
            g.drawString("NEURAL_CORE_ACTIVE", 12, getHeight() - 18);
            g.dispose();
        }

        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }
    }
}
