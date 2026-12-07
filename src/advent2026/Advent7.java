package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.SingularValueDecomposition;
import org.apache.commons.math3.util.Pair;
import org.knowm.xchart.*;
import util.Extensions;
import util.Point2D;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.google.common.collect.Lists.newArrayList;
import static com.google.common.collect.Maps.newHashMap;
import static com.google.common.collect.Sets.newHashSet;
import static java.lang.Long.parseLong;
import static util.InputUtils.fileStream;
import static util.InputUtils.replaceInFile;
import static util.Util.forEachTwo;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent7 {
    // https://adventofcode.com/2026/day/7

    public Long runP1(String file) {
        List<String> list = fileStream(file).toList();

        Map<String, QuantumPoint> quantumPointMap = newHashMap();
        for (String line : list) {
            String[] split = line.split(" ");

            if (split.length == 4) {
                quantumPointMap.put(split[0], new QuantumPoint(split));
                continue;
            } else if (split.length == 5) {
                quantumPointMap.put(split[0], new QuantumPoint(split[0], null, false, new DeltaFrom(split), null));
                continue;
            } else if (split.length == 6) {
                quantumPointMap.put(split[0], new QuantumPoint(split[0], null, false, null, new IsBetween(split)));
                continue;
            }
            throw new IllegalStateException("can't park there mate");
        }

        while (!quantumPointMap.get("SHOVEL").certain) {
            Iterator<Map.Entry<String, QuantumPoint>> iterator = quantumPointMap.entrySet().stream()
                    .filter(entry -> !entry.getValue().certain).iterator();

            Set<String> toRemove = newHashSet();
            while (iterator.hasNext()) {
                QuantumPoint current = iterator.next().getValue();

                if (current.deltaFrom != null) {
                    QuantumPoint other = quantumPointMap.get(current.deltaFrom.fromOther);
                    if (other == null) {
                        toRemove.add(current.label);
                        break;
                    }

                    if (other.certain) {
                        Point2D newPos = new Point2D(other.position.row() + current.deltaFrom.deltaX, other.position.col() + current.deltaFrom.deltaY);
                        QuantumPoint collapsed = new QuantumPoint(current.label, newPos, true, null, null);
                        quantumPointMap.put(current.label, collapsed);
                    }
                } else if (current.isBetween != null) {
                    QuantumPoint first = quantumPointMap.get(current.isBetween.first);
                    if (first == null) {
                        toRemove.add(current.label);
                        break;
                    }
                    QuantumPoint second = quantumPointMap.get(current.isBetween.second);
                    if (second == null) {
                        toRemove.add(current.label);
                        break;
                    }

                    if (first.certain && second.certain) {
                        Point2D newPos = new Point2D((first.position.row() + second.position.row()) / 2, (first.position.col() + second.position.col()) / 2);
                        QuantumPoint collapsed = new QuantumPoint(current.label, newPos, true, null, null);
                        quantumPointMap.put(current.label, collapsed);
                    }
                }
            }
            toRemove.forEach(quantumPointMap::remove);
        }

        QuantumPoint shovel = quantumPointMap.get("SHOVEL");
        System.out.println(shovel);
        return -1L;
    }

    public Long runP2(String file) {
        List<String> list = fileStream(file).toList();

        List<Equation> equations = newArrayList();
        for (String line : list) {
            String[] split = line.split(" ");
            String label = split[0];

            if (split.length == 4) {
                Point2D position = new QuantumPoint(split).position();
                equations.add(new Equation(label, position.row(), position.col()));
                continue;
            }

            if (split.length == 5) {
                DeltaFrom deltaFrom = new DeltaFrom(split);
                equations.add(new Equation(label, deltaFrom.deltaX, deltaFrom.deltaY)
                        .add(deltaFrom.fromOther, -1));
                continue;
            }

            if (split.length == 6) {
                IsBetween isBetween = new IsBetween(split);
                equations.add(new Equation(label, 0, 0)
                        .add(label, 1)
                        .add(isBetween.first, -1)
                        .add(isBetween.second, -1));
                continue;
            }
            throw new IllegalStateException("can't park there mate");
        }

        Point2D treasure = solve(equations);
        System.out.println(treasure);
        return -1L;
    }

    private static Point2D solve(List<Equation> equations) {
        Map<String, Integer> index = newHashMap();
        for (Equation equation : equations) {
            for (String label : equation.terms.keySet()) {
                index.putIfAbsent(label, index.size());
            }
        }

        RealMatrix coefficients = new Array2DRowRealMatrix(equations.size(), index.size());
        RealMatrix constants = new Array2DRowRealMatrix(equations.size(), 2);

        for (int row = 0; row < equations.size(); row++) {
            Equation equation = equations.get(row);
            for (Map.Entry<String, Long> term : equation.terms.entrySet()) {
                coefficients.setEntry(row, index.get(term.getKey()), term.getValue());
            }
            constants.setRow(row, new double[]{equation.x, equation.y});
        }

        RealMatrix solution = new SingularValueDecomposition(coefficients).getSolver().solve(constants);
        int column = index.get("X");
        return new Point2D((long) solution.getEntry(column, 0), (long) solution.getEntry(column, 1));
    }

    record Equation(Map<String, Long> terms, long x, long y) {
        Equation(String label, long x, long y) {
            this(newHashMap(), x, y);
            add(label, 1);
        }

        Equation add(String label, long coefficient) {
            terms.merge(label, coefficient, Long::sum);
            return this;
        }
    }

    private static void transitiveOverlaps(String file, Map<String, QuantumPointMultiDep> quantumPointMap) {
        List<Pair<QuantumPointMultiDep, QuantumPointMultiDep>> pairs = newArrayList();
        for (QuantumPointMultiDep point : quantumPointMap.values()) {
            forEachTwo(point.isBetween, (isBetween1, isBetween2) -> {
                QuantumPointMultiDep point1_1 = quantumPointMap.get(isBetween1.first);
                QuantumPointMultiDep point1_2 = quantumPointMap.get(isBetween1.second);
                QuantumPointMultiDep point2_1 = quantumPointMap.get(isBetween2.first);
                QuantumPointMultiDep point2_2 = quantumPointMap.get(isBetween2.second);

                if (point1_1.label.equals(point2_2.label) && point1_2.label.equals(point2_1.label)) {
                    return;
                }
                if (point1_1.label.equals(point2_1.label) && point1_2.label.equals(point2_2.label)) {
                    return;
                }

                if (point1_1.label.equals(point2_1.label)) {
                    pairs.add(new Pair<>(point1_2, point2_2));
                } else if (point1_1.label.equals(point2_2.label)) {
                    pairs.add(new Pair<>(point1_2, point2_1));
                } else if (point1_2.label.equals(point2_1.label)) {
                    pairs.add(new Pair<>(point1_1, point2_2));
                } else if (point1_2.label.equals(point2_2.label)) {
                    pairs.add(new Pair<>(point1_1, point2_1));
                }
            });
        }
        replaceOverlap(file, pairs);
    }

    private static int finishedCollapsingEarly(String file, Map<String, QuantumPointMultiDep> quantumPointMap, int oldCertain) {
        List<Map.Entry<String, QuantumPointMultiDep>> certain = quantumPointMap
                .entrySet().stream()
                .filter(entry -> entry.getValue().certain)
                .toList();
        if (certain.size() == oldCertain) {
            System.out.println("End of collapse after " + certain.size() + "/" + quantumPointMap.size());
            System.exit(0);
        }
        oldCertain = certain.size();

        sameCoordOverlap(file, certain);
        return oldCertain;
    }

    private static void sameCoordOverlap(String file, List<Map.Entry<String, QuantumPointMultiDep>> certain) {
        List<Pair<QuantumPointMultiDep, QuantumPointMultiDep>> overlap = newArrayList();
        forEachTwo(certain, (e1, e2) -> {
            if (e1.getValue().position.equals(e2.getValue().position) && !e1.getKey().equals(e2.getKey())) {
                overlap.add(new Pair<>(e1.getValue(), e2.getValue()));
            }
        });
        replaceOverlap(file, overlap);
    }

    private static void replaceOverlap(String file, List<Pair<QuantumPointMultiDep, QuantumPointMultiDep>> overlap) {
        for (Pair<QuantumPointMultiDep, QuantumPointMultiDep> pair : overlap) {
            replaceInFile(file, "\\b" + pair.getSecond().label + "\\b", pair.getFirst().label);
        }
        System.out.println("Replaced " + overlap.size() + " pairs");
    }

    private static void complementDeltaFrom(DeltaFrom deltaFrom, String label, Map<String, QuantumPointMultiDep> quantumPointMap) {
        DeltaFrom inverse = deltaFrom.inverse(label);
        if (quantumPointMap.get(deltaFrom.fromOther) != null) {
            quantumPointMap.get(deltaFrom.fromOther).deltaFrom.add(inverse);
        } else {
            QuantumPointMultiDep other = new QuantumPointMultiDep(deltaFrom.fromOther, null, false, newArrayList(inverse), newArrayList(), newArrayList());
            quantumPointMap.put(deltaFrom.fromOther, other);
        }
    }

    private static void complementIsBetween(IsBetween isBetween, String center, Map<String, QuantumPointMultiDep> quantumPointMap) {
        IsOpposite opposite1 = new IsOpposite(center, isBetween.second);
        IsOpposite opposite2 = new IsOpposite(center, isBetween.first);

        if (quantumPointMap.get(isBetween.first) != null) {
            quantumPointMap.get(isBetween.first).isOpposite.add(opposite1);
        } else {
            QuantumPointMultiDep other = new QuantumPointMultiDep(isBetween.first, null, false, newArrayList(), newArrayList(), newArrayList(opposite1));
            quantumPointMap.put(isBetween.first, other);
        }

        if (quantumPointMap.get(isBetween.second) != null) {
            quantumPointMap.get(isBetween.second).isOpposite.add(opposite2);
        } else {
            QuantumPointMultiDep other = new QuantumPointMultiDep(isBetween.second, null, false, newArrayList(), newArrayList(), newArrayList(opposite2));
            quantumPointMap.put(isBetween.second, other);
        }
    }

    record QuantumPoint(String label, Point2D position, boolean certain, DeltaFrom deltaFrom, IsBetween isBetween) {
        QuantumPoint(String[] split) {
            String[] coords = split[3].split(",");
            this(split[0], new Point2D(parseLong(coords[0]), parseLong(coords[1])), true, null, null);
        }
    }

    record DeltaFrom(String fromOther, long deltaX, long deltaY) {
        DeltaFrom(String[] split) {
            String[] coords = split[2].split(",");
            this(split[4], parseLong(coords[0]), parseLong(coords[1]));
        }

        public DeltaFrom inverse(String label) {
            return new DeltaFrom(label, -deltaX, -deltaY);
        }
    }

    record IsBetween(String first, String second) {
        IsBetween(String[] split) {
            this(split[3], split[5]);
        }
    }

    record IsOpposite(String center, String opposite) {
    }

    record QuantumPointMultiDep(String label, Point2D position, boolean certain, List<DeltaFrom> deltaFrom, List<IsBetween> isBetween, List<IsOpposite> isOpposite) {
        QuantumPointMultiDep(String[] split, boolean certain) {
            String[] coords = split[3].split(",");
            this(split[0], new Point2D(parseLong(coords[0]), parseLong(coords[1])), certain, newArrayList(), newArrayList(), newArrayList());
        }

        // update point with position, maintain dependencies
        public QuantumPointMultiDep update(QuantumPointMultiDep updated) {
            return new QuantumPointMultiDep(label, updated.position, true, deltaFrom, isBetween, isOpposite);
        }
    }

    private static void draw(Map<String, QuantumPointMultiDep> quantumPointMap) throws IOException {
        //config
        XYChart chart = new XYChartBuilder().width(800).height(600).title("Title").xAxisTitle("X").yAxisTitle("Y").build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setZoomEnabled(true);
        chart.getStyler().setToolTipsEnabled(true);

        // data
        List<Long> x = newArrayList();
        List<Long> y = newArrayList();
        quantumPointMap.values().forEach(quantumPoint -> {
            x.add(quantumPoint.position.row());
            y.add(quantumPoint.position.col());
            AnnotationText annotation = new AnnotationText(quantumPoint.label,
                    quantumPoint.position.row(),
                    quantumPoint.position.col() + 35, false);
            chart.addAnnotation(annotation);
        });

        // draw
        chart.addSeries("points", x, y);
        new SwingWrapper<>(chart).displayChart();
        System.in.read();
    }
}
