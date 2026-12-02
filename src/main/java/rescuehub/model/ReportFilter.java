package rescuehub.model;

/**
 * Параметры каталога: тип объявления, поиск по описанию, фильтры и сортировка.
 * Значение null у фильтра означает «все».
 */
public record ReportFilter(
        ReportKind kind,
        String query,
        District district,
        Species species,
        ReportStatus status,
        boolean newestFirst) {

    public static ReportFilter all(ReportKind kind) {
        return new ReportFilter(kind, "", null, null, null, true);
    }
}
