package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;
import org.base.advent.util.Point;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * <a href="https://adventofcode.com/2026/day/3">Day 3</a>
 */
public class Day03 implements Function<List<String>, Pair<Integer, Integer>> {
    @Override
    public Pair<Integer, Integer> apply(List<String> input) {
        int size = input.size();
        return Pair.of(countSquares(mapTrees(input, 1L), size), countRotatedSquares(mapTrees(input, 2L)));
    }

    public int countRotatedSquares(List<String> map) {
        return countRotatedSquares(mapTrees(map, 2L));
    }

    public int countRotatedSquares(Set<Point> trees) {
        Set<Set<Point>> unique = new HashSet<>();
        var list = new ArrayList<>(trees);
        for (int i = 0; i < list.size(); i++) {
            var c1 = list.get(i);
            for (int j = i + 1; j < list.size(); j++) {
                Set<Point> shape = new HashSet<>();
                shape.add(c1);
                var c3 = list.get(j);
                shape.add(c3);
                var mid = Point.of((c1.x + c3.x) / 2, (c1.y + c3.y) / 2);
                long dx = c1.x - mid.x, dy = c1.y - mid.y;
                var corner2 = Point.of(mid.x - dy, mid.y + dx);
                if (!shape.contains(corner2) && trees.contains(corner2)) {
                    shape.add(corner2);
                    var corner4 = Point.of(mid.x + dy, mid.y - dx);
                    if (!shape.contains(corner4) && trees.contains(corner4)) {
                        shape.add(corner4);
                        unique.add(Set.copyOf(shape));
                    }
                }
            }
        }

        return unique.size();
    }

    public int countSquares(List<String> map) {
        return countSquares(mapTrees(map, 1L), map.size());
    }

    public int countSquares(Set<Point> trees, int size) {
        int squaresFound = 0;
        // upper-left corner of any square
        for (Point tree : trees) {
            for (int y = tree.iy() + 1; y < size; y++) {
                Point lowerLeft = Point.of(tree.ix(), y);
                if (trees.contains(lowerLeft)) {
                    int side = y - tree.iy();
                    Point upperRight = Point.of(tree.ix() + side, tree.iy());
                    Point lowerRight = Point.of(tree.ix() + side, y);
                    if (trees.contains(upperRight) && // upper right
                            trees.contains(lowerRight)) { // lower right
                        squaresFound++;
                    }
                }
            }
        }

        return squaresFound;
    }

    Set<Point> mapTrees(List<String> map, long scale) {
        Set<Point> trees = new HashSet<>();
        for (int y = 0; y < map.size(); y++) {
            String row = map.get(y);
            for (int x = 0; x < map.size(); x++) {
                if (row.charAt(x) == '#')
                    trees.add(Point.of(x * scale, y * scale));
            }
        }

        return trees;
    }
}

