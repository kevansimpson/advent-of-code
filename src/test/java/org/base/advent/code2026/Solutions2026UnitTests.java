package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;
import org.base.advent.PuzzleTester;
import org.base.advent.util.Point;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Verify answers for AoC days in 2026.
 */
public class Solutions2026UnitTests extends PuzzleTester {
    private static final ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

    @Test
    public void verifyDay01() {
        testSolutions(new Day01(), readNumbers("/2026/input01.txt"),
                71020800, Pair::getLeft,
                31507434, Pair::getRight);
    }

    @Test
    public void verifyDay02() {
        testSolutions(new Day02(), readInput("/2026/input02.txt"),
                3270, Pair::getLeft,
                5431, Pair::getRight);
    }

    @Test
    public void verifyDay03() {
        testParallelSolutions(new Day03(pool), readLines("/2026/input03.txt"), 387, 1916);
    }

    @Test
    public void verifyDay04() {
        testSolutions(new Day04(), readLines("/2026/input04.txt"),
                7904, Pair::getLeft,
                1613, Pair::getRight);
    }

    @Test
    public void verifyDay05() {
        var day = new Day05(pool);
        testParallelSolutions(day, day.toButtons("[*9] [0->3] [/3] [*5] [5] [oct] [1->9] [9] [bksp]"),
                19872, 38115539);
    }

    @Test
    public void verifyDay06() {
        testParallelSolutions(new Day06(pool), readLines("/2026/input06.txt"), 
                "1487", Point.of(42,55));
    }

    @Test
    public void verifyDay07() {
        testSolutions(new Day07(), readLines("/2026/input07.txt"),
                Point.of(14381,17240), Pair::getLeft,
                Point.of(13215,14202), Pair::getRight);
    }

    @Test
    public void verifyDay08() {
        testParallelSolutions(new Day08(pool, 1402L, 16), "cthspkfg",
                "kpthpshfkpscgfkp", "cgfkspthcgffhscg");
    }

    @BeforeAll
    public static void start() {
        banner(2026);
    }

    @AfterAll
    public static void stop() {
        banner(2026);
    }
}
