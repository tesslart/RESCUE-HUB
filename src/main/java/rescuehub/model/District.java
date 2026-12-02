package rescuehub.model;

/** Пять районов города, с которыми работает центр. */
public enum District implements Labeled {
    CENTRAL("Центральный"),
    NORTH("Северный"),
    SOUTH("Южный"),
    WEST("Западный"),
    EAST("Восточный");

    private final String label;

    District(String label) {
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
