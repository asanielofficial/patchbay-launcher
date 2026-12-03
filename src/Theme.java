import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.InputStream;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The launcher's look: Classic Look (see ClassicLook) with its three settings, Mode, Theme and Color,
 * or the theme "Original" (see OriginalLook), which has no Color.
 * The names below are the launcher's roles, each mapped onto the tokens of the chosen palette.
 */
public final class Theme {
    private Theme() { }

    // The launcher's roles; set by palette() before any window is built.
    static Color TITLE, FRAME, PAGE, HEAD, WELL, LINE, HAIR, TEXT, STRONG, SOFT, MUTED, DIM, FAULT, FAULT_TEXT, DANGER_HOVER, DISABLED;
    /** Marks and links (the data accent). */
    static Color ACCENT, ACCENT_SOFT;
    /** A selected row and the text on it. */
    static Color SEL, SEL_TEXT;
    static Color BADGE, UPDATE;
    static Color CONTROL, CONTROL_HOVER, EDGE;
    // used by the original look only
    static Color ACCENT_INK, ACCENT_SEL, START, START_INK, NAV_ON;
    private static boolean light, original;

    static final String ORIGINAL = "original";
    static boolean original() { return original; }

    /** The original theme, the default, and then Classic Look's. */
    static java.util.List<ClassicLook.Choice> themes() {
        java.util.List<ClassicLook.Choice> all = new java.util.ArrayList<>(ClassicLook.themes());
        all.add(0, new ClassicLook.Choice(ORIGINAL, "Original"));
        return all;
    }

    static { palette(); }

    static boolean light() { return light; }

    // The three settings, kept apart as Classic Look asks.
    /** The original look unless one of Classic Look's themes was chosen. */
    static String themeChoice() {
        String chosen = I18n.setting("theme");
        for (ClassicLook.Choice c : ClassicLook.themes()) if (c.id().equals(chosen)) return chosen;
        return ORIGINAL;
    }
    /**
     * Light or dark. Until one is chosen: the original look is dark, as it always was (or light, when the launcher's
     * earlier "appearance" setting says so), and Classic Look's themes are light.
     */
    static boolean darkChosen() {
        String chosen = I18n.setting("darkMode");
        if (chosen != null) return "true".equals(chosen);
        return ORIGINAL.equals(themeChoice()) && !"light".equals(I18n.setting("appearance"));
    }
    static String colourChoice() { return ClassicLook.colourId(I18n.setting("colour")); }
    static boolean lightChosen() { return !darkChosen(); }

    static void choose(String theme, boolean dark, String colour) {
        I18n.remember("theme", theme);
        I18n.remember("darkMode", String.valueOf(dark));
        I18n.remember("colour", colour);
    }

    /** Reads the settings and sets the colours. */
    static void palette() {
        original = ORIGINAL.equals(themeChoice());
        if (original) {
            originalPalette();
            return;
        }
        ClassicLook.Palette p = ClassicLook.palette(themeChoice(), darkChosen(), colourChoice());
        ClassicLook.pal = p;
        light = !p.dark;
        Color face = p.get("face"), window = p.get("window"), text = p.get("text");
        TITLE = face; FRAME = face; PAGE = face; HEAD = p.get("light"); WELL = window;
        LINE = p.get("shadow"); EDGE = p.get("shadow"); HAIR = ClassicLook.mix(window, p.get("shadow"), p.dark ? .8f : .4f);
        TEXT = text; STRONG = text;
        SOFT = ClassicLook.mix(text, face, .08f); MUTED = ClassicLook.mix(text, face, .24f); DIM = ClassicLook.mix(text, face, .52f);
        ACCENT = p.get("wave"); ACCENT_SOFT = p.get("wave");
        SEL = p.get("selection"); SEL_TEXT = p.get("selectionText");
        // status colours have no token: one set for light, one for dark
        FAULT = new Color(light ? 0xA80000 : 0xFF6B60); FAULT_TEXT = new Color(light ? 0x900000 : 0xFF8A80);
        DANGER_HOVER = ClassicLook.mix(face, FAULT, .15f); DISABLED = face;
        BADGE = new Color(0xC42B1C); UPDATE = FAULT;
        CONTROL = face; CONTROL_HOVER = p.get("light");
    }

    private static void originalPalette() {
        ClassicLook.pal = ClassicLook.palette("classic", darkChosen(), "default"); // not painted, only kept valid
        light = !darkChosen();
        if (darkChosen()) {
            TITLE = new Color(0x121212); FRAME = new Color(0x1C1C1C); HEAD = new Color(0x242424);
            WELL = new Color(0x161616); LINE = new Color(0x3A3A3A); HAIR = new Color(0x2A2A2A);
            TEXT = new Color(0xEDEDED); STRONG = Color.WHITE; SOFT = new Color(0xCFCFCF); MUTED = new Color(0x909090); DIM = new Color(0x5C5C5C);
            FAULT = new Color(0xFF4A3D); FAULT_TEXT = new Color(0xFF7A70); DANGER_HOVER = new Color(0x2A1614); DISABLED = new Color(0x1C1C1C);
            ACCENT = new Color(0xFF6A1A); ACCENT_INK = new Color(0x161616); ACCENT_SEL = new Color(0x2E2017); ACCENT_SOFT = new Color(0xFFA36B);
            START = new Color(0xFF6A1A); START_INK = new Color(0x161616);
            BADGE = new Color(0xFF4A3D); UPDATE = new Color(0xFF6A1A);
            CONTROL = new Color(0x2A2A2A); CONTROL_HOVER = new Color(0x333333); EDGE = new Color(0x3A3A3A); NAV_ON = new Color(0x2A2A2A);
        } else {
            TITLE = new Color(0xFBFBF9); FRAME = new Color(0xFFFFFF); HEAD = new Color(0xF1F1EE);
            WELL = new Color(0xF4F4F1); LINE = new Color(0xCFCFC9); HAIR = new Color(0xE6E6E1);
            TEXT = new Color(0x1D1E20); STRONG = new Color(0x0F1011); SOFT = new Color(0x33353A); MUTED = new Color(0x5C5F64); DIM = new Color(0x9A9CA1);
            FAULT = new Color(0xD93A30); FAULT_TEXT = new Color(0xB3261E); DANGER_HOVER = new Color(0xFCE8E6); DISABLED = new Color(0xECECE8);
            ACCENT = new Color(0xF2600F); ACCENT_INK = new Color(0x17181A); ACCENT_SEL = new Color(0xFCE6D8); ACCENT_SOFT = new Color(0xC2470A);
            START = new Color(0x2EC4B6); START_INK = new Color(0x06201D);
            BADGE = new Color(0xE5372E); UPDATE = new Color(0xC7362E);
            CONTROL = new Color(0xECECE7); CONTROL_HOVER = new Color(0xE2E2DC); EDGE = new Color(0xDEDED9); NAV_ON = new Color(0xFCE3D2);
        }
        PAGE = WELL; SEL = ACCENT_SEL; SEL_TEXT = TEXT;
    }

    /** A colour for HTML in labels. */
    static String hex(Color c) { return String.format("#%06X", c.getRGB() & 0xFFFFFF); }

    private static Font mono, regular, medium, semibold;
    private static final String FACE = face();

    private static String face() {
        String want = Platform.WINDOWS ? "Tahoma" : Platform.MAC ? "Geneva" : null;
        if (want != null)
            for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
                if (f.equals(want)) return f;
        return Font.SANS_SERIF;
    }

    /** Loads the bundled monospaced font, which the guide's code uses. */
    static void loadFonts() {
        mono = font("/fonts/JetBrainsMonoNL-Regular.ttf");
        regular = font("/fonts/Inter-Regular.ttf");
        medium = font("/fonts/Inter-Medium.ttf");
        semibold = font("/fonts/Inter-SemiBold.ttf");
    }

    private static Font font(String resource) {
        try (InputStream in = Theme.class.getResourceAsStream(resource)) {
            if (in == null) return null;
            Font f = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception ex) {
            return null;
        }
    }

    /** The original look's Inter, or the system's face without it. */
    static Font originalFont(boolean strong, float size) {
        Font f = strong ? semibold : regular;
        return f != null ? f.deriveFont(size) : new Font(Font.SANS_SERIF, strong ? Font.BOLD : Font.PLAIN, Math.round(size));
    }
    static Font text(float size) { return original ? originalFont(false, size) : new Font(FACE, Font.PLAIN, Math.round(size)); }
    static Font medium(float size) { return original && medium != null ? medium.deriveFont(size) : text(size); }
    static Font bold(float size) { return original ? originalFont(true, size) : new Font(FACE, Font.BOLD, Math.round(size)); }
    /** Versions and counts: monospaced in the original look, else the same face as the rest. */
    static Font mono(float size) { return original ? code(size) : text(size); }
    static Font code(float size) { return mono != null ? mono.deriveFont(size) : new Font(Font.MONOSPACED, Font.PLAIN, Math.round(size)); }

    /**
     * The look is Swing's own, which copies and pastes with Ctrl; on macOS ⌘C, ⌘V, ⌘X, ⌘A and ⌘Z
     * do it too, in every text field.
     */
    static void macEditKeys(UIDefaults d) {
        int cmd = java.awt.event.InputEvent.META_DOWN_MASK;
        String[][] keys = { { "C", javax.swing.text.DefaultEditorKit.copyAction }, { "V", javax.swing.text.DefaultEditorKit.pasteAction },
            { "X", javax.swing.text.DefaultEditorKit.cutAction }, { "A", javax.swing.text.DefaultEditorKit.selectAllAction } };
        for (String map : new String[] { "TextField.focusInputMap", "FormattedTextField.focusInputMap", "PasswordField.focusInputMap",
            "TextArea.focusInputMap", "TextPane.focusInputMap", "EditorPane.focusInputMap" }) {
            if (!(d.get(map) instanceof InputMap im)) continue;
            for (String[] k : keys) im.put(KeyStroke.getKeyStroke(k[0].charAt(0), cmd), k[1]);
            // ⌘← / ⌘→ to the start and end of the line, as everywhere else on a Mac
            im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_LEFT, cmd), javax.swing.text.DefaultEditorKit.beginLineAction);
            im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_RIGHT, cmd), javax.swing.text.DefaultEditorKit.endLineAction);
        }
    }

    private static boolean editMenuOn;

    /** Right-click in any text field: Cut, Copy, Paste, Select all. */
    private static void editMenu() {
        if (editMenuOn || GraphicsEnvironment.isHeadless()) return;
        editMenuOn = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (!(e instanceof java.awt.event.MouseEvent m) || !m.isPopupTrigger()
                || !(m.getComponent() instanceof javax.swing.text.JTextComponent t) || !t.isShowing()) return;
            JPopupMenu menu = new JPopupMenu();
            boolean editable = t.isEditable() && t.isEnabled();
            boolean selected = t.getSelectionStart() != t.getSelectionEnd();
            JMenuItem cut = new JMenuItem(PatchbayLauncher.t("Wytnij", "Cut"));
            cut.setEnabled(editable && selected);
            cut.addActionListener(a -> t.cut());
            JMenuItem copy = new JMenuItem(PatchbayLauncher.t("Kopiuj", "Copy"));
            copy.setEnabled(selected);
            copy.addActionListener(a -> t.copy());
            JMenuItem paste = new JMenuItem(PatchbayLauncher.t("Wklej", "Paste"));
            paste.setEnabled(editable);
            paste.addActionListener(a -> t.paste());
            JMenuItem all = new JMenuItem(PatchbayLauncher.t("Zaznacz wszystko", "Select all"));
            all.addActionListener(a -> { t.requestFocusInWindow(); t.selectAll(); });
            menu.add(cut); menu.add(copy); menu.add(paste); menu.addSeparator(); menu.add(all);
            menu.show(t, m.getX(), m.getY());
            m.consume();
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    /** The defaults the last install() set. */
    private static final java.util.List<Object> INSTALLED = new java.util.ArrayList<>();

    /** Sets the look before any window is built. */
    static void install() {
        for (Object key : INSTALLED) UIManager.put(key, null); // what the previous theme set
        INSTALLED.clear();
        SPLITS.clear(); // panes of a window built before (language or appearance changed)
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) { }
        if (Platform.MAC) macEditKeys(UIManager.getDefaults());
        editMenu();
        UIDefaults d = new UIDefaults();
        d.put("ClassLoader", Theme.class.getClassLoader());
        if (original) OriginalLook.install(d);
        else classicDefaults(d);
        for (Object key : java.util.Collections.list(d.keys())) {
            UIManager.put(key, d.get(key));
            INSTALLED.add(key);
        }
    }

    private static void classicDefaults(UIDefaults d) {
        Color face = ClassicLook.c("face"), window = ClassicLook.c("window");
        Color menu = ClassicLook.bevel() ? face : window;
        put(d, menu, "PopupMenu.background", "Menu.background", "MenuItem.background", "CheckBoxMenuItem.background", "RadioButtonMenuItem.background");
        put(d, face, "MenuBar.background");
        for (String k : new String[] { "Menu", "MenuItem", "CheckBoxMenuItem", "RadioButtonMenuItem" }) {
            put(d, TEXT, k + ".foreground");
            put(d, SEL, k + ".selectionBackground");
            put(d, SEL_TEXT, k + ".selectionForeground", k + ".acceleratorSelectionForeground");
            put(d, DIM, k + ".disabledForeground");
            put(d, MUTED, k + ".acceleratorForeground");
            d.put(k + ".font", new FontUIResource(text(13f)));
            d.put(k + ".acceleratorFont", new FontUIResource(text(12f)));
            d.put(k + ".border", new javax.swing.plaf.BorderUIResource(new EmptyBorder(3, 8, 3, 12)));
            d.put(k + ".borderPainted", false);
        }
        d.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, EDGE));
        d.put("MenuBarUI", javax.swing.plaf.basic.BasicMenuBarUI.class.getName());
        d.put("MenuUI", javax.swing.plaf.basic.BasicMenuUI.class.getName());
        d.put("PopupMenu.border", new javax.swing.plaf.BorderUIResource(new ClassicLook.Edge(false, 3, 2, 3, 2)));
        d.put("CheckBoxMenuItem.checkIcon", new MenuMark(false));
        d.put("RadioButtonMenuItem.checkIcon", new MenuMark(true));
        put(d, HAIR, "Separator.foreground", "PopupMenuSeparator.foreground");
        put(d, menu, "Separator.background", "PopupMenuSeparator.background");
        d.put("ButtonUI", ClassicButtonUI.class.getName());
        d.put("ScrollBarUI", ClassicLook.ScrollBar.class.getName());
        d.put("ComboBoxUI", ClassicComboUI.class.getName());
        d.put("ProgressBarUI", ClassicLook.Progress.class.getName());
        FontUIResource f = new FontUIResource(text(13f));
        for (String k : new String[] { "Label", "Button", "ComboBox", "TextField", "TextArea", "Table", "TableHeader",
            "OptionPane", "List", "CheckBox", "RadioButton", "ToolTip", "ProgressBar", "OptionPane.message", "OptionPane.button", "EditorPane" })
            d.put(k.endsWith(".message") || k.endsWith(".button") ? k + "Font" : k + ".font", f);
        put(d, PAGE, "Panel.background", "OptionPane.background", "ScrollPane.background", "SplitPane.background",
            "CheckBox.background", "RadioButton.background", "ProgressBar.background");
        put(d, window, "Viewport.background", "Table.background", "TextArea.background", "EditorPane.background",
            "TextField.background", "ComboBox.background", "List.background");
        put(d, TEXT, "Label.foreground", "Panel.foreground", "OptionPane.messageForeground", "Table.foreground", "CheckBox.foreground",
            "RadioButton.foreground", "TextField.foreground", "TextArea.foreground", "ComboBox.foreground", "Button.foreground",
            "TextField.caretForeground", "List.foreground", "EditorPane.foreground");
        put(d, SEL, "Table.selectionBackground", "ComboBox.selectionBackground", "List.selectionBackground", "TextField.selectionBackground",
            "TextArea.selectionBackground", "EditorPane.selectionBackground");
        put(d, SEL_TEXT, "Table.selectionForeground", "ComboBox.selectionForeground", "List.selectionForeground", "TextField.selectionForeground",
            "TextArea.selectionForeground", "EditorPane.selectionForeground");
        put(d, face, "TextField.inactiveBackground", "ComboBox.buttonBackground", "ComboBox.disabledBackground");
        put(d, MUTED, "Label.disabledForeground", "ComboBox.disabledForeground", "TextField.inactiveForeground");
        put(d, HAIR, "Table.gridColor", "SplitPane.dividerFocusColor");
        put(d, ClassicLook.c("tooltip"), "ToolTip.background");
        put(d, ClassicLook.c("tooltipText"), "ToolTip.foreground");
        d.put("ProgressBar.border", BorderFactory.createEmptyBorder());
        d.put("ComboBox.border", BorderFactory.createEmptyBorder(2, 2, 2, 2));
        d.put("TextField.border", new ClassicLook.Edge(true, 6, 6, 6, 6));
        d.put("ToolTip.border", BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ClassicLook.c("tooltipOutline")), new EmptyBorder(4, 6, 4, 6)));
        d.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        d.put("SplitPane.border", BorderFactory.createEmptyBorder());
        d.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        d.put("CheckBox.icon", new CheckIcon());
        d.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder());
        d.put("List.focusCellHighlightBorder", BorderFactory.createEmptyBorder(2, 8, 2, 8));
    }

    /** The tick or dot before a menu's checkable item. */
    record MenuMark(boolean radio) implements Icon {
        @Override public int getIconWidth() { return 13; }
        @Override public int getIconHeight() { return 13; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            if (!(c instanceof AbstractButton b) || !b.isSelected()) return;
            g.setColor(b.getModel().isArmed() ? SEL_TEXT : TEXT);
            if (radio) g.fillOval(x + 3, y + 3, 7, 7);
            else for (int i = 0; i < 7; i++) g.fillRect(x + 3 + i, y + (i < 3 ? 5 + i : 9 - i), 1, 3);
        }
    }

    private static void put(UIDefaults d, Color c, String... keys) {
        for (String k : keys) d.put(k, new ColorUIResource(c));
    }

    // ---------- buttons ----------

    /** primary and start (the section's main action), secondary, nav (tabs), danger. A client property "badge" (Integer) adds a red count. */
    static JButton button(String text, String kind) {
        JButton b = new JButton(text);
        b.putClientProperty("kind", kind);
        b.updateUI();
        return b;
    }

    public static final class ClassicButtonUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) { return new ClassicButtonUI(); }

        private static String kind(AbstractButton b) {
            Object k = b.getClientProperty("kind");
            return k == null ? "secondary" : k.toString();
        }

        private static int badge(Component c) {
            return c instanceof JComponent j && j.getClientProperty("badge") instanceof Integer n && n > 0 ? n : 0;
        }

        @Override protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            String k = kind(b);
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setBorder(new EmptyBorder(0, 14, 0, 14));
            b.setFont(k.equals("primary") || k.equals("start") ? bold(13f) : text(13f));
            b.setForeground(TEXT);
            b.setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            String k = kind((AbstractButton) c);
            int h = k.equals("nav") ? 27 : 28;
            if (Boolean.TRUE.equals(c.getClientProperty("small"))) h = 24;
            return new Dimension(d.width + (badge(c) > 0 ? 26 : 0), h);
        }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            String k = kind(b);
            if (k.equals("plain")) return;
            int w = c.getWidth(), h = c.getHeight();
            boolean on = Boolean.TRUE.equals(b.getClientProperty("current"));
            boolean hover = b.isEnabled() && m.isRollover();
            if (k.equals("nav")) paintTab(g, w, h, on, hover);
            else {
                boolean pressed = m.isArmed() && m.isPressed() || Boolean.TRUE.equals(b.getClientProperty("down"));
                ClassicLook.raised(g, 0, 0, w, h, pressed, hover);
                // the section's main action carries the extra outline of a default button
                if (ClassicLook.bevel() && b.isEnabled() && (k.equals("primary") || k.equals("start"))) {
                    g.setColor(ClassicLook.c("dark"));
                    g.drawRect(0, 0, w - 1, h - 1);
                }
            }
            if (b.isFocusOwner()) ClassicLook.focus(g, 4, 4, w - 8, h - 8);
            if (badge(c) > 0) paintBadge(g, String.valueOf(badge(c)), w - 8, h);
            super.paint(g, c);
        }

        /** The front tab is the face; back tabs are light and 3 lower. */
        private static void paintTab(Graphics g, int w, int h, boolean on, boolean hover) {
            int top = on ? 0 : 3;
            g.setColor(on ? ClassicLook.c("face") : ClassicLook.c("light"));
            g.fillRect(0, top, w, h - top);
            if (ClassicLook.bevel()) {
                g.setColor(ClassicLook.c("edge"));
                g.fillRect(0, top + 2, 1, h - top - 2);
                g.fillRect(2, top, w - 4, 1);
                g.fillRect(1, top + 1, 1, 1);
                g.setColor(ClassicLook.c("dark"));
                g.fillRect(w - 1, top + 2, 1, h - top - 2);
                g.fillRect(w - 2, top + 1, 1, 1);
                g.setColor(ClassicLook.c("shadow"));
                g.fillRect(w - 2, top + 2, 1, h - top - 2);
            } else {
                g.setColor(ClassicLook.c("shadow"));
                g.drawRect(0, top, w - 1, h - top);
                if (on || hover) {
                    g.setColor(ClassicLook.c(ClassicLook.pal.style == ClassicLook.Style.LUNA ? "hover" : "selection"));
                    g.fillRect(0, top, w, 2);
                }
            }
            if (!on) {
                g.setColor(ClassicLook.c(ClassicLook.bevel() ? "edge" : "shadow"));
                g.fillRect(0, h - 1, w, 1);
            }
        }

        @Override protected void paintText(Graphics g, AbstractButton b, Rectangle r, String text) {
            String k = kind(b);
            boolean on = Boolean.TRUE.equals(b.getClientProperty("current"));
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(!b.isEnabled() ? DIM : k.equals("danger") ? FAULT_TEXT : TEXT);
            FontMetrics fm = g2.getFontMetrics();
            int shift = badge(b) > 0 ? -13 : 0;
            int down = !k.equals("nav") && b.getModel().isArmed() && b.getModel().isPressed() ? 1 : 0;
            int drop = k.equals("nav") && !on ? 1 : 0;
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, g2, text, -1, r.x + shift + down, r.y + fm.getAscent() + down + drop);
        }

        @Override protected void paintFocus(Graphics g, AbstractButton b, Rectangle v, Rectangle t, Rectangle i) { }
    }

    /** A red count ending at right, in a button h tall. */
    private static void paintBadge(Graphics g, String s, int right, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(bold(11f));
        FontMetrics fm = g2.getFontMetrics();
        int w = Math.max(18, fm.stringWidth(s) + 10), x = right - w, y = (h - 18) / 2;
        g2.setColor(BADGE);
        g2.fillRoundRect(x, y, w, 18, 18, 18);
        g2.setColor(Color.WHITE);
        g2.drawString(s, x + (w - fm.stringWidth(s)) / 2, y + (18 + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }

    /** A sunken window field with a raised drop button, 16 wide. */
    public static final class ClassicComboUI extends javax.swing.plaf.basic.BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) { return new ClassicComboUI(); }

        @Override protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(new EmptyBorder(2, 2, 2, 2));
            comboBox.setBackground(WELL);
            comboBox.setForeground(TEXT);
        }

        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override public void updateUI() { setUI(new javax.swing.plaf.basic.BasicButtonUI()); }
                @Override protected void paintComponent(Graphics g) {
                    ClassicLook.raised(g, 0, 0, getWidth(), getHeight(), comboBox.isPopupVisible(), getModel().isRollover());
                    ClassicLook.triangle(g, getWidth() / 2, getHeight() / 2, SwingConstants.SOUTH, isEnabled() ? TEXT : DIM);
                }
            };
            b.setBorderPainted(false);
            b.setFocusable(false);
            b.setRolloverEnabled(true);
            b.setPreferredSize(new Dimension(16, 16));
            b.getAccessibleContext().setAccessibleName(PatchbayLauncher.t("Rozwiń listę", "Open the list"));
            return b;
        }

        @Override protected LayoutManager createLayoutManager() {
            return new ComboBoxLayoutManager() {
                @Override public void layoutContainer(Container parent) {
                    if (arrowButton != null) arrowButton.setBounds(parent.getWidth() - 18, 2, 16, parent.getHeight() - 4);
                }
            };
        }

        @Override protected Rectangle rectangleForCurrentValue() {
            return new Rectangle(6, 2, comboBox.getWidth() - 26, comboBox.getHeight() - 4);
        }

        @Override public void paint(Graphics g, JComponent c) {
            g.setColor(c.isEnabled() ? WELL : FRAME);
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            ClassicLook.edge(g, 0, 0, c.getWidth(), c.getHeight(), true);
            super.paint(g, c);
            if (comboBox.hasFocus()) ClassicLook.focus(g, 3, 3, c.getWidth() - 23, c.getHeight() - 6);
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }

        @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object v = comboBox.getSelectedItem();
            if (v == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(comboBox.getFont());
            g2.setColor(comboBox.isEnabled() ? TEXT : DIM);
            FontMetrics fm = g2.getFontMetrics();
            int y = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(fit(v.toString(), fm, bounds.width), bounds.x, y);
            g2.dispose();
        }

        /** The text, ending in "\u2026" when it is wider than the room, so a narrow list never runs under its button. */
        private static String fit(String text, FontMetrics fm, int room) {
            if (fm.stringWidth(text) <= room) return text;
            int end = text.length();
            while (end > 1 && fm.stringWidth(text.substring(0, end).stripTrailing() + "\u2026") > room) end--;
            return text.substring(0, end).stripTrailing() + "\u2026";
        }

        @Override protected javax.swing.plaf.basic.ComboPopup createPopup() {
            javax.swing.plaf.basic.BasicComboPopup p = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
            p.setBorder(BorderFactory.createLineBorder(ClassicLook.c("dark")));
            p.getList().setBackground(WELL);
            p.getList().setForeground(TEXT);
            p.getList().setSelectionBackground(SEL);
            p.getList().setSelectionForeground(SEL_TEXT);
            p.getList().setFont(comboBox.getFont());
            return p;
        }
    }

    static final class CheckIcon implements Icon {
        @Override public int getIconWidth() { return original ? 18 : 13; }
        @Override public int getIconHeight() { return original ? 18 : 13; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            if (original) { new OriginalLook.CheckIcon().paintIcon(c, g, x, y); return; }
            boolean on = c instanceof AbstractButton b && b.getModel().isSelected();
            ClassicLook.checkBox(g, x, y, on, c.isEnabled());
        }
    }

    /** A column for a scroll pane that takes the pane's width, so rows with right-hand parts never run off the edge. */
    static final class Column extends JPanel implements Scrollable {
        Column() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** A framed panel: raised when it is filled with the face, sunken when it is filled like a list. */
    static class Card extends JPanel {
        private final Color fill;
        Card(LayoutManager layout, Color fill) {
            super(layout);
            this.fill = fill;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            if (original) { OriginalLook.card(g, getWidth(), getHeight(), fill); return; }
            g.setColor(fill);
            g.fillRect(0, 0, getWidth(), getHeight());
            ClassicLook.edge(g, 0, 0, getWidth(), getHeight(), !fill.equals(FRAME));
        }
    }

    /** On or off as a check box (a real toggle button: Tab reaches it, Space flips it); the consumer gets the new state. */
    static final class Switch extends JToggleButton {
        Switch(boolean on, String label, Consumer<Boolean> changed) {
            super("", on);
            putClientProperty("kind", "switch");
            setPreferredSize(original ? new Dimension(40, 24) : new Dimension(21, 21));
            setMinimumSize(getPreferredSize());
            setToolTipText(label);
            getAccessibleContext().setAccessibleName(label);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            addActionListener(e -> changed.accept(isSelected()));
        }
        @Override protected void paintComponent(Graphics g) {
            if (original) { OriginalLook.toggle(g, this); return; }
            ClassicLook.checkBox(g, (getWidth() - 13) / 2, (getHeight() - 13) / 2, isSelected(), isEnabled());
            if (isFocusOwner()) ClassicLook.focus(g, 1, 1, getWidth() - 2, getHeight() - 2);
        }
    }

    /** Light or dark: a sun and a moon on two buttons, the one in use held down. Clicking switches. */
    static final class ModeSwitch extends JToggleButton {
        private final String lightName, darkName;

        ModeSwitch(boolean light, String lightName, String darkName, Consumer<Boolean> changed) {
            super("", light);
            this.lightName = lightName;
            this.darkName = darkName;
            putClientProperty("kind", "switch");
            setPreferredSize(original ? new Dimension(60, 28) : new Dimension(52, 24));
            setMinimumSize(getPreferredSize());
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            describe();
            addActionListener(e -> { describe(); repaint(); changed.accept(isSelected()); });
        }

        private void describe() {
            String now = isSelected() ? lightName : darkName;
            setToolTipText(now);
            getAccessibleContext().setAccessibleName(now);
        }

        @Override protected void paintComponent(Graphics g) {
            if (original) { OriginalLook.modeSwitch(g, this); return; }
            boolean light = isSelected();
            ClassicLook.raised(g, 0, 0, 26, 24, light, false);
            ClassicLook.raised(g, 26, 0, 26, 24, !light, false);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            sun(g2, 13, 12, light ? TEXT : DIM);
            moon(g2, 39, 12, light ? DIM : TEXT);
            g2.dispose();
            if (isFocusOwner()) ClassicLook.focus(g, 2, 2, 48, 20);
        }

        static void sun(Graphics2D g2, float cx, float cy, Color c) {
            g2.setColor(c);
            g2.fill(new java.awt.geom.Ellipse2D.Float(cx - 3.2f, cy - 3.2f, 6.4f, 6.4f));
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double a = Math.PI / 4 * i;
                float c1 = (float) Math.cos(a), s1 = (float) Math.sin(a);
                g2.draw(new java.awt.geom.Line2D.Float(cx + c1 * 5.4f, cy + s1 * 5.4f, cx + c1 * 7.2f, cy + s1 * 7.2f));
            }
        }

        static void moon(Graphics2D g2, float cx, float cy, Color c) {
            java.awt.geom.Area moon = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(cx - 5.5f, cy - 5.5f, 11f, 11f));
            moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(cx - 2.2f, cy - 7.6f, 11f, 11f)));
            g2.setColor(c);
            g2.fill(moon);
        }
    }

    /** The preview on the settings page: a title bar, a list with one selected row and a button, in a palette of its own. */
    static final class Preview extends JComponent {
        private String theme = themeChoice(), colour = colourChoice();
        private boolean dark = darkChosen();

        Preview() {
            setPreferredSize(new Dimension(300, 150));
        }

        @Override public javax.accessibility.AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override public javax.accessibility.AccessibleRole getAccessibleRole() { return javax.accessibility.AccessibleRole.ICON; }
                };
                accessibleContext.setAccessibleName(PatchbayLauncher.t("Podgląd motywu", "Theme preview"));
            }
            return accessibleContext;
        }

        void show(String theme, boolean dark, String colour) {
            this.theme = theme;
            this.dark = dark;
            this.colour = colour;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            if (ORIGINAL.equals(theme)) {
                Graphics2D o = (Graphics2D) g.create();
                o.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                OriginalLook.preview(o, getWidth(), getHeight(), dark);
                o.dispose();
                return;
            }
            ClassicLook.Palette now = ClassicLook.pal;
            ClassicLook.pal = ClassicLook.palette(theme, dark, colour); // painting is on one thread: swapped for this picture only
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(ClassicLook.c("face"));
                g2.fillRect(0, 0, w, h);
                ClassicLook.edge(g2, 0, 0, w, h, false);
                ClassicLook.titleBar(g2, 3, 3, w - 6, 22);
                g2.setFont(new Font(FACE, Font.BOLD, 13));
                g2.setColor(ClassicLook.c("titleText"));
                g2.drawString("Patchbay Launcher", 9, 19);
                g2.setColor(ClassicLook.c("window"));
                g2.fillRect(10, 32, w - 20, 68);
                ClassicLook.edge(g2, 10, 32, w - 20, 68, true);
                g2.setColor(ClassicLook.c("selection"));
                g2.fillRect(12, 54, w - 24, 20);
                g2.setFont(new Font(FACE, Font.PLAIN, 13));
                String[] rows = { "Patchbay", "My gear", "Browse" };
                for (int i = 0; i < rows.length; i++) {
                    g2.setColor(ClassicLook.c(i == 1 ? "selectionText" : "text"));
                    g2.drawString(rows[i], 18, 48 + i * 20);
                }
                ClassicLook.raised(g2, w - 90, h - 36, 80, 24, false, false);
                g2.setColor(ClassicLook.c("text"));
                g2.drawString("OK", w - 50 - g2.getFontMetrics().stringWidth("OK") / 2, h - 20);
            } finally {
                ClassicLook.pal = now;
                g2.dispose();
            }
        }
    }

    /**
     * "Update available" across a section, as macOS shows it: the text and what is new on the left,
     * a red count and a chevron on the right. Hidden while there is nothing to update; clicking it runs onClick.
     */
    static final class UpdateBar extends JButton {
        private int count;
        private String detail = "";

        UpdateBar(Runnable onClick) {
            putClientProperty("kind", "plain");
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> onClick.run());
            setVisible(false);
        }

        static String title(int count) {
            return count == 1 ? PatchbayLauncher.t("Dostępne uaktualnienie", "Update available")
                : PatchbayLauncher.t("Dostępne uaktualnienia", "Updates available");
        }

        void show(int count, String detail) {
            this.count = count;
            this.detail = detail == null ? "" : detail;
            getAccessibleContext().setAccessibleName(title(count) + ": " + count + (this.detail.isEmpty() ? "" : ". " + this.detail));
            setToolTipText(this.detail.isEmpty() ? null : this.detail);
            setVisible(count > 0);
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(200, 40); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 40); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (original) OriginalLook.updateBar(g2, this, w, h);
            else {
                ClassicLook.raised(g2, 0, 0, w, h, getModel().isArmed() && getModel().isPressed(), getModel().isRollover());
                if (isFocusOwner()) ClassicLook.focus(g2, 4, 4, w - 8, h - 8);
            }
            // right: count and chevron
            String n = String.valueOf(count);
            g2.setFont(bold(12f));
            FontMetrics bm = g2.getFontMetrics();
            int bw = Math.max(20, bm.stringWidth(n) + 12), bx = w - 14 - 8 - 10 - bw, by = (h - 20) / 2;
            g2.setColor(BADGE);
            g2.fillRoundRect(bx, by, bw, 20, 20, 20);
            g2.setColor(Color.WHITE);
            g2.drawString(n, bx + (bw - bm.stringWidth(n)) / 2, by + (20 + bm.getAscent() - bm.getDescent()) / 2);
            g2.setColor(MUTED);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w - 14 - 6, cy = h / 2;
            g2.drawPolyline(new int[] { cx, cx + 5, cx }, new int[] { cy - 5, cy, cy + 5 }, 3);
            // left: title and what is new, cut to fit
            g2.setFont(text(13f));
            FontMetrics fm = g2.getFontMetrics();
            String head = title(count);
            int x = 14, base = (h + fm.getAscent() - fm.getDescent()) / 2, room = bx - 12 - x;
            g2.setColor(TEXT);
            g2.drawString(head, x, base);
            int used = fm.stringWidth(head);
            if (!detail.isEmpty() && room - used > 40) {
                String more = " · " + detail;
                while (more.length() > 4 && fm.stringWidth(more) > room - used) more = more.substring(0, more.length() - 2) + "…";
                if (more.endsWith("……")) more = more.substring(0, more.length() - 1);
                g2.setColor(MUTED);
                g2.drawString(more, x + used, base);
            }
            g2.dispose();
        }
    }

    // ---------- labels and layout ----------

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Text that wraps to the width it is given; width is what it asks for when nothing gives it more. */
    static JLabel wrapped(String text, int width, Color color, float size) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        JLabel l = new Wrap("<html>" + safe + "</html>", width);
        l.setFont(text(size));
        l.setForeground(color);
        return l;
    }

    /**
     * An HTML label that wraps at its current width, so text in a panel the user can widen fills it.
     * It asks for the given width; a layout that gives it more (a column, the centre of a border layout) gets taller-to-shorter text.
     */
    static final class Wrap extends JLabel {
        private final int hint;
        private int measured = -1;

        Wrap(String html, int hint) {
            super(html);
            this.hint = hint;
            setVerticalAlignment(SwingConstants.TOP);
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) {
                    if (getWidth() != measured) { measured = getWidth(); revalidate(); }
                }
            });
        }

        private int heightAt(int width) {
            Object v = getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey);
            Insets in = getInsets();
            if (!(v instanceof javax.swing.text.View view)) return super.getPreferredSize().height;
            int w = Math.max(20, width - in.left - in.right);
            view.setSize(w, 0);
            return (int) Math.ceil(view.getPreferredSpan(javax.swing.text.View.Y_AXIS)) + in.top + in.bottom;
        }

        @Override public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) return super.getPreferredSize();
            return new Dimension(hint, heightAt(getWidth() > 0 ? getWidth() : hint));
        }
        @Override public Dimension getMinimumSize() { return new Dimension(Math.min(hint, 60), getPreferredSize().height); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }
    }

    /** A picture that takes the width it is given (up to its own) and keeps its proportions; at most maxHeight tall. */
    static final class Picture extends JComponent {
        private java.awt.image.BufferedImage image;
        private final int hint, maxHeight;
        private int measured = -1;

        Picture(int hint, int maxHeight) {
            this.hint = hint;
            this.maxHeight = maxHeight;
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override public void componentResized(java.awt.event.ComponentEvent e) {
                    if (getWidth() != measured) { measured = getWidth(); revalidate(); repaint(); }
                }
            });
        }

        void setImage(java.awt.image.BufferedImage img) { image = img; revalidate(); repaint(); }

        @Override public javax.accessibility.AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) accessibleContext = new AccessibleJComponent() {
                @Override public javax.accessibility.AccessibleRole getAccessibleRole() { return javax.accessibility.AccessibleRole.ICON; }
            };
            return accessibleContext;
        }

        private Dimension fit(int width) {
            if (image == null) return new Dimension(0, 0);
            double scale = Math.min(1.0, Math.min((double) width / image.getWidth(), (double) maxHeight / image.getHeight()));
            return new Dimension(Math.max(1, (int) (image.getWidth() * scale)), Math.max(1, (int) (image.getHeight() * scale)));
        }

        @Override public Dimension getPreferredSize() {
            if (image == null) return new Dimension(0, 0);
            return new Dimension(Math.min(hint, image.getWidth()), fit(getWidth() > 0 ? getWidth() : hint).height);
        }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, getPreferredSize().height); }

        @Override protected void paintComponent(Graphics g) {
            if (image == null) return;
            Dimension d = fit(getWidth());
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(image, 0, 0, d.width, d.height, null);
            g2.dispose();
        }
    }

    /** A copy no wider than maxWidth, scaled once with care, for pictures shown many times. */
    static java.awt.image.BufferedImage shrink(java.awt.image.BufferedImage img, int maxWidth) {
        if (img.getWidth() <= maxWidth) return img;
        int w = maxWidth, h = Math.max(1, (int) Math.round(img.getHeight() * (double) maxWidth / img.getWidth()));
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, null);
        g.dispose();
        return out;
    }

    // ---------- the list and its details, side by side ----------

    /** The details' share of the width, the same in every section; dragging the divider changes it, a double-click resets it. */
    static final double DETAILS_SHARE = 0.36;
    private static final java.util.List<JSplitPane> SPLITS = new java.util.ArrayList<>();

    static double detailsShare() {
        try {
            double v = Double.parseDouble(String.valueOf(I18n.setting("detailsShare")));
            return Math.max(0.2, Math.min(0.5, v));
        } catch (RuntimeException none) {
            return DETAILS_SHARE;
        }
    }

    /** A list on the left and its details on the right with a divider between them that the user can drag. */
    static JSplitPane split(JComponent list, JComponent details) {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, true, list, details);
        sp.setUI(new SplitUI());
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.setDividerSize(16);
        list.setMinimumSize(new Dimension(420, 100));
        details.setMinimumSize(new Dimension(280, 100));
        sp.setResizeWeight(1 - detailsShare());
        sp.getAccessibleContext().setAccessibleName(PatchbayLauncher.t("Podział między listą a szczegółami", "Divider between the list and the details"));
        SPLITS.add(sp);
        sp.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { place(sp, detailsShare()); }
        });
        return sp;
    }

    /** Puts the divider where the details get this share of the width, keeping both sides above their minimum. */
    private static void place(JSplitPane sp, double share) {
        int room = sp.getWidth() - sp.getDividerSize();
        if (room <= 0) return;
        int details = (int) Math.round(room * share);
        details = Math.max(sp.getRightComponent().getMinimumSize().width, Math.min(details, room - sp.getLeftComponent().getMinimumSize().width));
        sp.setResizeWeight(1 - share);
        sp.setDividerLocation(room - details);
    }

    private static void remember(double share) {
        I18n.remember("detailsShare", String.format(Locale.ROOT, "%.3f", share));
        for (JSplitPane other : SPLITS) place(other, share);
    }

    /** The divider: a short bar in the middle that lights up under the pointer; dragging it or double-clicking resets. */
    static final class SplitUI extends javax.swing.plaf.basic.BasicSplitPaneUI {
        @Override public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
            javax.swing.plaf.basic.BasicSplitPaneDivider d = new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                private boolean over;
                {
                    setBorder(null);
                    setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                    addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override public void mouseEntered(java.awt.event.MouseEvent e) { over = true; repaint(); }
                        @Override public void mouseExited(java.awt.event.MouseEvent e) { over = false; repaint(); }
                        @Override public void mouseReleased(java.awt.event.MouseEvent e) {
                            JSplitPane sp = splitPane;
                            int room = sp.getWidth() - sp.getDividerSize();
                            if (room > 0) remember((double) (room - sp.getDividerLocation()) / room);
                        }
                        @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (e.getClickCount() == 2) remember(DETAILS_SHARE);
                        }
                    });
                }
                @Override public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (original) OriginalLook.divider(g2, getWidth(), getHeight(), over);
                    else ClassicLook.raised(g2, (getWidth() - 7) / 2, (getHeight() - 44) / 2, 7, 44, false, over);
                    g2.dispose();
                }
            };
            return d;
        }
        @Override public void installUI(JComponent c) {
            super.installUI(c);
            c.setBorder(null);
        }
    }

    /** "Track: Hibernate Tracks" as a grey prefix and a light name. */
    static String twoTone(String name) {
        int colon = name.indexOf(':');
        String safe = name.replace("&", "&amp;").replace("<", "&lt;");
        if (colon < 0 || colon > 30) return "<html><nobr>" + safe + "</nobr></html>";
        return "<html><nobr><font color='" + hex(MUTED) + "'>" + safe.substring(0, colon + 1) + "</font>" + safe.substring(colon + 1) + "</nobr></html>";
    }

    // Category colours after Bitwig's track colours; the light set is darker so it reads on the pale background.
    private static final Color[] CATEGORY_DARK = { new Color(0xFF5A6E), new Color(0xFF8F3A), new Color(0xF2D34A), new Color(0xBBDD21), new Color(0x4FC42A),
        new Color(0x26D098), new Color(0x1FD0E0), new Color(0x5CA8EE), new Color(0xC36EFF), new Color(0xFF6EC0) };
    private static final Color[] CATEGORY_LIGHT = { new Color(0xC2283E), new Color(0xC45F0A), new Color(0x9A7B00), new Color(0x6E8A00), new Color(0x2F8A12),
        new Color(0x12876A), new Color(0x0A8592), new Color(0x2F6FB8), new Color(0x8A3FC7), new Color(0xC23A86) };

    /** A colour for each category of a list: the categories in alphabetical order take the palette in turn, so neighbours never share one. */
    /** A colour from the category palette, by position: neighbours never share one. */
    static Color categoryColour(int i) {
        Color[] palette = light ? CATEGORY_LIGHT : CATEGORY_DARK;
        return palette[Math.floorMod(i, palette.length)];
    }

    static final class TypeColours {
        private final java.util.Map<String, Integer> order = new java.util.HashMap<>();

        void reset(java.util.stream.Stream<String> categories) {
            order.clear();
            categories.filter(c -> !c.isEmpty()).map(c -> c.toLowerCase(Locale.ROOT)).distinct().sorted().forEach(c -> order.put(c, order.size()));
        }

        Color colour(String category) {
            Integer i = order.get(category.toLowerCase(Locale.ROOT));
            return i == null ? MUTED : categoryColour(i);
        }
    }

    /** A row of tabs (standing on a line; in a rounded well in the original look); the tabs are buttons of kind "nav". */
    static JPanel tabStrip(String name) {
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.CENTER, original && light ? 2 : 0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                if (original) OriginalLook.card(g, getWidth(), getHeight(), WELL);
            }
        };
        tabs.setOpaque(false);
        if (original) tabs.setBorder(new EmptyBorder(3, 3, 3, 3));
        tabs.getAccessibleContext().setAccessibleName(name);
        return tabs;
    }

    /**
     * A row of tools over a list: like row, but when the list is narrow the last part (the search field) gives
     * up width down to 60 px and the parts between the first and the last up to 10 px each. The list beside it is never narrower than this row at its smallest (see split).
     * Call it once the parts have their sizes.
     */
    static JPanel toolbar(int gap, JComponent... parts) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            JComponent c = parts[i];
            c.setAlignmentY(Component.CENTER_ALIGNMENT);
            Dimension pref = c.getPreferredSize();
            c.setMaximumSize(pref);
            int least = i == parts.length - 1 ? 60 : i == 0 ? pref.width : pref.width - 10; // search down to 60, the lists between a little
            c.setMinimumSize(new Dimension(Math.min(pref.width, least), pref.height));
            if (i > 0) p.add(Box.createHorizontalStrut(gap));
            p.add(c);
        }
        p.add(Box.createHorizontalGlue());
        return p;
    }

    static JPanel row(int gap, Component... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(gap));
            p.add(parts[i]);
        }
        return p;
    }

    /**
     * A section page: a title and a line under it, actions on the right, the body, and a footer
     * with a status line on the left and actions on the right. Any part may be null.
     */
    /**
     * A section with a list, the same on every such tab: the title with the counts at the right of its line,
     * an optional strip under it, the list beside its details (see split with tools), and the foot.
     */
    static JPanel listPage(String title, JLabel stats, JComponent strip, JComponent body, JComponent footLeft, JComponent footRight) {
        stats.setFont(mono(12f));
        stats.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel titleLine = new JPanel(new BorderLayout(16, 0));
        titleLine.setOpaque(false);
        titleLine.add(label(title, bold(20f), TEXT), BorderLayout.WEST);
        titleLine.add(stats, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(titleLine, BorderLayout.NORTH);
        if (strip != null) top.add(strip, BorderLayout.SOUTH);
        JPanel all = new JPanel(new BorderLayout(0, 10));
        all.setOpaque(false);
        all.add(top, BorderLayout.NORTH);
        all.add(body, BorderLayout.CENTER);
        JPanel p = page(title, null, null, all, footLeft, footRight);
        // page() adds its own title line: this layout has the title in its first row instead
        p.remove(((BorderLayout) p.getLayout()).getLayoutComponent(BorderLayout.NORTH));
        ((JComponent) ((BorderLayout) p.getLayout()).getLayoutComponent(BorderLayout.CENTER)).setBorder(
            new EmptyBorder(16, 18, footLeft == null && footRight == null ? 18 : 0, 18));
        return p;
    }

    /** A text field that says what it is for while it is empty ("Search"), in a quieter colour. */
    static final class HintField extends JTextField {
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
            getAccessibleContext().setAccessibleName(hint);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(DIM);
            Insets in = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(hint, in.left, in.top + (getHeight() - in.top - in.bottom + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /**
     * The list beside its details with a row of controls over each and a row under each, so the controls follow
     * the divider: over the list, tools at its left and atListEdge (Tick all) at its right edge; over the details,
     * atEdge (Refresh) at the window's edge. Under the list, underLeft (the connection key, ON / OFF) at its left with the
     * progress bar under it (its place kept while nothing runs, so the row doesn't jump),
     * the status beside them and listActions ending at the list's right edge; under the details, detailsActions
     * ending at the window's edge.
     */
    static JSplitPane split(JComponent tools, JComponent atListEdge, JComponent list, JComponent besideRefresh, JComponent atEdge, JComponent details,
            JComponent status, JComponent listActions, JComponent detailsActions, JComponent underLeft, Progress progress) {
        JPanel overList = new JPanel(new BorderLayout(8, 0));
        overList.setOpaque(false);
        overList.add(tools, BorderLayout.CENTER); // takes what Tick all leaves; a toolbar's search field gives way
        overList.add(atListEdge, BorderLayout.EAST);
        JPanel left = new JPanel(new BorderLayout(0, 10)) {
            /** Never narrower than the tools over it at their smallest, with Tick all: the details give way instead. */
            @Override public Dimension getMinimumSize() {
                return new Dimension(Math.max(420, tools.getMinimumSize().width + 8 + atListEdge.getPreferredSize().width), 100);
            }
        };
        left.setOpaque(false);
        left.add(overList, BorderLayout.NORTH);
        left.add(list, BorderLayout.CENTER);
        JPanel overDetails = new JPanel(new BorderLayout(8, 0));
        overDetails.setOpaque(false);
        if (besideRefresh != null) overDetails.add(besideRefresh, BorderLayout.WEST);
        overDetails.add(atEdge, BorderLayout.EAST);
        // both rows are as tall as the taller one, so the list and the details start on one line
        int tall = Math.max(overList.getPreferredSize().height, overDetails.getPreferredSize().height);
        overList.setPreferredSize(new Dimension(overList.getPreferredSize().width, tall));
        overDetails.setPreferredSize(new Dimension(overDetails.getPreferredSize().width, tall));
        JPanel underDetails = new JPanel(new BorderLayout());
        // the details are never narrower than the keys under them (their words change: counts, language), so none is cut off
        JPanel right = new JPanel(new BorderLayout(0, 10)) {
            @Override public Dimension getMinimumSize() {
                return new Dimension(Math.max(280, detailsActions == null ? 0 : detailsActions.getPreferredSize().width + 8), 100);
            }
        };
        right.setOpaque(false);
        right.add(overDetails, BorderLayout.NORTH);
        right.add(details, BorderLayout.CENTER);
        JPanel underList = new JPanel(new BorderLayout(12, 0));
        underList.setOpaque(false);
        if (status != null) underList.add(atTop(status, underLeft), BorderLayout.CENTER);
        if (listActions != null) underList.add(atTop(listActions, underLeft), BorderLayout.EAST);
        underDetails.setOpaque(false);
        if (detailsActions != null) underDetails.add(atTop(detailsActions, underLeft), BorderLayout.EAST);
        underList.add(under(underLeft, progress), BorderLayout.WEST);
        int low = Math.max(underList.getPreferredSize().height, underDetails.getPreferredSize().height);
        underList.setPreferredSize(new Dimension(underList.getPreferredSize().width, low));
        underDetails.setPreferredSize(new Dimension(underDetails.getPreferredSize().width, low));
        left.add(underList, BorderLayout.SOUTH);
        right.add(underDetails, BorderLayout.SOUTH);
        return split(left, right);
    }

    /** A part of the row under a list or its details, in line with the keys at the left (the progress bar under them makes the row taller). */
    private static JComponent atTop(JComponent part, JComponent keys) {
        JPanel line = new JPanel(new GridBagLayout()) {
            @Override public Dimension getPreferredSize() { return new Dimension(super.getPreferredSize().width, keys.getPreferredSize().height); }
        };
        line.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        line.add(part, c);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(line, BorderLayout.NORTH);
        return p;
    }

    /** The progress bar under the keys at the left; its place stays while it is hidden, so nothing moves when it shows. */
    private static JComponent under(JComponent keys, Progress progress) {
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override public Dimension getPreferredSize() { return new Dimension(progress.widest(), progress.strip()); }
        };
        holder.setOpaque(false);
        holder.add(progress);
        JPanel column = new JPanel(new BorderLayout(0, 6));
        column.setOpaque(false);
        column.add(keys, BorderLayout.NORTH);
        column.add(holder, BorderLayout.SOUTH);
        return column;
    }

    /**
     * The connection key on the lower bar, like Start: a lamp and a word. Lit "Online" while GitHub answers,
     * grey "Offline" when it can't be reached (the kept lists are shown), red "GitHub limit" while GitHub holds
     * requests back; the tooltip says how many requests are left or when they come back. A click asks again,
     * with a request that doesn't count against the limit.
     */
    static JButton connectionKey() {
        String[] words = { "Online", "Offline", PatchbayLauncher.t("Limit GitHuba", "GitHub limit"), "GitHub" };
        JButton b = new JButton("") {
            /** As wide as its longest word, so the keys beside it stay put when the state changes. */
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                FontMetrics fm = getFontMetrics(getFont());
                String now = getText();
                int widest = 0;
                for (String w : words) widest = Math.max(widest, fm.stringWidth(w));
                return new Dimension(d.width + widest - fm.stringWidth(now), d.height);
            }
        };
        b.putClientProperty("kind", "secondary");
        b.updateUI();
        Runnable show = () -> {
            Connection.State s = Connection.state();
            Color lamp = switch (s) { case ONLINE -> ACCENT; case LIMIT -> FAULT; default -> DIM; };
            b.setIcon(new Lamp(lamp, s == Connection.State.ONLINE || s == Connection.State.LIMIT));
            b.setText(words[switch (s) { case ONLINE -> 0; case OFFLINE -> 1; case LIMIT -> 2; default -> 3; }]);
            String left = Connection.remaining() >= 0 && Connection.limit() > 0
                ? PatchbayLauncher.t(" Zostało ", " ") + Connection.remaining() + PatchbayLauncher.t(" z ", " of ") + Connection.limit()
                    + PatchbayLauncher.t(" zapytań na tę godzinę.", " requests left this hour.") : "";
            String back = Connection.reset() > 0 ? java.time.LocalTime.ofInstant(java.time.Instant.ofEpochSecond(Connection.reset()),
                java.time.ZoneId.systemDefault()).withNano(0).withSecond(0).toString() : "?";
            b.setToolTipText(switch (s) {
                case ONLINE -> PatchbayLauncher.t("GitHub odpowiada.", "GitHub answers.") + left;
                case OFFLINE -> PatchbayLauncher.t("Brak połączenia z GitHubem: Launcher pokazuje zapamiętane listy.",
                    "GitHub can't be reached: the launcher shows the lists it kept.");
                case LIMIT -> PatchbayLauncher.t("GitHub wstrzymał zapytania (limit na godzinę) do ", "GitHub holds requests back (hourly limit) until ") + back
                    + PatchbayLauncher.t(". Do tego czasu Launcher pokazuje zapamiętane listy.", ". Until then the launcher shows the lists it kept.");
                default -> PatchbayLauncher.t("Jeszcze nie pytano GitHuba.", "GitHub hasn't been asked yet.");
            } + PatchbayLauncher.t(" Kliknij, żeby sprawdzić teraz.", " Click to check now."));
            b.getAccessibleContext().setAccessibleName(b.getText());
            b.revalidate();
            b.repaint();
        };
        show.run();
        Connection.onChange(() -> SwingUtilities.invokeLater(show));
        b.addActionListener(e -> {
            b.setEnabled(false);
            new Thread(() -> {
                Connection.check();
                SwingUtilities.invokeLater(() -> b.setEnabled(true));
            }, "connection-check").start();
        });
        return b;
    }

    /**
     * The progress bar under the connection key and ON / OFF, under a list: blocks in a sunken trough.
     * Running (no count known) a short piece sweeps along it; with a count it fills as far as it got, with
     * "3 / 8" beside it. Hidden while nothing runs.
     */
    static final class Progress extends JComponent {
        private static final int LENGTH = 186, PIECE = 48;
        private final int THICK = original ? 3 : 12;
        private int step, done, total;
        private final javax.swing.Timer sweep = new javax.swing.Timer(30, e -> { step = (step + 6) % (LENGTH + PIECE); repaint(); });

        Progress() {
            setOpaque(false);
            setFont(text(12f));
            setVisible(false);
        }

        /** Running, with no count: a short piece sweeps along the line. */
        void run() {
            total = 0;
            step = 0;
            sweep.start();
            lit(true);
        }

        /** How far it got: done of total, with the count beside the line. */
        void count(int done, int total) {
            sweep.stop();
            this.done = done;
            this.total = Math.max(1, total);
            lit(true);
        }

        void stop() {
            sweep.stop();
            lit(false);
        }

        private void lit(boolean on) {
            if (isVisible() != on) setVisible(on);
            revalidate(); // the count beside the line widens it
            String text = label();
            setToolTipText(text == null ? PatchbayLauncher.t("Trwa…", "Working…") : text);
            repaint();
        }

        private String label() { return total > 0 ? done + " / " + total : null; }

        @Override public Dimension getPreferredSize() {
            String text = label();
            return new Dimension(LENGTH + (text == null ? 0 : 10 + getFontMetrics(getFont()).stringWidth(text)), strip());
        }

        /** As tall as a line of its count, so it fits under the keys. */
        int strip() { return getFontMetrics(getFont()).getHeight(); }

        /** As wide as it gets: the line and the widest count. */
        int widest() { return LENGTH + 10 + getFontMetrics(getFont()).stringWidth("888 / 888"); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Graphics2D trough = (Graphics2D) g.create(0, (getHeight() - THICK) / 2, LENGTH, THICK);
            int from = total > 0 ? 0 : step - PIECE, to = total > 0 ? Math.round(LENGTH * Math.min(1f, done / (float) total)) : step;
            if (original) OriginalLook.progress(trough, LENGTH, THICK, from, to);
            else ClassicLook.blocks(trough, LENGTH, THICK, from, to);
            trough.dispose();
            String text = label();
            if (text != null) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(SOFT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, LENGTH + 10, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    /**
     * The author's links (links.json) at the end of the details: a small LINKS heading and, for each, its
     * label with a link icon, without a frame; the label lights up amber under the pointer. null when there are none.
     */
    static JComponent links(java.util.List<Sources.Link> links) {
        if (links == null || links.isEmpty()) return null;
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        String word = PatchbayLauncher.t("Linki", "Links");
        JLabel head = original ? label(word.toUpperCase(Locale.ROOT), text(11f), MUTED) : label(word, bold(12f), TEXT);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(head);
        box.add(Box.createVerticalStrut(6));
        JPanel keys = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override public Dimension getPreferredSize() { // wraps to more lines in a narrow panel
                int w = getParent() == null ? 300 : Math.max(120, getParent().getWidth());
                int x = 0, y = 0, line = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + d.width > w) { x = 0; y += line + 8; line = 0; }
                    x += d.width + 8;
                    line = Math.max(line, d.height);
                }
                return new Dimension(w, y + line);
            }
        };
        ((FlowLayout) keys.getLayout()).setHgap(8);
        ((FlowLayout) keys.getLayout()).setVgap(8);
        keys.setBorder(new javax.swing.border.EmptyBorder(-8, -8, 0, 0));
        keys.setOpaque(false);
        for (Sources.Link l : links) {
            JLabel b = new JLabel(l.label(), new LinkIcon(), SwingConstants.LEFT); // a link, not a key: no frame
            b.setFont(text(13f));
            b.setForeground(SOFT);
            b.setIconTextGap(6);
            b.setBorder(new javax.swing.border.EmptyBorder(4, 2, 4, 10));
            b.setToolTipText(l.url());
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addMouseListener(new java.awt.event.MouseAdapter() { // the label lights up under the pointer
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { b.setForeground(ACCENT); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { b.setForeground(SOFT); }
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { Platform.open(l.url()); }
            });
            b.getAccessibleContext().setAccessibleName(l.label());
            keys.add(b);
        }
        keys.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(keys);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        return box;
    }

    /** Two chain links, for an author's link (drawn). */
    private static final class LinkIcon implements Icon {
        @Override public int getIconWidth() { return 14; }
        @Override public int getIconHeight() { return 14; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(ACCENT);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.rotate(-Math.PI / 4, 7, 7);
            g2.drawRoundRect(0, 4, 8, 6, 6, 6);
            g2.drawRoundRect(6, 4, 8, 6, 6, 6);
            g2.dispose();
        }
    }

    /**
     * ON and OFF under a list: two keys with a lamp that narrow the list to the switched-on or the switched-off
     * items. A pressed key's lamp is lit in the accent colour, otherwise dark. One pressed shows only those; both show every
     * installed one; none shows all. Kept under a settings key ("on", "off", "both" or empty).
     */
    static final class OnOff {
        private final String key;
        private final Runnable changed;
        private final JButton onKey = button("ON", "secondary"), offKey = button("OFF", "secondary");
        private boolean on, off;

        OnOff(String settingsKey, Runnable changed) {
            key = settingsKey;
            this.changed = changed;
            String saved = I18n.setting(key);
            on = "on".equals(saved) || "both".equals(saved);
            off = "off".equals(saved) || "both".equals(saved);
            onKey.setFocusable(false); // no ring after a click: the lamp alone shows the state
            offKey.setFocusable(false);
            onKey.addActionListener(e -> set(!on, off));
            offKey.addActionListener(e -> set(on, !off));
            show();
        }

        /** Sets both, keeps them and lists again. */
        void set(boolean on, boolean off) {
            this.on = on;
            this.off = off;
            I18n.remember(key, on && off ? "both" : on ? "on" : off ? "off" : "");
            show();
            changed.run();
        }

        /** Whether an item passes: everything with neither pressed, else only installed ones of a pressed kind. */
        boolean accepts(boolean installed, boolean switchedOn) {
            if (!on && !off) return true;
            return installed && (switchedOn ? on : off);
        }

        JComponent keys() { return row(8, onKey, offKey); }

        private void show() {
            onKey.putClientProperty("down", on);
            offKey.putClientProperty("down", off);
            Color dark = DIM; // pressed: the lamp lit in the accent colour; not pressed: dark, no frame
            onKey.setIcon(new Lamp(on ? ACCENT : dark, on));
            offKey.setIcon(new Lamp(off ? ACCENT : dark, off));
            onKey.setToolTipText(PatchbayLauncher.t(on ? "Pokazuje tylko włączone. Kliknij, żeby zdjąć ten filtr." : "Pokaż tylko włączone.",
                on ? "Shows only the switched-on ones. Click to take this filter off." : "Show only the switched-on ones."));
            offKey.setToolTipText(PatchbayLauncher.t(off ? "Pokazuje tylko wyłączone. Kliknij, żeby zdjąć ten filtr." : "Pokaż tylko wyłączone.",
                off ? "Shows only the switched-off ones. Click to take this filter off." : "Show only the switched-off ones."));
            onKey.getAccessibleContext().setAccessibleDescription(onKey.getToolTipText());
            offKey.getAccessibleContext().setAccessibleDescription(offKey.getToolTipText());
            onKey.repaint();
            offKey.repaint();
        }
    }

    /** A lamp as an icon: a small round light, with a glow when lit. */
    private record Lamp(Color color, boolean lit) implements Icon {
        @Override public int getIconWidth() { return 12; }
        @Override public int getIconHeight() { return 12; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (lit) {
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
                g2.fillOval(x, y, 12, 12);
            }
            g2.setColor(color);
            g2.fillOval(x + 2, y + 2, 8, 8);
            g2.dispose();
        }
    }

    /** A dialog's text, wrapped at a fixed width, so a long list of names doesn't stretch the window across the screen. */
    static JComponent message(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(text(13f));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setSize(460, Short.MAX_VALUE);
        area.setPreferredSize(new Dimension(460, area.getPreferredSize().height));
        return area;
    }

    static JPanel page(String title, JComponent subtitle, JComponent actions, JComponent body, JComponent footLeft, JComponent footRight) {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(PAGE);
        JPanel head = new JPanel(new BorderLayout(16, 0));
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(16, 18, 12, 18));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = label(title, bold(20f), TEXT);
        titles.add(t);
        if (subtitle != null) {
            titles.add(Box.createVerticalStrut(3));
            if (subtitle instanceof JLabel l && l.getClientProperty("prose") == null) l.setFont(mono(12f));
            titles.add(subtitle);
        }
        head.add(titles, BorderLayout.CENTER);
        if (actions != null) {
            JPanel right = new JPanel(new BorderLayout());
            right.setOpaque(false);
            right.add(actions, BorderLayout.SOUTH);
            head.add(right, BorderLayout.EAST);
        }
        p.add(head, BorderLayout.NORTH);
        if (body != null) {
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.setBorder(new EmptyBorder(0, 18, footLeft == null && footRight == null ? 18 : 0, 18));
            wrap.add(body, BorderLayout.CENTER);
            p.add(wrap, BorderLayout.CENTER);
        }
        if (footLeft != null || footRight != null) {
            JPanel foot = new JPanel(new BorderLayout(12, 0));
            foot.setOpaque(false);
            foot.setBorder(new EmptyBorder(12, 18, 14, 18));
            if (footLeft != null) foot.add(footLeft, BorderLayout.CENTER);
            if (footRight != null) foot.add(footRight, BorderLayout.EAST);
            p.add(foot, BorderLayout.SOUTH);
        }
        return p;
    }

    // ---------- tables ----------

    static void styleTable(JTable table) {
        table.setRowHeight(original ? 34 : 24);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(HAIR);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(WELL);
        table.setSelectionBackground(SEL);
        table.setSelectionForeground(SEL_TEXT);
        table.setFont(text(13f));
        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(10, original ? 28 : 22));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v == null ? "" : v.toString(), false, false, r, c);
                l.setBackground(FRAME);
                l.setForeground(TEXT);
                l.setFont(text(12f));
                l.setBorder(new ClassicLook.Edge(false, 0, 8, 0, 4));
                if (original) {
                    l.setText(l.getText().toUpperCase(Locale.ROOT));
                    l.setForeground(MUTED);
                    l.setFont(mono(11f));
                    l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, EDGE), new EmptyBorder(0, 10, 0, 6)));
                }
                return l;
            }
        });
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 6));
                l.setFont(text(13f));
                l.setForeground(s ? SEL_TEXT : TEXT);
                return l;
            }
        };
        table.setDefaultRenderer(String.class, cells);
        table.setDefaultRenderer(Object.class, cells);
        TableCellRenderer checks = table.getDefaultRenderer(Boolean.class);
        table.setDefaultRenderer(Boolean.class, (t, v, s, f, r, c) -> {
            Component comp = checks.getTableCellRendererComponent(t, v, s, false, r, c);
            if (comp instanceof JCheckBox box) {
                box.setHorizontalAlignment(SwingConstants.CENTER);
                box.setOpaque(true);
                box.setBackground(s ? SEL : WELL);
                // the original look marks the selected row with an accent edge on its left
                box.setBorderPainted(original && s);
                box.setBorder(original && s ? BorderFactory.createMatteBorder(0, 2, 0, 0, ACCENT) : new EmptyBorder(0, 0, 0, 0));
                box.setEnabled(t.isCellEditable(r, c) || Boolean.TRUE.equals(v));
            }
            return comp;
        });
        if (table.getDefaultEditor(Boolean.class) instanceof DefaultCellEditor e && e.getComponent() instanceof JCheckBox box) {
            box.setHorizontalAlignment(SwingConstants.CENTER);
            box.setBackground(SEL);
        }
    }

    /** Versions in the mono face. */
    static DefaultTableCellRenderer monoCells(Color color) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 6));
                l.setFont(mono(12f));
                l.setForeground(s && !original ? SEL_TEXT : color);
                return l;
            }
        };
    }

    /** Names; a name starting with "~" is dimmed (a mod that can't run here). */
    static DefaultTableCellRenderer nameCells() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String name = v == null ? "" : v.toString();
                boolean dim = name.startsWith("~");
                if (dim) name = name.substring(1);
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, name, s, false, r, c);
                l.setToolTipText(name.isEmpty() ? null : name);
                l.setBorder(new EmptyBorder(0, 10, 0, 6));
                l.setFont(medium(13f));
                l.setForeground(s && !original ? SEL_TEXT : dim ? MUTED : TEXT);
                if (s && !original) l.setText(name.replaceAll("<font color='#[0-9A-Fa-f]{6}'>", "<font color='" + hex(SEL_TEXT) + "'>"));
                return l;
            }
        };
    }

    /** The Type column of Mods and Devices: the same width in both, values in their category colours. */
    static void typeColumn(javax.swing.table.TableColumn column, java.util.function.Function<String, Color> colours) {
        column.setMinWidth(104);
        column.setMaxWidth(130);
        column.setCellRenderer(categoryCells(colours));
    }

    /** A Category column in its category colour; a value starting with "~" is dimmed (a mod that can't run here). */
    private static DefaultTableCellRenderer categoryCells(java.util.function.Function<String, Color> colours) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String category = v == null ? "" : v.toString();
                boolean dim = category.startsWith("~");
                if (dim) category = category.substring(1);
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, category, s, false, r, c);
                l.setToolTipText(category.isEmpty() ? null : category);
                l.setBorder(new EmptyBorder(0, 10, 0, 6));
                l.setFont(text(13f));
                l.setForeground(s && !original ? SEL_TEXT : dim ? DIM : colours.apply(category));
                return l;
            }
        };
    }

    /** The favourite mark: a star, filled in the accent when on, an outline otherwise. Clicks are the table's to handle. */
    static TableCellRenderer starCells() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, "", s, false, r, c);
                boolean on = Boolean.TRUE.equals(v);
                l.setIcon(Categories.icon(on ? "favorites-filled" : "favorites", s && !original ? SEL_TEXT : on ? ACCENT : DIM, 16));
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setToolTipText(on ? PatchbayLauncher.t("Usuń z ulubionych", "Remove from favourites") : PatchbayLauncher.t("Dodaj do ulubionych", "Add to favourites"));
                return l;
            }
        };
    }

    /**
     * Status as a small drawn mark and coloured text; the value is "kind|label" with kind update (red dot),
     * installed (tick), new (plus), off (cross: can't run here) or active (accent dot).
     */
    static TableCellRenderer pillCells() {
        return new TableCellRenderer() {
            private final Status cell = new Status();
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String[] parts = v == null ? new String[] { "", "" } : v.toString().split("\\|", 2);
                cell.kind = parts[0];
                cell.text = parts.length > 1 ? parts[1] : "";
                cell.selected = s;
                cell.setBackground(s ? SEL : WELL);
                cell.setToolTipText(cell.text.isEmpty() ? null : cell.text);
                return cell;
            }
        };
    }

    static Color statusColor(String kind) {
        return switch (kind) { case "update" -> UPDATE; case "active" -> ACCENT; case "installed" -> SOFT; case "off" -> DIM;
            case "removed" -> ACCENT_SOFT; case "withdrawn" -> FAULT_TEXT; default -> MUTED; };
    }

    /** The mark before a status: dot, tick, plus or cross, drawn so it never depends on a font's glyphs. */
    static void paintMark(Graphics2D g2, String kind, int x, int cy, Color color) {
        if (original && !light && OriginalLook.paintDot(g2, kind, x, cy)) return;
        g2.setColor(color);
        switch (kind) {
            case "update", "active" -> g2.fillOval(x + 1, cy - 4, 8, 8);
            case "installed" -> {
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] { x, x + 3, x + 9 }, new int[] { cy, cy + 3, cy - 4 }, 3);
            }
            case "off" -> {
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 1, cy - 4, x + 8, cy + 3);
                g2.drawLine(x + 8, cy - 4, x + 1, cy + 3);
            }
            case "bundled" -> { // a small dot: part of Patchbay
                g2.fillOval(x + 3, cy - 2, 5, 5);
            }
            case "outside" -> { // a short dash: installed, but no source offers it
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 2, cy, x + 8, cy);
            }
            case "removed", "withdrawn" -> { // an exclamation mark: gone from its repository
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 5, cy - 5, x + 5, cy + 1);
                g2.fillOval(x + 4, cy + 3, 3, 3);
            }
            default -> {
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 1, cy, x + 9, cy);
                g2.drawLine(x + 5, cy - 4, x + 5, cy + 4);
            }
        }
    }

    /**
     * Author: a drop-down of the GitHub accounts the listed items come from (a source's owner), first "All
     * authors"; the choice is kept under a settings key and comes back when that author is listed again.
     */
    static final class AuthorBox extends JComboBox<String> {
        private final String key;
        private boolean filling;

        AuthorBox(String settingsKey, Runnable changed) {
            key = settingsKey;
            addItem(PatchbayLauncher.t("Wszyscy autorzy", "All authors"));
            setPreferredSize(new Dimension(150, 32));
            getAccessibleContext().setAccessibleName(PatchbayLauncher.t("Autor", "Author"));
            setToolTipText(PatchbayLauncher.t("Autor", "Author"));
            addActionListener(e -> {
                if (filling) return;
                I18n.remember(key, getSelectedIndex() <= 0 ? "" : (String) getSelectedItem());
                changed.run();
            });
        }

        /** The listed authors, sorted ignoring case; the remembered one is chosen when it is among them. */
        void refill(java.util.Collection<String> owners) {
            java.util.TreeSet<String> sorted = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (String o : owners) if (o != null && !o.isEmpty()) sorted.add(o);
            java.util.List<String> names = new java.util.ArrayList<>(sorted);
            java.util.List<String> now = new java.util.ArrayList<>();
            for (int i = 1; i < getItemCount(); i++) now.add(getItemAt(i));
            if (now.equals(names)) return;
            filling = true;
            while (getItemCount() > 1) removeItemAt(1);
            for (String n : names) addItem(n);
            String saved = I18n.setting(key);
            setSelectedIndex(saved != null && names.contains(saved) ? names.indexOf(saved) + 1 : 0);
            filling = false;
        }

        /** Whether an item of this owner is shown: always with "All authors", else only the chosen one's. */
        boolean accepts(String owner) {
            if (getSelectedIndex() > 0) return getSelectedItem().equals(owner);
            String saved = I18n.setting(key); // before the list is filled, the remembered choice already holds
            return saved == null || saved.isEmpty() || getItemCount() > 1 || saved.equals(owner);
        }
    }

    /** The owner part of "owner/name", or "" for none. */
    static String owner(String repo) {
        if (repo == null) return "";
        int slash = repo.indexOf('/');
        return slash < 0 ? repo : repo.substring(0, slash);
    }

    private static final class Status extends JComponent {
        String kind = "", text = "";
        boolean selected;
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (text.isEmpty()) { g2.dispose(); return; }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color color = selected && !original ? SEL_TEXT : statusColor(kind);
            int cy = getHeight() / 2, x = 10;
            paintMark(g2, kind, x, cy, color);
            g2.setFont(kind.equals("update") || kind.equals("active") ? medium(13f) : text(13f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(color);
            String shown = text;
            int room = getWidth() - x - 16 - 6;
            if (fm.stringWidth(shown) > room) {
                while (shown.length() > 1 && fm.stringWidth(shown + "…") > room) shown = shown.substring(0, shown.length() - 1);
                shown += "…";
            }
            g2.drawString(shown, x + 16, cy + (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** A column of details that scrolls when it is taller than its place, without a frame and following the width. */
    static JScrollPane scrolling(JComponent col) {
        Column holder = new Column();
        col.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(col);
        JScrollPane s = new JScrollPane(holder, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    /** A scroll pane with a sunken frame, for tables and lists. */
    static JScrollPane framed(JComponent inside) {
        JScrollPane s = new JScrollPane(inside);
        s.setBorder(original ? BorderFactory.createLineBorder(EDGE) : new ClassicLook.Edge(true, 2, 2, 2, 2));
        s.getViewport().setBackground(WELL);
        return s;
    }

    /**
     * The note on a mod or device gone from its repository: withdrawn by its author because of problems
     * (with the reason), or just removed. thisOne names it as the sentence starts: "Ten mod" / "This mod".
     */
    static JComponent goneNote(boolean withdrawn, String reason, String thisOne, int width) {
        JPanel box = new Card(new BorderLayout(0, 6), WELL);
        Color edge = withdrawn ? FAULT_TEXT : ACCENT_SOFT;
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(edge, 1, true), new EmptyBorder(10, 10, 10, 10)));
        box.add(label(withdrawn ? "!  " + PatchbayLauncher.t("Autor wycofał z powodu problemów", "Withdrawn by its author because of problems")
            : "!  " + PatchbayLauncher.t("Usunięto z repozytorium", "Removed from the repository"), bold(13f), edge), BorderLayout.NORTH);
        String text = withdrawn
            ? (reason == null || reason.isBlank() ? "" : reason + " ") + PatchbayLauncher.t("Najlepiej go wyłączyć albo odinstalować.", "Best switch it off or uninstall it.")
            : thisOne + PatchbayLauncher.t(" działa dalej, ale nie dostanie już aktualizacji. Możesz go zostawić albo odinstalować.",
                " still works, but won't get updates. You can keep it or uninstall it.");
        box.add(wrapped(text, width, SOFT, 13f), BorderLayout.CENTER);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, box.getPreferredSize().height));
        return box;
    }

    /** The note on an installed mod no enabled source offers: added by hand, or its repository is gone. */
    static JComponent outsideNote(int width) {
        JPanel box = new Card(new BorderLayout(0, 6), WELL);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE, 1, true), new EmptyBorder(10, 10, 10, 10)));
        box.add(label(PatchbayLauncher.t("Spoza źródeł", "Not in your sources"), bold(13f), TEXT), BorderLayout.NORTH);
        box.add(wrapped(PatchbayLauncher.t("Tego moda nie ma w żadnym włączonym źródle: dodano go ręcznie albo jego repozytorium zostało usunięte. Działa dalej, ale Launcher go nie zaktualizuje.",
            "No source you have switched on offers this mod: it was added by hand, or its repository is gone. It still works, but the launcher won't update it."), width, SOFT, 13f), BorderLayout.CENTER);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, box.getPreferredSize().height));
        return box;
    }

    /** The note for a mod that came with Patchbay: keep it, others need it. */
    static JComponent bundledNote(int width) {
        JPanel box = new Card(new BorderLayout(0, 6), WELL);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE, 1, true), new EmptyBorder(10, 10, 10, 10)));
        box.add(label(PatchbayLauncher.t("Część Patchbay", "Part of Patchbay"), bold(13f), TEXT), BorderLayout.NORTH);
        box.add(wrapped(PatchbayLauncher.t("Ten mod przyszedł razem z Patchbay. Potrzebują go inne mody, urządzenia albo motywy, więc zostaw go. Zaktualizuje się z nową wersją Patchbay.",
            "This mod came with Patchbay. Other mods, devices or themes need it, so keep it. It is updated with a new Patchbay version."), width, SOFT, 13f), BorderLayout.CENTER);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, box.getPreferredSize().height));
        return box;
    }

    /** Key/value lines (Author, Available, Source…) between two hairlines. */
    static JPanel facts(String[][] rows) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, LINE), new EmptyBorder(10, 0, 10, 0)));
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(3, 0, 3, 12);
        for (int i = 0; i < rows.length; i++) {
            g.gridy = i;
            g.gridx = 0; g.weightx = 0;
            p.add(label(rows[i][0], text(13f), MUTED), g);
            g.gridx = 1; g.weightx = 1;
            boolean monoValue = rows[i].length > 2;
            // long values ("Bitwig 6.1.7 · Windows", "owner/repository") wrap instead of ending in "…"
            JLabel value = monoValue ? label(rows[i][1], mono(12f), TEXT)
                : wrapped(rows[i][1].replace("/", "/\u200B"), 104, TEXT, 13f);
            value.setToolTipText(rows[i][1]);
            g.fill = GridBagConstraints.HORIZONTAL;
            p.add(value, g);
            g.fill = GridBagConstraints.NONE;
        }
        return p;
    }
}
