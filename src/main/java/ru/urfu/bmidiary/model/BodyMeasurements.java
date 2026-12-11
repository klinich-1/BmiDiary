package ru.urfu.bmidiary.model;

import java.util.Objects;

import ru.urfu.bmidiary.exception.InvalidMeasurementException;
import ru.urfu.bmidiary.formula.BodyCalculator;

public record BodyMeasurements(double weight, double height)
        implements Comparable<BodyMeasurements> {

    public BodyMeasurements {
        checkWeight(weight);
        checkHeight(height);
    }

    public static void checkWeight(double weight) {
        if (!(weight > 1 && weight <= 300)) {
            throw new InvalidMeasurementException("Вес должен быть больше 1 и не больше 300 кг.");
        }
    }

    public static void checkHeight(double height) {
        if (!(height > 40 && height <= 250)) {
            throw new InvalidMeasurementException("Рост должен быть больше 40 и не больше 250 см.");
        }
    }

    @Override
    public int compareTo(BodyMeasurements other) {
        return Double.compare(
                BodyCalculator.bmi(weight, height),
                BodyCalculator.bmi(other.weight(), other.height())
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BodyMeasurements other)) {
            return false;
        }
        return Double.compare(weight, other.weight) == 0
                && Double.compare(height, other.height) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(weight, height);
    }

    @Override
    public String toString() {
        return "BodyMeasurements[weight=" + weight + ", height=" + height + "]";
    }
}
