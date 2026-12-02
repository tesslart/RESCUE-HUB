package rescuehub.model;

/** Статус совпадения. REJECTED и CONFIRMED — итоговые решения. */
public enum MatchStatus implements Labeled {
    PENDING("Ожидает проверки"),
    REJECTED("Отклонено"),
    CONFIRMED("Подтверждено");

    private final String label;

    MatchStatus(String label) {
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
