package org.base.advent.code2025;

import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.tuple.Pair;
import org.base.advent.util.Point;

import java.util.*;
import java.util.function.Function;

import static java.lang.Integer.parseInt;
import static org.base.advent.util.Util.splitByBlankLine;

/**
 * <a href="https://adventofcode.com/2025/day/12">Day 12</a>
 */
public class Day12 implements Function<List<String>, Pair<Long, Integer>> {
    record Region(int height, int width, int[] presents) {
        @Override
        public String toString() {
            return "Region(h="+ height +",w="+ width +",p="+ Arrays.toString(presents) +")";
        }
    }
    record XmasTree(List<List<Shape>> shapeVariants, List<Region> regions) {}

    @Override
    public Pair<Long, Integer> apply(List<String> input) {
        XmasTree tree = parseInput(input);
        long canFit = tree.regions.stream().filter(r -> canFitAllPresents(r, tree.shapeVariants)).count();
        return Pair.of(canFit, 0);
    }

    static boolean canFitAllPresents(Region region, List<List<Shape>> shapeVariants) {
        boolean[][] grid = new boolean[region.height][region.width];
        List<Integer> presentsToPlace = new ArrayList<>();

        for (int shapeId = 0; shapeId < region.presents.length; shapeId++) {
            for (int i = 0; i < region.presents[shapeId]; i++) {
                presentsToPlace.add(shapeId);
            }
        }

        System.out.println("Trying region " + region.height + "x" + region.width +
                " with " + presentsToPlace.size() + " presents");
        long start = System.currentTimeMillis();
        boolean result = backtrack(grid, presentsToPlace, shapeVariants, 0);
        System.out.println("  Result: " + result + " in " + (System.currentTimeMillis() - start) + "ms");
        return result;
//        return backtrack(grid, presentsToPlace, shapeVariants, 0);
    }

    static boolean backtrack(boolean[][] grid,
                             List<Integer> presentsToPlace,
                             List<List<Shape>> shapeVariants,
                             int index) {
        if (index >= presentsToPlace.size())
            return true;

        // Find first empty cell
        int targetRow = -1, targetCol = -1;
        outer:
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                if (!grid[row][col]) {
                    targetRow = row;
                    targetCol = col;
                    break outer;
                }
            }
        }

        if (targetRow == -1) return index >= presentsToPlace.size();

        int shapeId = presentsToPlace.get(index);

        for (Shape variant : shapeVariants.get(shapeId)) {
            // Try all positions where this variant would cover the target cell
            for (Point p : variant.points) {
                int placeRow = targetRow - (int)p.y;
                int placeCol = targetCol - (int)p.x;

                // Verify this placement actually covers targetRow, targetCol
                boolean coversTarget = false;
                for (Point check : variant.points) {
                    if (placeRow + (int)check.y == targetRow &&
                            placeCol + (int)check.x == targetCol) {
                        coversTarget = true;
                        break;
                    }
                }

                if (coversTarget && canPlace(grid, variant, placeRow, placeCol)) {
                    place(grid, variant, placeRow, placeCol);
                    if (backtrack(grid, presentsToPlace, shapeVariants, index + 1)) {
                        return true;
                    }
                    remove(grid, variant, placeRow, placeCol);
                }
            }
        }

        return false;
    }

    static boolean canPlace(boolean[][] grid, Shape variant, int row, int col) {
        for (Point p : variant.points) {
            int r = row + (int)p.y;
            int c = col + (int)p.x;

            if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length) {
                System.out.println("  Out of bounds: (" + r + "," + c + ")");
                return false;
            }
            if (grid[r][c]) {
                System.out.println("  Already occupied: (" + r + "," + c + ")");
                return false;
            }
        }
        System.out.println("Can place shape with " + variant.points.size() + " points at (" + row + "," + col + ")");
        return true;
    }

    static void place(boolean[][] grid, Shape variant, int row, int col) {
        System.out.println("Placing shape at (" + row + "," + col + ")");
        for (Point p : variant.points) {
            grid[row + (int)p.y][col + (int)p.x] = true;
        }
    }

    static void remove(boolean[][] grid, Shape variant, int row, int col) {
        for (Point p : variant.points) {
            grid[row + (int)p.y][col + (int)p.x] = false;
        }
    }

    XmasTree parseInput(List<String> input) {
        List<List<String>> chunks = splitByBlankLine(input);
        List<List<Shape>> shapeVariants = getShapeVariants(chunks);

        List<Region> regions = new ArrayList<>();
        for (String line : chunks.get(chunks.size() - 1)) {
            String[] parts = line.split(": ");
            String[] dims = parts[0].split("x");
            String[] counts = parts[1].split(" ");
            int[] presents = new int[counts.length];
            for (int c = 0; c < counts.length; c++)
                presents[c] = parseInt(counts[c]);
            regions.add(new Region(parseInt(dims[0]), parseInt(dims[1]), presents));
        }

        regions.forEach(System.out::println);
        return new XmasTree(shapeVariants, regions);
    }

    static List<List<Shape>> getShapeVariants(List<List<String>> chunks) {
        List<List<Shape>> shapeVariants = new ArrayList<>();

        for (int c = 0; c < chunks.size() - 1; c++) {
            List<String> chunk = chunks.get(c);
            chunk.remove(0); // skip index
            System.out.println("Parsing shape " + c + " from: " + chunk);
            Shape shape = new Shape(chunk, '#');
            System.out.println("  Shape has " + shape.points.size() + " points: " + shape.points);
            
            Shape flipped = shape.flip();
            Set<Shape> variants = new HashSet<>();
            variants.add(shape);
            variants.add(flipped);

            for (int i = 0; i < 3; i++) {
                shape = shape.rotate();
                variants.add(shape);
                flipped = flipped.rotate();
                variants.add(flipped);
            }
            shapeVariants.add(new ArrayList<>(variants));
        }
        return shapeVariants;
    }

    @EqualsAndHashCode
    static class Shape {
        List<Point> points;

        Shape(List<Point> list) {
            points = list;
        }

        Shape(List<String> input, char included) {
            this(new ArrayList<>());
            for (int y = 0; y < input.size(); y++) {  // Changed: don't reverse
                for (int x = 0; x < input.get(0).length(); x++) {
                    if (input.get(y).charAt(x) == included)
                        points.add(Point.of(x, y));
                }
            }
        }

        public Shape flip() {
            List<Point> flipped = new ArrayList<>();
            for (Point p : points) {
                flipped.add(new Point(-p.x, p.y));
            }
            return normalize(new Shape(flipped));
        }

        private Shape normalize(Shape shape) {
            if (shape.points.isEmpty()) return shape;

            long minX = Long.MAX_VALUE;
            long minY = Long.MAX_VALUE;
            for (Point p : shape.points) {
                minX = Math.min(minX, p.x);
                minY = Math.min(minY, p.y);
            }

            List<Point> normalized = new ArrayList<>();
            for (Point p : shape.points) {
                normalized.add(new Point(p.x - minX, p.y - minY));
            }
            return new Shape(normalized);
        }
        Shape rotate() {
            List<Point> rotated = new ArrayList<>();
            for (Point p : points) {
                rotated.add(new Point(-p.y, p.x));
            }
            return normalize(new Shape(rotated));
        }
    }
}

