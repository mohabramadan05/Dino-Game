package objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Represents an obstacle (cactus) in the Dino game.
 * Obstacles change type and size based on the 'type' parameter.
 * They move from right to left and are drawn either with images or simple shapes.
 */
public class Obstacle {
    /** X coordinate of the obstacle. */
    public double x;

    /** Y coordinate of the obstacle (ground level offset). */
    public double y;

    /** Width of the obstacle. */
    public double width;

    /** Height of the obstacle. */
    public double height;

    /** Type of obstacle (e.g., small cactus, wide cactus). */
    int type;

    /**
     * Constructs an Obstacle of given type at starting position (x, groundY).
     * Sets width, height, and vertical position based on type.
     *
     * @param x horizontal starting position for the obstacle
     * @param groundY vertical coordinate of the ground level in the game
     * @param type integer specifying obstacle type (0 for small cactus, 1 for wide cactus)
     */
    public Obstacle(double x, double groundY, int type) {
        this.x = x;
        this.type = type;

        switch (type) {
            case 0: // Small cactus
                width = 17;
                height = 40;
                this.y = 304;
                break;
            case 1: // Wide cactus
                width = 40;
                height = 50;
                this.y = 295;
                break;
        }
    }

    /**
     * Updates obstacle position based on game speed and elapsed time.
     * Moves the obstacle leftward by speed * dt.
     *
     * @param dt delta time in seconds since last update
     * @param speed current game speed affecting obstacle movement
     */
    public void update(double dt, double speed) {
        x -= speed * dt;
    }

    /**
     * Renders the obstacle to the canvas using the provided images.
     * Draws fallback shapes if images are unavailable.
     *
     * @param gc GraphicsContext used for drawing
     * @param smallCactus Image for the small cactus type
     * @param tallCactus Image for the wide/tall cactus type
     */
    public void render(GraphicsContext gc, Image smallCactus, Image tallCactus) {
        if (type == 0 && smallCactus != null) {
            gc.drawImage(smallCactus, x, y, width, height);
        } else if ((type == 1 || type == 2) && tallCactus != null) {
            gc.drawImage(tallCactus, x, y, width, height);
        } else {
            // Fallback shape rendering
            gc.setFill(Color.rgb(83, 83, 83));
            gc.fillRect(x + width / 2 - 5, y, 10, height);
            if (type != 0) {
                gc.fillRect(x, y + height / 3, width / 2 - 5, 8);
                gc.fillRect(x, y + height / 3, 8, height / 3);
                gc.fillRect(x + width / 2 + 5, y + height / 2, width / 2 - 5, 8);
                gc.fillRect(x + width - 8, y + height / 2, 8, height / 3);
            }
        }
    }
}
