package rescuehub.model;

/** Тип объявления: животное потерялось или найдено. */
public enum ReportKind implements Labeled {
    LOST("Потерялся", "Потерялись"),
    FOUND("Найден", "Найдены");

    private final String label;
    private final String pluralLabel;

    ReportKind(String label, String pluralLabel) {
        this.label = label;
        this.pluralLabel = pluralLabel;
    }

    @Override
    public String label() {
        return label;
    }

    public String pluralLabel() {
        return pluralLabel;
    }

    /** Противоположный тип: для LOST — FOUND и наоборот. */
    public ReportKind opposite() {
        return this == LOST ? FOUND : LOST;
    }

    @Override
    public String toString() {
        return label;
    }
}
