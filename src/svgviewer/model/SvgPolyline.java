package svgviewer.model;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SvgPolyline extends AbstractSvgShape {

    private final List<Point2D.Double> points;

    public SvgPolyline(List<Point2D.Double> points, SvgStyle style) {
        super(style);
        List<Point2D.Double> copy = new ArrayList<>(points.size());
        for (Point2D.Double point : points) {
            copy.add(new Point2D.Double(point.x, point.y));
        }
        this.points = Collections.unmodifiableList(copy);
    }

    @Override
    public void draw(Graphics2D graphics) {
        if (points.size() < 2) {
            return;
        }
        Path2D.Double path = new Path2D.Double();
        Point2D.Double first = points.get(0);
        path.moveTo(first.x, first.y);
        for (int i = 1; i < points.size(); i++) {
            Point2D.Double point = points.get(i);
            path.lineTo(point.x, point.y);
        }
        renderAwtShape(graphics, path, true);
    }

    @Override
    public String getTagName() {
        return "polyline";
    }

    public List<Point2D.Double> getPoints() {
        return points;
    }
}
