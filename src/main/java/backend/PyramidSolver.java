package backend;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PyramidSolver {
    public static class Cell3 {
        int z;
        int r;
        int c;

        Cell3(int z, int r, int c) {
            this.z = z;
            this.r = r;
            this.c = c;
        }
    }

    public static class Piece3 {
        char id;
        List<Cell3> cells = new ArrayList<>();
        List<List<Cell3>> orientations = new ArrayList<>();
    }

    public static class Result {
        public final char[][][] pyramid;
        public final Storage.Information info;

        Result(char[][][] pyramid, Storage.Information info) {
            this.pyramid = pyramid;
            this.info = info;
        }
    }

    private static final List<int[][]> ROTATIONS = buildRotations();

    public static List<Piece3> parsePieces(BufferedReader br, int p) throws IOException {
        List<Piece3> pieces = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        Character currentId = null;
        int piecesAdded = 0;
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) {
                if (!lines.isEmpty()) {
                    pieces.add(buildPieceFromLines(currentId, lines));
                    piecesAdded++;
                    if (p > 0 && piecesAdded >= p) break;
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
                pieces.add(buildPieceFromLines(currentId, lines));
                piecesAdded++;
                if (p > 0 && piecesAdded >= p) break;
                lines.clear();
                currentId = lineId;
            }
            lines.add(line);
        }

        if (!lines.isEmpty() && (p <= 0 || piecesAdded < p)) {
            pieces.add(buildPieceFromLines(currentId, lines));
        }

        for (Piece3 piece : pieces) {
            piece.orientations = generateOrientations(piece.cells, true);
        }
        return pieces;
    }

    public static Result solve(int n, List<Piece3> pieces) {
        if (n <= 0 || pieces == null) return null;
        int totalCells = n * (n + 1) * (2 * n + 1) / 6;
        int pieceCells = 0;
        for (Piece3 p : pieces) {
            pieceCells += p.cells.size();
        }
        if (pieceCells != totalCells) return null;

        char[][][] pyr = new char[n + 1][][];
        for (int k = 1; k <= n; k++) {
            pyr[k] = new char[k][k];
            for (int r = 0; r < k; r++) {
                for (int c = 0; c < k; c++) {
                    pyr[k][r][c] = ' ';
                }
            }
        }

        long[] cases = new long[1];
        long start = System.nanoTime();
        boolean ok = dfs(pyr, n, pieces, 0, cases);
        if (!ok) return null;

        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        int iter = cases[0] > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) cases[0];
        int time = elapsedMs > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) elapsedMs;
        return new Result(pyr, new Storage.Information(iter, time));
    }

    public static String formatOutput(char[][][] pyr, int n) {
        StringBuilder sb = new StringBuilder();
        for (int z = 1; z <= n; z++) {
            for (int r = 0; r < z; r++) {
                for (int c = 0; c < z; c++) {
                    sb.append(pyr[z][r][c]);
                }
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private static boolean dfs(char[][][] pyr, int n, List<Piece3> pieces, int idx, long[] cases) {
        if (idx >= pieces.size()) return true;
        Piece3 piece = pieces.get(idx);
        int maxLayer = n;

        for (List<Cell3> orient : piece.orientations) {
            for (int baseZ = maxLayer; baseZ >= 1; baseZ--) {
                for (int baseR = 0; baseR < baseZ; baseR++) {
                    for (int baseC = 0; baseC < baseZ; baseC++) {
                        cases[0]++;
                        if (!canPlace(pyr, n, orient, baseZ, baseR, baseC)) continue;
                        place(pyr, orient, baseZ, baseR, baseC, piece.id);
                        if (dfs(pyr, n, pieces, idx + 1, cases)) return true;
                        unplace(pyr, orient, baseZ, baseR, baseC);
                    }
                }
            }
        }
        return false;
    }

    private static boolean canPlace(char[][][] pyr, int n, List<Cell3> cells, int baseZ, int baseR, int baseC) {
        for (Cell3 cell : cells) {
            int z = baseZ + cell.z - 1;
            int r = baseR + cell.r;
            int c = baseC + cell.c;
            if (z < 1 || z > n) return false;
            if (r < 0 || c < 0 || r >= z || c >= z) return false;
            if (pyr[z][r][c] != ' ') return false;
        }

        for (Cell3 cell : cells) {
            int z = baseZ + cell.z - 1;
            int r = baseR + cell.r;
            int c = baseC + cell.c;
            if (z >= n) continue;
            int zBelow = z + 1;
            if (!isFilledAfterPlacement(pyr, cells, baseZ, baseR, baseC, zBelow, r, c)) return false;
            if (!isFilledAfterPlacement(pyr, cells, baseZ, baseR, baseC, zBelow, r + 1, c)) return false;
            if (!isFilledAfterPlacement(pyr, cells, baseZ, baseR, baseC, zBelow, r, c + 1)) return false;
            if (!isFilledAfterPlacement(pyr, cells, baseZ, baseR, baseC, zBelow, r + 1, c + 1)) return false;
        }
        return true;
    }

    private static boolean isFilledAfterPlacement(char[][][] pyr, List<Cell3> cells,
                                                  int baseZ, int baseR, int baseC,
                                                  int z, int r, int c) {
        if (pyr[z][r][c] != ' ') return true;
        for (Cell3 cell : cells) {
            int cz = baseZ + cell.z - 1;
            int cr = baseR + cell.r;
            int cc = baseC + cell.c;
            if (cz == z && cr == r && cc == c) return true;
        }
        return false;
    }

    private static void place(char[][][] pyr, List<Cell3> cells, int baseZ, int baseR, int baseC, char id) {
        for (Cell3 cell : cells) {
            int z = baseZ + cell.z - 1;
            int r = baseR + cell.r;
            int c = baseC + cell.c;
            pyr[z][r][c] = id;
        }
    }

    private static void unplace(char[][][] pyr, List<Cell3> cells, int baseZ, int baseR, int baseC) {
        for (Cell3 cell : cells) {
            int z = baseZ + cell.z - 1;
            int r = baseR + cell.r;
            int c = baseC + cell.c;
            pyr[z][r][c] = ' ';
        }
    }

    private static char firstPieceChar(String line) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (Character.isLetter(c)) return c;
        }
        return 0;
    }

    private static Piece3 buildPieceFromLines(Character id, List<String> lines) {
        if (id == null) return new Piece3();
        Piece3 piece = new Piece3();
        piece.id = id;
        int minRow = Integer.MAX_VALUE;
        int minCol = Integer.MAX_VALUE;

        for (int r = 0; r < lines.size(); r++) {
            String line = lines.get(r);
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == id) {
                    piece.cells.add(new Cell3(1, r, c));
                    if (r < minRow) minRow = r;
                    if (c < minCol) minCol = c;
                }
            }
        }

        for (Cell3 cell : piece.cells) {
            cell.r -= minRow;
            cell.c -= minCol;
        }
        return piece;
    }

    private static List<List<Cell3>> generateOrientations(List<Cell3> base, boolean allowMirror) {
        List<List<Cell3>> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (int[][] rot : ROTATIONS) {
            addOrientation(result, seen, applyTransform(base, rot));
        }
        if (allowMirror) {
            List<Cell3> mirrored = mirrorX(base);
            for (int[][] rot : ROTATIONS) {
                addOrientation(result, seen, applyTransform(mirrored, rot));
            }
        }
        return result;
    }

    private static void addOrientation(List<List<Cell3>> result, Set<String> seen, List<Cell3> cells) {
        String sig = signature(cells);
        if (seen.add(sig)) result.add(cells);
    }

    private static List<Cell3> applyTransform(List<Cell3> base, int[][] rot) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        List<int[]> raw = new ArrayList<>();

        for (Cell3 cell : base) {
            int x = cell.c;
            int y = cell.r;
            int z = cell.z;
            int nx = rot[0][0] * x + rot[0][1] * y + rot[0][2] * z;
            int ny = rot[1][0] * x + rot[1][1] * y + rot[1][2] * z;
            int nz = rot[2][0] * x + rot[2][1] * y + rot[2][2] * z;
            raw.add(new int[] { nx, ny, nz });
            if (nx < minX) minX = nx;
            if (ny < minY) minY = ny;
            if (nz < minZ) minZ = nz;
        }

        List<Cell3> normalized = new ArrayList<>();
        for (int[] v : raw) {
            int x = v[0] - minX;
            int y = v[1] - minY;
            int z = v[2] - minZ;
            normalized.add(new Cell3(z + 1, y, x));
        }
        return normalized;
    }

    private static List<Cell3> mirrorX(List<Cell3> base) {
        List<Cell3> mirrored = new ArrayList<>();
        for (Cell3 cell : base) {
            mirrored.add(new Cell3(cell.z, cell.r, -cell.c));
        }
        return mirrored;
    }

    private static String signature(List<Cell3> cells) {
        List<String> coords = new ArrayList<>();
        for (Cell3 c : cells) {
            coords.add(c.z + "," + c.r + "," + c.c);
        }
        coords.sort(String::compareTo);
        StringBuilder sb = new StringBuilder();
        for (String s : coords) {
            sb.append(s).append(';');
        }
        return sb.toString();
    }

    private static List<int[][]> buildRotations() {
        List<int[][]> rotations = new ArrayList<>();
        int[][] axes = {
                { 1, 0, 0 }, { -1, 0, 0 },
                { 0, 1, 0 }, { 0, -1, 0 },
                { 0, 0, 1 }, { 0, 0, -1 }
        };

        for (int[] xAxis : axes) {
            for (int[] yAxis : axes) {
                if (dot(xAxis, yAxis) != 0) continue;
                int[] zAxis = cross(xAxis, yAxis);
                if (zAxis == null) continue;
                rotations.add(new int[][] { xAxis, yAxis, zAxis });
            }
        }
        return rotations;
    }

    private static int dot(int[] a, int[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static int[] cross(int[] a, int[] b) {
        int[] c = {
                a[1] * b[2] - a[2] * b[1],
                a[2] * b[0] - a[0] * b[2],
                a[0] * b[1] - a[1] * b[0]
        };
        int mag = Math.abs(c[0]) + Math.abs(c[1]) + Math.abs(c[2]);
        return mag == 0 ? null : c;
    }
}
