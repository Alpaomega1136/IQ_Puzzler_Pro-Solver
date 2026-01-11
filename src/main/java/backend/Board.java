package backend;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Board {
    public static class Cell {
        public char letter;
        public boolean able;
        public boolean filled;
        public char id;

        Cell(char letter,boolean able, boolean filled, char id) {
            this.letter = letter;
            this.filled = filled;
            this.able = able;
            this.id = id;
        }

        static Cell empty() {
            return new Cell('.', true, false, '\0');
        }
    }

    public static class BoardData {
        public List<List<Cell>> grid = new ArrayList<>();

        BoardData(int rows, int cols) {
            for (int r = 0; r < rows; r++) {
                List<Cell> row = new ArrayList<>(cols);
                for (int c = 0; c < cols; c++) {
                    row.add(Cell.empty());
                }
                grid.add(row);
            }
        }
    }

    // Membuat board Default
    public static BoardData createBoard(int rows, int cols) {
        return new BoardData(rows, cols);
    }

    // Membuat board Custom
    public static BoardData createCustomBoard(int rows, int cols, BufferedReader br)throws IOException {
        BoardData board = createBoard(rows, cols);
        for (int r = 0; r < rows; r++) {
            String line = br.readLine();
            if (line == null) {
                throw new IOException("Not enough rows for custom board");
            }
            for (int c = 0; c < cols; c++) {
                char ch = c < line.length() ? line.charAt(c) : '.';
                Cell cell = board.grid.get(r).get(c);
                if (ch == 'X' || ch == 'x') {
                    cell.able = true;
                    cell.filled = false;
                    cell.letter = '.';
                    cell.id = '\0';
                } else {
                    cell.able = false;
                    cell.filled = true;
                    cell.letter = '#';
                    cell.id = '#';
                }
            }
        }
        return board;
    }

    // Penempatan piece ke dalam board
    public static BoardData fillPiece(BoardData board, Storage.Piece piece, int row, int col) {
        for (Storage.Data cell : piece.cells) {
            board = fillBoardCell(board, row + cell.y, col + cell.x, piece.id, piece.id);
        }
        return board;
    }

    // Cek apakah piece dapat diletakkan
    // kondisi : ada tempat dan tidak terisi
    public static boolean canPlacePiece(BoardData board, Storage.Piece piece, int row, int col) {
        if (board == null || piece == null) return false;
        int rows = board.grid.size();
        if (rows == 0) return false;
        int cols = board.grid.get(0).size();

        for (Storage.Data cell : piece.cells) {
            int r = row + cell.y;
            int c = col + cell.x;
            if (r < 0 || c < 0 || r >= rows || c >= cols) return false;
            Cell target = board.grid.get(r).get(c);
            if (!target.able || target.filled) return false;
        }
        return true;
    }

    // Penempatan koordinat piece ke dalam board
    private static BoardData fillBoardCell (BoardData board, int row, int col, char letter, char id){
        board.grid.get(row).get(col).letter = letter;
        board.grid.get(row).get(col).filled = true;
        board.grid.get(row).get(col).id = id;
        return board;
    }


}
