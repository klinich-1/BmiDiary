package ru.urfu.bmidiary.app;

import ru.urfu.bmidiary.exception.InsufficientMeasurementsException;
import ru.urfu.bmidiary.exception.InvalidMeasurementException;
import ru.urfu.bmidiary.formula.BodyCalculator;
import ru.urfu.bmidiary.model.BodyMeasurements;
import ru.urfu.bmidiary.model.MeasurementEntry;
import ru.urfu.bmidiary.service.MeasurementHistory;
import ru.urfu.bmidiary.service.calculation.BmiCalculation;
import ru.urfu.bmidiary.service.calculation.BodyCalculation;
import ru.urfu.bmidiary.service.calculation.SurfaceAreaCalculation;
import ru.urfu.bmidiary.service.calculation.TargetWeightCalculation;
import ru.urfu.bmidiary.storage.CsvHistoryRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class BmiDemo {
    public static void main(String[] args) {
        Path historyFile = Path.of("history.csv");
        CsvHistoryRepository repository = new CsvHistoryRepository(historyFile);
        MeasurementHistory history;
        try {
            history = new MeasurementHistory(repository.load());
        } catch (IOException e) {
            System.out.printf("Не удалось прочитать %s. %s%n", historyFile, e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }

            MenuAction action = MenuAction.fromInput(scanner.nextLine().trim());
            if (action == null) {
                System.out.println("Выберите пункт от 1 до 8.");
                continue;
            }

            try {
                switch (action) {
                    case CURRENT_BMI -> showCurrentBmi(scanner, history, repository);
                    case TARGET_WEIGHT -> showTargetWeight(scanner);
                    case SURFACE_AREA -> showSurfaceArea(scanner);
                    case EXAMPLES -> showExamples();
                    case ABOUT -> showAbout();
                    case HISTORY -> showHistory(history);
                    case COMPARE -> compareMeasurements(history);
                    case EXIT -> {
                        running = false;
                        System.out.println("До свидания!");
                    }
                }
            } catch (IOException e) {
                System.out.println("Измерение не сохранено в history.csv. " + e.getMessage());
            } catch (InvalidMeasurementException | IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        for (MenuAction action : MenuAction.values()) {
            System.out.println(action.getNumber() + ". " + action.getTitle());
        }
        System.out.print("Выберите пункт: ");
    }

    private static void showCurrentBmi(Scanner scanner, MeasurementHistory history,
                                       CsvHistoryRepository repository) throws IOException {
        BodyMeasurements measurements = readMeasurements(scanner);
        if (measurements == null) return;

        BodyCalculation calculation = new BmiCalculation(measurements);
        double bmi = calculation.calculate();
        System.out.printf("Результат: %s: %.2f, категория: %s%n",
                calculation.getResultName(), bmi, BodyCalculator.bmiCategory(bmi));
        MeasurementEntry entry = new MeasurementEntry(LocalDate.now(), measurements);
        var updatedEntries = new ArrayList<>(history.entries());
        updatedEntries.add(entry);
        repository.save(updatedEntries);
        history.add(entry);
        System.out.println("Измерение сохранено в историю.");
    }

    private static void showTargetWeight(Scanner scanner) {
        double height = readHeight(scanner);
        if (height == 0) return;

        double targetBmi = readNumber(scanner, "Заданный ИМТ (больше 0, до 100)");
        if (targetBmi == 0) return;

        printResult(new TargetWeightCalculation(height, targetBmi));
    }

    private static void showSurfaceArea(Scanner scanner) {
        BodyMeasurements measurements = readMeasurements(scanner);
        if (measurements == null) return;

        printResult(new SurfaceAreaCalculation(measurements));
    }

    private static void printResult(BodyCalculation calculation) {
        String unit = calculation.getUnit();
        String suffix = unit.isEmpty() ? "" : " " + unit;
        System.out.printf("%s: %.2f%s%n", calculation.getResultName(), calculation.calculate(), suffix);
    }

    private static BodyMeasurements readMeasurements(Scanner scanner) {
        double weight = readWeight(scanner);
        if (weight == 0) return null;

        double height = readHeight(scanner);
        if (height == 0) return null;

        return new BodyMeasurements(weight, height);
    }

    private static double readWeight(Scanner scanner) {
        while (true) {
            double weight = readNumber(scanner, "Вес в кг (больше 1, до 300)");
            if (weight == 0) return 0;

            try {
                BodyMeasurements.checkWeight(weight);
                return weight;
            } catch (InvalidMeasurementException e) {
                System.out.println("Ошибка: " + e.getMessage() + " Повторите ввод веса.");
            }
        }
    }

    private static double readHeight(Scanner scanner) {
        while (true) {
            double height = readNumber(scanner, "Рост в см (больше 40, до 250)");
            if (height == 0) return 0;

            try {
                BodyMeasurements.checkHeight(height);
                return height;
            } catch (InvalidMeasurementException e) {
                System.out.println("Ошибка: " + e.getMessage() + " Повторите ввод роста.");
            }
        }
    }

    private static double readNumber(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " или 0 для возврата в меню: ");
            if (!scanner.hasNextLine()) {
                return 0;
            }

            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Введите число. Повторите ввод.");
            }
        }
    }

    private static void showExamples() {
        BodyMeasurements sample = new BodyMeasurements(80, 180);
        BodyCalculation[] calculations = {
                new BmiCalculation(sample),
                new TargetWeightCalculation(sample.height(), 23),
                new SurfaceAreaCalculation(sample)
        };

        System.out.println("Примеры расчётов (80 кг, 180 см, заданный ИМТ 23):");
        for (BodyCalculation calculation : calculations) {
            printResult(calculation);
        }

        BodyMeasurements[] examples = {
                sample,
                new BodyMeasurements(90, 180),
                new BodyMeasurements(65, 170),
                new BodyMeasurements(75, 175),
                new BodyMeasurements(72, 180)
        };

        Arrays.sort(examples);
        System.out.println("Примеры по возрастанию текущего ИМТ:");
        for (BodyMeasurements measurements : examples) {
            System.out.printf("Вес: %.1f кг, рост: %.1f см, ИМТ: %.2f%n",
                    measurements.weight(), measurements.height(), BodyCalculator.bmi(measurements.weight(), measurements.height()));
        }
    }

    private static void showHistory(MeasurementHistory history) {
        var entries = history.entries();
        if (entries.isEmpty()) {
            System.out.println("История пока пуста. Добавьте измерение через пункт 1.");
            return;
        }
        for (MeasurementEntry entry : entries) {
            BodyMeasurements measurements = entry.measurements();
            System.out.printf("%s | вес: %.1f кг | рост: %.1f см | ИМТ: %.2f%n",
                    entry.date(), measurements.weight(), measurements.height(), BodyCalculator.bmi(measurements.weight(), measurements.height()));
        }
    }

    private static void compareMeasurements(MeasurementHistory history) {
        try {
            System.out.printf("Изменение ИМТ между двумя последними записями: %+.2f%n",
                    history.latestBmiChange());
        } catch (InsufficientMeasurementsException e) {
            System.out.println("Ошибка: " + e.getMessage() + " Добавьте их через пункт 1.");
        }
    }

    private static void showAbout() {
        System.out.println("История сохраняется в файле history.csv в папке запуска.");
        System.out.println("ИМТ = вес в кг / (рост в метрах)^2.");
        System.out.println("Вес по заданному ИМТ = заданный ИМТ * (рост в метрах)^2.");
        System.out.println("Площадь поверхности тела по формуле Мостеллера = корень из (рост в см * вес в кг / 3600), кв. м.");
        System.out.println("Примеры измерений сортируются по текущему ИМТ.");
        System.out.println("Результаты расчёта служат для справки.");
    }
}
