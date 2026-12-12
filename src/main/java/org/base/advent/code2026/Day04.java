package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.function.Function;

/**
 * <a href="https://adventofcode.com/2026/day/4">Day 4</a>
 */
public class Day04 implements Function<List<String>, Pair<Integer, Integer>> {
    @Override
    public Pair<Integer, Integer> apply(List<String> input) {
        return Pair.of(
                input.parallelStream().mapToInt(this::reproduce).sum(),
                reproduce(String.join("", input)));
    }

    public int reproduce(String barcode) {
        int len = 1;
        while (!canRepeat(barcode, len))
            len++;

        return len;
    }

    boolean canRepeat(String barcode, int len) {
        for (int i = 0; i < len; i++) {
            char a = barcode.charAt(i);
            for (int ch = i + len; ch < barcode.length(); ch += len) {
                char b = barcode.charAt(ch);
                if (b != '?') {
                    if (a == '?')
                        a = b;
                    else if (a != b)
                        return false;
                } 
                    
            }
        }
        return true;
    }
}

