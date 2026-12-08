package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;

import java.util.function.Function;

/**
 * <a href="https://adventofcode.com/2026/day/2">Day 2</a>
 */
public class Day02 implements Function<String, Pair<Integer, Integer>> {
    private static final String WAYPOINTS = "roygbv";
    private static final int LEN = WAYPOINTS.length();

    @Override
    public Pair<Integer, Integer> apply(String input) {
        return Pair.of(distance(input), maxDistance(input));
    }

    int distance(String input) {
        int index = 0, dist = 0;
        for (char ch : input.toCharArray()) {
            int pos = WAYPOINTS.indexOf(ch);
            if (pos <= index) {
                dist += LEN;
            }
            dist += pos - index;
            index = pos;
        }

        return dist;
    }

    int maxDistance(String input) {
        //                                flip the order to move backwards, modulo to convert red's 6 to 0
        int worst = input.chars().map(c -> (LEN - WAYPOINTS.indexOf(c)) % LEN).max().orElse(0);
        return LEN * input.length() - worst;
    }
}

