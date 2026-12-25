import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class Interpolator {
    protected final List<Point> points;

    Interpolator(List<Point> points) {
        List<Point> copy = new ArrayList<>(points);
        copy.sort(Comparator.comparingInt(p -> p.x));
        this.points = copy;
    }

    abstract double value(double x);

    void draw(Graphics2D g2) {
        if (points.size() < 2) return;

        double xFrom = points.get(0).x;
        double xTo = points.get(points.size() - 1).x;
        int n = 1000;
        double step = (xTo - xFrom) / n;

        g2.setColor(new Color(210, 74, 67));
        g2.setStroke(new BasicStroke(2f));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        boolean started = false;
        for (int i = 0; i <= n; i++) {
            double x = xFrom + i * step;
            double y = value(x);
            if (!Double.isFinite(y)) continue;
            if (!started) {
                g2.drawLine((int) Math.round(x), (int) Math.round(y),
                        (int) Math.round(x), (int) Math.round(y));
                started = true;
            } else {
                g2.drawLine((int) Math.round(prevX), (int) Math.round(prevY),
                        (int) Math.round(x), (int) Math.round(y));
            }
            prevX = x;
            prevY = y;
        }

        g2.setColor(new Color(47, 111, 210));
        for (Point p : points) {
            g2.fillOval(p.x - 4, p.y - 4, 8, 8);
        }
    }

    private double prevX, prevY;
}

