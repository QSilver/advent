package advent2026;

import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import util.Extensions;

import java.util.List;

import static java.lang.Integer.parseInt;
import static util.InputUtils.fileStream;

@Slf4j
@ExtensionMethod(Extensions.class)
public class Advent8 {
    // https://adventofcode.com/2026/day/8

    public Long runP1(String file) {
        List<String> list = fileStream(file).toList();

        String seed = list.get(0).split(" ")[1];
        Integer start = parseInt(list.get(1).split(" ")[2]);
        Integer length = parseInt(list.get(2).split(" ")[2]);

        int step = 1;
        StringBuilder password = new StringBuilder(seed);
        while (password.length() < start + length) {
            password.append(new StringBuilder(password.substring(step - 1, 2 * step - 1)).reverse());
            step++;
        }

        long index = start - 1;
        System.out.println(password.substring((int) index, (int) (index + length)));
        return -1L;
    }

    public Long runP2(String file) {
        List<String> list = fileStream(file).toList();

        String seed = list.get(0).split(" ")[1];
        int start = parseInt(list.get(1).split(" ")[2]);
        int length = parseInt(list.get(2).split(" ")[2]);

        long add = 100_000_000_000_000L;
        long buffer = (long) Math.ceil(Math.sqrt((start + length) * 2)) * 2 + 30_000_000;


        int step = 1;
        StringBuilder password = new StringBuilder(seed);
        long skip = password.length();
        while (skip < start + add + length) {
            skip += step;

            if (password.length() <= buffer) {
                password.append(new StringBuilder(password.substring(step - 1, 2 * step - 1)).reverse());
            }

            step++;
        }
        step -= 1;
        password = new StringBuilder(password.substring(step - 1, 2 * step - 1)).reverse();

        long index = start + add - (skip - step) - 1;
        System.out.println(password.substring((int) index, (int) (index + length)));
        return -1L;
    }

}
