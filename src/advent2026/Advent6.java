package advent2026;

import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DefaultUndirectedGraph;
import org.jgrapht.traverse.BreadthFirstIterator;
import util.Extensions;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.google.common.collect.Maps.newHashMap;
import static java.util.Map.Entry.comparingByValue;
import static util.InputUtils.fileStream;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent6 {
    // https://adventofcode.com/2026/day/6

    public Long runP1(String file) {
        Graph<Integer, DefaultEdge> graph = getGraph(file);
        Map<Integer, Map<Integer, Integer>> graphDistances = getGraphDistances(graph);
        return (long) getMiddleNode(graph, graphDistances);
    }

    @SneakyThrows
    public Long runP2(String file) {
        Graph<Integer, DefaultEdge> graph = getGraph(file);
        Map<Integer, Map<Integer, Integer>> graphDistances = getGraphDistances(graph);

        int middleNode = getMiddleNode(graph, graphDistances);

        Map<Integer, Integer> fromCenter = graphDistances.get(middleNode);
        Integer conerDist = fromCenter.entrySet().stream()
                .max(comparingByValue()).orElseThrow().getValue();

        Set<Integer> corners = fromCenter.entrySet().stream()
                .filter(entry -> Objects.equals(entry.getValue(), conerDist))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        Iterator<Integer> iterator = corners.iterator();
        Map<Integer, Integer> fromCorner1 = graphDistances.get(iterator.next());
        Integer dist11 = fromCorner1.get(1);
        Integer dist21 = fromCorner1.get(2);
        Integer dist31 = fromCorner1.get(3);
        Map<Integer, Integer> fromCorner2 = graphDistances.get(iterator.next());
        Integer dist12 = fromCorner2.get(1);
        Integer dist22 = fromCorner2.get(2);
        Integer dist32 = fromCorner2.get(3);
        // only one 40x40 square touches both; pinpoint center
        // 40, 46

        Integer dist2026_center = fromCenter.get(2026);
        Integer dist2_1 = fromCorner2.get(2026);
        // corner 2 is at 20,26 and dist 36 from point 2026
        // intersection dist 16 x 26 = 30,52

        // https://www.desmos.com/calculator/w30lrq3pei
        return 0L;
    }

    private static @NonNull Graph<Integer, DefaultEdge> getGraph(String file) {
        Graph<Integer, DefaultEdge> graph = new DefaultUndirectedGraph<>(DefaultEdge.class);
        fileStream(file).forEach(line -> {
            graph.addVertex(Integer.parseInt(line.split("-")[0]));
            line.split("-")[1].split(",").stream()
                    .map(Integer::parseInt)
                    .forEach(edge -> {
                        graph.addVertex(edge);
                        graph.addEdge(Integer.parseInt(line.split("-")[0]), edge);
                    });
        });
        return graph;
    }

    private static @NonNull Map<Integer, Map<Integer, Integer>> getGraphDistances(Graph<Integer, DefaultEdge> graph) {
        Map<Integer, Map<Integer, Integer>> graphDistances = newHashMap();
        graph.vertexSet().forEach(vertex -> {
            Map<Integer, Integer> nodeDistances = newHashMap();
            BreadthFirstIterator<Integer, DefaultEdge> iterator = new BreadthFirstIterator<>(graph, vertex);

            while (iterator.hasNext()) {
                Integer next = iterator.next();
                nodeDistances.put(next, iterator.getDepth(next));
            }
            graphDistances.put(vertex, nodeDistances);
        });
        return graphDistances;
    }

    private static int getMiddleNode(Graph<Integer, DefaultEdge> graph, Map<Integer, Map<Integer, Integer>> graphDistances) {
        int graphSize = (int) Math.sqrt(graph.vertexSet().size());
        int middleNode = 0;

        for (Map.Entry<Integer, Map<Integer, Integer>> entry : graphDistances.entrySet()) {
            boolean valid = true;
            for (Integer integer : entry.getValue().values()) {
                if (integer >= graphSize) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                middleNode = entry.getKey();
                break;
            }
        }
        return middleNode;
    }
}
