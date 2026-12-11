package ru.urfu.bmidiary.service.calculation;

public abstract class BodyCalculation {
    private final String resultName;
    private final String unit;

    protected BodyCalculation(String resultName, String unit) {
        this.resultName = resultName;
        this.unit = unit;
    }

    public String getResultName() {
        return resultName;
    }

    public String getUnit() {
        return unit;
    }

    public abstract double calculate();
}
