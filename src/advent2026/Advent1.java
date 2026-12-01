package advent2026;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.Map;

import static java.util.Map.Entry.comparingByValue;
import static java.util.stream.Collectors.toMap;
import static util.InputUtils.fileStream;

@Slf4j
public class Advent1 {
    // https://adventofcode.com/2026/day/1

    private static @NonNull Map<Integer, Long> getFrequencies(String file) {
        return fileStream(file)
                .map(Integer::parseInt)
                .collect(toMap(key -> key, _ -> 1L, Long::sum));
    }

    private static @NonNull Long sortAndProduct(Map<Integer, Long> freq, Comparator<Map.Entry<Integer, Long>> entryComparator) {
        return freq.entrySet().stream()
                .sorted(entryComparator)
                .limit(3)
                .map(Map.Entry::getKey)
                .map(Long::valueOf)
                .reduce((l1, l2) -> l1 * l2)
                .orElseThrow();
    }

    public Long runP1(String file) {
        Map<Integer, Long> frequencies = getFrequencies(file);
        return sortAndProduct(frequencies, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));
    }


    public Long runP2(String file) {
        Map<Integer, Long> frequencies = getFrequencies(file);
        return sortAndProduct(frequencies, comparingByValue());
    }
}
