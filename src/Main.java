import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Main extends JPanel {
    private final List<Point> points = new ArrayList<>();
    private static final int DRAG_RADIUS = 10;
    private Point dragged = null;

    private final List<Interpolator> interpolators = new ArrayList<>();
    private int current = 0;

    Main() {
        setBackground(Color.WHITE);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                for (Point p : points) {
                    if (p.distanceTo(e.getX(), e.getY()) < DRAG_RADIUS) {
                        dragged = p;
                        return;
                    }
                }
                int x = e.getX(), y = e.getY();
                for (Point p : points) {
                    if (Math.abs(p.x - x) < 3) {
                        p.y = y;
                        rebuild();
                        repaint();
                        return;
                    }
                }
                points.add(new Point(x, y));
                rebuild();
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragged == null) return;
                dragged.x = e.getX();
                dragged.y = e.getY();
                rebuild();
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragged = null;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (Character.toLowerCase(e.getKeyChar()) == 'l') {
                    current = (current + 1) % interpolators.size();
                    repaint();
                }
            }
        });

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void rebuild() {
        interpolators.clear();
        interpolators.add(new LagrangeInterpolator(points));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (points.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
            g2.drawString("ЛКМ , чтобы ставить точки. "
                            + "Сами точки можно перетаскивать.",
                    20, 30);
            return;
        }

        if (interpolators.isEmpty()) return;
        interpolators.get(current).draw(g2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Интерполяционный полином Лагранжа");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new Main());
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
