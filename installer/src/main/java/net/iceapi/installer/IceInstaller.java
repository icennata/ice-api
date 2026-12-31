package net.iceapi.installer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.List;

public final class IceInstaller extends JFrame {

    private static final String AUTHOR = "Icen";
    private static final String DISCORD = "icennator";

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

    public IceInstaller() {
        super("Ice Installer - by " + AUTHOR + " (discord: " + DISCORD + ")");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(640, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(0x0b, 0x0f, 0x14));
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("Ice Installer");
        title.setForeground(new Color(0x7c, 0xc6, 0xff));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel sub = new JLabel("Installs Fabric loader + Ice API - by Icen - discord: icennator");
        sub.setForeground(new Color(0xa8, 0xdc, 0xff));
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private JComponent buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(10, 16, 10, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Minecraft version:"), c);
        c.gridx = 1; p.add(mcBox, c);
        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Install folder:"), c);
        c.gridx = 1; p.add(dirField, c);
        c.gridx = 2;
        JButton browse = new JButton("...");
        browse.addActionListener(this::onBrowse);
        p.add(browse, c);
        c.gridx = 1; c.gridy = 2; p.add(createProfile, c);
        c.gridx = 1; c.gridy = 3; p.add(copyApiJar, c);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 3; c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.weightx = 1;
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        p.add(new JScrollPane(logArea), c);
        return p;
    }

    private JComponent buildFooter() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBorder(new EmptyBorder(6, 16, 12, 16));
        bar.setStringPainted(true);
        p.add(bar, BorderLayout.CENTER);
        JButton install = new JButton("Install");
        install.setBackground(new Color(0x7c, 0xc6, 0xff));
        install.setForeground(Color.BLACK);
        install.addActionListener(this::onInstall);
        p.add(install, BorderLayout.EAST);
        return p;
    }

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
        new Thread(() -> runInstall(mc, dir), "ice-installer").start();
    }

    private void runInstall(String mc, Path dir) {
        try {
            log("=== Ice Installer start ===");
            log("Target: " + dir);
            log("MC version: " + mc);
            if (!Files.isDirectory(dir)) throw new IOException("Install folder not found: " + dir);
            step(10, "resolving fabric loader version");
            String loaderVer = resolveLatestLoader(mc);
            log("Fabric loader: " + loaderVer);
            if (createProfile.isSelected()) {
                step(35, "writing launcher profile");
                writeFabricProfile(dir, mc, loaderVer);
                log("Wrote version profile fabric-loader-" + loaderVer + "-" + mc);
            }
            if (copyApiJar.isSelected()) {
                step(65, "downloading Ice API jar");
                Path mods = dir.resolve("mods");
                Files.createDirectories(mods);
                Path target = mods.resolve("ice-api-0.1.0.jar");
                downloadTo(new URL(ICE_API_JAR_URL), target);
                log("Installed " + target.getFileName());
            }
            step(100, "done");
            log("=== Install complete ===");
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
        log("[" + pct + "%] " + msg);
    }

    private void log(String s) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(s + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new IceInstaller().setVisible(true));
    }
}
