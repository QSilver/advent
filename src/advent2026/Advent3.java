package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Extensions;
import util.Point2D;

import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

import static com.google.common.collect.Sets.newHashSet;
import static java.lang.Math.abs;
import static util.InputUtils.get2DPoints;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent3 {
    // https://adventofcode.com/2026/day/3

    public Long runP1(String file) {
        return countTrees(file, false);
    }

    public Long runP2(String file) {
        return countTrees(file, true);
    }

    private long countTrees(String file, boolean diagonals) {
        List<Point2D> trees = get2DPoints(file, '#');

        long treeCount = 0;
        for (int i = 0; i < trees.size() - 1; i++) {
            for (int j = i + 1; j < trees.size(); j++) {
                Point2D tree1 = trees.get(i);
                Point2D tree2 = trees.get(j);

                if (tree1 != tree2) {
                    PointValidationPair pair = new PointValidationPair(tree1.row(), tree2.row(), tree1.col(), tree2.col());
                    HashSet<Point2D> candidateSet = getCandidatePoints(diagonals).apply(pair);
                    treeCount += new HashSet<>(trees).containsAll(candidateSet) ? 1 : 0;
                }
            }
        }

        return treeCount / 2;
    }

    Function<PointValidationPair, HashSet<Point2D>> getCandidatePoints(boolean diagonals) {
        return pair -> diagonals
                ? getOtherCorners(pair.x1, pair.x2, pair.y1, pair.y2)
                : getOppositeCorners(pair.x1, pair.x2, pair.y1, pair.y2);
    }

    private static HashSet<Point2D> getOppositeCorners(long x1, long x2, long y1, long y2) {
        if (x1 == x2 || y1 == y2) {
            return newHashSet();
        }

        if (abs(x2 - x1) != abs(y2 - y1)) {
            return newHashSet();
        }

        Point2D candidate1 = new Point2D(x1, y2);
        Point2D candidate2 = new Point2D(x2, y1);
        return newHashSet(candidate1, candidate2);
    }

    private static HashSet<Point2D> getOtherCorners(long x1, long x2, long y1, long y2) {
        long deltaR = x2 - x1;
        long deltaC = y2 - y1;

        Point2D candidate1 = new Point2D(x1 + deltaC, y1 - deltaR);
        Point2D candidate2 = new Point2D(x2 + deltaC, y2 - deltaR);
        return newHashSet(candidate1, candidate2);
    }

    record PointValidationPair(long x1, long x2, long y1, long y2) {

    }
}
