package simulation;


public class Point {

    private final double x;
    private final double y;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }


    // Computes the distance to another point
    public double distanceTo(Point other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }


    // Performs Linear Interpolation between this and the target point
    public Point interpolate(Point other, double t) {
        return new Point(x + t * (other.x - x),
                y + t * (other.y - y));
    }

    @Override
    public String toString() {
        return String.format("(%.1f, %.1f)", x, y);
    }
}