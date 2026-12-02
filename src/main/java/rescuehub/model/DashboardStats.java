package rescuehub.model;

/** Показатели главного экрана; всегда вычисляются из базы данных. */
public record DashboardStats(int activeLost, int activeFound, int pendingMatches, int confirmedPairs) {

    public boolean isDatabaseEmpty() {
        return activeLost == 0 && activeFound == 0 && pendingMatches == 0 && confirmedPairs == 0;
    }
}
