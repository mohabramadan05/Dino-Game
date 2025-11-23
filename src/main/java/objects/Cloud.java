package objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Represents a cloud object in the background of the game.
 * Clouds move slowly from right to left to create a parallax effect.
 */
public class Cloud {
    /** Current x coordinate of the cloud. */
    public double x;

    /** Current y coordinate of the cloud. */
    public double y;

    /** Width of the cloud graphic. */
    public double width = 46;

    /** Height of the cloud graphic. */
    public double height = 14;

    /** Speed in pixels per second the cloud moves leftward. */
    double speed = 50;

    /**
     * Constructs a Cloud at the specified (x, y) position.
     *
     * @param x initial horizontal position
     * @param y initial vertical position
     */
    public Cloud(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Updates the cloud's position based on elapsed time.
     * Moves the cloud leftward by speed * delta time.
     *
     * @param dt delta time in seconds since last update
     */
    public void update(double dt) {
        x -= speed * dt;
    }

    /**
     * Renders the cloud on the given GraphicsContext.
     * Draws an image if provided; otherwise, draws simple ovals as fallback.
     *
     * @param gc the GraphicsContext to draw on
     * @param cloudImg the Image to draw; can be null
     */
    public void render(GraphicsContext gc, Image cloudImg) {
        if (cloudImg != null) {
            gc.drawImage(cloudImg, x, y, width, height);
        } else {
            // Fallback to drawing a simple cloud shape
            gc.setFill(Color.rgb(200, 200, 200));
            gc.fillOval(x, y + 5, 20, 10);
            gc.fillOval(x + 10, y, 20, 14);
            gc.fillOval(x + 20, y + 5, 20, 10);
        }
    }
}
