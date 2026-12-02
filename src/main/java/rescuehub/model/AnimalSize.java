package rescuehub.model;

/** Размер животного. */
public enum AnimalSize implements Labeled {
    SMALL("Маленький"),
    MEDIUM("Средний"),
    LARGE("Крупный");

    private final String label;

    AnimalSize(String label) {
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
