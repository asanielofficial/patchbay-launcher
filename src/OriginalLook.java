import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * The launcher's original look (as in Patchbay Launcher 0.9.10), offered as the theme "Original":
 * Patchbay's dark greys or warm off-white, Bitwig's orange, Inter, thin frames with small corners.
 * It has no Color setting. Theme calls in here when that theme is chosen.
 */
public final class OriginalLook {
    private OriginalLook() { }

    /** The swing defaults of this look. */
    static void install(UIDefaults d) {
        // the right-click menu in our colours, not Metal's light grey
        d.put("PopupMenu.background", Theme.FRAME);
        d.put("PopupMenu.border", new javax.swing.plaf.BorderUIResource(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.EDGE), new EmptyBorder(4, 0, 4, 0))));
        d.put("MenuItem.background", Theme.FRAME);
        d.put("MenuItem.foreground", Theme.TEXT);
        d.put("MenuItem.selectionBackground", Theme.ACCENT_SEL);
        d.put("MenuItem.selectionForeground", Theme.STRONG);
        d.put("MenuItem.disabledForeground", Theme.DIM);
        d.put("MenuItem.font", new FontUIResource(Theme.text(13f)));
        d.put("MenuItem.border", new javax.swing.plaf.BorderUIResource(new EmptyBorder(5, 12, 5, 24)));
        d.put("MenuItem.acceleratorForeground", Theme.MUTED);
        d.put("Separator.foreground", Theme.HAIR);
        d.put("Separator.background", Theme.FRAME);
        d.put("PopupMenuSeparator.foreground", Theme.HAIR);
        d.put("PopupMenuSeparator.background", Theme.FRAME);
        d.put("ButtonUI", FlatButtonUI.class.getName());
        d.put("ScrollBarUI", ThinScrollBarUI.class.getName());
        d.put("ComboBoxUI", FlatComboUI.class.getName());
        FontUIResource f = new FontUIResource(Theme.text(13f));
        for (String k : new String[] { "Label", "Button", "ComboBox", "TextField", "TextArea", "Table", "TableHeader",
            "OptionPane", "List", "CheckBox", "ToolTip", "ProgressBar", "OptionPane.message", "OptionPane.button", "EditorPane" })
            d.put(k.endsWith(".message") || k.endsWith(".button") ? k + "Font" : k + ".font", f);
        put(d, Theme.WELL, "Panel.background", "OptionPane.background", "Viewport.background", "ScrollPane.background",
            "Table.background", "SplitPane.background", "CheckBox.background", "TextArea.background", "EditorPane.background", "ProgressBar.background");
        put(d, Theme.TEXT, "Label.foreground", "Panel.foreground", "OptionPane.messageForeground", "Table.foreground", "CheckBox.foreground",
            "TextField.foreground", "TextArea.foreground", "ComboBox.foreground", "Button.foreground", "TextField.caretForeground",
            "ComboBox.selectionForeground", "Table.selectionForeground", "List.foreground", "List.selectionForeground", "ToolTip.foreground", "EditorPane.foreground");
        put(d, Theme.ACCENT_SEL, "Table.selectionBackground", "ComboBox.selectionBackground", "List.selectionBackground", "TextField.selectionBackground");
        put(d, Theme.CONTROL, "ComboBox.background", "ComboBox.buttonBackground", "List.background", "ToolTip.background");
        put(d, Theme.TITLE, "TextField.background", "TextField.inactiveBackground");
        put(d, Theme.MUTED, "Label.disabledForeground", "ComboBox.disabledForeground", "TextField.inactiveForeground");
        put(d, Theme.HAIR, "Table.gridColor", "SplitPane.dividerFocusColor", "Separator.foreground");
        put(d, Theme.ACCENT, "ProgressBar.foreground", "ProgressBar.selectionBackground");
        put(d, Theme.CONTROL, "ComboBox.buttonShadow", "ComboBox.buttonHighlight", "ComboBox.buttonDarkShadow", "ComboBox.disabledBackground");
        d.put("ProgressBar.border", BorderFactory.createEmptyBorder());
        d.put("ProgressBar.selectionForeground", new ColorUIResource(Theme.ACCENT_INK));
        d.put("ComboBox.border", BorderFactory.createEmptyBorder(4, 8, 4, 4));
        d.put("TextField.border", new Round(4, Theme.LINE, new Insets(7, 10, 7, 10)));
        d.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));
        d.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        d.put("SplitPane.border", BorderFactory.createEmptyBorder());
        d.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        d.put("CheckBox.icon", new Theme.CheckIcon()); // Swing keeps the first icon it sees: this one follows the theme
        d.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder());
        d.put("List.focusCellHighlightBorder", BorderFactory.createEmptyBorder(2, 8, 2, 8));
        // the Options menu, which the original window did not have
        put(d, Theme.TITLE, "MenuBar.background");
        put(d, Theme.FRAME, "Menu.background", "CheckBoxMenuItem.background", "RadioButtonMenuItem.background");
        for (String k : new String[] { "Menu", "CheckBoxMenuItem", "RadioButtonMenuItem" }) {
            put(d, Theme.TEXT, k + ".foreground");
            put(d, Theme.ACCENT_SEL, k + ".selectionBackground");
            put(d, Theme.STRONG, k + ".selectionForeground", k + ".acceleratorSelectionForeground");
            put(d, Theme.DIM, k + ".disabledForeground");
            put(d, Theme.MUTED, k + ".acceleratorForeground");
            d.put(k + ".font", new FontUIResource(Theme.text(13f)));
            d.put(k + ".border", new javax.swing.plaf.BorderUIResource(new EmptyBorder(5, 10, 5, 12)));
            d.put(k + ".borderPainted", false);
        }
        d.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.HAIR));
        d.put("MenuBarUI", javax.swing.plaf.basic.BasicMenuBarUI.class.getName());
        d.put("MenuUI", javax.swing.plaf.basic.BasicMenuUI.class.getName());
        d.put("CheckBoxMenuItem.checkIcon", new Theme.MenuMark(false));
        d.put("RadioButtonMenuItem.checkIcon", new Theme.MenuMark(true));
    }

    private static void put(UIDefaults d, Color c, String... keys) {
        for (String k : keys) d.put(k, new ColorUIResource(c));
    }

    public static final class FlatButtonUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) { return new FlatButtonUI(); }

        private static String kind(AbstractButton b) {
            Object k = b.getClientProperty("kind");
            return k == null ? "secondary" : k.toString();
        }

        @Override protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            String k = kind(b);
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setBorder(new EmptyBorder(0, 14, 0, 14));
            b.setFont(k.equals("primary") || k.equals("start") ? Theme.bold(13f) : Theme.text(13f));
            b.setHorizontalAlignment(SwingConstants.CENTER);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            String k = kind((AbstractButton) c);
            int h = k.equals("nav") ? 30 : 32;
            if (Boolean.TRUE.equals(c.getClientProperty("small"))) h = 28;
            int w = d.width + (c.getClientProperty("badge") instanceof Integer n && n > 0 ? 26 : 0);
            return new Dimension(w, h);
        }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            String k = kind(b);
            if (k.equals("plain")) return;
            boolean on = Boolean.TRUE.equals(b.getClientProperty("current"));
            if (!Theme.light()) { paintFlat(g, b, k, on); super.paint(g, c); return; }
            Color bg = switch (k) {
                case "primary" -> !b.isEnabled() ? Theme.CONTROL : m.isPressed() ? Theme.ACCENT.darker() : m.isRollover() ? Theme.ACCENT.brighter() : Theme.ACCENT;
                case "start" -> !b.isEnabled() ? Theme.CONTROL : m.isPressed() ? Theme.START.darker() : m.isRollover() ? Theme.START.brighter() : Theme.START;
                case "nav" -> on ? Theme.NAV_ON : m.isRollover() ? Theme.FRAME : null;
                case "danger" -> !b.isEnabled() ? Theme.DISABLED : m.isRollover() ? Theme.DANGER_HOVER : null;
                default -> !b.isEnabled() ? Theme.DISABLED : m.isPressed() ? Theme.LINE : m.isRollover() ? Theme.CONTROL_HOVER : Theme.CONTROL;
            };
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (bg != null) {
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), k.equals("nav") ? 6 : 8, k.equals("nav") ? 6 : 8);
            }
            if (k.equals("secondary") && b.isEnabled()) {
                g2.setColor(Theme.LINE);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8);
            }
            if (k.equals("danger") && b.isEnabled()) {
                g2.setColor(Theme.FAULT);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8);
            }
            if (b.isFocusOwner()) {
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, 6, 6);
            }
            if (c.getClientProperty("badge") instanceof Integer n && n > 0) {
                String s = String.valueOf(n);
                g2.setFont(Theme.bold(11f));
                FontMetrics fm = g2.getFontMetrics();
                int w = Math.max(18, fm.stringWidth(s) + 10), x = c.getWidth() - w - 12, y = (c.getHeight() - 18) / 2;
                g2.setColor(Theme.BADGE);
                g2.fillRoundRect(x, y, w, 18, 18, 18);
                g2.setColor(Color.WHITE);
                g2.drawString(s, x + (w - fm.stringWidth(s)) / 2, y + (18 + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
            super.paint(g, c);
        }

        /**
         * Dark: a flat graphite control with a hairline and small corners; the chosen tab is lifted with a orange line
         * under it, the main action (Install) is outlined in orange and Start is filled with it.
         */
        private static void paintFlat(Graphics g, AbstractButton b, String k, boolean on) {
            ButtonModel m = b.getModel();
            int w = b.getWidth(), h = b.getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg, line;
            switch (k) {
                case "start" -> { bg = !b.isEnabled() ? Theme.CONTROL : m.isPressed() ? Theme.ACCENT.darker() : m.isRollover() ? Theme.ACCENT_SOFT : Theme.ACCENT; line = null; }
                case "nav" -> { bg = on ? Theme.NAV_ON : m.isRollover() ? Theme.HEAD : null; line = null; }
                case "primary" -> { bg = !b.isEnabled() ? Theme.DISABLED : m.isRollover() ? Theme.ACCENT_SEL : Theme.CONTROL; line = b.isEnabled() ? Theme.ACCENT : Theme.HAIR; }
                case "danger" -> { bg = !b.isEnabled() ? Theme.DISABLED : m.isRollover() ? Theme.DANGER_HOVER : Theme.CONTROL; line = b.isEnabled() ? Theme.LINE : Theme.HAIR; }
                default -> { bg = !b.isEnabled() ? Theme.DISABLED : m.isPressed() ? Theme.HEAD : m.isRollover() ? Theme.CONTROL_HOVER : Theme.CONTROL; line = b.isEnabled() ? Theme.LINE : Theme.HAIR; }
            }
            if (bg != null) { g2.setColor(bg); g2.fillRoundRect(0, 0, w, h, 6, 6); }
            if (line != null) { g2.setColor(line); g2.drawRoundRect(0, 0, w - 1, h - 1, 6, 6); }
            if (k.equals("nav") && on) { g2.setColor(Theme.ACCENT); g2.fillRect(0, h - 2, w, 2); }
            if (b.isFocusOwner()) {
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 5, 5);
            }
            if (b.getClientProperty("badge") instanceof Integer n && n > 0) {
                String s = String.valueOf(n);
                g2.setFont(Theme.bold(11f));
                FontMetrics fm = g2.getFontMetrics();
                int bw = Math.max(18, fm.stringWidth(s) + 10), x = w - bw - 12, y = (h - 18) / 2;
                g2.setColor(Theme.BADGE);
                g2.fillRoundRect(x, y, bw, 18, 18, 18);
                g2.setColor(Color.WHITE);
                g2.drawString(s, x + (bw - fm.stringWidth(s)) / 2, y + (18 + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }

        @Override protected void paintText(Graphics g, AbstractButton b, Rectangle r, String text) {
            String k = kind(b);
            boolean on = Boolean.TRUE.equals(b.getClientProperty("current"));
            if (!Theme.light() && b.isEnabled() && k.equals("primary")) { // outlined in orange, orange words
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT);
                FontMetrics fm = g2.getFontMetrics();
                int shift = b.getClientProperty("badge") instanceof Integer n && n > 0 ? -13 : 0;
                BasicGraphicsUtils.drawStringUnderlineCharAt(b, g2, text, -1, r.x + shift, r.y + fm.getAscent());
                return;
            }
            Color fg = !b.isEnabled() ? Theme.DIM : switch (k) {
                case "primary" -> Theme.ACCENT_INK;
                case "start" -> Theme.START_INK;
                case "nav" -> on ? Theme.STRONG : Theme.SOFT;
                case "danger" -> Theme.FAULT_TEXT;
                default -> Theme.TEXT;
            };
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fg);
            if (k.equals("nav") && on) g2.setFont(Theme.bold(13f));
            FontMetrics fm = g2.getFontMetrics();
            int shift = b.getClientProperty("badge") instanceof Integer n && n > 0 ? -13 : 0;
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, g2, text, -1, r.x + shift, r.y + fm.getAscent());
        }

        @Override protected void paintFocus(Graphics g, AbstractButton b, Rectangle v, Rectangle t, Rectangle i) { }
    }

    public static final class FlatComboUI extends javax.swing.plaf.basic.BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) { return new FlatComboUI(); }

        @Override protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(new EmptyBorder(0, 10, 0, 4));
            comboBox.setBackground(Theme.CONTROL);
            comboBox.setForeground(Theme.TEXT);
            comboBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isEnabled() ? Theme.MUTED : Theme.DIM);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.drawPolyline(new int[] { cx - 4, cx, cx + 4 }, new int[] { cy - 2, cy + 2, cy - 2 }, 3);
                    g2.dispose();
                }
            };
            b.putClientProperty("kind", "plain");
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusable(false);
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setPreferredSize(new Dimension(28, 28));
            b.getAccessibleContext().setAccessibleName(PatchbayLauncher.t("Rozwiń listę", "Open the list"));
            return b;
        }

        @Override public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!c.isEnabled() ? Theme.FRAME : comboBox.isPopupVisible() ? Theme.CONTROL_HOVER : Theme.CONTROL);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 8, 8);
            g2.setColor(comboBox.hasFocus() ? Theme.ACCENT : Theme.LINE);
            g2.setStroke(new BasicStroke(comboBox.hasFocus() ? 1.5f : 1f));
            g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8);
            g2.dispose();
            super.paint(g, c);
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }

        @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object v = comboBox.getSelectedItem();
            if (v == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(comboBox.getFont());
            g2.setColor(comboBox.isEnabled() ? Theme.TEXT : Theme.DIM);
            FontMetrics fm = g2.getFontMetrics();
            int x = bounds.x, y = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(fit(v.toString(), fm, bounds.width + 12), x, y); // the arrow sits in the middle of its square: 12 px before it stay free
            g2.dispose();
        }

        /** The text, ending in "…" when it is wider than the room, so a narrow list never runs under its arrow. */
        private static String fit(String text, FontMetrics fm, int room) {
            if (fm.stringWidth(text) <= room) return text;
            int end = text.length();
            while (end > 1 && fm.stringWidth(text.substring(0, end).stripTrailing() + "…") > room) end--;
            return text.substring(0, end).stripTrailing() + "…";
        }

        /** The open list shows its values in the middle of each line. */
        @Override protected ListCellRenderer<Object> createRenderer() {
            javax.swing.plaf.basic.BasicComboBoxRenderer.UIResource r = new javax.swing.plaf.basic.BasicComboBoxRenderer.UIResource();
            r.setHorizontalAlignment(SwingConstants.CENTER);
            return r;
        }

        @Override protected javax.swing.plaf.basic.ComboPopup createPopup() {
            javax.swing.plaf.basic.BasicComboPopup p = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
            p.setBorder(BorderFactory.createLineBorder(Theme.LINE));
            p.getList().setBackground(Theme.FRAME);
            p.getList().setForeground(Theme.TEXT);
            p.getList().setSelectionBackground(Theme.ACCENT_SEL);
            p.getList().setSelectionForeground(Theme.STRONG);
            p.getList().setFont(comboBox.getFont());
            return p;
        }
    }

    public static final class ThinScrollBarUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) { return new ThinScrollBarUI(); }

        @Override protected void configureScrollBarColors() {
            thumbColor = Theme.CONTROL_HOVER;
            trackColor = Theme.WELL;
        }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private static JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
        @Override public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(10, 48) : new Dimension(48, 10);
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? Theme.LINE : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
    }

    static final class CheckIcon implements Icon {
        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 18; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            boolean on = c instanceof AbstractButton b && b.getModel().isSelected();
            boolean enabled = c.isEnabled();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (on) {
                g2.setColor(enabled ? Theme.ACCENT : Theme.DIM);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                g2.setColor(Theme.ACCENT_INK);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] { x + 4, x + 8, x + 14 }, new int[] { y + 9, y + 13, y + 5 }, 3);
            } else {
                g2.setColor(enabled ? Theme.DIM : Theme.HAIR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x + 1, y + 1, 16, 16, 5, 5);
            }
            g2.dispose();
        }
    }

    static final class Round extends AbstractBorder {
        private final int radius;
        private final Color color;
        private final Insets pad;
        Round(int radius, Color color, Insets pad) { this.radius = radius; this.color = color; this.pad = pad; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isFocusOwner() ? Theme.ACCENT : color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius * 2, radius * 2);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(pad.top, pad.left, pad.bottom, pad.right); }
    }

    static void card(Graphics g, int width, int height, Color fill) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, width, height, 8, 8);
            g2.setColor(Theme.EDGE);
            g2.drawRoundRect(0, 0, width - 1, height - 1, 8, 8);
            g2.dispose();
    }

    static void toggle(Graphics g, JToggleButton c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = c.isSelected();
            int x = (c.getWidth() - 36) / 2, y = (c.getHeight() - 20) / 2;
            g2.setColor(on ? Theme.ACCENT : Theme.LINE);
            g2.fillRoundRect(x, y, 36, 20, 20, 20);
            g2.setColor(on ? Theme.ACCENT_INK : Theme.MUTED);
            g2.fillOval(x + (on ? 18 : 2), y + 2, 16, 16);
            if (c.isFocusOwner()) {
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x - 2, y - 2, 39, 23, 24, 24);
            }
            g2.dispose();
    }

    static void modeSwitch(Graphics g, JToggleButton c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            boolean light = c.isSelected();
            int w = 56, h = 26, x = (c.getWidth() - w) / 2, y = (c.getHeight() - h) / 2;
            g2.setColor(c.getModel().isRollover() ? Theme.CONTROL_HOVER : Theme.CONTROL);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(Theme.EDGE);
            g2.drawRoundRect(x, y, w - 1, h - 1, h, h);
            int d = h - 6;
            int sunX = x + 3, moonX = x + w - 3 - d, ky = y + 3;
            int kx = light ? sunX : moonX;
            g2.setColor(Theme.ACCENT);
            g2.fillOval(kx, ky, d, d);
            float scx = sunX + d / 2f, mcx = moonX + d / 2f, cy = ky + d / 2f;
            Theme.ModeSwitch.sun(g2, scx, cy, light ? Color.WHITE : Theme.DIM);
            Theme.ModeSwitch.moon(g2, mcx, cy, light ? Theme.DIM : Color.WHITE);
            if (c.isFocusOwner()) {
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x - 2, y - 2, w + 3, h + 3, h + 4, h + 4);
            }
            g2.dispose();
    }

    static void updateBar(Graphics2D g2, JButton c, int w, int h) {
        g2.setColor(c.getModel().isRollover() ? Theme.CONTROL : Theme.FRAME);
        g2.fillRoundRect(0, 0, w, h, 8, 8);
        g2.setColor(c.isFocusOwner() ? Theme.ACCENT : c.getModel().isRollover() ? Theme.LINE : Theme.EDGE);
        g2.setStroke(new BasicStroke(c.isFocusOwner() ? 2f : 1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
    }

    static void divider(Graphics2D g2, int width, int height, boolean over) {
        g2.setColor(over ? Theme.ACCENT : Theme.DIM);
        int w = 4, h = 44;
        g2.fillRoundRect((width - w) / 2, (height - h) / 2, w, h, 4, 4);
    }

    static boolean paintDot(Graphics2D g2, String kind, int x, int cy) {
        int d = 8, lx = x + 1, ly = cy - d / 2;
        switch (kind) {
            case "active", "update", "installed" -> { g2.setColor(Theme.ACCENT); g2.fillOval(lx, ly, d, d); }
            case "off" -> { g2.setColor(Theme.MUTED); g2.setStroke(new BasicStroke(1.5f)); g2.drawOval(lx, ly, d - 1, d - 1); }
            case "outside" -> {
                g2.setColor(Theme.MUTED);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 2f, 2f }, 0f));
                g2.drawOval(lx, ly, d - 1, d - 1);
            }
            default -> { return false; }
        }
        return true;
    }

    /** The thin progress line: filled from `from` to `to` of its length. */
    static void progress(Graphics2D g, int length, int thick, int from, int to) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.LINE);
        g.fillRoundRect(0, 0, length, thick, thick, thick);
        g.setColor(Theme.ACCENT);
        from = Math.max(0, from);
        to = Math.min(length, to);
        if (to > from) g.fillRoundRect(from, 0, to - from, thick, thick, thick);
    }

    /** The settings page's preview of this look, in either mode, whatever theme is in use. */
    static void preview(Graphics2D g, int w, int h, boolean dark) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color title = new Color(dark ? 0x121212 : 0xFBFBF9), well = new Color(dark ? 0x161616 : 0xF4F4F1);
        Color text = new Color(dark ? 0xEDEDED : 0x1D1E20), sel = new Color(dark ? 0x2E2017 : 0xFCE6D8);
        Color line = new Color(dark ? 0x3A3A3A : 0xCFCFC9), accent = new Color(dark ? 0xFF6A1A : 0xF2600F);
        g.setColor(well);
        g.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
        g.setColor(title);
        g.fillRect(1, 4, w - 3, 22);
        g.setColor(line);
        g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
        g.drawLine(0, 26, w, 26);
        g.setFont(Theme.originalFont(true, 13f));
        g.setColor(text);
        g.drawString("Patchbay Launcher", 10, 19);
        g.setColor(sel);
        g.fillRect(10, 54, w - 20, 20);
        g.setColor(accent);
        g.fillRect(10, 54, 3, 20);
        g.setFont(Theme.originalFont(false, 13f));
        g.setColor(text);
        String[] rows = { "Patchbay", "My gear", "Browse" };
        for (int i = 0; i < rows.length; i++) g.drawString(rows[i], 18, 48 + i * 20);
        g.setColor(accent);
        g.fillRoundRect(w - 90, h - 36, 80, 24, 8, 8);
        g.setColor(new Color(0x161616));
        g.drawString("OK", w - 50 - g.getFontMetrics().stringWidth("OK") / 2, h - 20);
    }
}
