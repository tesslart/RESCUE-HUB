package rescuehub.view;

import rescuehub.model.AnimalColor;
import rescuehub.model.AnimalSize;
import rescuehub.model.District;
import rescuehub.model.Report;
import rescuehub.model.ReportInput;
import rescuehub.model.ReportKind;
import rescuehub.model.Species;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Форма создания и редактирования объявления. Перечисления выбираются из списков,
 * ошибки показываются рядом с полями. Статус в форме не задаётся (при создании — всегда OPEN).
 */
public class ReportForm extends JDialog {

    public interface Listener {
        void onSave(ReportForm form, ReportInput input);
    }

    private final JComboBox<ReportKind> kind = new JComboBox<>(ReportKind.values());
    private final JComboBox<Species> species = new JComboBox<>(Species.values());
    private final JComboBox<AnimalSize> size = new JComboBox<>(AnimalSize.values());
    private final JComboBox<AnimalColor> color = new JComboBox<>(AnimalColor.values());
    private final JComboBox<District> district = new JComboBox<>(District.values());
    private final JTextField eventDate = new JTextField(12);
    private final JTextArea description = new JTextArea(5, 36);
    private final JTextField contact = new JTextField(36);
    private final JLabel descriptionCounter = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final JLabel generalError = Theme.label(" ", Theme.SMALL, Theme.ERROR);
    private final Map<String, JLabel> errorLabels = new HashMap<>();
    private final JButton saveButton = Theme.primaryButton("Сохранить");
    private final JButton cancelButton = Theme.secondaryButton("Отмена");
    private Listener listener;

    /** @param existing объявление для редактирования или null для нового */
    public ReportForm(Window owner, Report existing, ReportKind defaultKind) {
        super(owner, existing == null ? "Новое объявление" : "Изменение объявления №" + existing.id(),
                ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        int row = 0;
        row = addRow(form, row, "Тип объявления *", kind, ReportInput.KIND);
        row = addRow(form, row, "Вид животного *", species, ReportInput.SPECIES);
        row = addRow(form, row, "Размер *", size, ReportInput.SIZE);
        row = addRow(form, row, "Окрас *", color, ReportInput.COLOR);
        row = addRow(form, row, "Район *", district, ReportInput.DISTRICT);
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        datePanel.setOpaque(false);
        datePanel.add(eventDate);
        datePanel.add(Theme.label("  формат ГГГГ-ММ-ДД, не позже сегодняшней", Theme.SMALL, Theme.MUTED));
        row = addRow(form, row, "Дата происшествия *", datePanel, ReportInput.EVENT_DATE);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JPanel descriptionPanel = new JPanel(new BorderLayout(0, 2));
        descriptionPanel.setOpaque(false);
        descriptionPanel.add(new JScrollPane(description), BorderLayout.CENTER);
        descriptionPanel.add(descriptionCounter, BorderLayout.SOUTH);
        row = addRow(form, row, "Описание * (10–500)", descriptionPanel, ReportInput.DESCRIPTION);
        addRow(form, row, "Учебный контакт * (3–80)", contact, ReportInput.CONTACT);

        if (existing == null) {
            kind.setSelectedItem(defaultKind);
            species.setSelectedIndex(-1);
            size.setSelectedIndex(-1);
            color.setSelectedIndex(-1);
            district.setSelectedIndex(-1);
            eventDate.setText(LocalDate.now().toString());
        } else {
            kind.setSelectedItem(existing.kind());
            kind.setEnabled(false);
            species.setSelectedItem(existing.species());
            size.setSelectedItem(existing.size());
            color.setSelectedItem(existing.color());
            district.setSelectedItem(existing.district());
            eventDate.setText(existing.eventDate().toString());
            description.setText(existing.description());
            contact.setText(existing.contact());
        }
        updateCounter();
        description.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCounter();
            }
        });

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBorder(BorderFactory.createEmptyBorder(4, 18, 14, 18));
        buttons.add(generalError, BorderLayout.CENTER);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(cancelButton);
        right.add(saveButton);
        buttons.add(right, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);

        saveButton.addActionListener(e -> {
            if (listener != null) {
                listener.onSave(this, input());
            }
        });
        cancelButton.addActionListener(e -> dispose());
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    private int addRow(JPanel form, int row, String title, JComponent field, String errorKey) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(6, 0, 0, 12);
        form.add(Theme.label(title, Theme.BOLD, Theme.MUTED), c);

        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 0, 0);
        form.add(field, c);

        JLabel error = Theme.label(" ", Theme.SMALL, Theme.ERROR);
        errorLabels.put(errorKey, error);
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row + 1;
        c.anchor = GridBagConstraints.WEST;
        form.add(error, c);
        return row + 2;
    }

    private void updateCounter() {
        int length = description.getText().strip().length();
        descriptionCounter.setText(length + " / " + ReportInput.DESCRIPTION_MAX);
        descriptionCounter.setForeground(length > ReportInput.DESCRIPTION_MAX ? Theme.ERROR : Theme.MUTED);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public ReportInput input() {
        return new ReportInput(
                (ReportKind) kind.getSelectedItem(),
                (Species) species.getSelectedItem(),
                (AnimalSize) size.getSelectedItem(),
                (AnimalColor) color.getSelectedItem(),
                (District) district.getSelectedItem(),
                eventDate.getText(),
                description.getText(),
                contact.getText());
    }

    /** Блокирует повторное сохранение на время операции. */
    public void setSaving(boolean saving) {
        saveButton.setEnabled(!saving);
        cancelButton.setEnabled(!saving);
        saveButton.setText(saving ? "Сохранение…" : "Сохранить");
    }

    public void clearErrors() {
        errorLabels.values().forEach(l -> l.setText(" "));
        generalError.setText(" ");
    }

    public void showFieldErrors(Map<String, String> errors) {
        clearErrors();
        errors.forEach((field, message) -> {
            JLabel label = errorLabels.get(field);
            if (label != null) {
                label.setText(message);
            }
        });
        generalError.setText("Исправьте отмеченные поля.");
        pack();
    }

    public void showGeneralError(String message) {
        generalError.setText("<html>" + StatePanel.escape(message) + "</html>");
        pack();
    }
}
