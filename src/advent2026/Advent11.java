package advent2026;

import lombok.extern.slf4j.Slf4j;
import util.BigInterval;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static advent2026.Advent11.ConditionType.GT;
import static advent2026.Advent11.ConditionType.LT;
import static advent2026.Advent11.InstructionType.ADD;
import static advent2026.Advent11.InstructionType.SUB;
import static com.google.common.collect.Sets.newHashSet;
import static java.math.BigInteger.ONE;
import static util.BigInterval.merge;
import static util.InputUtils.fileStream;

@Slf4j
public class Advent11 {
    // https://adventofcode.com/2026/day/11

    public Long runP1(String file) {
        List<Instruction> list = fileStream(file)
                .map(Instruction::new)
                .toList();

        BigInteger acc = BigInteger.valueOf(2026);
        for (Instruction instruction : list) {
            acc = instruction.apply(acc);
        }

        return acc.longValue();
    }

    public Long runP2(String file) {
        List<Instruction> list = fileStream(file)
                .map(Instruction::new)
                .toList();

        Set<BigInterval> intervals = newHashSet(new BigInterval(2026, 2026));

        for (Instruction instruction : list.reversed()) {
            Set<BigInterval> next = intervals.stream()
                    .map(instruction::inverse)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toSet());
            intervals = merge(next);
        }

        return intervals.stream()
                .map(BigInterval::count)
                .reduce(BigInteger.ZERO, BigInteger::add) // sum
                .longValueExact();
    }


    record Instruction(InstructionType type, BigInteger val, Condition condition) {
        Instruction(String line) {
            String[] split = line.split(" ");

            InstructionType instructionType = split[3].charAt(0) == '+' ? ADD : SUB;

            BigInteger val;
            if (instructionType == ADD) {
                val = new BigInteger(split[4]);
            } else {
                val = new BigInteger(split[2]);
            }

            Condition condition;
            if (split.length == 5) {
                condition = null;
            } else if (split.length == 9) {
                ConditionType conditionType = split[7].charAt(0) == '>' ? GT : LT;
                BigInteger conditionValue = new BigInteger(split[8]);
                condition = new Condition(conditionType, conditionValue);
            } else {
                throw new IllegalStateException();
            }

            this(instructionType, val, condition);
        }

        public BigInteger apply(BigInteger acc) {
            if (condition != null && !condition.satisfies(acc)) {
                return acc;
            }
            return type == ADD ? acc.add(val) : val.subtract(acc);
        }

        public Set<BigInterval> inverse(BigInterval acc) {
            BigInterval inversed = type == InstructionType.ADD
                    ? new BigInterval(acc.start().subtract(val), acc.end().subtract(val))
                    : new BigInterval(val.subtract(acc.end()), val.subtract(acc.start()));
            if (condition == null) {
                return newHashSet(inversed);
            }

            BigInterval applied = condition.clipSatisfying(inversed);
            BigInterval skipped = condition.clipFailing(acc);
            return Stream.of(applied, skipped)
                    .filter(interval -> !interval.isEmpty())
                    .collect(Collectors.toSet());
        }
    }

    record Condition(ConditionType type, BigInteger val) {
        boolean satisfies(BigInteger x) {
            int compareTo = x.compareTo(val);
            return type == GT ? compareTo > 0 : compareTo < 0;
        }

        BigInterval clipSatisfying(BigInterval interval) {
            return type == GT
                    ? interval.withStart(interval.start().max(val.add(ONE)))
                    : interval.withEnd(interval.end().min(val.subtract(ONE)));
        }

        BigInterval clipFailing(BigInterval interval) {
            return type == GT
                    ? interval.withEnd(interval.end().min(val))
                    : interval.withStart(interval.start().max(val));
        }
    }

    enum ConditionType {
        GT,
        LT
    }

    enum InstructionType {
        ADD,
        SUB
    }
}
