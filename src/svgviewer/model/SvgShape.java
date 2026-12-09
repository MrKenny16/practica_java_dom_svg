package svgviewer.model;

import java.awt.Graphics2D;

public interface SvgShape {

    void draw(Graphics2D graphics);

    SvgStyle getStyle();

    String getTagName();
}
