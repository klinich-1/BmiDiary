package ru.urfu.bmidiary.service.calculation;

import ru.urfu.bmidiary.model.BodyMeasurements;
import ru.urfu.bmidiary.formula.BodyCalculator;

public class SurfaceAreaCalculation extends BodyCalculation {
    private final BodyMeasurements measurements;

    public SurfaceAreaCalculation(BodyMeasurements measurements) {
        super("Площадь поверхности тела", "кв. м");
        this.measurements = measurements;
    }

    @Override
    public double calculate() {
        return BodyCalculator.surfaceArea(measurements.weight(), measurements.height());
    }
}
