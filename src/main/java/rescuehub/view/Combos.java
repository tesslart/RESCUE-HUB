package rescuehub.view;

import javax.swing.JComboBox;

/** Выпадающие списки фильтров с пунктом «Все …» (означает null). */
final class Combos {

    private Combos() {
    }

    static JComboBox<Object> withAll(String allLabel, Object[] values) {
        JComboBox<Object> combo = new JComboBox<>();
        combo.addItem(allLabel);
        for (Object v : values) {
            combo.addItem(v);
        }
        return combo;
    }

    static <T> T selected(JComboBox<?> combo, Class<T> type) {
        Object value = combo.getSelectedItem();
        return type.isInstance(value) ? type.cast(value) : null;
    }
}
