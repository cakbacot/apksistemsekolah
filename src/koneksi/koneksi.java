package koneksi;

import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingConstants;

/**
 * Koneksi database terpusat dengan dukungan otomatis MariaDB Portable (tanpa XAMPP/MySQL eksternal).
 */
public class koneksi {

    public static Connection con;
    public static Statement stm;

    private static Connection connection = null;
    private static boolean shutdownHookRegistered = false;
    private static boolean startedEmbeddedServer = false;
    private static File activeMariaDbDir = null;

    private static final String DB_NAME = "db_sekolah";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private static final int EMBEDDED_PORT = 13306;
    private static final int DEFAULT_PORT = 13306;

    public static synchronized Connection getConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                return connection;
            }
        } catch (SQLException ignore) {
            connection = null;
        }

        File mariaDbDir = findMariaDbDir();
        if (mariaDbDir != null) {
            activeMariaDbDir = mariaDbDir;
            connection = connectEmbeddedMariaDb(mariaDbDir);
            if (connection != null) {
                ensureTransaksiSchema(connection);
                con = connection;
                return connection;
            }
        }

        // Fallback ke MySQL/XAMPP lokal standar (port 3306) bila folder mariadb portable tidak ada
        MysqlDataSource data = new MysqlDataSource();
        data.setServerName("127.0.0.1");
        data.setPortNumber(DEFAULT_PORT);
        data.setDatabaseName(DB_NAME);
        data.setUser(DB_USER);
        data.setPassword(DB_PASS);
        try {
            connection = data.getConnection();
            ensureTransaksiSchema(connection);
            con = connection;
            System.out.println("Koneksi Sukses (Port " + DEFAULT_PORT + ")");
        } catch (SQLException se) {
            System.out.println("Koneksi gagal " + se);
        }
        return connection;
    }

    private static void ensureTransaksiSchema(Connection conn) {
        if (conn == null) {
            return;
        }
        try (Statement st = conn.createStatement()) {
            boolean hasTable = false;
            try (ResultSet rsTbl = st.executeQuery("SHOW TABLES LIKE 'tbl_transaksi'")) {
                hasTable = rsTbl.next();
            }
            if (!hasTable) {
                st.executeUpdate("CREATE TABLE `tbl_transaksi` ("
                        + "`no_transaksi` varchar(15) NOT NULL,"
                        + "`tgl` date DEFAULT NULL,"
                        + "`nisn` varchar(15) NOT NULL,"
                        + "`jumlah_bayar` int(11) NOT NULL DEFAULT 0,"
                        + "`bulan_bayar` varchar(20) DEFAULT NULL,"
                        + "`tahun_bayar` varchar(10) DEFAULT NULL,"
                        + "PRIMARY KEY (`no_transaksi`),"
                        + "KEY `nisn` (`nisn`)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");
                return;
            }

            List<String> existingCols = new ArrayList<String>();
            try (ResultSet rsCols = st.executeQuery("SHOW COLUMNS FROM `tbl_transaksi`")) {
                while (rsCols.next()) {
                    String field = rsCols.getString("Field");
                    if (field != null) {
                        existingCols.add(field.toLowerCase());
                    }
                }
            }

            st.executeUpdate("ALTER TABLE `tbl_transaksi` "
                    + "MODIFY `no_transaksi` varchar(15) NOT NULL, "
                    + "MODIFY `nisn` varchar(15) NOT NULL");

            if (!existingCols.contains("jumlah_bayar")) {
                st.executeUpdate("ALTER TABLE `tbl_transaksi` ADD COLUMN `jumlah_bayar` int(11) NOT NULL DEFAULT 0");
            }
            if (!existingCols.contains("bulan_bayar")) {
                st.executeUpdate("ALTER TABLE `tbl_transaksi` ADD COLUMN `bulan_bayar` varchar(20) DEFAULT NULL");
            }
            if (!existingCols.contains("tahun_bayar")) {
                st.executeUpdate("ALTER TABLE `tbl_transaksi` ADD COLUMN `tahun_bayar` varchar(10) DEFAULT NULL");
            }
        } catch (Exception ex) {
            System.err.println("Peringatan sinkronisasi skema tbl_transaksi: " + ex.getMessage());
        }
    }

    private static Connection connectEmbeddedMariaDb(File mariaDbDir) {
        JWindow splash = null;
        try {
            File appStorageDir = getAppDataStorageDir();
            File dataDir = new File(appStorageDir, "mariadb-data");
            File logFile = new File(appStorageDir, "mariadb.log");
            File myIniFile = new File(appStorageDir, "my.ini");

            if (!appStorageDir.exists()) {
                appStorageDir.mkdirs();
            }

            boolean needInitDataDir = !new File(dataDir, "mysql").exists();
            boolean portAlreadyOpen = isPortOpen("127.0.0.1", EMBEDDED_PORT, 350);

            if (needInitDataDir || !portAlreadyOpen) {
                splash = showStatusSplash(needInitDataDir
                        ? "Menyiapkan database lokal pertama kali, mohon tunggu..."
                        : "Menjalankan layanan database lokal...");
            }

            writeMyIni(myIniFile, mariaDbDir, dataDir, logFile);

            if (needInitDataDir) {
                initializeSystemTables(mariaDbDir, dataDir, appStorageDir);
            }

            if (!portAlreadyOpen) {
                startMariaDbProcess(mariaDbDir, myIniFile, appStorageDir);
                startedEmbeddedServer = true;
                registerShutdownHook();
            }

            if (!waitForServerReady(EMBEDDED_PORT, 25000)) {
                throw new IOException("Server MariaDB Portable tidak merespons di port " + EMBEDDED_PORT
                        + ". Periksa log di: " + logFile.getAbsolutePath());
            }

            ensureDatabaseAndSchema(mariaDbDir, splash);

            Class.forName("com.mysql.jdbc.Driver");
            String jdbcUrl = "jdbc:mysql://127.0.0.1:" + EMBEDDED_PORT + "/" + DB_NAME
                    + "?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&autoReconnect=true";
            Connection embeddedConn = DriverManager.getConnection(jdbcUrl, DB_USER, DB_PASS);
            System.out.println("Koneksi Sukses (MariaDB Portable Port " + EMBEDDED_PORT + ")");
            return embeddedConn;

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal menyiapkan database lokal otomatis:\n" + ex.getMessage(),
                    "Kesalahan Database Lokal",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            if (splash != null) {
                splash.setVisible(false);
                splash.dispose();
            }
        }
    }

    private static void initializeSystemTables(File mariaDbDir, File dataDir, File appStorageDir) throws Exception {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        File installDbExe = new File(new File(mariaDbDir, "bin"), "mysql_install_db.exe");
        if (!installDbExe.exists()) {
            throw new IOException("File mysql_install_db.exe tidak ditemukan di " + installDbExe.getAbsolutePath());
        }

        List<String> cmd = buildHiddenCommand(mariaDbDir,
                installDbExe.getAbsolutePath(),
                "--datadir=" + dataDir.getAbsolutePath());

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(new File(mariaDbDir, "bin"));
        pb.redirectErrorStream(true);
        File initLog = new File(appStorageDir, "mariadb-init.log");
        pb.redirectOutput(initLog);

        Process p = pb.start();
        int exitCode = p.waitFor();
        if (exitCode != 0 && !new File(dataDir, "mysql").exists()) {
            throw new IOException("Inisialisasi tabel sistem MariaDB gagal (exit code " + exitCode + ").");
        }
    }

    private static void startMariaDbProcess(File mariaDbDir, File myIniFile, File appStorageDir) throws Exception {
        File mysqldExe = new File(new File(mariaDbDir, "bin"), "mysqld.exe");
        if (!mysqldExe.exists()) {
            throw new IOException("File mysqld.exe tidak ditemukan di " + mysqldExe.getAbsolutePath());
        }

        List<String> cmd = buildHiddenCommand(mariaDbDir,
                mysqldExe.getAbsolutePath(),
                "--defaults-file=" + myIniFile.getAbsolutePath());

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(new File(mariaDbDir, "bin"));
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File(appStorageDir, "mariadb-console.log")));
        pb.start();
    }

    private static void ensureDatabaseAndSchema(File mariaDbDir, JWindow splash) throws Exception {
        Class.forName("com.mysql.jdbc.Driver");
        String rootUrl = "jdbc:mysql://127.0.0.1:" + EMBEDDED_PORT + "/?characterEncoding=utf8";

        boolean needImport = false;
        try (Connection rootConn = DriverManager.getConnection(rootUrl, DB_USER, DB_PASS);
             Statement st = rootConn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
        }

        String dbUrl = "jdbc:mysql://127.0.0.1:" + EMBEDDED_PORT + "/" + DB_NAME + "?characterEncoding=utf8";
        try (Connection dbConn = DriverManager.getConnection(dbUrl, DB_USER, DB_PASS);
             Statement st = dbConn.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES LIKE 'users'")) {
            if (!rs.next()) {
                needImport = true;
            }
        }

        if (needImport) {
            if (splash == null) {
                splash = showStatusSplash("Mengimpor struktur & data awal database sekolah...");
            }
            try {
                importInitialSql(mariaDbDir, dbUrl);
            } finally {
                // Jika splash baru dibuat lokal di method ini, tutup; jika dari pemanggil, pemanggil yang menutup
            }
        }
    }

    private static void importInitialSql(File mariaDbDir, String dbUrl) throws Exception {
        File sqlFile = resolveInitialSqlFile();
        File mysqlClientExe = new File(new File(mariaDbDir, "bin"), "mysql.exe");
        if (sqlFile != null && sqlFile.exists() && mysqlClientExe.exists()) {
            try {
                String sourcePath = sqlFile.getAbsolutePath().replace('\\', '/');
                List<String> cmd = buildHiddenCommand(mariaDbDir,
                        mysqlClientExe.getAbsolutePath(),
                        "--host=127.0.0.1",
                        "--port=" + EMBEDDED_PORT,
                        "--default-character-set=utf8mb4",
                        "-u", DB_USER,
                        DB_NAME,
                        "-e", "SOURCE " + sourcePath
                );
                ProcessBuilder pb = new ProcessBuilder(cmd);
                pb.directory(new File(mariaDbDir, "bin"));
                pb.redirectErrorStream(true);
                pb.redirectOutput(new File(getAppDataStorageDir(), "mariadb-import.log"));
                Process proc = pb.start();
                int code = proc.waitFor();
                if (code == 0) {
                    return;
                }
            } catch (Exception ignoreAndFallback) {
                // Lanjut ke fallback JDBC murni
            }
        }

        // Fallback import murni via JDBC jika mysql.exe gagal dipanggil
        try (InputStream fallbackStream = openInitialSqlStream();
             Connection dbConn = DriverManager.getConnection(dbUrl, DB_USER, DB_PASS)) {
            if (fallbackStream == null) {
                throw new IOException("Gagal membaca db_sekolah.sql untuk import database awal.");
            }
            executeSqlScriptViaJdbc(dbConn, fallbackStream);
        }
    }

    private static File resolveInitialSqlFile() {
        File appDir = getApplicationBaseDir();
        List<File> candidates = Arrays.asList(
                new File(appDir, "database/db_sekolah.sql"),
                new File(System.getProperty("user.dir"), "database/db_sekolah.sql"),
                new File(appDir.getParentFile() != null ? appDir.getParentFile() : appDir, "database/db_sekolah.sql")
        );
        for (File f : candidates) {
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        try (InputStream in = koneksi.class.getResourceAsStream("/database/db_sekolah.sql")) {
            if (in != null) {
                File extracted = new File(getAppDataStorageDir(), "db_sekolah_init.sql");
                try (FileOutputStream out = new FileOutputStream(extracted)) {
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = in.read(buf)) != -1) {
                        out.write(buf, 0, len);
                    }
                }
                return extracted;
            }
        } catch (Exception ignore) {
        }
        return null;
    }

    private static void executeSqlScriptViaJdbc(Connection conn, InputStream sqlInput) throws Exception {
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inBacktick = false;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(sqlInput, StandardCharsets.UTF_8));
             Statement stmt = conn.createStatement()) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("#")) {
                    continue;
                }
                for (int i = 0; i < line.length(); i++) {
                    char c = line.charAt(i);
                    if (c == '\'' && !inBacktick) {
                        boolean escaped = (i > 0 && line.charAt(i - 1) == '\\');
                        if (!escaped) {
                            inSingleQuote = !inSingleQuote;
                        }
                    } else if (c == '`' && !inSingleQuote) {
                        inBacktick = !inBacktick;
                    }

                    if (c == ';' && !inSingleQuote && !inBacktick) {
                        String sql = current.toString().trim();
                        if (!sql.isEmpty()) {
                            stmt.execute(sql);
                        }
                        current.setLength(0);
                    } else {
                        current.append(c);
                    }
                }
                current.append('\n');
            }
            String tail = current.toString().trim();
            if (!tail.isEmpty()) {
                stmt.execute(tail);
            }
        }
    }

    private static InputStream openInitialSqlStream() throws IOException {
        File appDir = getApplicationBaseDir();
        List<File> candidates = Arrays.asList(
                new File(appDir, "database/db_sekolah.sql"),
                new File(System.getProperty("user.dir"), "database/db_sekolah.sql"),
                new File(appDir.getParentFile() != null ? appDir.getParentFile() : appDir, "database/db_sekolah.sql")
        );
        for (File f : candidates) {
            if (f.exists() && f.isFile()) {
                return new FileInputStream(f);
            }
        }
        return koneksi.class.getResourceAsStream("/database/db_sekolah.sql");
    }

    private static void writeMyIni(File myIniFile, File mariaDbDir, File dataDir, File logFile) throws IOException {
        String base = mariaDbDir.getAbsolutePath().replace('\\', '/');
        String data = dataDir.getAbsolutePath().replace('\\', '/');
        String share = new File(mariaDbDir, "share").getAbsolutePath().replace('\\', '/');
        String errLog = logFile.getAbsolutePath().replace('\\', '/');

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(myIniFile), StandardCharsets.UTF_8))) {
            pw.println("[mysqld]");
            pw.println("basedir=\"" + base + "\"");
            pw.println("datadir=\"" + data + "\"");
            pw.println("lc-messages-dir=\"" + share + "\"");
            pw.println("lc-messages=en_US");
            pw.println("port=" + EMBEDDED_PORT);
            pw.println("bind-address=127.0.0.1");
            pw.println("character-set-server=utf8mb4");
            pw.println("collation-server=utf8mb4_general_ci");
            pw.println("default-storage-engine=InnoDB");
            pw.println("innodb_buffer_pool_size=64M");
            pw.println("innodb_log_file_size=16M");
            pw.println("max_allowed_packet=32M");
            pw.println("sql_mode=NO_AUTO_VALUE_ON_ZERO,NO_ENGINE_SUBSTITUTION");
            pw.println("skip-name-resolve");
            pw.println("log-error=\"" + errLog + "\"");
            pw.println();
            pw.println("[client]");
            pw.println("port=" + EMBEDDED_PORT);
            pw.println("host=127.0.0.1");
            pw.println("default-character-set=utf8mb4");
        }
    }

    private static void registerShutdownHook() {
        if (shutdownHookRegistered) {
            return;
        }
        shutdownHookRegistered = true;
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                if (!startedEmbeddedServer || activeMariaDbDir == null) {
                    return;
                }
                try {
                    if (connection != null && !connection.isClosed()) {
                        connection.close();
                    }
                } catch (Exception ignore) {
                }
                try {
                    File adminExe = new File(new File(activeMariaDbDir, "bin"), "mysqladmin.exe");
                    if (adminExe.exists()) {
                        List<String> cmd = buildHiddenCommand(activeMariaDbDir,
                                adminExe.getAbsolutePath(),
                                "--host=127.0.0.1",
                                "--port=" + EMBEDDED_PORT,
                                "-u", DB_USER,
                                "shutdown");
                        ProcessBuilder pb = new ProcessBuilder(cmd);
                        pb.directory(new File(activeMariaDbDir, "bin"));
                        Process p = pb.start();
                        p.waitFor();
                    }
                } catch (Exception ignore) {
                }
            }
        }, "MariaDB-Portable-Shutdown"));
    }

    private static List<String> buildHiddenCommand(File mariaDbDir, String... args) {
        List<String> list = new ArrayList<String>();
        File runner = new File(new File(mariaDbDir, "bin"), "runhidden.exe");
        if (runner.exists()) {
            list.add(runner.getAbsolutePath());
        }
        list.addAll(Arrays.asList(args));
        return list;
    }

    private static boolean waitForServerReady(int port, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String pingUrl = "jdbc:mysql://127.0.0.1:" + port + "/?connectTimeout=1000&socketTimeout=2000";
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException ignore) {
        }
        while (System.currentTimeMillis() < deadline) {
            if (isPortOpen("127.0.0.1", port, 300)) {
                try (Connection testConn = DriverManager.getConnection(pingUrl, DB_USER, DB_PASS)) {
                    return true;
                } catch (SQLException ignore) {
                }
            }
            try {
                Thread.sleep(300);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private static boolean isPortOpen(String host, int port, int timeoutMs) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static File findMariaDbDir() {
        File appDir = getApplicationBaseDir();
        File userDir = new File(System.getProperty("user.dir"));
        List<File> candidates = new ArrayList<File>();
        candidates.add(new File(appDir, "mariadb"));
        if (appDir.getParentFile() != null) {
            candidates.add(new File(appDir.getParentFile(), "mariadb"));
        }
        candidates.add(new File(userDir, "mariadb"));
        candidates.add(new File(userDir, "release/AplikasiSekolah/mariadb"));

        for (File candidate : candidates) {
            if (new File(new File(candidate, "bin"), "mysqld.exe").exists()) {
                return candidate;
            }
        }
        return null;
    }

    private static File getApplicationBaseDir() {
        String propHome = System.getProperty("app.home");
        if (propHome != null && !propHome.trim().isEmpty()) {
            File f = new File(propHome.trim());
            if (f.exists()) {
                return f.isDirectory() ? f : f.getParentFile();
            }
        }
        try {
            File codeSource = new File(koneksi.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (codeSource.isFile()) {
                return codeSource.getParentFile();
            } else if (codeSource.isDirectory()) {
                return codeSource;
            }
        } catch (Exception ignore) {
        }
        return new File(System.getProperty("user.dir"));
    }

    private static File getAppDataStorageDir() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.trim().isEmpty()) {
            return new File(localAppData, "SistemSekolahSMP259");
        }
        return new File(System.getProperty("user.home"), ".SistemSekolahSMP259");
    }

    private static JWindow showStatusSplash(String message) {
        try {
            JWindow window = new JWindow();
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            panel.setBackground(new Color(15, 23, 42));
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(56, 189, 248), 2),
                    BorderFactory.createEmptyBorder(18, 28, 18, 28)));

            JLabel title = new JLabel("Sistem Manajemen Administrasi Sekolah", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 14));
            title.setForeground(Color.WHITE);

            JLabel sub = new JLabel(message, SwingConstants.CENTER);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            sub.setForeground(new Color(148, 163, 184));

            panel.add(title, BorderLayout.NORTH);
            panel.add(sub, BorderLayout.CENTER);
            window.setContentPane(panel);
            window.pack();

            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            window.setLocation((screen.width - window.getWidth()) / 2, (screen.height - window.getHeight()) / 2);
            window.setAlwaysOnTop(true);
            window.setVisible(true);
            if (window.getContentPane() instanceof JComponent) {
                JComponent comp = (JComponent) window.getContentPane();
                comp.paintImmediately(0, 0, comp.getWidth(), comp.getHeight());
            }
            return window;
        } catch (Exception ignore) {
            return null;
        }
    }
}
