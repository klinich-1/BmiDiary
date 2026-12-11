package ru.urfu.bmidiary.storage;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import ru.urfu.bmidiary.exception.InvalidMeasurementException;
import ru.urfu.bmidiary.model.BodyMeasurements;
import ru.urfu.bmidiary.model.MeasurementEntry;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public final class CsvHistoryRepository {
    private static final List<String> HEADER = List.of("date", "weight", "height");
    private static final CSVFormat INPUT = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).get();
    private static final CSVFormat OUTPUT = CSVFormat.DEFAULT.builder()
            .setHeader(HEADER.toArray(String[]::new)).get();

    private final Path file;

    public CsvHistoryRepository(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    public List<MeasurementEntry> load() throws IOException {
        try (var reader = Files.newBufferedReader(file); var parser = INPUT.parse(reader)) {
            if (!parser.getHeaderNames().equals(HEADER)) {
                throw new IOException("Ожидаются столбцы date, weight, height.");
            }

            List<MeasurementEntry> entries = new ArrayList<>();
            for (CSVRecord row : parser.getRecords()) {
                entries.add(readEntry(row));
            }
            return entries;
        } catch (NoSuchFileException e) {
            return List.of();
        } catch (UncheckedIOException e) {
            throw new IOException("Некорректный CSV: " + e.getCause().getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IOException("Некорректный заголовок CSV.", e);
        }
    }

    private MeasurementEntry readEntry(CSVRecord row) throws IOException {
        if (row.size() != HEADER.size()) {
            throw new IOException("Неверное количество столбцов в записи " + row.getRecordNumber() + ".");
        }
        try {
            LocalDate date = LocalDate.parse(row.get("date"));
            double weight = Double.parseDouble(row.get("weight"));
            double height = Double.parseDouble(row.get("height"));
            return new MeasurementEntry(date, new BodyMeasurements(weight, height));
        } catch (DateTimeParseException | NumberFormatException | InvalidMeasurementException e) {
            throw new IOException("Некорректные данные в записи " + row.getRecordNumber() + ".", e);
        }
    }

    public void save(List<MeasurementEntry> entries) throws IOException {
        Path temp = Files.createTempFile(file.getParent(), "history-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temp); var printer = new CSVPrinter(writer, OUTPUT)) {
                for (MeasurementEntry entry : entries) {
                    BodyMeasurements measurements = entry.measurements();
                    printer.printRecord(entry.date(), measurements.weight(), measurements.height());
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
