package ru.urfu.bmidiary.service.calculation;

import ru.urfu.bmidiary.model.BodyMeasurements;
import ru.urfu.bmidiary.formula.BodyCalculator;

public class BmiCalculation extends BodyCalculation {
    private final BodyMeasurements measurements;

    public BmiCalculation(BodyMeasurements measurements) {
        super("ИМТ", "");
        this.measurements = measurements;
    }

    @Override
    public double calculate() {
        return BodyCalculator.bmi(measurements.weight(), measurements.height());
    }
}
