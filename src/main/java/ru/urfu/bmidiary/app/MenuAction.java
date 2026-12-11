package ru.urfu.bmidiary.app;

public enum MenuAction {
    CURRENT_BMI("1", "Рассчитать текущий ИМТ"),
    TARGET_WEIGHT("2", "Рассчитать вес по заданному ИМТ"),
    SURFACE_AREA("3", "Рассчитать площадь поверхности тела"),
    EXAMPLES("4", "Показать примеры расчётов и сортировку измерений"),
    ABOUT("5", "О программе"),
    HISTORY("6", "Посмотреть историю измерений"),
    COMPARE("7", "Сравнить два последних измерения"),
    EXIT("8", "Выход");

    private final String number;
    private final String title;

    MenuAction(String number, String title) {
        this.number = number;
        this.title = title;
    }

    public String getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public static MenuAction fromInput(String input) {
        for (MenuAction action : values()) {
            if (action.number.equals(input)) {
                return action;
            }
        }
        return null;
    }
}
