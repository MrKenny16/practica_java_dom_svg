# Visualizador SVG con Java DOM, Swing y Java 2D

Aplicación de escritorio en Java SE para interpretar documentos SVG (*Scalable Vector Graphics*) mediante el modelo DOM (*Document Object Model*) y renderizar sus elementos gráficos (`line`, `circle`, `polyline`, `rect`, `ellipse` y `text`) utilizando Java Swing y Java 2D, sin bibliotecas externas de procesamiento o renderizado SVG.

## 1. Análisis de la estructura XML de SVG (Actividad 1)

Un documento SVG es un documento XML cuyo elemento raíz es `<svg>`. Cada figura visual corresponde a una etiqueta hija (o anidada dentro de contenedores como `<g>`) cuyos atributos describen tanto su geometría como su presentación visual.

Tomando como referencia el ejemplo de la práctica:

```xml
<svg xmlns="http://www.w3.org/2000/svg"
     width="500" height="350">
    <line x1="20" y1="20" x2="180" y2="100"
          stroke="blue" stroke-width="3"/>
    <circle cx="250" cy="100" r="50"
            fill="yellow" stroke="black"/>
</svg>
```

### Representación en el árbol DOM

Al analizar el documento mediante `DocumentBuilderFactory` y `DocumentBuilder`:

1. **`Document`**: representa el documento XML completo y actúa como nodo raíz del árbol DOM en memoria.
2. **`Element` raíz (`svg`)**: obtenido con `document.getDocumentElement()`. Contiene el espacio de nombres (`http://www.w3.org/2000/svg`) y los atributos dimensionales del lienzo (`width="500"`, `height="350"`).
3. **Nodos hijos (`NodeList`)**: el elemento `<svg>` contiene nodos de texto (saltos de línea y espacios de sangría, con `Node.TEXT_NODE`) y nodos de elemento (`Node.ELEMENT_NODE`):
   - Primer elemento `<line>`: almacena los atributos geométricos `x1="20"`, `y1="20"`, `x2="180"`, `y2="100"` y los atributos de presentación `stroke="blue"` y `stroke-width="3"`. Para dibujarlo se requieren las coordenadas de sus dos extremos, el color del trazo y su grosor.
   - Segundo elemento `<circle>`: almacena los atributos geométricos `cx="250"`, `cy="100"`, `r="50"` y de presentación `fill="yellow"`, `stroke="black"` (y hereda el valor predeterminado `stroke-width="1"`). Para dibujarlo se requieren el centro, el radio (que permite calcular el rectángulo delimitador `(cx - r, cy - r, 2r, 2r)`), el color de relleno y el contorno.

## 2. Arquitectura y diagrama de clases UML

El proyecto se divide en tres paquetes principales con responsabilidades desacopladas:

- **`svgviewer.model`**: modelo orientado a objetos de las figuras SVG (`SvgShape`, `AbstractSvgShape`, `SvgLine`, `SvgCircle`, `SvgPolyline`, `SvgRect`, `SvgEllipse`, `SvgText`), estilos (`SvgStyle`) y documento (`SvgDocument`).
- **`svgviewer.parser`**: carga, validación y recorrido DOM (`SvgDomParser`), conversión reutilizable de atributos numéricos y listas de puntos (`SvgAttributeParser`), colores CSS/SVG (`SvgColorParser`) y manejo de errores (`SvgParseException`).
- **`svgviewer.ui`** y **`svgviewer.Main`**: interfaz gráfica Swing (`SvgViewerFrame`), lienzo de dibujo Java 2D (`SvgCanvasPanel`) y punto de entrada.

```mermaid
classDiagram
    class SvgShape {
        <<interface>>
        +draw(Graphics2D graphics) void
        +getStyle() SvgStyle
        +getTagName() String
    }

    class AbstractSvgShape {
        <<abstract>>
        -SvgStyle style
        #renderAwtShape(Graphics2D graphics, Shape shape, boolean fillable) void
        +getStyle() SvgStyle
    }

    class SvgLine {
        -double x1
        -double y1
        -double x2
        -double y2
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgCircle {
        -double cx
        -double cy
        -double r
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgPolyline {
        -List~Point2D.Double~ points
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgRect {
        -double x
        -double y
        -double width
        -double height
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgEllipse {
        -double cx
        -double cy
        -double rx
        -double ry
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgText {
        -double x
        -double y
        -String content
        +draw(Graphics2D graphics) void
        +getTagName() String
    }

    class SvgStyle {
        -Color fill
        -Color stroke
        -double strokeWidth
        -String fontFamily
        -double fontSize
        +defaults() SvgStyle
        +withOverrides(...) SvgStyle
    }

    class SvgDocument {
        -double width
        -double height
        -List~SvgShape~ shapes
    }

    class SvgDomParser {
        -Map~String, ShapeElementParser~ elementParsers
        +parse(File file) SvgDocument
    }

    class SvgAttributeParser {
        +parseDouble(Element, String, double) double
        +parseNonNegativeDouble(Element, String, double) double
        +parsePositiveDouble(Element, String, double) double
        +parsePoints(Element) List~Point2D.Double~
        +parseStyle(Element, SvgStyle) SvgStyle
    }

    class SvgColorParser {
        +parseColor(String, String) Color
    }

    class SvgParseException {
    }

    class SvgCanvasPanel {
        -SvgDocument document
        +setDocument(SvgDocument) void
        #paintComponent(Graphics) void
    }

    class SvgViewerFrame {
        -SvgDomParser parser
        -SvgCanvasPanel canvasPanel
        +loadFile(File) boolean
    }

    SvgShape <|.. AbstractSvgShape
    AbstractSvgShape <|-- SvgLine
    AbstractSvgShape <|-- SvgCircle
    AbstractSvgShape <|-- SvgPolyline
    AbstractSvgShape <|-- SvgRect
    AbstractSvgShape <|-- SvgEllipse
    AbstractSvgShape <|-- SvgText
    AbstractSvgShape --> SvgStyle
    SvgDocument o-- SvgShape
    SvgDomParser ..> SvgDocument
    SvgDomParser ..> SvgAttributeParser
    SvgAttributeParser ..> SvgColorParser
    SvgDomParser ..> SvgParseException
    SvgCanvasPanel --> SvgDocument
    SvgViewerFrame --> SvgDomParser
    SvgViewerFrame --> SvgCanvasPanel
```

## 3. Principales decisiones de implementación

1. **Seguridad y espacios de nombres en DOM**: `SvgDomParser` habilita `setNamespaceAware(true)` para reconocer correctamente etiquetas SVG con o sin prefijo, y deshabilita `DOCTYPE`, XInclude y la resolución de entidades externas (`disallow-doctype-decl`, `external-general-entities`, `external-parameter-entities`, `load-external-dtd`, `FEATURE_SECURE_PROCESSING`). Además, utiliza un `ErrorHandler` estricto para convertir fallos sintácticos en `SvgParseException`.
2. **Registro extensible mediante mapa de analizadores**: en lugar de condicionales extensos, `SvgDomParser` asocia cada nombre de etiqueta (`line`, `circle`, `polyline`, `rect`, `ellipse`, `text`) con un `ShapeElementParser`. Agregar nuevas figuras requiere únicamente crear la nueva subclase de `AbstractSvgShape` y registrar una entrada en el mapa, sin modificar `SvgCanvasPanel`.
3. **Recorrido recursivo con soporte para `<g>`**: el analizador recorre los nodos en orden de aparición para conservar el orden de superposición (*z-order*), propagando y combinando los atributos de presentación heredados en grupos `<g>`.
4. **Valores predeterminados de SVG**: cuando se omiten atributos opcionales se aplican los estándares de SVG (`fill = black`, `stroke = none`, `stroke-width = 1.0`, `font-size = 16`, coordenadas de origen en `0.0`).
5. **Reutilización del dibujado en `AbstractSvgShape`**: el método protegido `renderAwtShape(Graphics2D, Shape, boolean)` centraliza la lógica de relleno (`fill`) y contorno (`BasicStroke` con `CAP_BUTT` y `JOIN_MITER`), evitando duplicación entre `SvgLine`, `SvgCircle`, `SvgPolyline`, `SvgRect` y `SvgEllipse`.
6. **Manejo fiel de `polyline`**: se construye un `Path2D.Double` sin llamar a `closePath()`. De esta forma, `graphics.fill(path)` aplica el cierre implícito cuando existe relleno y `graphics.draw(path)` traza únicamente los segmentos abiertos definidos en `points`.
7. **Separación estricta entre lectura XML y pintado**: `SvgCanvasPanel.paintComponent(Graphics)` únicamente dibuja las figuras ya construidas en memoria usando `Graphics2D` con antialiasing activado; nunca accede al sistema de archivos ni ejecuta el parser XML.
8. **Interpretación reutilizable de atributos y colores**: `SvgAttributeParser` valida números finitos (`double`) y restricciones geométricas (radios, dimensiones y grosores no negativos, tamaños de fuente positivos), mientras que `SvgColorParser` soporta `none`, `transparent`, formatos hexadecimales (`#RGB`, `#RRGGBB`, `#RRGGBBAA`), `rgb(...)` y los 147 nombres de color estándar de SVG.

## 4. Estructura de archivos del proyecto

- `src/svgviewer/Main.java`: punto de entrada de la aplicación Swing.
- `src/svgviewer/model/`: `SvgShape.java`, `AbstractSvgShape.java`, `SvgDocument.java`, `SvgStyle.java`, `SvgLine.java`, `SvgCircle.java`, `SvgPolyline.java`, `SvgRect.java`, `SvgEllipse.java`, `SvgText.java`.
- `src/svgviewer/parser/`: `SvgDomParser.java`, `SvgAttributeParser.java`, `SvgColorParser.java`, `SvgParseException.java`.
- `src/svgviewer/ui/`: `SvgViewerFrame.java`, `SvgCanvasPanel.java`.
- `test/svgviewer/SvgViewerVerificationTest.java`: batería de pruebas automatizadas sin dependencias externas.
- `test_svg_dom.svg`: documento de prueba con múltiples instancias de los 6 elementos y un grupo `<g>`.
- `build.bat` y `run.bat`: scripts de compilación y ejecución en Windows.
- `evidencias/`: capturas de funcionamiento y comparación con navegador.

## 5. Compilación y ejecución

### Compilar y ejecutar la aplicación

Desde la carpeta raíz del proyecto:

```bat
build.bat
run.bat
```

También es posible abrir un documento directamente desde línea de comandos:

```bat
run.bat test_svg_dom.svg
```

### Ejecutar las pruebas automatizadas

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName })
javac -encoding UTF-8 -cp out -d out-test (Get-ChildItem -Path test -Filter *.java -Recurse | ForEach-Object { $_.FullName })
java -cp "out;out-test" svgviewer.SvgViewerVerificationTest
```

## 6. Pruebas realizadas

El archivo [test_svg_dom.svg](file:///C:/Users/PC/OneDrive/Documentos/Proyectos%20Antigravity/practica_java_dom_svg/test_svg_dom.svg) contiene 15 elementos gráficos distribuidos entre los seis tipos requeridos (al menos 2 instancias de cada tipo), incluyendo un grupo `<g>` anidado, superposición explícita, colores por nombre y hexadecimales, grosores de contorno variables y `polyline` tanto sin relleno (`fill="none"`) como con relleno y contorno abierto (`fill="khaki" stroke="purple"`).

Se ejecutó `SvgViewerVerificationTest`, pasando todas las verificaciones:

1. **Apertura correcta del documento**: lectura y validación de `test_svg_dom.svg` (`760 x 520`).
2. **Identificación completa de elementos**: reconocimiento de los 15 elementos en orden exacto, incluyendo las líneas dentro de `<g>` con herencia y sobrescritura de `stroke-width`.
3. **Correspondencia de coordenadas y dimensiones**: validación de propiedades `double` en todas las figuras y valores predeterminados cuando se omiten atributos opcionales.
4. **Colores de relleno y contorno**: verificación de colores nombrados (`lightblue`, `navy`, `khaki`, etc.), hexadecimales (`#RGB`, `#RRGGBB`), `rgb(...)` y `none`.
5. **Orden de superposición**: comprobación del orden de almacenamiento y dibujado secuencial (rectángulos, círculos y líneas superpuestas).
6. **Manejo de errores**: rechazo mediante `SvgParseException` con mensajes descriptivos ante radios negativos, números inválidos, `points` incompletos, colores inexistentes, `font-size <= 0`, elemento raíz distinto de `<svg>`, XML mal formado, `DOCTYPE` prohibido y archivos inexistentes.
7. **Carga múltiple sin reiniciar**: sustitución de `SvgDocument` en `SvgCanvasPanel` y renderizado correcto de un segundo archivo SVG.
8. **Comparación con navegador**: cotejo visual entre la aplicación Java Swing/Java 2D y Microsoft Edge.

## 7. Evidencias de funcionamiento

### Aplicación Java Swing (archivo `test_svg_dom.svg`)

![Aplicación Java Swing](evidencias/java_swing_app.png)

### Renderizado directo en `SvgCanvasPanel` vs. Microsoft Edge

| Java 2D (`SvgCanvasPanel`) | Navegador (Microsoft Edge) |
|---|---|
| ![Render Java 2D](evidencias/java_canvas_render.png) | ![Render Edge](evidencias/navegador_edge.png) |

Se observa coincidencia exacta en posición, dimensiones, colores, grosores de trazo, orden de superposición y en el comportamiento de `<polyline>` con relleno (`khaki`) y contorno abierto (`purple`). La única diferencia menor apreciable corresponde al motor tipográfico propio del navegador frente a las fuentes AWT del sistema operativo en `<text>`.

## 8. Problemas encontrados y limitaciones

### Problemas resueltos durante el desarrollo

- En `polyline` con relleno y contorno simultáneos, el uso de `closePath()` cerraba indebidamente el trazo visual; se resolvió dejando el `Path2D.Double` abierto para que `fill()` realice el cierre implícito sin cerrar el contorno de `draw()`.
- Algunos nombres de colores estándar de SVG presentes en los ejemplos (`lightblue`, `navy`, `lightgreen`, `khaki`, `slategray`) no existen como constantes en `java.awt.Color`, por lo que se incorporó el diccionario completo de 147 colores SVG 1.1 en `SvgColorParser`.

### Limitaciones del alcance

- No se soportan hojas de estilo CSS (`style="..."`, `<style>`), gradientes, patrones, máscaras, recortes (`clipPath`), animaciones ni elementos `<path>` o `<polygon>`.
- No se implementan transformaciones geométricas (`transform`), escalado automático por `viewBox` ni conversión de unidades relativas (`em`, `%`, `pt`, `cm`).

## 9. Preguntas de reflexión

1. **¿Qué ventajas y desventajas presenta DOM frente a SAX para procesar documentos SVG?**
   DOM carga el documento XML completo en memoria como una estructura en árbol, lo que facilita recorrer elementos anidados (como `<g>`), consultar atributos directamente, validar la estructura global del documento y preservar jerarquías de estilo de forma sencilla. Su principal desventaja es el consumo de memoria proporcional al tamaño del archivo XML, mientras que SAX procesa el flujo secuencialmente con mínima memoria, aunque exige mantener manualmente una pila de estados para grupos y atributos heredados.

2. **¿Cómo se relaciona la estructura jerárquica de un documento XML con su representación mediante objetos Java?**
   La jerarquía padre-hijo del árbol XML (`<svg>` -> `<g>` -> figuras) se traduce directamente en composición y agregación de objetos en Java: el nodo raíz `<svg>` corresponde a `SvgDocument`, el cual contiene una colección ordenada de objetos `SvgShape`; los atributos XML se mapean a campos tipados (`double`, `Color`, `String`) dentro de cada clase de figura y en `SvgStyle`.

3. **¿Qué ventajas ofrece utilizar polimorfismo para implementar el renderizado de diferentes figuras?**
   Permite que el componente gráfico (`SvgCanvasPanel`) trabaje exclusivamente contra la interfaz común `SvgShape` invocando `shape.draw(graphics)` sin conocer el tipo concreto de cada figura. Esto elimina bloques condicionales en el renderizador, mantiene desacoplada la interfaz gráfica y permite incorporar nuevos elementos SVG sin modificar el código del lienzo.

4. **¿Por qué es conveniente separar el procesamiento XML de la representación gráfica?**
   Separar el análisis DOM de `paintComponent` evita volver a leer archivos y reconstruir objetos cada vez que Swing repinta la ventana (por ejemplo al redimensionar o desplazar barras de desplazamiento), mejora el rendimiento, permite validar errores antes de actualizar la vista y facilita probar el parser de forma independiente sin requerir interfaz gráfica.

5. **¿Qué dificultades aparecen al interpretar atributos geométricos expresados como cadenas de texto?**
   En XML todos los atributos llegan como `String`, por lo que pueden contener espacios adicionales, separadores mixtos (espacios y comas en `points`), valores no numéricos, valores negativos sin sentido geométrico (radios o dimensiones negativas), formatos de color heterogéneos o atributos omitidos que exigen aplicar valores predeterminados según la especificación SVG.

6. **¿Cómo podría ampliarse la arquitectura para incorporar nuevos elementos SVG?**
   Bastaría con crear una nueva clase que extienda `AbstractSvgShape` (implementando su método `draw(Graphics2D)` y `getTagName()`), definir su función de parseo de atributos y registrarla en el mapa `elementParsers` de `SvgDomParser`. Ni `SvgDocument`, ni `SvgCanvasPanel`, ni `SvgViewerFrame` requerirían modificaciones.

7. **¿Qué modificaciones serían necesarias para implementar transformaciones geométricas como traslación, rotación y escalamiento?**
   Sería necesario analizar el atributo `transform` (por ejemplo `translate`, `rotate`, `scale` o matrices) para construir un objeto `AffineTransform` asociado a cada `SvgStyle` o `AbstractSvgShape` (acumulando transformaciones heredadas desde grupos `<g>`). Durante el renderizado en `draw(Graphics2D)`, se guardaría la transformación actual con `graphics.getTransform()`, se aplicaría `graphics.transform(affineTransform)` antes de dibujar la figura y se restauraría al finalizar.
