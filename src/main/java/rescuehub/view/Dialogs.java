package rescuehub.view;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Стандартные диалоги с русскими подписями кнопок. */
public final class Dialogs {

    private Dialogs() {
    }

    public static boolean confirm(Component parent, String title, String message, String yesText) {
        Object[] options = {yesText, "Отмена"};
        int answer = JOptionPane.showOptionDialog(parent, message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        return answer == 0;
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
