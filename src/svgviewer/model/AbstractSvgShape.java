package svgviewer.model;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.Objects;

public abstract class AbstractSvgShape implements SvgShape {

    private final SvgStyle style;

    protected AbstractSvgShape(SvgStyle style) {
        this.style = Objects.requireNonNull(style, "El estilo no puede ser nulo.");
    }

    @Override
    public SvgStyle getStyle() {
        return style;
    }

    protected void renderAwtShape(Graphics2D graphics, Shape shape, boolean fillable) {
        if (fillable && style.hasFill()) {
            graphics.setColor(style.getFill());
            graphics.fill(shape);
        }
        if (style.hasStroke() && style.getStrokeWidth() > 0.0) {
            graphics.setColor(style.getStroke());
            graphics.setStroke(new BasicStroke(
                    (float) style.getStrokeWidth(),
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER
            ));
            graphics.draw(shape);
        }
    }
}
