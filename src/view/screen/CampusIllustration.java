package view.screen;

import javafx.scene.Group;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Scale;

/**
 * The picture beside the log in form: a campus hall with bunting, at dusk.
 * Drawn on a 700 x 720 canvas, then scaled to cover whatever space it gets.
 */
class CampusIllustration extends Region {

    private static final double WIDTH = 700;
    private static final double HEIGHT = 720;

    private static final Color STONE = Color.web("#f6ead8");
    private static final Color STONE_SHADE = Color.web("#dcc7ad");
    private static final Color ROOF = Color.web("#b4492f");
    private static final Color DOOR = Color.web("#24346b");
    private static final Color WINDOW = Color.web("#ffcf6b");

    private final Group drawing = new Group();
    private final Scale scale = new Scale(1, 1, 0, 0);

    CampusIllustration() {
        getStyleClass().add("auth-picture");
        setMinSize(0, 0);

        drawSky();
        drawHall();
        drawBunting();
        drawLawn();

        drawing.setManaged(false);
        drawing.getTransforms().add(scale);
        getChildren().add(drawing);

        // the drawing is larger than the region when the window is an odd shape
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
    }

    @Override
    protected void layoutChildren() {
        double factor = Math.max(getWidth() / WIDTH, getHeight() / HEIGHT);
        scale.setX(factor);
        scale.setY(factor);
        // centred, and standing on the bottom edge
        drawing.setLayoutX((getWidth() - WIDTH * factor) / 2);
        drawing.setLayoutY(getHeight() - HEIGHT * factor);
    }

    private void drawSky() {
        add(new Circle(520, 300, 92), Color.web("#ffb65c"));
        add(new Ellipse(150, 600, 330, 170), Color.web("#3d5bb0"));
        add(new Ellipse(600, 610, 300, 150), Color.web("#35509f"));
    }

    private void drawHall() {
        // side wings
        add(new Rectangle(90, 410, 520, 190), STONE_SHADE);
        add(new Rectangle(78, 396, 544, 18), ROOF);
        for (double x : new double[]{112, 162, 504, 554}) {
            drawWindow(x, 450);
        }

        // clock tower behind the front
        add(new Rectangle(310, 170, 80, 130), STONE_SHADE);
        add(new Polygon(300, 172, 350, 96, 400, 172), ROOF);
        add(new Circle(350, 212, 24), STONE);
        Line hour = new Line(350, 212, 350, 198);
        Line minute = new Line(350, 212, 362, 218);
        hour.setStrokeWidth(3);
        minute.setStrokeWidth(3);
        hour.setStroke(DOOR);
        minute.setStroke(DOOR);
        drawing.getChildren().addAll(hour, minute);

        // temple front: pediment, columns, door
        add(new Rectangle(220, 360, 260, 240), STONE);
        add(new Polygon(200, 362, 350, 272, 500, 362), ROOF);
        add(new Polygon(236, 352, 350, 286, 464, 352), STONE);
        add(new Rectangle(205, 362, 290, 16), STONE_SHADE);
        add(new Rectangle(318, 468, 64, 132), DOOR);
        Arc arch = new Arc(350, 468, 32, 32, 0, 180);
        arch.setType(ArcType.ROUND);
        add(arch, WINDOW);
        for (double x : new double[]{232, 276, 402, 446}) {
            add(new Rectangle(x, 378, 22, 222), Color.WHITE);
            add(new Rectangle(x + 15, 378, 7, 222), STONE_SHADE);
        }

        // steps
        add(new Rectangle(204, 588, 292, 14), STONE_SHADE);
        add(new Rectangle(188, 600, 324, 16), STONE);
    }

    private void drawWindow(double x, double y) {
        add(new Rectangle(x, y, 34, 66), WINDOW);
        Arc top = new Arc(x + 17, y, 17, 17, 0, 180);
        top.setType(ArcType.ROUND);
        add(top, WINDOW);
        add(new Rectangle(x + 15, y - 16, 4, 82), STONE_SHADE);
    }

    private void drawBunting() {
        Color[] colors = {Color.web("#ffcf6b"), Color.web("#f27f5c"), Color.WHITE};
        drawString(-20, 150, 160, 290, 350, 98, colors);
        drawString(350, 98, 540, 290, 720, 130, colors);
    }

    /** One hanging string of flags, following a curve from (x1, y1) to (x2, y2). */
    private void drawString(double x1, double y1, double cx, double cy, double x2, double y2, Color[] colors) {
        QuadCurve string = new QuadCurve(x1, y1, cx, cy, x2, y2);
        string.setFill(null);
        string.setStroke(Color.web("#f6ead8"));
        string.setStrokeWidth(2);
        drawing.getChildren().add(string);

        int flags = 9;
        for (int i = 0; i < flags; i++) {
            double t = (i + 0.5) / flags;
            double x = (1 - t) * (1 - t) * x1 + 2 * (1 - t) * t * cx + t * t * x2;
            double y = (1 - t) * (1 - t) * y1 + 2 * (1 - t) * t * cy + t * t * y2;
            add(new Polygon(x - 11, y, x + 11, y, x, y + 28), colors[i % colors.length]);
        }
    }

    private void drawLawn() {
        add(new Ellipse(350, 740, 620, 140), Color.web("#2f6b4f"));
        add(new Polygon(322, 616, 378, 616, 470, 720, 230, 720), STONE_SHADE);
        for (double[] tree : new double[][]{{50, 560, 58}, {650, 566, 52}}) {
            add(new Rectangle(tree[0] - 6, tree[1], 12, 80), Color.web("#5a3b2e"));
            add(new Circle(tree[0], tree[1] - 10, tree[2]), Color.web("#24563f"));
            add(new Circle(tree[0] - 14, tree[1] - 26, tree[2] * 0.6), Color.web("#387a5a"));
        }
    }

    private void add(Shape shape, Color color) {
        shape.setFill(color);
        drawing.getChildren().add(shape);
    }
}
