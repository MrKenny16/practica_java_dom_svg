package svgviewer.model;

import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public final class SvgCircle extends AbstractSvgShape {

    private final double cx;
    private final double cy;
    private final double r;

    public SvgCircle(double cx, double cy, double r, SvgStyle style) {
        super(style);
        this.cx = cx;
        this.cy = cy;
        this.r = r;
    }

    @Override
    public void draw(Graphics2D graphics) {
        if (r <= 0.0) {
            return;
        }
        double diameter = 2.0 * r;
        renderAwtShape(graphics, new Ellipse2D.Double(cx - r, cy - r, diameter, diameter), true);
    }

    @Override
    public String getTagName() {
        return "circle";
    }

    public double getCx() {
        return cx;
    }

    public double getCy() {
        return cy;
    }

    public double getR() {
        return r;
    }
}
