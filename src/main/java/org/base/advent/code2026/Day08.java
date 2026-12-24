package org.base.advent.code2026;

import org.base.advent.ParallelSolution;

import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * <a href="https://adventofcode.com/2026/day/8">Day 8</a>
 */
public class Day08 extends ParallelSolution<String> {
    private static final long BOOST = 100000000000000L;
    private final long start;
    private final int length;

    public Day08(ExecutorService pool, long start, int length) {
        super(pool);
        this.start = start;
        this.length = length;
    }

    @Override
    public String solvePart1(String seed) {
        return lookahead(seed, 0L);
    }

    @Override
    public String solvePart2(String seed) {
        return lookahead(seed, BOOST);
    }

    String lookahead(String seed, long boost) {
        long len = seed.length();
        long step = 0L;
        
        for (; step < Long.MAX_VALUE; step++) {
            len += (int) (step + 1L);
            if (len > (boost + start + length))
                break;
        }
        long[] indexes = new long[length];
        for (int i = 0; i < length; i++)
            indexes[i] = boost + start - 1 + i;

        for (; step >= 0; step--) {
            long sum = step - 1 + len, stepMax = sum - step, stepMin = sum - 2L * step;
            for (int i = 0; i < length; i++) {
                long ix = indexes[i];
                if (ix >= seed.length() && (ix >= stepMin && ix <= stepMax)) {
                    ix = sum - ix;
                    indexes[i] = ix;
                }
            }

            len -= (step + 1);
        }

        return LongStream.of(indexes)
                .mapToObj(ix -> String.valueOf(seed.charAt((int) ix))).collect(Collectors.joining());
    }
}

