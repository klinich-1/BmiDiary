package ru.urfu.bmidiary.service;

import ru.urfu.bmidiary.exception.InsufficientMeasurementsException;
import ru.urfu.bmidiary.formula.BodyCalculator;
import ru.urfu.bmidiary.model.BodyMeasurements;
import ru.urfu.bmidiary.model.MeasurementEntry;

import java.util.ArrayList;
import java.util.List;

public class MeasurementHistory {
    private final List<MeasurementEntry> entries;

    public MeasurementHistory(List<MeasurementEntry> entries) {
        this.entries = new ArrayList<>(entries);
    }

    public void add(MeasurementEntry entry) {
        entries.add(entry);
    }

    public List<MeasurementEntry> entries() {
        return List.copyOf(entries);
    }

    public double latestBmiChange() throws InsufficientMeasurementsException {
        int count = entries.size();
        if (count < 2) {
            throw new InsufficientMeasurementsException(
                    "Для сравнения нужно минимум два измерения.");
        }
        BodyMeasurements previous = entries.get(count - 2).measurements();
        BodyMeasurements latest = entries.get(count - 1).measurements();
        double latestBmi = BodyCalculator.bmi(latest.weight(), latest.height());
        double previousBmi = BodyCalculator.bmi(previous.weight(), previous.height());
        return latestBmi - previousBmi;
    }
}
