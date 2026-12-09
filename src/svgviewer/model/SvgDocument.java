package svgviewer.model;

import java.util.Collections;
import java.util.List;

public final class SvgDocument {

    private final double width;
    private final double height;
    private final List<SvgShape> shapes;

    public SvgDocument(double width, double height, List<SvgShape> shapes) {
        this.width = width;
        this.height = height;
        this.shapes = Collections.unmodifiableList(shapes);
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public List<SvgShape> getShapes() {
        return shapes;
    }
}
