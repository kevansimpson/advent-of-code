package org.base.advent.code2026;

import org.base.advent.ParallelSolution;
import org.base.advent.util.Point;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static java.util.Comparator.comparingInt;

/**
 * <a href="https://adventofcode.com/2026/day/6">Day 6</a>
 */
public class Day06 extends ParallelSolution<List<String>> {
    record Light(String id, List<String> connections) {
        int size() {
            return connections.size();
        }

        boolean isCorner() {
            return size() == 2;
        }
    }

    @FunctionalInterface
    interface RotationRule extends BiFunction<Point, Integer, Point> {}

    // Your list of 8 orientations to iterate through
    @SuppressWarnings("SuspiciousNameCombination")
    static final List<RotationRule> ALL_8_ORIENTATIONS = List.of(
            (p, _) -> p,                                              // 0° (Original)
            (p, dim) -> Point.of(dim - 1 - p.y, p.x),              // 90° Clockwise
            (p, dim) -> Point.of(dim - 1 - p.x, dim - 1 - p.y), // 180°
            (p, dim) -> Point.of(p.y, dim - 1 - p.x),              // 270° Clockwise
            (p, dim) -> Point.of(dim - 1 - p.x, p.y),              // Flip Horizontal
            (p, dim) -> Point.of(p.x, dim - 1 - p.y),              // Flip Vertical
            (p, _) -> Point.of(p.y, p.x),                             // Diagonal Transpose
            (p, dim) -> Point.of(dim - 1 - p.y, dim - 1 - p.x)  // Anti-Diagonal
    );

    record Grid(int dim, Map<String, Point> points) {
        Grid rotate(RotationRule rule) {
            return new Grid(dim, points.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> rule.apply(e.getValue(), dim))));
        }
    }

    public Day06(ExecutorService pool) {
        super(pool);
    }

    @Override
    public Object solvePart1(List<String> input) {
        return findCenter(untangle(input));
    }

    @Override
    public Object solvePart2(List<String> input) {
        //        lights.forEach((id, l) -> System.out.printf("%s = %s%n", id, l));
        return positionLighting(untangle(input), "2026",
                Map.of("1", Point.of(47,30), "2", Point.of(29,59), "3", Point.of(56,35)));
    }

    Point positionLighting(Map<String, Light> lights, String targetId, Map<String, Point> startMap) {
        var grid = buildGrid(lights);
        var start = new ArrayList<>(startMap.entrySet());
        var e1 = start.getFirst();
        var e2 = start.get(1);
        var e3 = start.get(2);
        long dx12 = e2.getValue().x - e1.getValue().x, dy12 = e2.getValue().y - e1.getValue().y;
        long dx13 = e3.getValue().x - e1.getValue().x, dy13 = e3.getValue().y - e1.getValue().y;
//        long dx23 = e2.getValue().x - e3.getValue().x, dy23 = e2.getValue().y - e3.getValue().y;

        for (var rule : ALL_8_ORIENTATIONS) {
            var g = grid.rotate(rule);
            var pt1 = g.points.get(e1.getKey());
            var pt2 = g.points.get(e2.getKey());
            var pt3 = g.points.get(e3.getKey());
            if (dx12 == (pt2.x - pt1.x) && dy12 == (pt2.y - pt1.y) &&
                    dx13 == (pt3.x - pt1.x) && dy13 == (pt3.y - pt1.y)) {
                long offsetX = e1.getValue().x - pt1.x;
                long offsetY = e1.getValue().y - pt1.y;

                var target = g.points.get(targetId);
                return Point.of(target.x + offsetX, target.y + offsetY);
            }
        }

        return Point.ORIGIN;
    }

    Grid buildGrid(Map<String, Light> lights) {
        var dim = (int) Math.sqrt(lights.size());
        // find corner, build edges
        var corner = lights.values().stream().filter(Light::isCorner).findFirst().orElseThrow();
        var visited = new HashSet<>();
        List<List<String>> grid = new ArrayList<>();
        for (int i = 0; i < dim; i++)
            grid.add(new ArrayList<>());

        // build horizontal edge
        grid.getFirst().add(corner.id);
        visited.add(corner.id);
        var row = grid.getFirst();
        for (int i = 0; i < dim - 1; i++) {
            var current = row.get(i);
            var light = lights.get(current);
            var next = light.connections.stream()
                    .filter(c -> !visited.contains(c) && lights.get(c).size() < 4)
                    .max(comparingInt(l -> lights.get(l).size())).orElseThrow();
            row.add(next);
            visited.add(next);
        }

        // build vertical edge
        for (int i = 0; i < dim - 1; i++) {
            var current = grid.get(i).getFirst();
            var light = lights.get(current);
            var next = light.connections.stream()
                    .filter(c -> !visited.contains(c) && lights.get(c).size() < 4)
                    .max(comparingInt(l -> lights.get(l).size())).orElseThrow();
            grid.get(i + 1).add(next);
            visited.add(next);
        }
        // fill grid
        for (int c = 1; c < dim; c++)
            for (int r = 1; r < dim; r++) {
                var above = grid.get(c - 1).get(r);
                var aLight = lights.get(above);
                var left = grid.get(c).get(r - 1);
                var lLights = new HashSet<>(lights.get(left).connections);
                var next = aLight.connections.stream()
                        .filter(conn -> lLights.contains(conn) && !visited.contains(conn))
                        .distinct().findFirst().orElseThrow();
                grid.get(c).add(next);
                visited.add(next);
            }

        Map<String, Point> points = new HashMap<>();
        for (int c = 0; c < dim; c++)
            for (int r = 0; r < dim; r++)
                points.put(grid.get(c).get(r), Point.of(r, c));

        return new Grid(dim, points);
    }

    String findCenter(Map<String, Light> lights) {
        var center = lights;
        String centerId;
        while (true) {
            Set<String> outer = center.entrySet().stream()
                    .filter(e -> e.getValue().connections.size() < 4)
                    .map(Map.Entry::getKey).collect(Collectors.toSet());
            if (outer.size() == 1) {
                centerId = outer.iterator().next();
                break;
            }
            Map<String, Light> next = new HashMap<>();
            center.forEach((id, l) -> {
                if (!outer.contains(id)) {
                    next.put(id, new Light(id, l.connections.stream()
                            .filter(c -> !outer.contains(c))
                            .distinct()
                            .collect(Collectors.toCollection(ArrayList::new))));
                }
            });
            center = next;
        }

        return centerId;
    }

    void doubleMap(Map<String, Light> lights, String id, Set<String> newLights) {
        if (lights.containsKey(id))
            lights.get(id).connections.addAll(newLights);
        else
            lights.put(id, new Light(id, new ArrayList<>(newLights)));
    }

    Map<String, Light> untangle(List<String> input) {
        Map<String, Light> lights = new HashMap<>();
        for (String instruction : input) {
            String[] entry = instruction.split("-");
            var id = entry[0];
            Set<String> newLights = Arrays.stream(entry[1].split(",")).collect(Collectors.toCollection(HashSet::new));
            doubleMap(lights, id, newLights);
            newLights.forEach(newId -> doubleMap(lights, newId, new HashSet<>(Set.of(id))));
        }

        return lights;
    }
}

