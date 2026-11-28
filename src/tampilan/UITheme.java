package tampilan;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.RingPlot;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.RectangleInsets;

/**
 * Sistem desain, tema, & tata letak responsif terpusat (Modern Navy & Royal Blue).
 * Kompatibel penuh dengan JDK 8 dan NetBeans 8.2 GUI Builder (Matisse).
 */
public final class UITheme {

    // Palet Utama — Modern Navy & Royal Blue
    public static final Color NAVY_DARK = new Color(15, 23, 42);        // #0F172A
    public static final Color NAVY_SURFACE = new Color(30, 41, 59);     // #1E293B
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);    // #2563EB
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);   // #1D4ED8
    public static final Color ACCENT_SKY = new Color(56, 189, 248);     // #38BDF8

    // Latar & Kartu
    public static final Color BG_MAIN = new Color(241, 245, 249);       // #F1F5F9
    public static final Color BG_CARD = new Color(255, 255, 255);       // #FFFFFF
    public static final Color BG_CARD_HOVER = new Color(248, 250, 255); // #F8FAFF
    public static final Color BG_BADGE_BLUE = new Color(239, 246, 255); // #EFF6FF
    public static final Color BG_BADGE_HOVER = new Color(219, 234, 254);// #DBEAFE

    // Garis & Teks
    public static final Color BORDER_SOFT = new Color(226, 232, 240);   // #E2E8F0
    public static final Color BORDER_INPUT = new Color(203, 213, 225);  // #CBD5E1
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // #0F172A
    public static final Color TEXT_BODY = new Color(51, 65, 85);        // #334155
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);// #64748B
    public static final Color TEXT_ON_NAVY = new Color(148, 163, 184);  // #94A3B8

    // Warna Aksi Semantik (untuk tombol CRUD)
    public static final Color SUCCESS = new Color(22, 163, 74);         // #16A34A
    public static final Color WARNING = new Color(217, 119, 6);         // #D97706
    public static final Color DANGER = new Color(220, 38, 38);          // #DC2626
    public static final Color NEUTRAL = new Color(100, 116, 139);       // #64748B

    // Tipografi Standar
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private static final String PROP_RESPONSIVE_WRAPPED = "UITheme.responsiveWrapped";
    private static final String PROP_TABLE_RESPONSIVE = "UITheme.tableResponsive";

    private static boolean initialized = false;
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<String, ImageIcon>();

    private UITheme() {
    }

    /**
     * Panel pembungkus Scrollable cerdas agar GroupLayout menyesuaikan 100% lebar & tinggi
     * layar laptop (baik layar kecil 1366x768 / DPI 125%-150% maupun layar besar 1080p/1440p/4K),
     * dan otomatis memunculkan scrollbar mulus hanya ketika ruang layar benar-benar lebih kecil
     * dari kebutuhan minimum komponen.
     */
    private static class ResponsiveScrollablePanel extends JPanel implements Scrollable {

        private final int minTrackWidth;
        private final int minTrackHeight;
        private final Color bgColor;

        ResponsiveScrollablePanel(Component content, int minTrackWidth, int minTrackHeight, Color bg) {
            super(new BorderLayout());
            this.minTrackWidth = minTrackWidth;
            this.minTrackHeight = minTrackHeight;
            this.bgColor = (bg != null) ? bg : BG_MAIN;
            setOpaque(true);
            setBackground(this.bgColor);
            if (content != null) {
                add(content, BorderLayout.CENTER);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            if (orientation == SwingConstants.VERTICAL) {
                return Math.max(80, visibleRect.height - 60);
            }
            return Math.max(80, visibleRect.width - 60);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            Container parent = getParent();
            if (parent instanceof JViewport) {
                int vw = ((JViewport) parent).getWidth();
                if (vw <= 0) {
                    return true;
                }
                int minCompW = super.getMinimumSize().width;
                int thresholdW = Math.max(minTrackWidth, Math.min(minCompW, 760));
                return vw >= thresholdW;
            }
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            if (parent instanceof JViewport) {
                int vh = ((JViewport) parent).getHeight();
                if (vh <= 0) {
                    return true;
                }
                int prefH = super.getPreferredSize().height;
                int thresholdH = Math.max(minTrackHeight, prefH);
                return vh >= thresholdH;
            }
            return true;
        }
    }

    /**
     * Mengambil area layar efektif laptop (otomatis memperhitungkan resolusi layar,
     * skala DPI Windows 100%/125%/150%, serta tinggi Taskbar).
     */
    public static Rectangle getUsableScreenBounds() {
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                if (bounds != null && bounds.width > 200 && bounds.height > 200) {
                    return bounds;
                }
            }
        } catch (Exception ignore) {
        }
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        return new Rectangle(0, 0, Math.max(800, screen.width), Math.max(600, screen.height - 40));
    }

    /**
     * Mengatur JFrame utama (Portal, Login, & Dashboard) agar otomatis mengikuti ukuran
     * layar laptop mana pun (terbuka penuh/maximized dengan ukuran restore proporsional
     * yang tidak pernah melebihi batas layar laptop).
     */
    public static void configureFullscreenWindow(final JFrame frame, int minW, int minH, boolean wrapScrollContent) {
        if (frame == null) {
            return;
        }
        applyWindowIcon(frame);
        if (wrapScrollContent) {
            wrapRootScrollable(frame.getRootPane(), minW - 40, minH - 60, frame.getContentPane().getBackground());
        }

        final Rectangle usable = getUsableScreenBounds();
        int safeMinW = Math.min(Math.max(640, minW), Math.max(640, usable.width - 24));
        int safeMinH = Math.min(Math.max(460, minH), Math.max(460, usable.height - 24));
        frame.setMinimumSize(new Dimension(safeMinW, safeMinH));
        frame.setResizable(true);

        int restoreW = Math.min(usable.width, Math.max(safeMinW, (int) Math.round(usable.width * 0.90)));
        int restoreH = Math.min(usable.height, Math.max(safeMinH, (int) Math.round(usable.height * 0.90)));
        int rx = usable.x + Math.max(0, (usable.width - restoreW) / 2);
        int ry = usable.y + Math.max(0, (usable.height - restoreH) / 2);
        frame.setBounds(rx, ry, restoreW, restoreH);
        frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
                frame.revalidate();
                frame.repaint();
            }
        });
    }

    /**
     * Mengatur jendela anak / popup (JFrame / JDialog) agar ukurannya proporsional terhadap
     * layar laptop, dapat di-resize, memiliki scroll pengaman, dan tidak pernah terpotong taskbar.
     */
    public static void configureResponsiveWindow(
            final Window window,
            Component parent,
            double ratioW,
            double ratioH,
            int prefW,
            int prefH,
            int minW,
            int minH) {
        if (window == null) {
            return;
        }
        applyWindowIcon(window);

        if (window instanceof JFrame) {
            JFrame jf = (JFrame) window;
            jf.setResizable(true);
            wrapRootScrollable(jf.getRootPane(), minW - 40, minH - 60, BG_MAIN);
        } else if (window instanceof JDialog) {
            JDialog jd = (JDialog) window;
            jd.setResizable(true);
            wrapRootScrollable(jd.getRootPane(), minW - 40, minH - 60, BG_MAIN);
        }

        Rectangle usable = getUsableScreenBounds();
        int maxAllowedW = Math.max(480, usable.width - 32);
        int maxAllowedH = Math.max(380, usable.height - 32);

        int safeMinW = Math.min(minW, maxAllowedW);
        int safeMinH = Math.min(minH, maxAllowedH);
        window.setMinimumSize(new Dimension(safeMinW, safeMinH));

        int scaledW = (ratioW > 0) ? (int) Math.round(usable.width * ratioW) : prefW;
        int scaledH = (ratioH > 0) ? (int) Math.round(usable.height * ratioH) : prefH;
        int targetW = Math.min(maxAllowedW, Math.max(safeMinW, Math.max(prefW, scaledW)));
        int targetH = Math.min(maxAllowedH, Math.max(safeMinH, Math.max(prefH, scaledH)));

        // Jika layar laptop lebih kecil dari prefW/prefH, ikuti maxAllowed agar 0% terpotong
        targetW = Math.min(targetW, maxAllowedW);
        targetH = Math.min(targetH, maxAllowedH);

        window.setSize(targetW, targetH);
        if (parent != null && parent.isShowing()) {
            window.setLocationRelativeTo(parent);
        } else {
            window.setLocationRelativeTo(null);
        }

        // Pastikan posisi jendela tidak keluar dari batas layar atau tertutup taskbar
        Rectangle cur = window.getBounds();
        int clampedX = Math.max(usable.x, Math.min(cur.x, usable.x + usable.width - cur.width));
        int clampedY = Math.max(usable.y, Math.min(cur.y, usable.y + usable.height - cur.height));
        window.setLocation(clampedX, clampedY);
    }

    private static void wrapRootScrollable(javax.swing.JRootPane rootPane, int minTrackW, int minTrackH, Color bg) {
        if (rootPane == null) {
            return;
        }
        if (Boolean.TRUE.equals(rootPane.getClientProperty(PROP_RESPONSIVE_WRAPPED))) {
            return;
        }
        Container content = rootPane.getContentPane();
        if (content instanceof JScrollPane) {
            rootPane.putClientProperty(PROP_RESPONSIVE_WRAPPED, Boolean.TRUE);
            return;
        }
        ResponsiveScrollablePanel wrapper = new ResponsiveScrollablePanel(content, minTrackW, minTrackH, bg);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getHorizontalScrollBar().setUnitIncrement(20);
        scroll.getViewport().setBackground(bg != null ? bg : BG_MAIN);
        rootPane.setContentPane(scroll);
        rootPane.putClientProperty(PROP_RESPONSIVE_WRAPPED, Boolean.TRUE);
    }

    /**
     * Membuat sidebar dashboard (jPanel1) otomatis dapat di-scroll secara vertikal dengan halus
     * apabila tinggi layar laptop sangat pendek (misal 1366x768 dengan skala Windows 125%-150%),
     * tanpa mengubah struktur .form Matisse.
     */
    public static void enableResponsiveSidebar(JFrame frame, final JPanel sidebarPanel, int fixedWidth) {
        if (frame == null || sidebarPanel == null) {
            return;
        }
        Container contentPane = frame.getContentPane();
        LayoutManager lm = contentPane.getLayout();
        if (!(lm instanceof GroupLayout)) {
            return;
        }
        if (sidebarPanel.getParent() != contentPane) {
            return;
        }

        final ResponsiveScrollablePanel navWrapper = new ResponsiveScrollablePanel(
                null, 180, 0, NAVY_DARK) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }
        };

        JScrollPane sideScroll = new JScrollPane(navWrapper);
        sideScroll.setBorder(null);
        sideScroll.setViewportBorder(null);
        sideScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sideScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        sideScroll.getViewport().setBackground(NAVY_DARK);
        sideScroll.setBackground(NAVY_DARK);
        sideScroll.getVerticalScrollBar().setUnitIncrement(16);
        sideScroll.getVerticalScrollBar().putClientProperty("FlatLaf.style",
                "track: #0F172A; thumb: #334155; width: 6; thumbInsets: 1,1,1,1");

        Dimension prefDim = new Dimension(fixedWidth, 200);
        Dimension minDim = new Dimension(fixedWidth, 120);
        Dimension maxDim = new Dimension(fixedWidth, Short.MAX_VALUE);
        sideScroll.setPreferredSize(prefDim);
        sideScroll.setMinimumSize(minDim);
        sideScroll.setMaximumSize(maxDim);

        ((GroupLayout) lm).replace(sidebarPanel, sideScroll);
        navWrapper.add(sidebarPanel, BorderLayout.CENTER);
    }

    /**
     * Memasang ikon logo sekolah SMP 259 Jakarta pada title bar & taskbar jendela.
     */
    public static void applyWindowIcon(java.awt.Window window) {
        if (window == null) {
            return;
        }
        ImageIcon icon = getScaledIcon("/resource/logosekolah.png", 64, 64);
        if (icon != null) {
            window.setIconImage(icon.getImage());
        }
    }

    /**
     * Inisialisasi tema global FlatLaf beserta properti sudut membulat & fokus.
     */
    public static void setup() {
        if (initialized && UIManager.getLookAndFeel() instanceof FlatLightLaf) {
            return;
        }
        try {
            FlatLightLaf.setup();
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("Button.arc", Integer.valueOf(10));
            UIManager.put("Component.arc", Integer.valueOf(10));
            UIManager.put("TextComponent.arc", Integer.valueOf(10));
            UIManager.put("CheckBox.arc", Integer.valueOf(6));
            UIManager.put("Component.focusWidth", Integer.valueOf(1));
            UIManager.put("Component.innerFocusWidth", Integer.valueOf(0));
            UIManager.put("Component.focusedBorderColor", PRIMARY_BLUE);
            UIManager.put("PasswordField.showRevealButton", Boolean.TRUE);
            UIManager.put("ScrollBar.thumbArc", Integer.valueOf(999));
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("ScrollBar.width", Integer.valueOf(10));
            UIManager.put("Table.rowHeight", Integer.valueOf(34));
            UIManager.put("Table.showHorizontalLines", Boolean.TRUE);
            UIManager.put("Table.showVerticalLines", Boolean.FALSE);
            UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
            UIManager.put("TableHeader.height", Integer.valueOf(38));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
            UIManager.put("TableHeader.background", new Color(248, 250, 252));
            UIManager.put("TableHeader.foreground", TEXT_BODY);
            initialized = true;
        } catch (Exception ex) {
            System.err.println("UITheme gagal memuat FlatLaf: " + ex.getMessage());
        }
    }

    /**
     * Memuat dan mengubah ukuran ikon secara tajam (progressive bilinear) dengan cache.
     */
    public static ImageIcon getScaledIcon(String resourcePath, int targetW, int targetH) {
        if (resourcePath == null || targetW <= 0 || targetH <= 0) {
            return null;
        }
        String key = resourcePath + "@" + targetW + "x" + targetH;
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            URL url = UITheme.class.getResource(resourcePath);
            if (url == null) {
                return null;
            }
            BufferedImage src = ImageIO.read(url);
            if (src == null) {
                return null;
            }
            double ratio = Math.min((double) targetW / src.getWidth(), (double) targetH / src.getHeight());
            int finalW = Math.max(1, (int) Math.round(src.getWidth() * ratio));
            int finalH = Math.max(1, (int) Math.round(src.getHeight() * ratio));

            BufferedImage current = src;
            int w = src.getWidth();
            int h = src.getHeight();
            while (w / 2 >= finalW && h / 2 >= finalH) {
                w /= 2;
                h /= 2;
                BufferedImage tmp = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = tmp.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawImage(current, 0, 0, w, h, null);
                g2.dispose();
                current = tmp;
            }
            BufferedImage resized = new BufferedImage(finalW, finalH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = resized.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, finalW, finalH, null);
            g2.dispose();

            ImageIcon result = new ImageIcon(resized);
            ICON_CACHE.put(key, result);
            return result;
        } catch (Exception ex) {
            System.err.println("Gagal memuat ikon " + resourcePath + ": " + ex.getMessage());
            return null;
        }
    }

    /**
     * Menerapkan gaya kartu putih modern bersudut membulat.
     */
    public static void styleCard(JPanel panel) {
        if (panel == null) {
            return;
        }
        panel.setOpaque(false);
        panel.setBackground(BG_CARD);
        panel.setBorder(null);
        panel.putClientProperty("FlatLaf.style",
                "arc: 18; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,18");
    }

    /**
     * Menerapkan gaya wadah ikon membulat (badge).
     */
    public static void styleIconBadge(JPanel badge, String hexBg, int arc) {
        if (badge == null) {
            return;
        }
        badge.setOpaque(false);
        badge.setBorder(null);
        badge.putClientProperty("FlatLaf.style",
                "arc: " + arc + "; background: " + hexBg);
    }

    /**
     * Menerapkan gaya input teks modern dengan placeholder dan tombol hapus cepat.
     */
    public static void styleTextField(JTextField field, String placeholder) {
        if (field == null) {
            return;
        }
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CARD);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.putClientProperty("JTextField.showClearButton", Boolean.TRUE);
        field.putClientProperty("FlatLaf.style",
                "arc: 10; margin: 6,12,6,12; borderColor: #CBD5E1; focusedBorderColor: #2563EB");
    }

    /**
     * Menerapkan gaya input password modern dengan placeholder dan tombol lihat sandi.
     */
    public static void stylePasswordField(JPasswordField field, String placeholder) {
        if (field == null) {
            return;
        }
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_CARD);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.putClientProperty("FlatLaf.style",
                "arc: 10; margin: 6,12,6,12; borderColor: #CBD5E1; focusedBorderColor: #2563EB; showRevealButton: true");
    }

    /**
     * Menerapkan gaya tombol utama (Royal Blue CTA).
     */
    public static void stylePrimaryButton(final JButton button) {
        if (button == null) {
            return;
        }
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_BLUE);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.putClientProperty("FlatLaf.style",
                "arc: 10; background: #2563EB; hoverBackground: #1D4ED8; pressedBackground: #1E40AF; "
                + "foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
    }

    /**
     * Menerapkan gaya tombol sekunder (Outline Slate bersih).
     */
    public static void styleSecondaryButton(final JButton button) {
        if (button == null) {
            return;
        }
        button.setBorder(UIManager.getBorder("Button.border"));
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(TEXT_BODY);
        button.setBackground(BG_CARD);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.putClientProperty("FlatLaf.style",
                "arc: 10; background: #FFFFFF; hoverBackground: #F1F5F9; pressedBackground: #E2E8F0; "
                + "foreground: #334155; borderColor: #CBD5E1; borderWidth: 1; focusWidth: 0");
    }

    /**
     * Membuat seluruh permukaan kartu portal interaktif saat di-hover dan diklik.
     */
    public static void makePortalCardInteractive(
            final JPanel card,
            final JPanel badge,
            final JButton actionBtn,
            final Runnable onActivate) {
        if (card == null) {
            return;
        }
        styleCard(card);
        if (badge != null) {
            styleIconBadge(badge, "#EFF6FF", 24);
        }
        if (actionBtn != null) {
            stylePrimaryButton(actionBtn);
        }

        final MouseAdapter cardAdapter = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.putClientProperty("FlatLaf.style",
                        "arc: 18; background: #F8FAFF; border: 1,1,1,1,#2563EB,1,18");
                if (badge != null) {
                    badge.putClientProperty("FlatLaf.style", "arc: 24; background: #DBEAFE");
                }
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                java.awt.Point p = SwingUtilities.convertPoint(
                        e.getComponent(), e.getPoint(), card);
                if (p.x >= 0 && p.y >= 0 && p.x < card.getWidth() && p.y < card.getHeight()) {
                    return;
                }
                card.putClientProperty("FlatLaf.style",
                        "arc: 18; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,18");
                if (badge != null) {
                    badge.putClientProperty("FlatLaf.style", "arc: 24; background: #EFF6FF");
                }
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onActivate != null && !(e.getSource() instanceof JButton)) {
                    onActivate.run();
                }
            }
        };

        attachRecursive(card, cardAdapter);
    }

    private static void attachRecursive(Component comp, MouseAdapter adapter) {
        comp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        comp.addMouseListener(adapter);
        if (comp instanceof Container) {
            Component[] children = ((Container) comp).getComponents();
            for (int i = 0; i < children.length; i++) {
                attachRecursive(children[i], adapter);
            }
        }
    }

    /**
     * Merapikan tampilan JTable modern dengan zebra-striping halus & lebar kolom responsif
     * (melebar proporsional di layar besar, dan memunculkan scroll horizontal rapi pada tabel
     * berkolom banyak di layar kecil agar teks tidak terpotong).
     */
    public static void styleTable(final JTable table, final JScrollPane scrollPane) {
        if (table == null) {
            return;
        }
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setGridColor(BORDER_SOFT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer stripedRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    c.setBackground(new Color(219, 234, 254));
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground((row % 2 == 0) ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, stripedRenderer);
        table.setDefaultRenderer(String.class, stripedRenderer);
        table.setDefaultRenderer(Number.class, stripedRenderer);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(new Font("Segoe UI", Font.BOLD, 12));
            header.setBackground(new Color(248, 250, 252));
            header.setForeground(TEXT_BODY);
            header.setReorderingAllowed(false);
            Border bottomLine = BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT);
            header.setBorder(bottomLine);
            if (header.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
                ((DefaultTableCellRenderer) header.getDefaultRenderer())
                        .setHorizontalAlignment(SwingConstants.LEFT);
            }
        }
        if (scrollPane != null) {
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
            if (scrollPane.getColumnHeader() == null && header != null) {
                scrollPane.setColumnHeaderView(header);
            }
            if (!Boolean.TRUE.equals(table.getClientProperty(PROP_TABLE_RESPONSIVE))) {
                table.putClientProperty(PROP_TABLE_RESPONSIVE, Boolean.TRUE);
                scrollPane.getViewport().addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        adjustTableColumns(table, scrollPane);
                    }
                });
                table.addPropertyChangeListener("model", new PropertyChangeListener() {
                    @Override
                    public void propertyChange(PropertyChangeEvent evt) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                adjustTableColumns(table, scrollPane);
                            }
                        });
                    }
                });
            }
            adjustTableColumns(table, scrollPane);
        }
    }

    private static void adjustTableColumns(JTable table, JScrollPane scrollPane) {
        if (table == null || scrollPane == null) {
            return;
        }
        TableColumnModel cm = table.getColumnModel();
        int cols = cm.getColumnCount();
        if (cols <= 0) {
            return;
        }

        int[] weights = new int[cols];
        int totalMinWidth = 0;
        for (int i = 0; i < cols; i++) {
            TableColumn tc = cm.getColumn(i);
            String title = (tc.getHeaderValue() != null)
                    ? tc.getHeaderValue().toString().toLowerCase(Locale.ROOT)
                    : "";
            int w = 110;
            if (title.contains("nama") || title.contains("alamat") || title.contains("keterangan")
                    || title.contains("pelajaran") || title.contains("kategori")) {
                w = 155;
            } else if (title.contains("nis") || title.contains("nip") || title.contains("kode")
                    || title.contains("id ") || title.equals("id") || title.contains("tanggal")
                    || title.contains("telepon") || title.contains("no ")) {
                w = 110;
            } else if (title.contains("kelas") || title.contains("jam") || title.contains("tugas")
                    || title.contains("uts") || title.contains("uas") || title.contains("level")
                    || title.contains("status") || title.contains("angkatan")) {
                w = 88;
            }
            weights[i] = w;
            totalMinWidth += (cols >= 8 ? Math.max(85, w - 15) : 78);
        }

        int viewportW = scrollPane.getViewport().getWidth();
        boolean useHorizontalTableScroll = (cols >= 5) && (viewportW <= 0 || viewportW < totalMinWidth);
        int targetMode = useHorizontalTableScroll
                ? JTable.AUTO_RESIZE_OFF
                : JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS;
        if (table.getAutoResizeMode() != targetMode) {
            table.setAutoResizeMode(targetMode);
        }
        for (int i = 0; i < cols; i++) {
            TableColumn tc = cm.getColumn(i);
            tc.setMinWidth(Math.min(60, weights[i]));
            tc.setPreferredWidth(weights[i]);
            if (useHorizontalTableScroll) {
                tc.setWidth(weights[i]);
            }
        }
        table.doLayout();
    }

    /**
     * Menyiapkan JInternalFrame tanpa border/titlebar bawaan dengan pembungkus Scrollable
     * responsif agar otomatis melebar 100% mengikuti resolusi laptop dan tetap bisa di-scroll
     * pada layar kecil.
     */
    public static void prepareInternalFrame(JInternalFrame frame) {
        if (frame == null) {
            return;
        }
        frame.setBorder(null);
        if (frame.getUI() instanceof javax.swing.plaf.basic.BasicInternalFrameUI) {
            ((javax.swing.plaf.basic.BasicInternalFrameUI) frame.getUI()).setNorthPane(null);
        }

        Container content = frame.getContentPane();
        if (content instanceof JScrollPane) {
            return;
        }
        content.setBackground(BG_MAIN);

        ResponsiveScrollablePanel scrollableWrapper = new ResponsiveScrollablePanel(
                content, 720, 420, BG_MAIN);
        JScrollPane scrollUtama = new JScrollPane(scrollableWrapper);
        scrollUtama.setBorder(null);
        scrollUtama.setViewportBorder(null);
        scrollUtama.getVerticalScrollBar().setUnitIncrement(20);
        scrollUtama.getHorizontalScrollBar().setUnitIncrement(20);
        scrollUtama.getViewport().setBackground(BG_MAIN);
        frame.setContentPane(scrollUtama);
    }

    /**
     * Menerapkan gaya tombol aksi CRUD semantik:
     * variant: "SAVE", "EDIT", "DELETE", "RESET", "PRINT", "SEARCH", "NAVY", "SOFT"
     */
    public static void styleActionButton(JButton button, String variant, String iconPath) {
        if (button == null) {
            return;
        }
        button.setBorder(UIManager.getBorder("Button.border"));
        if (iconPath != null) {
            ImageIcon ic = getScaledIcon(iconPath, 16, 16);
            if (ic != null) {
                button.setIcon(ic);
                button.setIconTextGap(8);
            }
        }
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.CENTER);

        String v = (variant == null) ? "PRIMARY" : variant.toUpperCase();
        if ("SAVE".equals(v) || "SUCCESS".equals(v)) {
            button.setForeground(Color.WHITE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,12,6,12; background: #16A34A; hoverBackground: #15803D; "
                    + "pressedBackground: #166534; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
        } else if ("DELETE".equals(v) || "DANGER".equals(v)) {
            button.setForeground(Color.WHITE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,12,6,12; background: #DC2626; hoverBackground: #B91C1C; "
                    + "pressedBackground: #991B1B; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
        } else if ("RESET".equals(v) || "SECONDARY".equals(v)) {
            button.setForeground(TEXT_BODY);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,12,6,12; background: #FFFFFF; hoverBackground: #F1F5F9; "
                    + "pressedBackground: #E2E8F0; foreground: #334155; borderColor: #CBD5E1; borderWidth: 1; focusWidth: 0");
        } else if ("PRINT".equals(v) || "NAVY".equals(v)) {
            button.setForeground(Color.WHITE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,12,6,12; background: #0F172A; hoverBackground: #1E293B; "
                    + "pressedBackground: #334155; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
        } else if ("SOFT".equals(v)) {
            button.setForeground(PRIMARY_BLUE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,10,6,10; background: #EFF6FF; hoverBackground: #DBEAFE; "
                    + "pressedBackground: #BFDBFE; foreground: #1D4ED8; borderColor: #BFDBFE; borderWidth: 1; focusWidth: 0");
        } else {
            // EDIT / PRIMARY / SEARCH
            button.setForeground(Color.WHITE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 6,12,6,12; background: #2563EB; hoverBackground: #1D4ED8; "
                    + "pressedBackground: #1E40AF; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
        }
    }

    /**
     * Menerapkan gaya JComboBox modern.
     */
    public static void styleComboBox(JComboBox combo) {
        if (combo == null) {
            return;
        }
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.putClientProperty("FlatLaf.style",
                "arc: 10; padding: 4,8,4,8; borderColor: #CBD5E1; focusedBorderColor: #2563EB");
    }

    /**
     * Menerapkan gaya JSpinner modern.
     */
    public static void styleSpinner(JSpinner spinner) {
        if (spinner == null) {
            return;
        }
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.putClientProperty("FlatLaf.style",
                "arc: 10; borderColor: #CBD5E1; focusedBorderColor: #2563EB");
    }

    /**
     * Menerapkan gaya JTextArea di dalam JScrollPane modern.
     */
    public static void styleTextArea(JTextArea area, JScrollPane scroll, String placeholder) {
        if (area != null) {
            area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            area.setForeground(TEXT_PRIMARY);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setMargin(new Insets(8, 10, 8, 10));
            if (placeholder != null) {
                area.putClientProperty("JTextField.placeholderText", placeholder);
            }
        }
        if (scroll != null) {
            scroll.setBorder(UIManager.getBorder("ScrollPane.border"));
            scroll.putClientProperty("FlatLaf.style",
                    "arc: 10; borderColor: #CBD5E1; focusedBorderColor: #2563EB");
        }
    }

    /**
     * Merapikan komponen JDateChooser (JCalendar) agar serasi dengan input FlatLaf.
     */
    public static void styleDateChooser(JComponent dateChooser) {
        if (dateChooser == null) {
            return;
        }
        dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateChooser.setBackground(Color.WHITE);
        Component[] comps = dateChooser.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof JTextField) {
                JTextField tf = (JTextField) comps[i];
                tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                tf.putClientProperty("FlatLaf.style",
                        "arc: 10; margin: 4,10,4,10; borderColor: #CBD5E1; focusedBorderColor: #2563EB");
            } else if (comps[i] instanceof JButton) {
                JButton b = (JButton) comps[i];
                b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
        }
    }

    /**
     * Menerapkan gaya tombol navigasi sidebar gelap (Navy) beserta indikator aktif.
     */
    public static void styleSidebarItem(JButton button, String iconPath, boolean active) {
        if (button == null) {
            return;
        }
        button.setBorder(UIManager.getBorder("Button.border"));
        if (iconPath != null) {
            ImageIcon ic = getScaledIcon(iconPath, 18, 18);
            if (ic != null) {
                button.setIcon(ic);
            }
        }
        button.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setIconTextGap(12);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(button.isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        applySidebarState(button, active);
    }

    /**
     * Mengubah status aktif di antara daftar tombol navigasi sidebar.
     */
    public static void setActiveSidebar(JButton activeBtn, JButton[] allButtons) {
        if (allButtons == null) {
            return;
        }
        for (int i = 0; i < allButtons.length; i++) {
            JButton b = allButtons[i];
            if (b != null) {
                boolean isAct = (b == activeBtn);
                b.setFont(new Font("Segoe UI", isAct ? Font.BOLD : Font.PLAIN, 13));
                applySidebarState(b, isAct);
            }
        }
    }

    private static void applySidebarState(JButton button, boolean active) {
        if (!button.isEnabled()) {
            button.setForeground(new Color(100, 116, 139));
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 5,14,5,12; background: #0F172A; "
                    + "disabledText: #475569; borderWidth: 0; focusWidth: 0");
            return;
        }
        if (active) {
            button.setForeground(Color.WHITE);
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 5,14,5,12; background: #2563EB; hoverBackground: #1D4ED8; "
                    + "pressedBackground: #1E40AF; foreground: #FFFFFF; borderWidth: 0; focusWidth: 0");
        } else {
            button.setForeground(new Color(203, 213, 225));
            button.putClientProperty("FlatLaf.style",
                    "arc: 10; margin: 5,14,5,12; background: #0F172A; hoverBackground: #1E293B; "
                    + "pressedBackground: #334155; foreground: #CBD5E1; borderWidth: 0; focusWidth: 0");
        }
    }

    /**
     * Menerapkan gaya tombol keluar (Logout) pada bagian bawah sidebar.
     */
    public static void styleSidebarLogout(JButton button, String iconPath) {
        if (button == null) {
            return;
        }
        button.setBorder(UIManager.getBorder("Button.border"));
        if (iconPath != null) {
            ImageIcon ic = getScaledIcon(iconPath, 18, 18);
            if (ic != null) {
                button.setIcon(ic);
            }
        }
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(new Color(252, 165, 165));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setIconTextGap(12);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty("FlatLaf.style",
                "arc: 10; margin: 5,14,5,12; background: #1E293B; hoverBackground: #DC2626; "
                + "pressedBackground: #B91C1C; foreground: #FCA5A5; borderWidth: 0; focusWidth: 0");
    }

    /**
     * Menerapkan gaya lencana profil pengguna di bilah atas (Top Header).
     */
    public static void styleUserProfileBadge(JPanel badge) {
        if (badge == null) {
            return;
        }
        badge.setOpaque(false);
        badge.setBorder(null);
        badge.putClientProperty("FlatLaf.style",
                "arc: 12; background: #F8FAFC; border: 1,1,1,1,#E2E8F0,1,12");
    }

    /**
     * Membuat panel grafik Donut/Ring modern yang tajam & responsif di semua resolusi layar.
     */
    public static ChartPanel createModernRingChartPanel(
            DefaultPieDataset dataset,
            Color[] palette,
            int prefW,
            int prefH) {
        JFreeChart chart = ChartFactory.createRingChart(null, dataset, true, true, false);
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setPadding(new RectangleInsets(4, 4, 4, 4));

        if (chart.getLegend() != null) {
            chart.getLegend().setPosition(RectangleEdge.BOTTOM);
            chart.getLegend().setBackgroundPaint(Color.WHITE);
            chart.getLegend().setItemPaint(TEXT_BODY);
            chart.getLegend().setItemFont(new Font("Segoe UI", Font.BOLD, 12));
            chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
            chart.getLegend().setPadding(new RectangleInsets(6, 0, 2, 0));
        }

        RingPlot plot = (RingPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionDepth(0.42);
        plot.setSeparatorsVisible(true);
        plot.setSeparatorPaint(Color.WHITE);
        plot.setSeparatorStroke(new BasicStroke(2.5f));
        plot.setBaseSectionOutlinePaint(Color.WHITE);
        plot.setBaseSectionOutlineStroke(new BasicStroke(2.0f));
        plot.setSimpleLabels(false);
        plot.setLabelFont(new Font("Segoe UI", Font.BOLD, 11));
        plot.setLabelPaint(TEXT_BODY);
        plot.setLabelBackgroundPaint(new Color(248, 250, 252));
        plot.setLabelOutlinePaint(BORDER_SOFT);
        plot.setLabelShadowPaint(null);
        plot.setLabelLinkPaint(BORDER_INPUT);
        plot.setLabelLinkStroke(new BasicStroke(1.2f));
        plot.setInteriorGap(0.04);

        if (palette != null && palette.length > 0) {
            for (int i = 0; i < dataset.getItemCount(); i++) {
                Comparable key = dataset.getKey(i);
                Color c = palette[i % palette.length];
                plot.setSectionPaint(key, c);
            }
        }

        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(Color.WHITE);
        cp.setOpaque(false);
        cp.setPopupMenu(null);
        cp.setDomainZoomable(false);
        cp.setRangeZoomable(false);
        // Pastikan grafik tajam tanpa distorsi dari layar kecil (1280px) hingga layar besar (4K)
        cp.setMinimumDrawWidth(180);
        cp.setMinimumDrawHeight(150);
        cp.setMaximumDrawWidth(3840);
        cp.setMaximumDrawHeight(2160);
        cp.setPreferredSize(new Dimension(
                prefW > 0 ? Math.min(prefW, 300) : 280,
                prefH > 0 ? Math.min(prefH, 230) : 220));
        return cp;
    }
}
