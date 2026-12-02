package rescuehub.service;

import rescuehub.model.Report;
import rescuehub.model.ReportKind;
import rescuehub.model.ScoreBreakdown;

import java.time.temporal.ChronoUnit;

/**
 * Прозрачная система баллов без машинного обучения.
 * <ul>
 *     <li>район совпадает — 35;</li>
 *     <li>окрас совпадает — 30;</li>
 *     <li>от пропажи до нахождения прошло 0…7 дней включительно — 20;</li>
 *     <li>размер совпадает — 15.</li>
 * </ul>
 * Кандидат — допустимая пара с оценкой не ниже {@link #THRESHOLD}.
 * Все настраиваемые числа собраны здесь, интерфейс от них не зависит.
 */
public class MatchScorer {

    public static final int THRESHOLD = 50;
    public static final int DATE_WINDOW_DAYS = 7;

    public static final int DISTRICT_POINTS = 35;
    public static final int COLOR_POINTS = 30;
    public static final int DATE_POINTS = 20;
    public static final int SIZE_POINTS = 15;

    /**
     * Условия допуска: оба объявления активны, одно LOST, другое FOUND,
     * вид совпадает, дата нахождения не раньше даты пропажи.
     */
    public boolean isEligible(Report lost, Report found) {
        if (lost == null || found == null) {
            return false;
        }
        if (lost.kind() != ReportKind.LOST || found.kind() != ReportKind.FOUND) {
            return false;
        }
        if (!lost.isOpen() || !found.isOpen()) {
            return false;
        }
        if (lost.species() != found.species()) {
            return false;
        }
        return !found.eventDate().isBefore(lost.eventDate());
    }

    /** Расчёт баллов по признакам (допуск пары проверяется отдельно в {@link #isEligible}). */
    public ScoreBreakdown score(Report lost, Report found) {
        long days = ChronoUnit.DAYS.between(lost.eventDate(), found.eventDate());
        return new ScoreBreakdown(
                lost.district() == found.district() ? DISTRICT_POINTS : 0,
                lost.color() == found.color() ? COLOR_POINTS : 0,
                days >= 0 && days <= DATE_WINDOW_DAYS ? DATE_POINTS : 0,
                lost.size() == found.size() ? SIZE_POINTS : 0,
                days);
    }

    public boolean meetsThreshold(int score) {
        return score >= THRESHOLD;
    }

    /** Пара допустима и набирает не меньше порога. */
    public boolean isCandidate(Report lost, Report found) {
        return isEligible(lost, found) && meetsThreshold(score(lost, found).total());
    }
}
