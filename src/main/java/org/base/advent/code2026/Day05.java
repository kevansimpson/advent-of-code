package org.base.advent.code2026;

import org.base.advent.ParallelSolution;

import java.util.*;
import java.util.concurrent.ExecutorService;

import static java.lang.Integer.parseInt;

/**
 * <a href="https://adventofcode.com/2026/day/5">Day 5</a>
 */
public class Day05 extends ParallelSolution<List<String>> {
    public Day05(ExecutorService pool) {
        super(pool);
    }

    @Override
    public Object solvePart1(List<String> buttons) {
        Set<Integer> unique = new HashSet<>();
        LinkedList<String> perm = new LinkedList<>();
        for (String b1 : buttons) {
            perm.add(b1);
            unique.add(pressButtons(perm, 0));
            for (String b2 : buttons) {
                perm.add(b2);
                unique.add(pressButtons(perm, 0));
                for (String b3 : buttons) {
                    perm.add(b3);
                    unique.add(pressButtons(perm, 0));
                    perm.removeLast();
                }
                perm.removeLast();
            }
            perm.removeLast();
        }

        return unique.stream().reduce(0, Integer::sum);
    }

    @Override
    public Object solvePart2(List<String> buttons) {
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new ArrayDeque<>();

        int display = 0;
        visited.add(display);
        queue.add(display);
        while (!queue.isEmpty()) {
            var current = queue.poll();
            for (String btn : buttons) {
                int next = pressButtons(List.of(btn), current);
                if (visited.add(next))
                    queue.add(next);
            }
        }

        return visited.stream().reduce(0, Integer::sum);
    }

    int pressButtons(List<String> buttons, int display) {
        for (String btn : buttons) {
            int backup = display;
            display = press(btn, display);
            if (display >= 10000)
                display = backup;
        }

        return display;
    }

    int press(String btn, int display) {
        switch (btn) {
            case "bksp" -> display /= 10;
            case "oct" -> display = parseInt(Long.toOctalString(display));
            default -> {
                if (btn.contains("->")) {
                    var str = String.valueOf(display);
                    var ix = btn.indexOf("->");
                    display = parseInt(str.replaceAll(btn.substring(0, ix), btn.substring(ix + 2)));
                }
                else if (btn.startsWith("*"))
                    display *= parseInt(btn.substring(1));
                else if (btn.startsWith("/"))
                    display /= parseInt(btn.substring(1));
                else if (display == 0L)
                    display = parseInt(btn);
                else
                    display = parseInt(display + btn);
            }
        }

        return display;
    }

    List<String> toButtons(String input) {
        return Arrays.stream(input.split(" "))
                .map(str -> str.substring(1).replaceAll("]", ""))
                .toList();
    }
}

