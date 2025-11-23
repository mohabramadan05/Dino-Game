package player;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import objects.Obstacle;

public class Dino {
    double x, y;
    double width = 44;
    double height = 47;
    double velocityY = 0;
    double gravity = 1200;
    double jumpPower = -500;
    boolean onGround = true;
    double groundY;
    int animFrame = 0;
    double animTimer = 0;

    public Dino(double x, double groundY) {
        this.x = x;
        this.groundY = groundY;
        this.y = 290;
    }

    public void jump() {
        if (onGround) {
            velocityY = jumpPower;
            onGround = false;
        }
    }

    public void update(double dt) {
        velocityY += gravity * dt;
        y += velocityY * dt;

        if (y >= 290) {
            y = 290;
            velocityY = 0;
            onGround = true;
        }

        // Animation
        if (onGround) {
            animTimer += dt;
            if (animTimer > 0.1) {
                animFrame = (animFrame + 1) % 2;
                animTimer = 0;
            }
        }
    }

    public void render(GraphicsContext gc, Image run1, Image run2, Image jump) {
        if (jump != null && !onGround) {
            gc.drawImage(jump, x, y, width, height);
        } else if (run1 != null && run2 != null) {
            gc.drawImage(animFrame == 0 ? run1 : run2, x, y, width, height);
        } else {
            // Fallback to shapes if no images
            gc.setFill(Color.rgb(83, 83, 83));
            // Body
            gc.fillRect(x + 6, y + 20, 32, 24);
            // Head
            gc.fillRect(x + 26, y + 6, 16, 16);
            // Tail
            gc.fillRect(x, y + 30, 10, 4);
            // Legs
            if (onGround) {
                if (animFrame == 0) {
                    gc.fillRect(x + 12, y + 44, 6, 8);
                    gc.fillRect(x + 26, y + 44, 6, 8);
                } else {
                    gc.fillRect(x + 16, y + 44, 6, 8);
                    gc.fillRect(x + 30, y + 44, 6, 8);
                }
            } else {
                gc.fillRect(x + 16, y + 44, 6, 8);
            }
            // Eye
            gc.setFill(Color.WHITE);
            gc.fillRect(x + 32, y + 10, 4, 4);
        }
    }

    public boolean collidesWith(Obstacle obs) {
        return x + 6 < obs.x + obs.width &&
                x + width - 6 > obs.x &&
                y + 6 < obs.y + obs.height &&
                y + height > obs.y;
    }
}
