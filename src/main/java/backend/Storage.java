package backend;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;

public class Storage {
    public static class Information{
        public final int iteration;
        public final int time;
        Information(int iteration, int time){
            this.iteration = iteration;
            this.time = time;
        }
    }

    public static class Data {
        int x, y;
        Data(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static class Piece {
        char id;
        List<Data> cells = new ArrayList<>();
    }

    public static class Block {
        List<Piece> blocks = new ArrayList<>();
    }

    public void inputBlock(Block game, BufferedReader br, int P) throws IOException {
        if (game == null) return;
        List<String> lines = new ArrayList<>();
        Character currentId = null;
        int piecesAdded = 0;
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) {
                if (!lines.isEmpty()) {
                    addPieceFromLines(game, currentId, lines);
                    piecesAdded++;
                    if (P > 0 && piecesAdded >= P) return;
                    lines.clear();
                    currentId = null;
                }
                continue;
            }

            char lineId = firstPieceChar(line);
            if (lineId == 0) {
                continue;
            }
            if (currentId == null) {
                currentId = lineId;
            } else if (lineId != currentId) {
                addPieceFromLines(game, currentId, lines);
                piecesAdded++;
                if (P > 0 && piecesAdded >= P) return;
                lines.clear();
                currentId = lineId;
            }
            lines.add(line);
        }

        if (!lines.isEmpty() && (P <= 0 || piecesAdded < P)) {
            addPieceFromLines(game, currentId, lines);
        }
    }

    private char firstPieceChar(String line) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (!Character.isWhitespace(c) && c != '.') return c;
        }
        return 0;
    }

    private void addPieceFromLines(Block game, Character id, List<String> lines) {
        if (id == null) return;
        Piece piece = new Piece();
        piece.id = id;
        int minRow = Integer.MAX_VALUE;
        int minCol = Integer.MAX_VALUE;

        for (int r = 0; r < lines.size(); r++) {
            String line = lines.get(r);
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == id) {
                    piece.cells.add(new Data(c, r));
                    if (r < minRow) minRow = r;
                    if (c < minCol) minCol = c;
                }
            }
        }

        if (piece.cells.isEmpty()) return;
        for (Data cell : piece.cells) {
            cell.x -= minCol;
            cell.y -= minRow;
        }
        game.blocks.add(piece);
    }

}
