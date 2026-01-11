package backend;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solve{
    private static long casesTried = 0;
    private static Storage.Information info = null;

    public static Storage.Information getInfo() {
        return info;
    }

    public static Board.BoardData solve(Board.BoardData board, Storage.Block game) {
        if (board == null || game == null) return null;
        if (!isSolveAble(board, game)) return null;
        casesTried = 0;
        long startTime = System.nanoTime();
        if (dfs(board, game.blocks, 0)) {
            long elapsedMs = (System.nanoTime() - startTime) / 1_000_000L;
            int iter = casesTried > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) casesTried;
            int time = elapsedMs > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) elapsedMs;
            info = new Storage.Information(iter, time);
            return board;
        }
        info = null;
        return null;
    }

    // Check if the board can be solved by the given blocks
    private static boolean isSolveAble(Board.BoardData board, Storage.Block game) {
        if (board == null || game == null) return false;
        int boardSlots = 0;
        for (int r = 0; r < board.grid.size(); r++) {
            for (int c = 0; c < board.grid.get(r).size(); c++) {
                if (board.grid.get(r).get(c).able) boardSlots++;
            }
        }

        int blockCells = 0;
        for (Storage.Piece piece : game.blocks) {
            blockCells += piece.cells.size();
        }

        return boardSlots == blockCells;
    }

    // Backtracking algorithm
    private static boolean dfs(Board.BoardData board, List<Storage.Piece> pieces, int index) {
        if (index >= pieces.size()) return true;
        Storage.Piece piece = pieces.get(index);
        List<Storage.Piece> orientations = generateOrientations(piece);
        int rows = board.grid.size();
        if (rows == 0) return false;
        int cols = board.grid.get(0).size();

        for (Storage.Piece oriented : orientations) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    casesTried++;
                    if (!Board.canPlacePiece(board, oriented, r, c)) continue;
                    Board.fillPiece(board, oriented, r, c);
                    if (dfs(board, pieces, index + 1)) return true;
                    clearPiece(board, oriented, r, c);
                }
            }
        }
        return false;
    }

    // Clear piece from board
    private static void clearPiece(Board.BoardData board, Storage.Piece piece, int row, int col) {
        for (Storage.Data cell : piece.cells) {
            int r = row + cell.y;
            int c = col + cell.x;
            Board.Cell target = board.grid.get(r).get(c);
            target.letter = '.';
            target.filled = false;
            target.id = '\0';
        }
    }

    // Generate all possible orientations of a piece
    private static List<Storage.Piece> generateOrientations(Storage.Piece piece) {
        List<Storage.Piece> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Storage.Piece current = normalizePiece(piece);

        for (int i = 0; i < 4; i++) {
            addOrientation(result, seen, current);
            addOrientation(result, seen, mirrorXPiece(current));
            current = rotatePiece(current);
        }
        return result;
    }

    private static void addOrientation(List<Storage.Piece> result, Set<String> seen, Storage.Piece piece) {
        if (piece == null) return;
        Storage.Piece normalized = normalizePiece(piece);
        String sig = pieceSignature(normalized);
        if (seen.add(sig)) result.add(normalized);
    }

    private static String pieceSignature(Storage.Piece piece) {
        List<String> coords = new ArrayList<>();
        for (Storage.Data cell : piece.cells) {
            coords.add(cell.x + "," + cell.y);
        }
        coords.sort(String::compareTo);
        StringBuilder sb = new StringBuilder();
        for (String coord : coords) {
            sb.append(coord).append(';');
        }
        return sb.toString();
    }

    private static Storage.Piece normalizePiece(Storage.Piece piece) {
        if (piece == null) return null;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (Storage.Data cell : piece.cells) {
            if (cell.x < minX) minX = cell.x;
            if (cell.y < minY) minY = cell.y;
        }
        Storage.Piece normalized = new Storage.Piece();
        normalized.id = piece.id;
        for (Storage.Data cell : piece.cells) {
            normalized.cells.add(new Storage.Data(cell.x - minX, cell.y - minY));
        }
        return normalized;
    }

    // // Mirror sb-X piece
    // private static Storage.Piece mirrorYPiece(Storage.Piece piece) {
    //     if (piece == null) return null;
    //     Storage.Piece mirrored = new Storage.Piece();
    //     mirrored.id = piece.id;
    //     int minX = Integer.MAX_VALUE;
    //     int minY = Integer.MAX_VALUE;
    //     for (Storage.Data cell : piece.cells) {
    //         int x = cell.x;
    //         int y = -cell.y;
    //         mirrored.cells.add(new Storage.Data(x, y));
    //         if (x < minX) minX = x;
    //         if (y < minY) minY = y;
    //     }
    //     for (Storage.Data cell : mirrored.cells) {
    //         cell.x -= minX;
    //         cell.y -= minY;
    //     }
    //     return mirrored;
    // }

    // Mirror sb-Y piece
    private static Storage.Piece mirrorXPiece(Storage.Piece piece) {
        if (piece == null) return null;
        Storage.Piece mirrored = new Storage.Piece();
        mirrored.id = piece.id;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (Storage.Data cell : piece.cells) {
            int x = -cell.x;
            int y = cell.y;
            mirrored.cells.add(new Storage.Data(x, y));
            if (x < minX) minX = x;
            if (y < minY) minY = y;
        }
        for (Storage.Data cell : mirrored.cells) {
            cell.x -= minX;
            cell.y -= minY;
        }
        return mirrored;
    }
    
    // Rotate piece counter clockwise 90 degree
    private static Storage.Piece rotatePiece(Storage.Piece piece) {
        if (piece == null) return null;
        Storage.Piece rotated = new Storage.Piece();
        rotated.id = piece.id;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (Storage.Data cell : piece.cells) {
            int x = -cell.y;
            int y = cell.x;
            rotated.cells.add(new Storage.Data(x, y));
            if (x < minX) minX = x;
            if (y < minY) minY = y;
        }
        if (rotated.cells.isEmpty()) return rotated;
        for (Storage.Data cell : rotated.cells) {
            cell.x -= minX;
            cell.y -= minY;
        }
        return rotated;
    }


}
