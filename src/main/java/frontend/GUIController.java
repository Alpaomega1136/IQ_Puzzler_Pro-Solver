package frontend;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import backend.Board;
import backend.PyramidSolver;
import backend.Save;
import backend.Solve;
import backend.Storage;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;

public class GUIController {
    // Inputs
    @FXML private TextField nField, mField, pField;
    @FXML private ChoiceBox<String> modeChoice;
    @FXML private TextArea blocksArea;
    @FXML private TextArea customBoardArea;
    @FXML private VBox customInputBox; // Container untuk input custom board

    // Outputs
    @FXML private Label statusLabel, timeLabel, casesLabel;
    @FXML private GridPane boardGrid;
    @FXML private StackPane boardContainer;
    @FXML private HBox saveBox;
    @FXML private TextField saveNameField;

    private Board.BoardData currentSolvedBoard;
    private PyramidSolver.Result currentPyramidResult;
    
    // Warna
    private final Color[] PIECE_COLORS = {
            Color.web("#e74c3c"), Color.web("#3498db"), Color.web("#2ecc71"), Color.web("#f1c40f"),
            Color.web("#9b59b6"), Color.web("#e67e22"), Color.web("#1abc9c"), Color.web("#34495e"),
            Color.web("#d35400"), Color.web("#7f8c8d"), Color.web("#c0392b"), Color.web("#2980b9"),
            Color.web("#27ae60"), Color.web("#f39c12"), Color.web("#8e44ad"), Color.web("#16a085")
    };

    @FXML
    private void initialize() {
        modeChoice.getItems().addAll("DEFAULT", "CUSTOM", "PYRAMID");
        modeChoice.setValue("DEFAULT");
        modeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isCustom = "CUSTOM".equals(newVal);
            customInputBox.setVisible(isCustom);
            customInputBox.setManaged(isCustom);
        });
    }

    @FXML
    private void onSolveClicked() {
        try {
            statusLabel.setText("Sedang mencari solusi...");
            saveBox.setVisible(false);
            
            // take input
            int N = Integer.parseInt(nField.getText());
            int M = Integer.parseInt(mField.getText());
            int P = Integer.parseInt(pField.getText());

            String mode = modeChoice.getValue();

            String blocksText = blocksArea.getText();
            if (blocksText.trim().isEmpty()) throw new Exception("Blok puzzle kosong!");

            if ("PYRAMID".equals(mode)) {
                BufferedReader brBlocks = new BufferedReader(new StringReader(blocksText));
                List<PyramidSolver.Piece3> pieces = PyramidSolver.parsePieces(brBlocks, P);
                PyramidSolver.Result result = PyramidSolver.solve(N, pieces);
                if (result != null) {
                    currentPyramidResult = result;
                    currentSolvedBoard = null;
                    Storage.Information info = result.info;

                    timeLabel.setText("Waktu: " + info.time + " ms");
                    casesLabel.setText("Iterasi: " + info.iteration);
                    statusLabel.setText("Solusi Ditemukan!");
                    statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

                    renderPyramid(result.pyramid);
                    saveBox.setVisible(true);
                } else {
                    currentSolvedBoard = null;
                    currentPyramidResult = null;
                    statusLabel.setText("Tidak ada solusi.");
                    statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    boardContainer.getChildren().setAll(boardGrid);
                    boardGrid.getChildren().clear();
                }
                return;
            }

            // make board
            Board.BoardData board;
            if ("CUSTOM".equals(mode)) {
                String customText = customBoardArea.getText();
                if (customText.trim().isEmpty()) throw new Exception("Custom board kosong!");
                BufferedReader br = new BufferedReader(new StringReader(customText));
                board = Board.createCustomBoard(N, M, br);
            } else {
                board = Board.createBoard(N, M);
            }

            // make and input blocks
            Storage storage = new Storage();
            Storage.Block game = new Storage.Block();
            BufferedReader brBlocks = new BufferedReader(new StringReader(blocksText));
            storage.inputBlock(game, brBlocks, P);

            // solve
            Board.BoardData solvedBoard = Solve.solve(board, game);

            // Update UI
            if (solvedBoard != null) {
                currentSolvedBoard = solvedBoard;
                currentPyramidResult = null;
                Storage.Information info = Solve.getInfo();

                timeLabel.setText("Waktu: " + info.time + " ms");
                casesLabel.setText("Iterasi: " + info.iteration);
                statusLabel.setText("Solusi Ditemukan!");
                statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

                renderSolvedBoard(solvedBoard);
                saveBox.setVisible(true); // visiable save button
            } else {
                currentSolvedBoard = null;
                currentPyramidResult = null;
                statusLabel.setText("Tidak ada solusi.");
                statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                boardGrid.getChildren().clear();
            }

        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Input angka tidak valid!");
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void onLoadClicked() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
        File file = chooser.showOpenDialog(boardContainer.getScene().getWindow());
        if (file == null) return;

        try (BufferedReader br = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            ParsedInput parsed = parseInput(br);
            nField.setText(String.valueOf(parsed.n));
            mField.setText(String.valueOf(parsed.m));
            pField.setText(String.valueOf(parsed.p));
            modeChoice.setValue(parsed.mode);
            customBoardArea.setText(parsed.customBoard == null ? "" : parsed.customBoard);
            blocksArea.setText(parsed.blocksText == null ? "" : parsed.blocksText);
            statusLabel.setText("Input dimuat: " + file.getName());
            statusLabel.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");
            saveBox.setVisible(false);
            currentSolvedBoard = null;
            currentPyramidResult = null;
            boardGrid.getChildren().clear();
        } catch (IOException e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        }
    }

    private void renderSolvedBoard(Board.BoardData board) {
        if (!boardContainer.getChildren().contains(boardGrid)) {
            boardContainer.getChildren().setAll(boardGrid);
        }
        boardGrid.getChildren().clear();
        boardGrid.setHgap(0);
        boardGrid.setVgap(0);
        int rows = board.grid.size();
        int cols = board.grid.get(0).size();
        int cellSize = 36;
        int radius = 16;
        int connectorThickness = radius * 2 - 4;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Board.Cell cellData = board.grid.get(r).get(c);
                StackPane cellPane = new StackPane();
                cellPane.setPrefSize(cellSize, cellSize);
                
                if (cellData.filled && cellData.letter != '#') {
                    // Blok Puzzle
                    int colorIndex = (cellData.letter - 'A') % PIECE_COLORS.length;
                    if(colorIndex < 0) colorIndex = 0;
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
                boardGrid.add(cellPane, c, r);
            }
        }
    }

    private ParsedInput parseInput(BufferedReader br) throws IOException {
        String header = readNextNonEmptyLine(br);
        if (header == null) {
            throw new IOException("File kosong");
        }
        String[] parts = header.trim().split("\\s+");
        if (parts.length < 3) {
            throw new IOException("Header tidak valid");
        }
        int n = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int p = Integer.parseInt(parts[2]);

        String mode;
        if (parts.length >= 4) {
            mode = parts[3];
        } else {
            String modeLine = readNextNonEmptyLine(br);
            if (modeLine == null) {
                throw new IOException("Mode tidak ditemukan");
            }
            mode = modeLine;
        }
        mode = mode.trim().toUpperCase();

        String customBoard = null;
        if ("CUSTOM".equals(mode)) {
            StringBuilder custom = new StringBuilder();
            for (int i = 0; i < n; i++) {
                String line = br.readLine();
                if (line == null) {
                    throw new IOException("Custom board kurang baris");
                }
                if (i > 0) custom.append('\n');
                custom.append(line);
            }
            customBoard = custom.toString();
        }

        StringBuilder blocks = new StringBuilder();
        String line;
        boolean first = true;
        while ((line = br.readLine()) != null) {
            if (!first) blocks.append('\n');
            blocks.append(line);
            first = false;
        }

        ParsedInput parsed = new ParsedInput();
        parsed.n = n;
        parsed.m = m;
        parsed.p = p;
        parsed.mode = mode;
        parsed.customBoard = customBoard;
        parsed.blocksText = blocks.toString();
        return parsed;
    }

    private String readNextNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty()) return line;
        }
        return null;
    }

    private void renderPyramid(char[][][] pyramid) {
        if (!boardContainer.getChildren().contains(boardGrid)) {
            boardContainer.getChildren().setAll(boardGrid);
        }
        boardGrid.getChildren().clear();
        boardGrid.setHgap(0);
        boardGrid.setVgap(0);
        int n = pyramid.length - 1;
        int cellSize = 36;
        int radius = 16;
        int connectorThickness = radius * 2 - 4;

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
                    boardGrid.add(cellPane, c, displayRow);
                }
                displayRow++;
            }
        }
    }

    private Paint glossyPaint(Color base) {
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

    @FXML
    private void onClearClicked() {
        nField.clear(); mField.clear(); pField.clear();
        blocksArea.clear(); customBoardArea.clear();
        boardContainer.getChildren().setAll(boardGrid);
        boardGrid.getChildren().clear();
        statusLabel.setText("Siap.");
        timeLabel.setText("Waktu: -");
        casesLabel.setText("Iterasi: -");
        saveBox.setVisible(false);
        currentSolvedBoard = null;
        currentPyramidResult = null;
    }

    private static class ParsedInput {
        int n;
        int m;
        int p;
        String mode;
        String customBoard;
        String blocksText;
    }


    @FXML
    private void onSaveTxtClicked() {
        String fileName = saveNameField != null ? saveNameField.getText().trim() : "";
        if (fileName.isEmpty()) {
            statusLabel.setText("Nama file belum diisi.");
            statusLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
            return;
        }
        if (currentSolvedBoard != null) {
            Storage.Information info = Solve.getInfo();
            Save.saveTxt(currentSolvedBoard, info, fileName);
            statusLabel.setText("TXT disimpan ke Data/Output.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else if (currentPyramidResult != null) {
            Save.saveTxtPyramid(currentPyramidResult.pyramid, currentPyramidResult.info, fileName);
            statusLabel.setText("TXT disimpan ke Data/Output.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void onSaveImgClicked() {
        String fileName = saveNameField != null ? saveNameField.getText().trim() : "";
        if (fileName.isEmpty()) {
            statusLabel.setText("Nama file belum diisi.");
            statusLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
            return;
        }
        if (currentSolvedBoard != null) {
            Save.savePng(currentSolvedBoard, fileName);
            statusLabel.setText("PNG disimpan ke Data/Output.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else if (currentPyramidResult != null) {
            Save.savePngPyramid(currentPyramidResult.pyramid, fileName);
            statusLabel.setText("PNG disimpan ke Data/Output.");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        }
    }
}
