package rescuehub.model;

/**
 * Данные формы объявления «как ввёл пользователь» — ещё не проверенные.
 * Дата передаётся строкой, чтобы проверку формата выполнял сервис.
 */
public record ReportInput(
        ReportKind kind,
        Species species,
        AnimalSize size,
        AnimalColor color,
        District district,
        String eventDate,
        String description,
        String contact) {
}
