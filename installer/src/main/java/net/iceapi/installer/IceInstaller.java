package net.iceapi.installer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IceInstaller extends JFrame {

    private static final String AUTHOR = "Icen";
    private static final String DISCORD = "icennator";

    private static final Color PAGE  = new Color(0xf5, 0xf1, 0xea);
    private static final Color PAPER = new Color(0xed, 0xe6, 0xd9);
    private static final Color INK   = new Color(0x0d, 0x11, 0x16);
    private static final Color RULE  = new Color(0xcb, 0xc2, 0xb0);
    private static final Color MUTED = new Color(0x6a, 0x65, 0x58);
    private static final Color ICE   = new Color(0x3a, 0x7f, 0xb8);
    private static final Color MARK  = new Color(0xc2, 0x5a, 0x2c);

    private static final Font SERIF_IT = new Font("Georgia", Font.ITALIC | Font.BOLD, 28);
    private static final Font BODY     = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font BODY_B   = new Font("SansSerif", Font.BOLD, 13);
    private static final Font MONO     = new Font("Monospaced", Font.PLAIN, 11);
    private static final Font LABEL    = new Font("SansSerif", Font.PLAIN, 11);

    private static final String FABRIC_META = "https://meta.fabricmc.net/v2/versions";
    private static final String ICE_API_JAR_URL =
            "https://github.com/icennata/ice-api/releases/latest/download/ice-api-0.1.0.jar";
    private static final DateTimeFormatter SNAP_FMT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final JComboBox<String> mcBox     = new JComboBox<>();
    private final JComboBox<String> loaderBox = new JComboBox<>();
    private final JTextField dirField = new JTextField(defaultMinecraftDir().toString(), 28);
    private final JCheckBox backupMods    = new JCheckBox("Back up existing /mods to a snapshot", true);
    private final JCheckBox createProfile = new JCheckBox("Create launcher profile", true);
    private final JCheckBox copyApiJar    = new JCheckBox("Install Ice API jar into /mods", true);
    private final JTextArea logArea = new JTextArea(10, 48);
    private final JProgressBar bar  = new JProgressBar();
    private final JButton installBtn = new JButton("Install");
    private final JButton previewBtn = new JButton("Preview");
    private final JButton restoreBtn = new JButton("Restore last snapshot");

    public IceInstaller() {
        super("Ice Installer");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 640);
        setMinimumSize(new Dimension(720, 540));
        setLocationRelativeTo(null);
        getContentPane().setBackground(PAGE);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        mcBox.addActionListener(e -> refreshLoaders());
        SwingUtilities.invokeLater(this::bootMeta);
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PAGE);
        p.setBorder(new CompoundBorder(
                new EmptyBorder(32, 40, 24, 40),
                new MatteBorder(0, 0, 1, 0, RULE)));

        JLabel title = new JLabel("Ice Installer");
        title.setFont(SERIF_IT.deriveFont(36f));
        title.setForeground(INK);

        JLabel sub = new JLabel("A quiet installer for Ice API \u00b7 Fabric \u00b7 Minecraft");
        sub.setFont(BODY);
        sub.setForeground(MUTED);
        sub.setBorder(new EmptyBorder(6, 0, 10, 0));

        JLabel issue = new JLabel("NO. 0.1.0   \u00b7   AUTHOR " + AUTHOR.toUpperCase() + "   \u00b7   DISCORD " + DISCORD.toUpperCase());
        issue.setFont(LABEL);
        issue.setForeground(MARK);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        issue.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title); left.add(sub); left.add(issue);

        p.add(left, BorderLayout.WEST);
        return p;
    }

    private JComponent buildBody() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(PAGE);
        p.setBorder(new EmptyBorder(28, 40, 20, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 0, 8, 10);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;

        c.gridx = 0; c.gridy = row; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(fieldLabel("MINECRAFT VERSION"), c);
        c.gridx = 1; c.gridwidth = 2; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(styleCombo(mcBox), c);
        row++;

        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(fieldLabel("FABRIC LOADER"), c);
        c.gridx = 1; c.gridwidth = 2; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(styleCombo(loaderBox), c);
        row++;

        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(fieldLabel("INSTALL FOLDER"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(styleField(dirField), c);
        c.gridx = 2; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        JButton browse = ghostButton("Browse\u2026");
        browse.addActionListener(this::onBrowse);
        p.add(browse, c);
        row++;

        c.gridx = 1; c.gridy = row; c.gridwidth = 2; c.insets = new Insets(14, 0, 2, 0);
        p.add(styleCheck(backupMods), c);    row++;
        c.gridx = 1; c.gridy = row; c.insets = new Insets(2, 0, 2, 0);
        p.add(styleCheck(createProfile), c); row++;
        c.gridx = 1; c.gridy = row; c.insets = new Insets(2, 0, 14, 0);
        p.add(styleCheck(copyApiJar), c);    row++;

        c.gridx = 0; c.gridy = row; c.gridwidth = 3; c.insets = new Insets(10, 0, 6, 0);
        p.add(fieldLabel("\u00A7 LOG"), c); row++;

        c.gridx = 0; c.gridy = row; c.gridwidth = 3;
        c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        logArea.setEditable(false);
        logArea.setFont(MONO);
        logArea.setBackground(INK);
        logArea.setForeground(new Color(0xe6, 0xe2, 0xd8));
        logArea.setCaretColor(PAGE);
        logArea.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(new MatteBorder(1, 1, 1, 1, INK));
        sp.getViewport().setBackground(INK);
        p.add(sp, c);

        return p;
    }

    private JComponent buildFooter() {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setBackground(PAGE);
        p.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, RULE),
                new EmptyBorder(16, 40, 24, 40)));

        bar.setStringPainted(true);
        bar.setFont(LABEL);
        bar.setForeground(ICE);
        bar.setBackground(PAPER);
        bar.setBorder(new MatteBorder(1, 1, 1, 1, RULE));
        bar.setPreferredSize(new Dimension(300, 26));

        styleInstall(installBtn);
        installBtn.addActionListener(this::onInstall);

        ghostStyle(previewBtn);
        previewBtn.addActionListener(this::onPreview);

        ghostStyle(restoreBtn);
        restoreBtn.addActionListener(this::onRestore);

        JLabel license = new JLabel("MIT \u00b7 2026 \u00b7 built by " + AUTHOR + " \u00b7 discord: " + DISCORD);
        license.setFont(LABEL);
        license.setForeground(MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(restoreBtn);
        right.add(previewBtn);
        right.add(installBtn);

        JPanel leftFoot = new JPanel(new BorderLayout());
        leftFoot.setOpaque(false);
        leftFoot.add(bar, BorderLayout.CENTER);
        leftFoot.add(license, BorderLayout.SOUTH);

        p.add(leftFoot, BorderLayout.CENTER);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ---- styling helpers ----
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL);
        l.setForeground(MARK);
        l.setBorder(new EmptyBorder(0, 0, 0, 12));
        return l;
    }
    private JTextField styleField(JTextField f) {
        f.setFont(MONO.deriveFont(12f));
        f.setBackground(PAPER);
        f.setForeground(INK);
        f.setCaretColor(INK);
        f.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, RULE),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }
    private JComboBox<String> styleCombo(JComboBox<String> cb) {
        cb.setFont(BODY);
        cb.setBackground(PAPER);
        cb.setForeground(INK);
        cb.setBorder(new MatteBorder(1, 1, 1, 1, RULE));
        return cb;
    }
    private JCheckBox styleCheck(JCheckBox c) {
        c.setOpaque(false);
        c.setFont(BODY);
        c.setForeground(INK);
        c.setFocusPainted(false);
        return c;
    }
    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        ghostStyle(b);
        return b;
    }
    private void ghostStyle(JButton b) {
        b.setFont(BODY);
        b.setForeground(INK);
        b.setBackground(PAGE);
        b.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, INK),
                new EmptyBorder(8, 16, 8, 16)));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
    }
    private void styleInstall(JButton b) {
        b.setFont(BODY_B);
        b.setForeground(PAGE);
        b.setBackground(INK);
        b.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, INK),
                new EmptyBorder(10, 28, 10, 28)));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(MARK);
                b.setBorder(new CompoundBorder(new MatteBorder(1,1,1,1,MARK), new EmptyBorder(10,28,10,28)));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(INK);
                b.setBorder(new CompoundBorder(new MatteBorder(1,1,1,1,INK), new EmptyBorder(10,28,10,28)));
            }
        });
    }

    // ---- live meta fetch ----
    private void bootMeta() {
        log("\u00a7 loading Fabric meta\u2026");
        new Thread(() -> {
            try {
                List<String> mcs = fetchGameVersions();
                SwingUtilities.invokeLater(() -> {
                    mcBox.removeAllItems();
                    for (String v : mcs) mcBox.addItem(v);
                    if (!mcs.isEmpty()) mcBox.setSelectedIndex(0);
                    log("   " + mcs.size() + " stable Minecraft versions loaded");
                });
            } catch (Exception ex) {
                log("WARN: Fabric meta offline, using fallback list");
                SwingUtilities.invokeLater(() -> {
                    mcBox.removeAllItems();
                    for (String v : List.of("1.21.4","1.21.3","1.21.1","1.21","1.20.4","1.20.1")) mcBox.addItem(v);
                    refreshLoaders();
                });
            }
        }, "ice-meta").start();
    }

    private void refreshLoaders() {
        String mc = (String) mcBox.getSelectedItem();
        if (mc == null) return;
        new Thread(() -> {
            try {
                List<String> loaders = fetchLoaders(mc);
                SwingUtilities.invokeLater(() -> {
                    loaderBox.removeAllItems();
                    for (String v : loaders) loaderBox.addItem(v);
                    if (!loaders.isEmpty()) loaderBox.setSelectedIndex(0);
                });
            } catch (Exception ex) {
                log("WARN: could not load loader list for " + mc);
            }
        }, "ice-loader").start();
    }

    private List<String> fetchGameVersions() throws IOException {
        String json = httpGet(FABRIC_META + "/game").replaceAll("\\s+", "");
        List<String> out = new ArrayList<>();
        Matcher m = Pattern.compile("\\{\"version\":\"([^\"]+)\",\"stable\":(true|false)\\}").matcher(json);
        while (m.find()) {
            if ("true".equals(m.group(2))) out.add(m.group(1));
        }
        return out;
    }

    private List<String> fetchLoaders(String mc) throws IOException {
        String json = httpGet(FABRIC_META + "/loader/" + mc).replaceAll("\\s+", "");
        List<String> out = new ArrayList<>();
        Matcher m = Pattern.compile("\"version\":\"([0-9][^\"]+)\",\"stable\":(true|false)").matcher(json);
        while (m.find()) {
            if ("true".equals(m.group(2))) out.add(m.group(1));
            if (out.size() >= 10) break;
        }
        if (out.isEmpty()) {
            Matcher f = Pattern.compile("\"version\":\"([0-9][^\"]+)\"").matcher(json);
            while (f.find() && out.size() < 10) out.add(f.group(1));
        }
        return out;
    }

    private String httpGet(String url) throws IOException {
        try (InputStream in = new URL(url).openStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            in.transferTo(out);
            return out.toString("UTF-8");
        }
    }

    // ---- actions ----
    private void onBrowse(ActionEvent e) {
        JFileChooser fc = new JFileChooser(dirField.getText());
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirField.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }

    private void onPreview(ActionEvent e) {
        String mc = (String) mcBox.getSelectedItem();
        String loader = (String) loaderBox.getSelectedItem();
        Path dir = Paths.get(dirField.getText());
        if (mc == null || loader == null) {
            JOptionPane.showMessageDialog(this, "Pick a Minecraft version and loader first.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("The following changes WILL be made when you click Install:\n\n");
        sb.append("Target:   ").append(dir).append("\n");
        sb.append("Version:  ").append(mc).append("\n");
        sb.append("Loader:   fabric-loader-").append(loader).append("-").append(mc).append("\n\n");
        if (backupMods.isSelected()) {
            sb.append("  + copy  ").append(dir.resolve("mods")).append("/*\n");
            sb.append("          -> ").append(dir.resolve("ice-backups").resolve("snap-<timestamp>")).append("/\n");
        }
        if (createProfile.isSelected()) {
            String id = "fabric-loader-" + loader + "-" + mc;
            sb.append("  + write ").append(dir.resolve("versions").resolve(id).resolve(id + ".json")).append("\n");
        }
        if (copyApiJar.isSelected()) {
            sb.append("  + fetch ").append(ICE_API_JAR_URL).append("\n");
            sb.append("          -> ").append(dir.resolve("mods").resolve("ice-api-0.1.0.jar")).append("\n");
        }
        sb.append("\nNothing has happened yet. Click Install to proceed.");
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false); ta.setFont(MONO); ta.setBackground(PAPER); ta.setForeground(INK);
        ta.setBorder(new EmptyBorder(12, 14, 12, 14));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Preview install",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onRestore(ActionEvent e) {
        Path dir = Paths.get(dirField.getText());
        Path backups = dir.resolve("ice-backups");
        if (!Files.isDirectory(backups)) {
            JOptionPane.showMessageDialog(this, "No snapshots to restore.");
            return;
        }
        try {
            Path latest = Files.list(backups)
                    .filter(Files::isDirectory)
                    .max(Comparator.comparing(IceInstaller::safeMtime))
                    .orElse(null);
            if (latest == null) {
                JOptionPane.showMessageDialog(this, "No snapshots to restore.");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                    "Restore from snapshot:\n" + latest + "\n\nThis will REPLACE your current /mods folder.",
                    "Restore snapshot", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            installBtn.setEnabled(false);
            new Thread(() -> {
                try {
                    Path mods = dir.resolve("mods");
                    if (Files.isDirectory(mods)) deleteRecursive(mods);
                    Files.createDirectories(mods);
                    copyAll(latest, mods);
                    log("\u00a7 restored snapshot " + latest.getFileName());
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, "Restored.", "Done",
                                    JOptionPane.INFORMATION_MESSAGE));
                } catch (Exception ex) {
                    log("ERROR restore: " + ex.getMessage());
                } finally {
                    SwingUtilities.invokeLater(() -> installBtn.setEnabled(true));
                }
            }, "ice-restore").start();
        } catch (IOException ex) {
            log("ERROR: " + ex.getMessage());
        }
    }

    private void onInstall(ActionEvent e) {
        String mc = (String) mcBox.getSelectedItem();
        String loader = (String) loaderBox.getSelectedItem();
        Path dir = Paths.get(dirField.getText());
        if (mc == null || loader == null) {
            JOptionPane.showMessageDialog(this, "Pick a Minecraft version and loader first.");
            return;
        }
        installBtn.setEnabled(false);
        new Thread(() -> {
            try { runInstall(mc, loader, dir); }
            finally { SwingUtilities.invokeLater(() -> installBtn.setEnabled(true)); }
        }, "ice-installer").start();
    }

    private void runInstall(String mc, String loader, Path dir) {
        try {
            log("\u00a7 Ice Installer \u00b7 start");
            log("   target : " + dir);
            log("   version: " + mc);
            log("   loader : " + loader);
            if (!Files.isDirectory(dir)) throw new IOException("Install folder not found: " + dir);

            if (backupMods.isSelected()) {
                step(15, "backing up /mods");
                Path mods = dir.resolve("mods");
                if (Files.isDirectory(mods) && Files.list(mods).findAny().isPresent()) {
                    Path snap = dir.resolve("ice-backups").resolve("snap-" + LocalDateTime.now().format(SNAP_FMT));
                    Files.createDirectories(snap);
                    copyAll(mods, snap);
                    log("   snapshot: " + snap);
                } else {
                    log("   /mods was empty, no backup needed");
                }
            }

            if (createProfile.isSelected()) {
                step(45, "writing launcher profile");
                writeFabricProfile(dir, mc, loader);
                log("   profile : fabric-loader-" + loader + "-" + mc);
            }

            if (copyApiJar.isSelected()) {
                step(75, "downloading Ice API jar");
                Path mods = dir.resolve("mods");
                Files.createDirectories(mods);
                Path target = mods.resolve("ice-api-0.1.0.jar");
                downloadTo(new URL(ICE_API_JAR_URL), target);
                log("   installed: " + target.getFileName());
            }

            step(100, "done");
            log("\u00a7 complete");
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this,
                            "Ice API installed.\nLaunch the Minecraft launcher and pick the fabric profile.",
                            "Done", JOptionPane.INFORMATION_MESSAGE));
        } catch (Exception ex) {
            log("ERROR: " + ex.getMessage());
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Install failed", JOptionPane.ERROR_MESSAGE));
        }
    }

    private void writeFabricProfile(Path mcDir, String mc, String loader) throws IOException {
        String id = "fabric-loader-" + loader + "-" + mc;
        Path verDir = mcDir.resolve("versions").resolve(id);
        Files.createDirectories(verDir);
        String json = "{\n" +
                "  \"id\": \"" + id + "\",\n" +
                "  \"inheritsFrom\": \"" + mc + "\",\n" +
                "  \"type\": \"release\",\n" +
                "  \"mainClass\": \"net.fabricmc.loader.impl.launch.knot.KnotClient\",\n" +
                "  \"arguments\": { \"game\": [], \"jvm\": [] },\n" +
                "  \"libraries\": [\n" +
                "    { \"name\": \"net.fabricmc:fabric-loader:" + loader + "\",\n" +
                "      \"url\": \"https://maven.fabricmc.net/\" }\n" +
                "  ]\n" +
                "}\n";
        Files.writeString(verDir.resolve(id + ".json"), json);
    }

    private void downloadTo(URL url, Path target) throws IOException {
        try (InputStream in = url.openStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void copyAll(Path from, Path to) throws IOException {
        Files.walk(from).forEach(src -> {
            try {
                Path rel = from.relativize(src);
                Path dst = to.resolve(rel.toString());
                if (Files.isDirectory(src)) Files.createDirectories(dst);
                else Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) { throw new RuntimeException(e); }
        });
    }

    private static void deleteRecursive(Path p) throws IOException {
        if (!Files.exists(p)) return;
        Files.walk(p)
                .sorted(Comparator.reverseOrder())
                .forEach(x -> { try { Files.delete(x); } catch (IOException ignored) {} });
    }

    private static long safeMtime(Path p) {
        try {
            BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class);
            return a.lastModifiedTime().toMillis();
        } catch (IOException e) { return 0L; }
    }

    private static Path defaultMinecraftDir() {
        String os = System.getProperty("os.name").toLowerCase();
        String home = System.getProperty("user.home");
        if (os.contains("win")) {
            String appdata = System.getenv("APPDATA");
            if (appdata != null) return Paths.get(appdata, ".minecraft");
            return Paths.get(home, "AppData", "Roaming", ".minecraft");
        }
        if (os.contains("mac")) return Paths.get(home, "Library", "Application Support", "minecraft");
        return Paths.get(home, ".minecraft");
    }

    private void step(int pct, String msg) {
        SwingUtilities.invokeLater(() -> { bar.setValue(pct); bar.setString(msg); });
        log("   [" + String.format("%3d", pct) + "%] " + msg);
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private static class CompoundBorder extends javax.swing.border.CompoundBorder {
        CompoundBorder(javax.swing.border.Border outer, javax.swing.border.Border inner) { super(outer, inner); }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        UIManager.put("ToolTip.background", PAPER);
        UIManager.put("ToolTip.foreground", INK);
        SwingUtilities.invokeLater(() -> new IceInstaller().setVisible(true));
    }
}
