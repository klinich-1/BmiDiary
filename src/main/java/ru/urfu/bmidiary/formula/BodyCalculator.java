package ru.urfu.bmidiary.formula;

public final class BodyCalculator {
    private BodyCalculator() {
    }

    public static double bmi(double weight, double height) {
        double heightMeters = height / 100;
        return weight / (heightMeters * heightMeters);
    }

    public static double targetWeight(double height, double targetBmi) {
        if (!(targetBmi > 0 && targetBmi <= 100)) {
            throw new IllegalArgumentException("Недопустимый заданный ИМТ");
        }
        double heightMeters = height / 100;
        return targetBmi * heightMeters * heightMeters;
    }

    public static double surfaceArea(double weight, double height) {
        return Math.sqrt(height * weight / 3600);
    }

    public static String bmiCategory(double bmi) {
        if (bmi < 18.5) return "Недостаточный вес";
        if (bmi < 25) return "Нормальный вес";
        if (bmi < 30) return "Избыточный вес";
        return "Ожирение";
    }
}
