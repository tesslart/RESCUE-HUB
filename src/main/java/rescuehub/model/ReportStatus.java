package rescuehub.model;

/** Статус объявления. RESOLVED и ARCHIVED — конечные состояния. */
public enum ReportStatus implements Labeled {
    OPEN("Активно"),
    RESOLVED("Завершено"),
    ARCHIVED("В архиве");

    private final String label;

    ReportStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
