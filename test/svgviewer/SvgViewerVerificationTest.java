package svgviewer;

import svgviewer.model.SvgCircle;
import svgviewer.model.SvgDocument;
import svgviewer.model.SvgEllipse;
import svgviewer.model.SvgLine;
import svgviewer.model.SvgPolyline;
import svgviewer.model.SvgRect;
import svgviewer.model.SvgShape;
import svgviewer.model.SvgText;
import svgviewer.parser.SvgDomParser;
import svgviewer.parser.SvgParseException;
import svgviewer.ui.SvgCanvasPanel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class SvgViewerVerificationTest {

    private SvgViewerVerificationTest() {
    }

    public static void main(String[] args) throws Exception {
        SvgDomParser parser = new SvgDomParser();
        testMainSampleDocument(parser);
        testDefaultSvgAttributes(parser);
        testInvalidAttributesAndMalformedXml(parser);
        testMultipleDocumentReloadAndRendering(parser);
        System.out.println("TODAS LAS PRUEBAS PASARON CORRECTAMENTE.");
    }

    private static void testMainSampleDocument(SvgDomParser parser) throws SvgParseException {
        File file = new File("test_svg_dom.svg");
        SvgDocument document = parser.parse(file);
        assertEquals(760.0, document.getWidth(), "Ancho de test_svg_dom.svg");
        assertEquals(520.0, document.getHeight(), "Alto de test_svg_dom.svg");

        List<SvgShape> shapes = document.getShapes();
        assertEquals(15, shapes.size(), "Cantidad total de elementos en test_svg_dom.svg");
        assertEquals("rect", shapes.get(0).getTagName(), "Elemento 0");
        assertEquals("text", shapes.get(1).getTagName(), "Elemento 1");
        assertEquals("line", shapes.get(2).getTagName(), "Elemento 2");
        assertEquals("rect", shapes.get(3).getTagName(), "Elemento 3");
        assertEquals("rect", shapes.get(4).getTagName(), "Elemento 4");
        assertEquals("circle", shapes.get(5).getTagName(), "Elemento 5");
        assertEquals("circle", shapes.get(6).getTagName(), "Elemento 6");
        assertEquals("ellipse", shapes.get(7).getTagName(), "Elemento 7");
        assertEquals("ellipse", shapes.get(8).getTagName(), "Elemento 8");
        assertEquals("line", shapes.get(9).getTagName(), "Elemento 9 dentro de <g>");
        assertEquals("line", shapes.get(10).getTagName(), "Elemento 10 dentro de <g>");
        assertEquals("polyline", shapes.get(11).getTagName(), "Elemento 11");
        assertEquals("polyline", shapes.get(12).getTagName(), "Elemento 12");
        assertEquals("text", shapes.get(13).getTagName(), "Elemento 13");
        assertEquals("text", shapes.get(14).getTagName(), "Elemento 14");

        SvgLine groupedLine = (SvgLine) shapes.get(9);
        assertEquals(4.0, groupedLine.getStyle().getStrokeWidth(), "Herencia de stroke-width desde <g>");

        SvgLine overriddenLine = (SvgLine) shapes.get(10);
        assertEquals(6.0, overriddenLine.getStyle().getStrokeWidth(), "Sobrescritura de stroke-width en <line>");

        SvgPolyline openPolyline = (SvgPolyline) shapes.get(11);
        assertEquals(5, openPolyline.getPoints().size(), "Vertices de polyline 1");
        assertTrue(!openPolyline.getStyle().hasFill(), "Polyline 1 sin relleno");

        SvgPolyline filledPolyline = (SvgPolyline) shapes.get(12);
        assertEquals(4, filledPolyline.getPoints().size(), "Vertices de polyline 2");
        assertTrue(filledPolyline.getStyle().hasFill(), "Polyline 2 con relleno");

        SvgText titleText = (SvgText) shapes.get(1);
        assertEquals("Prueba de Visualizacion SVG - DOM y Java 2D", titleText.getContent(), "Texto extraido");
    }

    private static void testDefaultSvgAttributes(SvgDomParser parser) throws IOException, SvgParseException {
        Path temp = Files.createTempFile("svg_defaults_", ".svg");
        try {
            String xml = "<svg xmlns=\"http://www.w3.org/2000/svg\">"
                    + "<rect width=\"40\" height=\"20\"/>"
                    + "<circle r=\"15\"/>"
                    + "<ellipse rx=\"12\" ry=\"8\"/>"
                    + "<line x2=\"50\" stroke=\"#f0a\"/>"
                    + "<text>Hola</text>"
                    + "</svg>";
            Files.writeString(temp, xml, StandardCharsets.UTF_8);

            SvgDocument document = parser.parse(temp.toFile());
            assertEquals(800.0, document.getWidth(), "Ancho predeterminado");
            assertEquals(600.0, document.getHeight(), "Alto predeterminado");
            assertEquals(5, document.getShapes().size(), "Cantidad de figuras con defaults");

            SvgRect rect = (SvgRect) document.getShapes().get(0);
            assertEquals(0.0, rect.getX(), "x predeterminada en rect");
            assertEquals(0.0, rect.getY(), "y predeterminada en rect");
            assertEquals(Color.BLACK, rect.getStyle().getFill(), "fill predeterminado en SVG");
            assertTrue(!rect.getStyle().hasStroke(), "stroke predeterminado en SVG es none");
            assertEquals(1.0, rect.getStyle().getStrokeWidth(), "stroke-width predeterminado");

            SvgCircle circle = (SvgCircle) document.getShapes().get(1);
            assertEquals(0.0, circle.getCx(), "cx predeterminada");
            assertEquals(0.0, circle.getCy(), "cy predeterminada");

            SvgEllipse ellipse = (SvgEllipse) document.getShapes().get(2);
            assertEquals(12.0, ellipse.getRx(), "rx en ellipse");
            assertEquals(8.0, ellipse.getRy(), "ry en ellipse");

            SvgLine line = (SvgLine) document.getShapes().get(3);
            assertEquals(new Color(255, 0, 170), line.getStyle().getStroke(), "Color hex #RGB");

            SvgText text = (SvgText) document.getShapes().get(4);
            assertEquals(16.0, text.getStyle().getFontSize(), "font-size predeterminado");
            assertEquals("SansSerif", text.getStyle().getFontFamily(), "font-family predeterminado");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void testInvalidAttributesAndMalformedXml(SvgDomParser parser) throws IOException {
        assertThrowsParseException(parser, "<svg><circle cx=\"10\" cy=\"10\" r=\"-5\"/></svg>", "Radio negativo");
        assertThrowsParseException(parser, "<svg><rect x=\"abc\" y=\"0\" width=\"10\" height=\"10\"/></svg>", "Numero invalido");
        assertThrowsParseException(parser, "<svg><polyline points=\"10,20 30\"/></svg>", "Points impar");
        assertThrowsParseException(parser, "<svg><rect width=\"10\" height=\"10\" fill=\"invalido\"/></svg>", "Color invalido");
        assertThrowsParseException(parser, "<svg><text font-size=\"0\">Texto</text></svg>", "Tamano fuente cero");
        assertThrowsParseException(parser, "<html/>", "Elemento raiz distinto de svg");
        assertThrowsParseException(parser, "<svg><rect></svg>", "XML mal formado");
        assertThrowsParseException(
                parser,
                "<!DOCTYPE svg [<!ENTITY test \"abc\">]><svg><text>&test;</text></svg>",
                "DOCTYPE prohibido"
        );

        boolean missingFileFailed = false;
        try {
            parser.parse(new File("archivo_inexistente_12345.svg"));
        } catch (SvgParseException ex) {
            missingFileFailed = true;
        }
        assertTrue(missingFileFailed, "Archivo inexistente debe lanzar SvgParseException");
    }

    private static void testMultipleDocumentReloadAndRendering(SvgDomParser parser)
            throws IOException, SvgParseException {
        SvgCanvasPanel panel = new SvgCanvasPanel();
        SvgDocument firstDoc = parser.parse(new File("test_svg_dom.svg"));
        panel.setDocument(firstDoc);
        renderToImage(panel, (int) firstDoc.getWidth(), (int) firstDoc.getHeight());

        Path secondTemp = Files.createTempFile("svg_second_", ".svg");
        try {
            String xml = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"300\" height=\"200\">"
                    + "<rect x=\"10\" y=\"10\" width=\"100\" height=\"80\" fill=\"rgb(10, 120, 200)\"/>"
                    + "</svg>";
            Files.writeString(secondTemp, xml, StandardCharsets.UTF_8);
            SvgDocument secondDoc = parser.parse(secondTemp.toFile());
            panel.setDocument(secondDoc);
            assertEquals(1, panel.getDocument().getShapes().size(), "Recarga de segundo documento");
            renderToImage(panel, (int) secondDoc.getWidth(), (int) secondDoc.getHeight());
        } finally {
            Files.deleteIfExists(secondTemp);
        }
    }

    private static void renderToImage(SvgCanvasPanel panel, int width, int height) {
        panel.setSize(width, height);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            panel.printAll(graphics);
        } finally {
            graphics.dispose();
        }
    }

    private static void assertThrowsParseException(SvgDomParser parser, String xml, String label)
            throws IOException {
        Path temp = Files.createTempFile("svg_invalid_", ".svg");
        try {
            Files.writeString(temp, xml, StandardCharsets.UTF_8);
            boolean threw = false;
            try {
                parser.parse(temp.toFile());
            } catch (SvgParseException ex) {
                threw = true;
            }
            assertTrue(threw, label + " debe lanzar SvgParseException");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " | Esperado: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 1e-6) {
            throw new AssertionError(message + " | Esperado: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Fallo asercion: " + message);
        }
    }
}
