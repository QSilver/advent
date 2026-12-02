package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Extensions;

import java.util.Map;

import static java.util.stream.Collectors.toMap;
import static util.InputUtils.getFirstLine;
import static util.InputUtils.getFirstLineSplit;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent2 {
    // https://adventofcode.com/2026/day/2

    public static final String ROYGBV = "roygbv";

    public Long runP1(String file) {
        String input = getFirstLine(file);

        int current = 0;
        int pos = current;

        for (char c : input.toCharArray()) {
            int next = ROYGBV.indexOf(c);

            int delta = 0;
            if (next > current) {
                delta = next - current;
            }
            if (next == current) {
                delta += 6;
            }
            if (next < current) {
                delta = next - current + 6;
            }

            pos += delta;
            current = next;
        }

        return (long) pos;
    }


    public Long runP2(String file) {
        Map<String, Long> freq = getFirstLineSplit(file, "")
                .collect(toMap(key -> key, _ -> 1L, Long::sum));
        return ROYGBV.split("").stream()
                .mapToLong(c -> freq.getOrDefault(c, 0L) * 6 - 1)
                .sum() + 1;
    }
}
