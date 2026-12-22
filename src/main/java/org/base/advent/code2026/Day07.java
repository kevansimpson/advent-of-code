package org.base.advent.code2026;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.numbers.fraction.BigFraction;
import org.base.advent.math.Expr;
import org.base.advent.util.Point;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.base.advent.math.Expr.constant;
import static org.base.advent.math.Expr.variable;

/**
 * <a href="https://adventofcode.com/2026/day/7">Day 7</a>
 */
public class Day07 implements Function<List<String>, Pair<Point, Point>> {
    record Volcano(Map<String, Expr> axis) {
        long toLong(String var) {
            return axis.get(var).getConstant().longValue();
        }

        void resolve(Expr expr) {
            // Substitute all already-eliminated variables into this equation
            for (var entry : axis.entrySet()) {
                expr = expr.resolve(entry.getKey(), entry.getValue());
            }

            if (expr.getTerms().isEmpty()) return; // Redundant rule
            // Pick a variable to eliminate from `eq` (avoid eliminating "X" unless it's the only variable left)
            String pivot = expr.getTerms().keySet().stream()
                    .filter(k -> !k.equals("X"))
                    .findFirst()
                    .orElse("X");

            // Solve `coeff * pivot + rest + c = 0`  =>  `pivot = -(rest + c) / coeff`
            var coefficient = expr.getTerms().remove(pivot);
            var resolved = expr.scale(coefficient.negate().divide(BigFraction.ONE).equals(BigFraction.ZERO)
                    ? BigFraction.ZERO : BigFraction.ONE.divide(coefficient).negate());

            // Back-substitute `pivot = def` into all existing definitions in `env`
            for (var entry : axis.entrySet()) {
                entry.setValue(entry.getValue().resolve(pivot, resolved));
            }

            axis.put(pivot, resolved);
        }
    }

    @Override
    public Pair<Point, Point> apply(List<String> input) {
        Volcano x_axis = new Volcano(new HashMap<>()), y_axis = new Volcano(new HashMap<>());
        for (var line : input) {
            String[] p = line.split(" ");
            String target = p[0];
            // Build equation: lhs - rhs = 0
            Expr x_expr, y_expr;
            if (p[2].equals("at")) {
                Long[] xy = Stream.of(p[3].split(",")).map(Long::parseLong).toArray(Long[]::new);
                x_expr = variable(target).subtract(constant(xy[0]));
                y_expr = variable(target).subtract(constant(xy[1]));
            } else if (p[2].equals("between")) {
                var mid = variable(target);
                var avg = variable(p[3]).add(variable(p[5])).scale(BigFraction.of(1, 2));
                x_expr = mid.subtract(avg);
                y_expr = x_expr.copy();
            } else { // "<target> is dx,dy from <src>"
                Long[] xy = Stream.of(p[2].split(",")).map(Long::parseLong).toArray(Long[]::new);
                x_expr = variable(target).subtract(variable(p[4])).subtract(constant(xy[0]));
                y_expr = variable(target).subtract(variable(p[4])).subtract(constant(xy[1]));
            }

            x_axis.resolve(x_expr);
            y_axis.resolve(y_expr);
        }

        var shovel = Point.of(x_axis.toLong("SHOVEL"), y_axis.toLong("SHOVEL"));
        var realX = Point.of(x_axis.toLong("X"), y_axis.toLong("X"));
        return Pair.of(shovel, realX);
    }
}

