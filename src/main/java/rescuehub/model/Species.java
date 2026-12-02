package rescuehub.model;

/** Вид животного. */
public enum Species implements Labeled {
    DOG("Собака"),
    CAT("Кошка"),
    OTHER("Другое");

    private final String label;

    Species(String label) {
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
