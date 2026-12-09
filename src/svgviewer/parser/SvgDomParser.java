package svgviewer.parser;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import svgviewer.model.SvgCircle;
import svgviewer.model.SvgDocument;
import svgviewer.model.SvgEllipse;
import svgviewer.model.SvgLine;
import svgviewer.model.SvgPolyline;
import svgviewer.model.SvgRect;
import svgviewer.model.SvgShape;
import svgviewer.model.SvgStyle;
import svgviewer.model.SvgText;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SvgDomParser {

    private static final String SVG_NAMESPACE = "http://www.w3.org/2000/svg";
    private static final double DEFAULT_WIDTH = 800.0;
    private static final double DEFAULT_HEIGHT = 600.0;

    @FunctionalInterface
    private interface ShapeElementParser {
        SvgShape parse(Element element, SvgStyle style) throws SvgParseException;
    }

    private final Map<String, ShapeElementParser> elementParsers;

    public SvgDomParser() {
        this.elementParsers = createElementParsers();
    }

    public SvgDocument parse(File file) throws SvgParseException {
        validateFile(file);
        Document document = parseXmlDocument(file);
        Element root = document.getDocumentElement();
        validateRootElement(root);

        double width = SvgAttributeParser.parsePositiveDouble(root, "width", DEFAULT_WIDTH);
        double height = SvgAttributeParser.parsePositiveDouble(root, "height", DEFAULT_HEIGHT);
        SvgStyle rootStyle = SvgAttributeParser.parseStyle(root, SvgStyle.defaults());

        List<SvgShape> shapes = new ArrayList<>();
        collectShapes(root, rootStyle, shapes);
        return new SvgDocument(width, height, shapes);
    }

    private static void validateFile(File file) throws SvgParseException {
        if (file == null) {
            throw new SvgParseException("No se especificó ningún archivo SVG.");
        }
        if (!file.exists()) {
            throw new SvgParseException("El archivo no existe: " + file.getAbsolutePath());
        }
        if (!file.isFile()) {
            throw new SvgParseException("La ruta seleccionada no corresponde a un archivo: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            throw new SvgParseException("No se tienen permisos de lectura sobre el archivo: " + file.getAbsolutePath());
        }
    }

    private static Document parseXmlDocument(File file) throws SvgParseException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new StrictErrorHandler());
            Document document = builder.parse(file);
            document.getDocumentElement().normalize();
            return document;
        } catch (ParserConfigurationException ex) {
            throw new SvgParseException("Error al configurar el analizador XML DOM.", ex);
        } catch (SAXParseException ex) {
            throw new SvgParseException(
                    "Documento XML mal formado en línea " + ex.getLineNumber()
                            + ", columna " + ex.getColumnNumber() + ": " + ex.getMessage(),
                    ex
            );
        } catch (SAXException ex) {
            throw new SvgParseException("Error de sintaxis XML al analizar el documento: " + ex.getMessage(), ex);
        } catch (IOException ex) {
            throw new SvgParseException("Error de entrada/salida al leer el archivo: " + ex.getMessage(), ex);
        }
    }

    private static void validateRootElement(Element root) throws SvgParseException {
        if (root == null) {
            throw new SvgParseException("El documento XML no contiene elemento raíz.");
        }
        String localName = resolveLocalName(root);
        if (!"svg".equals(localName)) {
            throw new SvgParseException(
                    "El elemento raíz debe ser <svg>, pero se encontró <" + root.getTagName() + ">."
            );
        }
        String namespace = root.getNamespaceURI();
        if (namespace != null && !namespace.isEmpty() && !SVG_NAMESPACE.equals(namespace)) {
            throw new SvgParseException(
                    "Espacio de nombres XML no compatible para <svg>: " + namespace
            );
        }
    }

    private void collectShapes(Element container, SvgStyle containerStyle, List<SvgShape> shapes)
            throws SvgParseException {
        NodeList children = container.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element element = (Element) node;
            String namespace = element.getNamespaceURI();
            if (namespace != null && !namespace.isEmpty() && !SVG_NAMESPACE.equals(namespace)) {
                continue;
            }
            String tagName = resolveLocalName(element);
            if ("g".equals(tagName)) {
                SvgStyle groupStyle = SvgAttributeParser.parseStyle(element, containerStyle);
                collectShapes(element, groupStyle, shapes);
                continue;
            }
            ShapeElementParser parser = elementParsers.get(tagName);
            if (parser != null) {
                SvgStyle elementStyle = SvgAttributeParser.parseStyle(element, containerStyle);
                shapes.add(parser.parse(element, elementStyle));
            }
        }
    }

    private static String resolveLocalName(Element element) {
        String localName = element.getLocalName();
        return localName != null ? localName : element.getTagName();
    }

    private static Map<String, ShapeElementParser> createElementParsers() {
        Map<String, ShapeElementParser> parsers = new HashMap<>();
        parsers.put("line", SvgDomParser::parseLine);
        parsers.put("circle", SvgDomParser::parseCircle);
        parsers.put("polyline", SvgDomParser::parsePolyline);
        parsers.put("rect", SvgDomParser::parseRect);
        parsers.put("ellipse", SvgDomParser::parseEllipse);
        parsers.put("text", SvgDomParser::parseText);
        return parsers;
    }

    private static SvgShape parseLine(Element element, SvgStyle style) throws SvgParseException {
        double x1 = SvgAttributeParser.parseDouble(element, "x1", 0.0);
        double y1 = SvgAttributeParser.parseDouble(element, "y1", 0.0);
        double x2 = SvgAttributeParser.parseDouble(element, "x2", 0.0);
        double y2 = SvgAttributeParser.parseDouble(element, "y2", 0.0);
        return new SvgLine(x1, y1, x2, y2, style);
    }

    private static SvgShape parseCircle(Element element, SvgStyle style) throws SvgParseException {
        double cx = SvgAttributeParser.parseDouble(element, "cx", 0.0);
        double cy = SvgAttributeParser.parseDouble(element, "cy", 0.0);
        double r = SvgAttributeParser.parseNonNegativeDouble(element, "r", 0.0);
        return new SvgCircle(cx, cy, r, style);
    }

    private static SvgShape parsePolyline(Element element, SvgStyle style) throws SvgParseException {
        return new SvgPolyline(SvgAttributeParser.parsePoints(element), style);
    }

    private static SvgShape parseRect(Element element, SvgStyle style) throws SvgParseException {
        double x = SvgAttributeParser.parseDouble(element, "x", 0.0);
        double y = SvgAttributeParser.parseDouble(element, "y", 0.0);
        double width = SvgAttributeParser.parseNonNegativeDouble(element, "width", 0.0);
        double height = SvgAttributeParser.parseNonNegativeDouble(element, "height", 0.0);
        return new SvgRect(x, y, width, height, style);
    }

    private static SvgShape parseEllipse(Element element, SvgStyle style) throws SvgParseException {
        double cx = SvgAttributeParser.parseDouble(element, "cx", 0.0);
        double cy = SvgAttributeParser.parseDouble(element, "cy", 0.0);
        double rx = SvgAttributeParser.parseNonNegativeDouble(element, "rx", 0.0);
        double ry = SvgAttributeParser.parseNonNegativeDouble(element, "ry", 0.0);
        return new SvgEllipse(cx, cy, rx, ry, style);
    }

    private static SvgShape parseText(Element element, SvgStyle style) throws SvgParseException {
        double x = SvgAttributeParser.parseDouble(element, "x", 0.0);
        double y = SvgAttributeParser.parseDouble(element, "y", 0.0);
        String rawText = element.getTextContent();
        String normalized = rawText == null ? "" : rawText.replaceAll("\\s+", " ").trim();
        return new SvgText(x, y, normalized, style);
    }

    private static final class StrictErrorHandler implements ErrorHandler {

        @Override
        public void warning(SAXParseException exception) {
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    }
}
