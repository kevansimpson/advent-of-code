package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;
import org.base.advent.PuzzleTester;
import org.base.advent.util.Point;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for 2026 daily puzzle examples.
 */
public class Examples2026UnitTests extends PuzzleTester {
    private final ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

    @Test
    public void testDay01Examples() {
        List<Integer> nums = List.of(57, 57, 55, 57, 76, 78, 57, 45, 43, 78, 43,
                76, 43, 78, 57, 45, 57, 76, 43, 43, 76);
        testSolutions(new Day01(), nums, 186276, Pair::getLeft, 193050, Pair::getRight);
    }

    @Test
    public void testDay02Examples() {
        var day02 = new Day02();
        assertEquals(11, day02.distance("roygbv"));
        assertEquals(30, day02.distance("vbgyor"));
        assertEquals(35, day02.distance("vvvvvv"));

        assertEquals(33, day02.maxDistance("vrvbvg"));
        assertEquals(55, day02.maxDistance("groovyyoyo"));
        assertEquals(103, day02.maxDistance("roygbvroygbvroygbv"));
    }

    @Nested
    class Day03Examples {
        Day03 day03 = new Day03(pool);

        @Test
        public void testPart1() {
            // 1 square each
            List<String> map1 = List.of("#...#", ".....", ".....", ".....", "#...#");
            List<String> map2 = List.of(".#..#", ".....", ".....", ".#..#", ".....");
            List<String> map3 = List.of(".....", ".....", ".##..", ".##..", ".....");
            List<String> map4 = List.of("#.###", ".##.#", "##.##", ".#.#.", ".##.#");
            // 2 squares each
            List<String> map5 = List.of("#..#", ".##.", ".##.", "#..#");
            List<String> map6 = List.of("#...#", ".....", "..#.#", ".....", "#.#.#");
            List<String> map7 = List.of("#...#..", ".......", "..#...#", ".......", "#...#..", ".......", "..#...#");
            List<String> map8 = List.of(".##..", ".##.#", ".....", "#.##.", "..##.");
            // 5 squares (four small, one large)
            List<String> map9 = List.of("#.#.#", ".....", "#.#.#", ".....", "#.#.#");
            // 30 squares
            List<String> map10 = List.of("#####", "#####", "#####", "#####", "#####");

            List.of(map1, map2, map3, map4).forEach(
                    m -> assertEquals(1, day03.countSquares(m), m.toString()));
            List.of(map5, map6, map7, map8).forEach(
                    m -> assertEquals(2, day03.countSquares(m), m.toString()));
            assertEquals(5, day03.countSquares(map9));
            assertEquals(30, day03.countSquares(map10));
        }

        @Test
        public void testPart2() {
            // 1 square each
            List<String> map1 = List.of("#...#", ".....", ".....", ".....", "#...#");
            List<String> map2 = List.of(".#...", "....#", ".....", "#....", "...#.");
            List<String> map3 = List.of("..#..", ".....", "#...#", ".....", "..#..");
            List<String> map4 = List.of("....#..", ".......", "#......", ".......", "......#", ".......", "..#....");
            // 6 squares each (four small, one medium, one large)
            List<String> map5 = List.of("#..#..#", ".......", ".......", "#..#..#", ".......", ".......", "#..#..#");
            List<String> map6 = List.of("..#....", "....#..", ".#....#", "...#...", "#....#.", "..#....", "....#..");
            // 5 squares
            List<String> map7 = List.of("#.###", ".##.#", "##.##", ".#.#.", ".##.#");
            // 196 squares
            List<String> map8 = List.of("#######", "#######", "#######", "#######", "#######", "#######", "#######");

            List.of(map1, map2, map3, map4).forEach(
                    m -> assertEquals(1, day03.countRotatedSquares(m), m.toString()));
            List.of(map5, map6).forEach(
                    m -> assertEquals(6, day03.countRotatedSquares(m), m.toString()));
            assertEquals(5, day03.countRotatedSquares(map7));
            assertEquals(196, day03.countRotatedSquares(map8));
        }
    }

    @Test
    public void testDay04Examples() {
        List<String> barcodes = List.of("rgbrgbrgbr", "?rv", "o??v???y", "??bg?v??", "??b?????", "???");
        var day = new Day04();
        testSolutions(day, barcodes, 16, Pair::getLeft, 29, Pair::getRight);
        assertEquals(16,
                day.reproduce("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r"));
    }

    @Test
    public void testDay05Examples() {
        var day = new Day05(pool);
        testParallelSolutions(day, day.toButtons("[9] [*9] [/2] [1->9] [oct] [bksp]"),
                4268, 35332647);
    }

    @Test
    public void testDay06Examples() {
        List<String> instructions = List.of("7-8", "6-9,8", "1-4,6", "5-7,6,2", "9-2,4", "3-1", "8-3");
        var day = new Day06(pool);
        assertEquals("6", day.findCenter(day.untangle(instructions)));
        assertEquals(Point.of(12,22), day.positionLighting(
                day.untangle(instructions),
                "7",
                Map.of("1", Point.of(11,20), "2", Point.of(10,22), "3", Point.of(12,20))));
    }

    @Test
    public void testDay07Examples() {
        List<String> instructions = List.of(
                "X is at 0,0", // avoids part 2 spinning endlessly
                "A is at 10606,13707",
                "B is +17,-161 from A",
                "C is -91,+60 from D",
                "E is at 10379,13888",
                "G is +0,-0 from H",
                "SHOVEL is between F and C",
                "F is at 9960,13817",
                "D is between E and B");
        testSolutions(new Day07(), instructions,
                Point.of(10185,13797), Pair::getLeft, Point.ORIGIN, Pair::getRight);
    }

    @Test
    public void testDay08Examples() {
        testParallelSolutions(new Day08(pool, 60L, 8), "abcde",
                "dceacbed", "edebcaac");
    }
}
