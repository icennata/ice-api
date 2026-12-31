package net.iceapi.installer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.List;

public final class IceInstaller extends JFrame {

    private static final String AUTHOR = "Icen";
    private static final String DISCORD = "icennator";

    // --- Paper/ink palette, matched to icennata.github.io/ice-api ---
    private static final Color PAGE   = new Color(0xf5, 0xf1, 0xea);
    private static final Color PAPER  = new Color(0xed, 0xe6, 0xd9);
    private static final Color INK    = new Color(0x0d, 0x11, 0x16);
    private static final Color RULE   = new Color(0xcb, 0xc2, 0xb0);
    private static final Color MUTED  = new Color(0x6a, 0x65, 0x58);
    private static final Color ICE    = new Color(0x3a, 0x7f, 0xb8);
    private static final Color MARK   = new Color(0xc2, 0x5a, 0x2c);

    private static final Font SERIF = loadFont("Georgia", Font.PLAIN, 28);
    private static final Font SERIF_IT = loadFont("Georgia", Font.ITALIC | Font.BOLD, 28);
    private static final Font BODY  = loadFont("SansSerif", Font.PLAIN, 13);
    private static final Font BODY_B = loadFont("SansSerif", Font.BOLD, 13);
    private static final Font MONO  = loadFont("Monospaced", Font.PLAIN, 11);
    private static final Font LABEL = loadFont("SansSerif", Font.PLAIN, 11);

    private static final List<String> MC_VERSIONS = List.of("1.21.1", "1.21", "1.20.1");
    private static final String FABRIC_META = "https://meta.fabricmc.net/v2/versions/loader";
    private static final String ICE_API_JAR_URL =
            "https://github.com/icennata/ice-api/releases/latest/download/ice-api-0.1.0.jar";

    private final JComboBox<String> mcBox = new JComboBox<>(MC_VERSIONS.toArray(new String[0]));
    private final JTextField dirField = new JTextField(defaultMinecraftDir().toString(), 28);
    private final JCheckBox createProfile = new JCheckBox("Create launcher profile", true);
    private final JCheckBox copyApiJar    = new JCheckBox("Install Ice API jar into /mods", true);
    private final JTextArea logArea = new JTextArea(10, 48);
    private final JProgressBar bar = new JProgressBar();
    private final JButton installBtn = new JButton("Install");

    public IceInstaller() {
        super("Ice Installer");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 560);
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
        getContentPane().setBackground(PAGE);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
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

        JLabel sub = new JLabel("A quiet installer for Ice API \u00b7 Fabric 1.21");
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
        left.add(title);
        left.add(sub);
        left.add(issue);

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
        c.fill = GridBagConstraints.NONE;

        // -- field labels in mono + MARK, like the site's section tags --
        c.gridx = 0; c.gridy = 0; p.add(fieldLabel("MINECRAFT VERSION"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; p.add(styleCombo(mcBox), c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(fieldLabel("INSTALL FOLDER"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(styleField(dirField), c);
        c.gridx = 2; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        JButton browse = ghostButton("Browse\u2026");
        browse.addActionListener(this::onBrowse);
        p.add(browse, c);

        c.gridx = 1; c.gridy = 2; c.gridwidth = 2; c.insets = new Insets(14, 0, 2, 0);
        p.add(styleCheck(createProfile), c);
        c.gridx = 1; c.gridy = 3; c.insets = new Insets(2, 0, 14, 0);
        p.add(styleCheck(copyApiJar), c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 3;
        c.insets = new Insets(10, 0, 6, 0);
        p.add(fieldLabel("\u00A7 LOG"), c);

        c.gridx = 0; c.gridy = 5; c.gridwidth = 3;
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

        JLabel license = new JLabel("MIT \u00b7 2026 \u00b7 built by " + AUTHOR);
        license.setFont(LABEL);
        license.setForeground(MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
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
        b.setFont(BODY);
        b.setForeground(INK);
        b.setBackground(PAGE);
        b.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, INK),
                new EmptyBorder(6, 14, 6, 14)));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        return b;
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

    // ---- actions ----
    private void onBrowse(ActionEvent e) {
        JFileChooser fc = new JFileChooser(dirField.getText());
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirField.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }

    private void onInstall(ActionEvent e) {
        String mc = (String) mcBox.getSelectedItem();
        Path dir = Paths.get(dirField.getText());
        installBtn.setEnabled(false);
        new Thread(() -> {
            try { runInstall(mc, dir); }
            finally { SwingUtilities.invokeLater(() -> installBtn.setEnabled(true)); }
        }, "ice-installer").start();
    }

    private void runInstall(String mc, Path dir) {
        try {
            log("\u00a7 Ice Installer \u00b7 start");
            log("   target : " + dir);
            log("   version: " + mc);
            if (!Files.isDirectory(dir)) throw new IOException("Install folder not found: " + dir);

            step(10, "resolving fabric loader version");
            String loaderVer = resolveLatestLoader(mc);
            log("   loader : " + loaderVer);

            if (createProfile.isSelected()) {
                step(35, "writing launcher profile");
                writeFabricProfile(dir, mc, loaderVer);
                log("   profile: fabric-loader-" + loaderVer + "-" + mc);
            }
            if (copyApiJar.isSelected()) {
                step(65, "downloading Ice API jar");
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

    private String resolveLatestLoader(String mc) throws IOException {
        URL u = new URL(FABRIC_META + "/" + mc);
        try (InputStream in = u.openStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            in.transferTo(out);
            String json = out.toString("UTF-8");
            int i = json.indexOf("\"version\":\"");
            if (i < 0) throw new IOException("bad fabric meta response");
            int start = i + "\"version\":\"".length();
            int end = json.indexOf('"', start);
            return json.substring(start, end);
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

    private static Path defaultMinecraftDir() {
        String os = System.getProperty("os.name").toLowerCase();
        String home = System.getProperty("user.home");
        if (os.contains("win")) return Paths.get(System.getenv("APPDATA"), ".minecraft");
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

    private static Font loadFont(String name, int style, int size) {
        return new Font(name, style, size);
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
