package backend;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Save{
    private static final Path OUTPUT_DIR = Paths.get(
            "D:\\Semester-4\\Strategi Algotima (IF2211)\\Tugas Kecil 2024-2025\\Tucil1 2024-2025\\Data\\Output"
    );
    private static volatile boolean fxReady = false;

    private static final Color[] PIECE_COLORS = {
            Color.web("#e74c3c"), Color.web("#3498db"), Color.web("#2ecc71"), Color.web("#f1c40f"),
            Color.web("#9b59b6"), Color.web("#e67e22"), Color.web("#1abc9c"), Color.web("#34495e"),
            Color.web("#d35400"), Color.web("#7f8c8d"), Color.web("#c0392b"), Color.web("#2980b9"),
            Color.web("#27ae60"), Color.web("#f39c12"), Color.web("#8e44ad"), Color.web("#16a085")
    };

    public static void saveTxt(Board.BoardData board, Storage.Information info, String fileName) {
        if (board == null || info == null) return;
        try {
            ensureDirs();
            Path out = resolvePath(OUTPUT_DIR, fileName, ".txt");
            StringBuilder sb = new StringBuilder();
            for (List<Board.Cell> row : board.grid) {
                for (Board.Cell cell : row) {
                    char ch = cell.letter == '\0' ? '.' : cell.letter;
                    sb.append(ch);
                }
                sb.append(System.lineSeparator());
            }
            sb.append(System.lineSeparator());
            sb.append("Waktu pencarian: ").append(info.time).append(" ms");
            sb.append(System.lineSeparator()).append(System.lineSeparator());
            sb.append("Banyak kasus yang ditinjau: ").append(info.iteration);
            Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan TXT", e);
        }
    }

    public static void saveTxtPyramid(char[][][] pyramid, Storage.Information info, String fileName) {
        if (pyramid == null || info == null) return;
        try {
            ensureDirs();
            Path out = resolvePath(OUTPUT_DIR, fileName, ".txt");
            int n = pyramid.length - 1;
            StringBuilder sb = new StringBuilder();
            sb.append(PyramidSolver.formatOutput(pyramid, n));
            sb.append(System.lineSeparator());
            sb.append("Waktu pencarian: ").append(info.time).append(" ms");
            sb.append(System.lineSeparator()).append(System.lineSeparator());
            sb.append("Banyak kasus yang ditinjau: ").append(info.iteration);
            Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan TXT", e);
        }
    }

    public static void savePng(Board.BoardData board, String fileName) {
        if (board == null) return;
        try {
            ensureDirs();
            Path out = resolvePath(OUTPUT_DIR, fileName, ".png");
            WritableImage image = renderBoardImage(board);
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", out.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan PNG", e);
        }
    }

    public static void savePngPyramid(char[][][] pyramid, String fileName) {
        if (pyramid == null) return;
        try {
            ensureDirs();
            Path out = resolvePath(OUTPUT_DIR, fileName, ".png");
            WritableImage image = renderPyramidImage(pyramid);
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", out.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan PNG", e);
        }
    }

    private static void ensureDirs() throws IOException {
        Files.createDirectories(OUTPUT_DIR);
    }

    private static Path resolvePath(Path dir, String fileName, String ext) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Nama file wajib diisi");
        }
        String base = fileName.trim();
        if (!base.toLowerCase().endsWith(ext)) base += ext;
        return dir.resolve(base);
    }

    private static WritableImage renderBoardImage(Board.BoardData board) {
        if (Platform.isFxApplicationThread()) {
            return renderBoardImageFx(board);
        }
        ensureFx();
        CountDownLatch latch = new CountDownLatch(1);
        WritableImage[] result = new WritableImage[1];
        Platform.runLater(() -> {
            result[0] = renderBoardImageFx(board);
            latch.countDown();
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Snapshot terinterupsi", e);
        }
        return result[0];
    }

    private static WritableImage renderPyramidImage(char[][][] pyramid) {
        if (Platform.isFxApplicationThread()) {
            return renderPyramidImageFx(pyramid);
        }
        ensureFx();
        CountDownLatch latch = new CountDownLatch(1);
        WritableImage[] result = new WritableImage[1];
        Platform.runLater(() -> {
            result[0] = renderPyramidImageFx(pyramid);
            latch.countDown();
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Snapshot terinterupsi", e);
        }
        return result[0];
    }

    private static void ensureFx() {
        if (fxReady) return;
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX already started
        }
        fxReady = true;
    }

    private static WritableImage renderBoardImageFx(Board.BoardData board) {
        int rows = board.grid.size();
        int cols = board.grid.get(0).size();
        int cellSize = 36;
        int radius = 16;
        int connectorThickness = radius * 2 - 4;

        GridPane grid = new GridPane();
        grid.setHgap(0);
        grid.setVgap(0);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Board.Cell cellData = board.grid.get(r).get(c);
                StackPane cellPane = new StackPane();
                cellPane.setPrefSize(cellSize, cellSize);

                if (cellData.filled && cellData.letter != '#') {
                    int colorIndex = (cellData.letter - 'A') % PIECE_COLORS.length;
                    if (colorIndex < 0) colorIndex = 0;
                    Color fill = PIECE_COLORS[colorIndex];
                    boolean sameRight = c + 1 < cols
                            && board.grid.get(r).get(c + 1).filled
                            && board.grid.get(r).get(c + 1).letter == cellData.letter;
                    boolean sameDown = r + 1 < rows
                            && board.grid.get(r + 1).get(c).filled
                            && board.grid.get(r + 1).get(c).letter == cellData.letter;

                    if (sameRight) {
                        Rectangle link = new Rectangle(cellSize, connectorThickness);
                        link.setArcWidth(connectorThickness);
                        link.setArcHeight(connectorThickness);
                        link.setFill(fill);
                        link.setTranslateX(cellSize / 2.0);
                        cellPane.getChildren().add(link);
                    }
                    if (sameDown) {
                        Rectangle link = new Rectangle(connectorThickness, cellSize);
                        link.setArcWidth(connectorThickness);
                        link.setArcHeight(connectorThickness);
                        link.setFill(fill);
                        link.setTranslateY(cellSize / 2.0);
                        cellPane.getChildren().add(link);
                    }

                    Circle ball = new Circle(radius);
                    ball.setFill(glossyPaint(fill));
                    ball.setStroke(Color.rgb(15, 23, 42, 0.2));
                    ball.setStrokeWidth(1.2);
                    ball.setEffect(new DropShadow(6, Color.rgb(15, 23, 42, 0.25)));

                    Circle highlight = new Circle(radius * 0.45, Color.rgb(255, 255, 255, 0.28));
                    highlight.setTranslateX(-radius * 0.35);
                    highlight.setTranslateY(-radius * 0.35);

                    Text text = new Text(String.valueOf(cellData.letter));
                    text.setFill(Color.WHITE);
                    text.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    cellPane.getChildren().addAll(ball, highlight, text);
                } else if (!cellData.able) {
                    Circle hole = new Circle(radius);
                    hole.setFill(Color.TRANSPARENT);
                    hole.setStroke(Color.rgb(148, 163, 184, 0.5));
                    hole.setStrokeWidth(1.0);
                    cellPane.getChildren().add(hole);
                } else {
                    Circle dot = new Circle(4, Color.rgb(203, 213, 225));
                    cellPane.getChildren().add(dot);
                }
                grid.add(cellPane, c, r);
            }
        }

        StackPane container = new StackPane(grid);
        container.setPadding(new Insets(12));
        container.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(container);
        container.applyCss();
        container.layout();

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        return container.snapshot(params, null);
    }

    private static WritableImage renderPyramidImageFx(char[][][] pyramid) {
        int n = pyramid.length - 1;
        int cellSize = 36;
        int radius = 16;
        int connectorThickness = radius * 2 - 4;

        GridPane grid = new GridPane();
        grid.setHgap(0);
        grid.setVgap(0);

        int displayRow = 0;
        for (int z = 1; z <= n; z++) {
            for (int r = 0; r < z; r++) {
                for (int c = 0; c < z; c++) {
                    char ch = pyramid[z][r][c];
                    StackPane cellPane = new StackPane();
                    cellPane.setPrefSize(cellSize, cellSize);

                    if (ch != ' ') {
                        int colorIndex = (ch - 'A') % PIECE_COLORS.length;
                        if (colorIndex < 0) colorIndex = 0;
                        Color fill = PIECE_COLORS[colorIndex];
                        boolean sameRight = c + 1 < z && pyramid[z][r][c + 1] == ch;
                        boolean sameDown = r + 1 < z && pyramid[z][r + 1][c] == ch;

                        if (sameRight) {
                            Rectangle link = new Rectangle(cellSize, connectorThickness);
                            link.setArcWidth(connectorThickness);
                            link.setArcHeight(connectorThickness);
                            link.setFill(fill);
                            link.setTranslateX(cellSize / 2.0);
                            cellPane.getChildren().add(link);
                        }
                        if (sameDown) {
                            Rectangle link = new Rectangle(connectorThickness, cellSize);
                            link.setArcWidth(connectorThickness);
                            link.setArcHeight(connectorThickness);
                            link.setFill(fill);
                            link.setTranslateY(cellSize / 2.0);
                            cellPane.getChildren().add(link);
                        }

                        Circle ball = new Circle(radius);
                        ball.setFill(glossyPaint(fill));
                        ball.setStroke(Color.rgb(15, 23, 42, 0.2));
                        ball.setStrokeWidth(1.2);
                        ball.setEffect(new DropShadow(6, Color.rgb(15, 23, 42, 0.25)));

                        Circle highlight = new Circle(radius * 0.45, Color.rgb(255, 255, 255, 0.28));
                        highlight.setTranslateX(-radius * 0.35);
                        highlight.setTranslateY(-radius * 0.35);

                        Text text = new Text(String.valueOf(ch));
                        text.setFill(Color.WHITE);
                        text.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                        cellPane.getChildren().addAll(ball, highlight, text);
                    } else {
                        Circle dot = new Circle(4, Color.rgb(203, 213, 225));
                        cellPane.getChildren().add(dot);
                    }
                    grid.add(cellPane, c, displayRow);
                }
                displayRow++;
            }
        }

        StackPane container = new StackPane(grid);
        container.setPadding(new Insets(12));
        container.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(container);
        container.applyCss();
        container.layout();

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        return container.snapshot(params, null);
    }

    private static Paint glossyPaint(Color base) {
        Color light = base.interpolate(Color.WHITE, 0.45);
        Color mid = base;
        Color dark = base.interpolate(Color.BLACK, 0.25);
        return new RadialGradient(
                0, 0,
                0.35, 0.35,
                0.85, true,
                CycleMethod.NO_CYCLE,
                new Stop(0.0, light),
                new Stop(0.55, mid),
                new Stop(1.0, dark)
        );
    }

}
