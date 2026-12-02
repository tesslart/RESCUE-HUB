package rescuehub.model;

/**
 * Расшифровка оценки совпадения по четырём компонентам.
 * Число — совпадение признаков, а не вероятность того, что это одно животное.
 *
 * @param daysBetween сколько дней прошло от даты пропажи до даты нахождения
 */
public record ScoreBreakdown(
        int districtPoints,
        int colorPoints,
        int datePoints,
        int sizePoints,
        long daysBetween) {

    public int total() {
        return districtPoints + colorPoints + datePoints + sizePoints;
    }
}
