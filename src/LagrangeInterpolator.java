import java.util.List;

public class LagrangeInterpolator extends Interpolator {
    LagrangeInterpolator(List<Point> points) {
        super(points);
    }

    @Override
    double value(double x) {
        double result = 0;
        for (int i = 0; i < points.size(); i++) {
            Point pi = points.get(i);
            double term = pi.y;
            for (int j = 0; j < points.size(); j++) {
                if (j == i) continue;
                Point pj = points.get(j);
                term *= (x - pj.x) / (double) (pi.x - pj.x);
            }
            result += term;
        }
        return result;
    }
}

