package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Extensions;
import util.Point2D;

import java.util.HashSet;
import java.util.List;

import static com.google.common.collect.Sets.newHashSet;
import static java.lang.Math.abs;
import static util.InputUtils.get2DPoints;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent3 {
    // https://adventofcode.com/2026/day/3

    public Long runP1(String file) {
        List<Point2D> trees = get2DPoints(file, '#');

        long treeCount = 0;
        for (int i = 0; i < trees.size() - 1; i++) {
            for (int j = i + 1; j < trees.size(); j++) {
                Point2D tree1 = trees.get(i);
                Point2D tree2 = trees.get(j);

                if (tree1 != tree2) {
                    long x1 = tree1.row();
                    long x2 = tree2.row();
                    long y1 = tree1.col();
                    long y2 = tree2.col();

                    if (x1 == x2 || y1 == y2) {
                        continue;
                    }

                    if (abs(x2 - x1) != abs(y2 - y1)) {
                        continue;
                    }

                    if (new HashSet<>(trees).containsAll(newHashSet(new Point2D(x1, y2), new Point2D(x2, y1)))) {
                        treeCount++;
                    }
                }
            }
        }
        return treeCount / 2;
    }


    public Long runP2(String file) {
        List<Point2D> trees = get2DPoints(file, '#');

        long treeCount = 0;
        for (int i = 0; i < trees.size() - 1; i++) {
            for (int j = i + 1; j < trees.size(); j++) {
                Point2D tree1 = trees.get(i);
                Point2D tree2 = trees.get(j);

                if (tree1 != tree2) {
                    long x1 = tree1.row();
                    long x2 = tree2.row();
                    long y1 = tree1.col();
                    long y2 = tree2.col();

                    long deltaR = x2 - x1;
                    long deltaC = y2 - y1;

                    Point2D candidate1 = new Point2D(x1 + deltaC, y1 - deltaR);
                    Point2D candidate2 = new Point2D(x2 + deltaC, y2 - deltaR);
                    if (new HashSet<>(trees).containsAll(newHashSet(candidate1, candidate2))) {
                        treeCount++;
                    }
                }
            }
        }

        return treeCount / 2;
    }
}
