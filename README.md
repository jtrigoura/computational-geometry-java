# Computational geometry in Java

Three small Swing programs and a closest-pair solver, all built on one tiny geometry library with no runtime dependencies.

| Squash game | Car animation | Campus map |
| --- | --- | --- |
| ![Squash game](docs/squash.png) | ![Car animation](docs/car.png) | ![Campus map](docs/map.png) |

| Demo | Geometry behind it |
| --- | --- |
| `squash` | Moving polygons and bounding-box collisions. Use the arrow keys. The ball speeds up every 5 points |
| `car` | A car made of polygons turns and drives along a route read from [`route.txt`](src/main/resources/route.txt) |
| `map` | Point-in-polygon tests by ray casting name the place under the mouse. The map is schematic |

[`ClosestPair`](src/main/java/io/github/jtrigoura/geometry/algorithms/ClosestPair.java) finds the smallest distance between any two points in O(n log n) by divide and conquer. The tests compare it with brute force on 200 random inputs, including many points with equal x values.

## Run it

Needs Java 17 or newer and Maven.

```bash
mvn package
java -jar target/computational-geometry-java-1.0.0.jar squash
java -jar target/computational-geometry-java-1.0.0.jar car
java -jar target/computational-geometry-java-1.0.0.jar map
```

## Layout

| Package | Contents |
| --- | --- |
| `core` | Immutable `Vec2`, `Polygon` and `Bounds` |
| `algorithms` | Closest pair of points |
| `apps` | The three demos. Game rules live in `SquashWorld`, apart from the drawing code, so they can be tested |

These began as computational geometry course projects at FIU and were later rewritten.
