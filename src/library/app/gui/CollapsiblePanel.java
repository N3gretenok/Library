package library.app.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

public class CollapsiblePanel extends JPanel {

    private static final Color INK = new Color(31, 42, 68);
    private static final Color INK_SOFT = new Color(90, 104, 136);
    private static final Color PARCHMENT = new Color(247, 243, 234);
    private static final Color SURFACE = new Color(255, 253, 248);
    private static final Color LINE = new Color(224, 216, 200);
    private static final Color BRASS = new Color(184, 134, 43);
    private static final Color TEAL = new Color(31, 111, 99);

    private static final long DURATION_NS = 160_000_000L;

    private final JPanel header = new JPanel(new BorderLayout(10, 0));
    private final JPanel body = new JPanel(new BorderLayout());
    private final JLabel titleLabel = new JLabel();
    private final JLabel summaryLabel = new JLabel("Все записи");
    private final JButton clearButton = new JButton("Сбросить всё");
    private final Chevron chevron = new Chevron();
    private final Timer timer;

    private boolean expanded;
    private boolean animating;
    private double angle;
    private int fromHeight;
    private int toHeight;
    private long startNs;

    public CollapsiblePanel(String title, JComponent content) {
        setLayout(new BorderLayout());
        setOpaque(false);

        titleLabel.setText(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 12f));
        titleLabel.setForeground(INK);

        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.PLAIN, 11f));
        summaryLabel.setForeground(INK_SOFT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel(chevron));
        left.add(titleLabel);

        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        header.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.setToolTipText("Развернуть или свернуть панель (Ctrl+F)");
        header.add(left, BorderLayout.WEST);
        header.add(summaryLabel, BorderLayout.CENTER);

        clearButton.setFont(clearButton.getFont().deriveFont(Font.PLAIN, 11f));
        clearButton.setForeground(TEAL);
        clearButton.setBorderPainted(false);
        clearButton.setContentAreaFilled(false);
        clearButton.setFocusPainted(false);
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearButton.setVisible(false);
        header.add(clearButton, BorderLayout.EAST);

        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        body.add(content, BorderLayout.CENTER);
        body.setVisible(false);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        MouseAdapter toggle = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                setExpanded(!expanded, true);
            }
        };
        bindToggle(header, toggle);

        timer = new Timer(15, this::tick);
        timer.setCoalesce(true);
    }

    private void bindToggle(Component component, MouseAdapter listener) {
        if (component instanceof AbstractButton) {
            return;
        }
        component.addMouseListener(listener);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                bindToggle(child, listener);
            }
        }
    }

    public void setExpanded(boolean value, boolean animate) {
        if (expanded == value && !animating) {
            return;
        }
        timer.stop();
        body.setPreferredSize(null);
        int full = body.getPreferredSize().height;
        int current = body.isVisible() ? body.getHeight() : 0;
        expanded = value;

        if (!animate || full <= 0) {
            animating = false;
            finish();
            return;
        }

        body.setVisible(true);
        fromHeight = current;
        toHeight = value ? full : 0;
        startNs = System.nanoTime();
        animating = true;
        timer.start();
    }

    public boolean isExpanded() {
        return expanded;
    }

    private void tick(ActionEvent event) {
        double t = (System.nanoTime() - startNs) / (double) DURATION_NS;
        if (t >= 1.0) {
            t = 1.0;
            timer.stop();
            animating = false;
        }
        double eased = 1 - Math.pow(1 - t, 3);
        int height = (int) Math.round(fromHeight + (toHeight - fromHeight) * eased);
        body.setPreferredSize(new Dimension(Math.max(1, body.getWidth()), height));
        angle = (expanded ? eased : 1 - eased) * (Math.PI / 2);
        revalidate();
        repaint();
        if (!animating) {
            finish();
        }
    }

    private void finish() {
        body.setPreferredSize(null);
        body.setVisible(expanded);
        angle = expanded ? Math.PI / 2 : 0;
        revalidate();
        repaint();
    }

    public void setSummary(String text) {
        summaryLabel.setText(text);
    }

    public void setClearVisible(boolean visible) {
        clearButton.setVisible(visible);
    }

    public void setClearAction(Runnable action) {
        for (ActionListener listener : clearButton.getActionListeners()) {
            clearButton.removeActionListener(listener);
        }
        clearButton.addActionListener(e -> action.run());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, SURFACE, 0, h, PARCHMENT));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        g2.setColor(LINE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        if (body.isVisible()) {
            int y = header.getHeight();
            g2.setColor(new Color(224, 216, 200, 150));
            g2.drawLine(11, y, w - 12, y);
        }
        g2.dispose();
    }

    private final class Chevron implements Icon {

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x + 6.0, y + 6.0);
            g2.rotate(angle);
            g2.setColor(BRASS);
            Path2D.Double path = new Path2D.Double();
            path.moveTo(-3.0, -4.5);
            path.lineTo(4.0, 0.0);
            path.lineTo(-3.0, 4.5);
            path.closePath();
            g2.fill(path);
            g2.dispose();
        }
    }
}