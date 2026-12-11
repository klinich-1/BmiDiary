package ru.urfu.bmidiary.model;

import java.time.LocalDate;

public record MeasurementEntry(LocalDate date, BodyMeasurements measurements) {
}
