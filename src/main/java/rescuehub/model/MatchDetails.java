package rescuehub.model;

/**
 * Совпадение вместе с обоими объявлениями и расшифровкой баллов — то, что показывает экран сравнения.
 */
public record MatchDetails(Match match, Report lost, Report found, ScoreBreakdown breakdown) {

    public int score() {
        return match.score();
    }
}
