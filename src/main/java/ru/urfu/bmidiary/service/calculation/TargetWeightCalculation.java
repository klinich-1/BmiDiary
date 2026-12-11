package ru.urfu.bmidiary.service.calculation;

import ru.urfu.bmidiary.formula.BodyCalculator;
import ru.urfu.bmidiary.model.BodyMeasurements;

public class TargetWeightCalculation extends BodyCalculation {
    private final double height;
    private final double targetBmi;

    public TargetWeightCalculation(double height, double targetBmi) {
        super("Расчётный вес", "кг");
        this.height = height;
        this.targetBmi = targetBmi;
    }

    @Override
    public double calculate() {
        BodyMeasurements.checkHeight(height);
        return BodyCalculator.targetWeight(height, targetBmi);
    }
}
