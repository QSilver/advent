package advent2026;

import lombok.NonNull;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.BreadthFirstIterator;
import util.Extensions;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static advent2026.Advent5.FUNC.*;
import static com.google.common.collect.Sets.newHashSet;
import static java.lang.Integer.parseInt;
import static java.lang.Integer.toOctalString;
import static util.InputUtils.readSplitLine;
import static util.Util.generateCombinations;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent5 {
    // https://adventofcode.com/2026/day/5

    public Long runP1(String file) {
        List<Button> buttons = readSplitLine(file)
                .map(Advent5::getButton)
                .toList();

        long sum = 0L;
        Set<Integer> seen = newHashSet();
        for (int toPress = 1; toPress <= 3; toPress++) {
            List<List<Button>> combinations = generateCombinations(toPress, buttons, true);
            for (List<Button> list : combinations) {
                int display = 0;
                for (Button button : list) {
                    display = button.apply(display);
                }

                if (!seen.contains(display)) {
                    seen.add(display);
                    sum += display;
                }
            }
        }

        return sum;
    }

    private static @NonNull Button getButton(String s) {
        String replace = s.replace("[", "").replace("]", "");
        if (replace.contains("*")) {
            return new Button(MULT, parseInt(replace.substring(1)), null);
        }
        if (replace.contains("/")) {
            return new Button(DIV, parseInt(replace.substring(1)), null);
        }
        if (replace.contains("->")) {
            return new Button(SWAP, parseInt(replace.substring(0, 1)), parseInt(replace.substring(3, 4)));
        }
        if (replace.contains("oct")) {
            return new Button(OCT, null, null);
        }
        if (replace.contains("bksp")) {
            return new Button(BKSP, null, null);
        }
        return new Button(APPEND, parseInt(replace), null);
    }

    public record Button(FUNC func, Integer digit, Integer digit2) {
        @Override
        public @NonNull String toString() {
            return "Button{" + func + ", " + digit + ", " + digit2 + '}';
        }

        public int apply(int existing) {
            return switch (func) {
                case APPEND -> existing * 10 + digit;
                case MULT -> existing * digit;
                case DIV -> existing / digit;
                case SWAP -> parseInt((existing + "").replace(digit + "", digit2 + ""));
                case OCT -> parseInt(toOctalString(existing));
                case BKSP -> existing / 10;
            };
        }
    }

    public enum FUNC {
        APPEND,
        MULT,
        DIV,
        SWAP,
        OCT,
        BKSP
    }

    public Long runP2(String file) {
        List<Button> buttons = readSplitLine(file)
                .map(Advent5::getButton)
                .toList();

        Graph<Integer, DefaultEdge> graph = new DefaultDirectedGraph<>(DefaultEdge.class);

        IntStream.range(0, 10000).forEach(graph::addVertex);
        IntStream.range(0, 10000).forEach(value -> buttons.stream()
                .map(button -> button.apply(value))
                .filter(integer -> integer < 10000)
                .forEach(integer -> graph.addEdge(value, integer)));


        long sum = 0;
        BreadthFirstIterator<Integer, DefaultEdge> reachable = new BreadthFirstIterator<>(graph, 0);
        while (reachable.hasNext()) {
            sum += reachable.next();
        }
        return sum;
    }
}
