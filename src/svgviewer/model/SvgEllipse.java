package svgviewer.model;

import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public final class SvgEllipse extends AbstractSvgShape {

    private final double cx;
    private final double cy;
    private final double rx;
    private final double ry;

    public SvgEllipse(double cx, double cy, double rx, double ry, SvgStyle style) {
        super(style);
        this.cx = cx;
        this.cy = cy;
        this.rx = rx;
        this.ry = ry;
    }

    @Override
    public void draw(Graphics2D graphics) {
        if (rx <= 0.0 || ry <= 0.0) {
            return;
        }
        renderAwtShape(
                graphics,
                new Ellipse2D.Double(cx - rx, cy - ry, 2.0 * rx, 2.0 * ry),
                true
        );
    }

    @Override
    public String getTagName() {
        return "ellipse";
    }

    public double getCx() {
        return cx;
    }

    public double getCy() {
        return cy;
    }

    public double getRx() {
        return rx;
    }

    public double getRy() {
        return ry;
    }
}
