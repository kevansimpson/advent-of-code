package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;
import org.base.advent.PuzzleTester;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Unit tests for 2026 daily puzzle examples.
 */
public class Examples2026UnitTests extends PuzzleTester {
    private final ExecutorService pool = Executors.newSingleThreadExecutor();

    @Test
    public void testDay01Examples() {
        List<Integer> nums = List.of(57, 57, 55, 57, 76, 78, 57, 45, 43, 78, 43,
                76, 43, 78, 57, 45, 57, 76, 43, 43, 76);
        testSolutions(new Day01(), nums, 186276, Pair::getLeft, 193050, Pair::getRight);
    }
}
