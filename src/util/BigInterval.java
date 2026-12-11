package util;

import lombok.With;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.google.common.collect.Lists.newArrayList;
import static java.math.BigInteger.ONE;
import static java.util.Comparator.comparing;

@With
public record BigInterval(BigInteger start, BigInteger end) {
    public BigInterval(long start, long end) {
        this(BigInteger.valueOf(start), BigInteger.valueOf(end));
    }

    public BigInteger count() {
        return end.subtract(start).add(ONE);
    }

    public boolean isEmpty() {
        return start.compareTo(end) > 0;
    }

    public static Set<BigInterval> merge(Set<BigInterval> intervals) {
        List<BigInterval> sorted = intervals.stream()
                .sorted(comparing(BigInterval::start))
                .toList();

        List<BigInterval> merged = newArrayList();
        for (BigInterval current : sorted) {
            if (!merged.isEmpty()) {
                BigInterval last = merged.getLast();
                // if overlaps
                if (current.start().compareTo(last.end().add(ONE)) <= 0) {
                    BigInterval appendToEnd = last.withEnd(last.end().max(current.end()));
                    merged.set(merged.size() - 1, appendToEnd);
                    continue;
                }
            }
            merged.add(current);
        }
        return merged.stream().collect(Collectors.toSet());
    }
}