package rescuehub.model;

/** Окрас животного (общий список). */
public enum AnimalColor implements Labeled {
    BLACK("Чёрный"),
    WHITE("Белый"),
    GRAY("Серый"),
    BROWN("Коричневый"),
    MIXED("Смешанный"),
    OTHER("Другой");

    private final String label;

    AnimalColor(String label) {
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
