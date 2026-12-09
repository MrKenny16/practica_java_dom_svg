package svgviewer.model;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public final class SvgRect extends AbstractSvgShape {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public SvgRect(double x, double y, double width, double height, SvgStyle style) {
        super(style);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public void draw(Graphics2D graphics) {
        if (width <= 0.0 || height <= 0.0) {
            return;
        }
        renderAwtShape(graphics, new Rectangle2D.Double(x, y, width, height), true);
    }

    @Override
    public String getTagName() {
        return "rect";
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
