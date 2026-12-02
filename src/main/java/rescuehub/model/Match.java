package rescuehub.model;

/**
 * Совпадение (пара) потерянного и найденного объявления.
 *
 * @param decidedAt дата решения; null, пока статус PENDING
 */
public record Match(
        long id,
        long lostId,
        long foundId,
        int score,
        MatchStatus status,
        String createdAt,
        String decidedAt) {

    public boolean isPending() {
        return status == MatchStatus.PENDING;
    }

    public boolean involves(long reportId) {
        return lostId == reportId || foundId == reportId;
    }
}
