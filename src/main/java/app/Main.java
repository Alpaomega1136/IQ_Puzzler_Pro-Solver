package app;

import backend.Board;
import backend.PyramidSolver;
import backend.Solve;
import backend.Storage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String header = readNextNonEmptyLine(br);
        if (header == null) return;

        String[] parts = header.trim().split("\\s+");
        if (parts.length < 3) {
            System.out.println("Input tidak valid.");
            return;
        }

        int n = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int p = Integer.parseInt(parts[2]);

        String mode;
        if (parts.length >= 4) {
            mode = parts[3].trim();
        } else {
            String modeLine = readNextNonEmptyLine(br);
            if (modeLine == null) {
                System.out.println("Input tidak valid.");
                return;
            }
            mode = modeLine.trim();
        }
        mode = mode.toUpperCase();

        if ("PYRAMID".equals(mode)) {
            List<PyramidSolver.Piece3> pieces = PyramidSolver.parsePieces(br, p);
            PyramidSolver.Result result = PyramidSolver.solve(n, pieces);
            if (result == null) {
                System.out.println("Tidak ada solusi yang ditemukan");
                return;
            }
            System.out.print(PyramidSolver.formatOutput(result.pyramid, n));
            return;
        }

        Board.BoardData board;
        if ("CUSTOM".equals(mode)) {
            board = Board.createCustomBoard(n, m, br);
        } else {
            board = Board.createBoard(n, m);
        }

        Storage storage = new Storage();
        Storage.Block game = new Storage.Block();
        storage.inputBlock(game, br, p);

        Board.BoardData solved = Solve.solve(board, game);
        if (solved == null) {
            System.out.println("Tidak ada solusi yang ditemukan");
            return;
        }
        printBoardWithInfo(solved, Solve.getInfo());
    }

    private static String readNextNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty()) return line;
        }
        return null;
    }

    private static void printBoardWithInfo(Board.BoardData board, Storage.Information info) {
        StringBuilder sb = new StringBuilder();
        for (List<Board.Cell> row : board.grid) {
            for (Board.Cell cell : row) {
                char ch = cell.letter == '\0' ? '.' : cell.letter;
                sb.append(ch);
            }
            sb.append(System.lineSeparator());
        }
        if (info != null) {
            sb.append(System.lineSeparator());
            sb.append("Waktu pencarian: ").append(info.time).append(" ms");
            sb.append(System.lineSeparator()).append(System.lineSeparator());
            sb.append("Banyak kasus yang ditinjau: ").append(info.iteration);
        }
        System.out.print(sb.toString());
    }
}
