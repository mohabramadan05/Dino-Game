import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import objects.Cloud;
import objects.Obstacle;
import player.Dino;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Main class that implements the Chrome Dinosaur Game using JavaFX.
 * Manages game loop, rendering, input, and game state.
 *
 * Uses AnimationTimer to provide smooth frame updates and timing.
 *
 * @author YourName
 */

public class DinoGame extends Application {
    /** Width of the game window in pixels. */
    private static final int WIDTH = 800;

    /** Height of the game window in pixels. */
    private static final int HEIGHT = 400;

    /** Y-coordinate of the ground level. */
    private static final int GROUND_Y = 300;

    /** The player Dino instance representing the main character. */
    private Dino dino;

    /** List of obstacles currently present in the game. */
    private List<Obstacle> obstacles;

    /** List of clouds for background decoration. */
    private List<Cloud> clouds;

    /** Flag indicating whether the game is over. */
    private boolean gameOver;

    /** Flag indicating whether the game has started. */
    private boolean gameStarted;

    /** Current player score, increases with time survived. */
    private double score;

    /** Current game level, increases over time to scale difficulty. */
    private double level;

    /** Random generator for spawning clouds and obstacles. */
    private Random random;

    /** Nanosecond timestamp of last obstacle spawned for timing control. */
    private long lastObstacleTime;

    /** Nanosecond timestamp of last cloud spawned for timing control. */
    private long lastCloudTime;

    /** Current speed of the game to adjust obstacle pace. */
    private double gameSpeed;

    /** Images for Dino animations and obstacles. */
    private Image dinoRunImg1, dinoRunImg2, dinoJumpImg;
    private Image cactusSmallImg, cactusTallImg, cloudImg;

    /**
     * Entry point into the JavaFX application.
     * Initializes the canvas, scene, input events, and animation timer.
     *
     * @param stage the primary stage for app window
     */
    @Override
    public void start(Stage stage) {
        // Implementation - set up canvas, scene, event handlers, and start AnimationTimer.
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // Load images (if available, otherwise will use shapes)
        loadImages();

        initGame();

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) {
                if (!gameStarted) {
                    gameStarted = true;
                } else if (gameOver) {
                    initGame();
                    gameOver = false;
                    gameStarted = true;
                } else {
                    dino.jump();
                }
            }
        });

        new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;

                update(deltaTime, now);
                render(gc);
            }
        }.start();

        stage.setTitle("Chrome Dinosaur Game");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * Loads all image assets from the resources folder.
     * Falls back to drawing shapes if images are unavailable.
     */
    private void loadImages() {
        // Implementation omitted for brevity.
        try {
            // Try to load from resources folder
            dinoRunImg1 = new Image(getClass().getResourceAsStream("/images/Walk1.png"));
            dinoRunImg2 = new Image(getClass().getResourceAsStream("/images/Walk2.png"));
            dinoJumpImg = new Image(getClass().getResourceAsStream("/images/Jump.png"));
            cactusSmallImg = new Image(getClass().getResourceAsStream("/images/small_cac.png"));
            cactusTallImg = new Image(getClass().getResourceAsStream("/images/big_cac.png"));
            cloudImg = new Image(getClass().getResourceAsStream("/images/cloud.png"));
        } catch (Exception e) {
            System.out.println("Images not found, using shapes instead");
            // Images will be null, code will use shapes
        }
    }

    /**
     * Initializes or resets all game state variables.
     * Sets player position, empty obstacle/cloud lists, and resets scores.
     */
    private void initGame() {
        // Implementation omitted for brevity.
        dino = new Dino(50, GROUND_Y);
        obstacles = new ArrayList<>();
        clouds = new ArrayList<>();
        gameOver = false;
        gameStarted = false;
        score = 0.0;
        level = 0.0;
        random = new Random();
        lastObstacleTime = 0;
        lastCloudTime = 0;
        gameSpeed = 300;
    }

    /**
     * Updates all game elements based on elapsed time.
     * Spawns clouds and obstacles, moves them, updates score and level,
     * handles user input effects, and detects collision.
     *
     * @param dt delta time in seconds since last frame
     * @param now current timestamp in nanoseconds
     */
    private void update(double dt, long now) {
        // Implementation omitted for brevity.
        if (!gameStarted || gameOver) return;

        dino.update(dt);

        // Update score - fixed to increment properly
        score += dt * 10; // 10 points per second
        level += dt * 0.34; // 10 points per second

        // Increase speed as score increases
        gameSpeed = 300 + (score / 10);

        // Spawn clouds
        if (now - lastCloudTime > 2_000_000_000L) {
            clouds.add(new Cloud(WIDTH, random.nextInt(150) + 100));
            lastCloudTime = now;
        }

        // Update and remove clouds
        clouds.removeIf(cloud -> {
            cloud.update(dt);
            return cloud.x < -cloud.width;
        });

        // Spawn obstacles
        if (now - lastObstacleTime > 2_000_000_000L) {
            obstacles.add(new Obstacle(WIDTH, GROUND_Y, random.nextInt(2)));
            lastObstacleTime = now;
        }

        // Update and remove obstacles
        obstacles.removeIf(obs -> {
            obs.update(dt, gameSpeed);
            return obs.x < -obs.width;
        });

        // Check collisions
        for (Obstacle obs : obstacles) {
            if (dino.collidesWith(obs)) {
                gameOver = true;
            }
        }
    }

    /**
     * Draws the entire game frame including background, cloud, player,
     * obstacles, score, and UI messages like game over or start instructions.
     *
     * @param gc the GraphicsContext used for JavaFX canvas drawing
     */
    private void render(GraphicsContext gc) {
        // Implementation omitted for brevity.

        // Clear with background color
        gc.setFill(Color.rgb(247, 247, 247)); // Light gray background
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Ground
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeLine(0, GROUND_Y + 40, WIDTH, GROUND_Y + 40);

        // Draw dashed ground line
        for (int i = 0; i < WIDTH; i += 20) {
            gc.strokeLine(i, GROUND_Y + 45, i + 10, GROUND_Y + 45);
        }

        // Clouds (drawn behind everything)
        for (Cloud cloud : clouds) {
            cloud.render(gc, cloudImg);
        }

        // Dino
        dino.render(gc, dinoRunImg1, dinoRunImg2, dinoJumpImg);

        // Obstacles
        for (Obstacle obs : obstacles) {
            obs.render(gc, cactusSmallImg, cactusTallImg);
        }

        // Score - now displays as integer
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", 20));
        String scoreText = String.format("Level: %05d \nScore: %05d", (int)level, (int)score);
        gc.fillText(scoreText, 20, 30);

        // Instructions/Game Over
        if (!gameStarted) {
            gc.setFont(Font.font("Arial", 30));
            gc.fillText("Press SPACE to Start", WIDTH / 2 - 150, HEIGHT / 2);
            gc.setFont(Font.font("Arial", 16));
            gc.fillText("Jump over the cacti!", WIDTH / 2 - 80, HEIGHT / 2 + 30);
        } else if (gameOver) {
            gc.setFont(Font.font("Arial", 40));
            gc.fillText("GAME OVER", WIDTH / 2 - 120, HEIGHT / 2);
            gc.setFont(Font.font("Arial", 20));
            gc.fillText("Press SPACE to Restart", WIDTH / 2 - 120, HEIGHT / 2 + 40);
        }
    }
    /**
     * Launches the JavaFX application.
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}

