package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;

import java.util.*;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * <a href="https://adventofcode.com/2026/day/1">Day 1</a>
 */
public class Day01 implements Function<List<Integer>, Pair<Integer, Integer>> {
    @Override
    public Pair<Integer, Integer> apply(List<Integer> input) {
        int[] counts = new int[1000];
        for (Integer num : input) {
            counts[num]++;
        }

        var sorted = IntStream.range(10, 1000)
                .filter(v -> counts[v] > 0)
                .boxed()
                .sorted(Comparator.comparingInt((Integer v) -> counts[v]))   // ascending
                .toList();
        int part1 = 1, part2 = 1;
        for (int i = 0, last = sorted.size() - 1; i < 3; i++) {
            part1 *= sorted.get(last - i);
            part2 *= sorted.get(i);
        }
        
        return Pair.of(part1, part2);
    }
}

