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

    /** Имена полей — ключи сообщений об ошибках проверки. */
    public static final String KIND = "kind";
    public static final String SPECIES = "species";
    public static final String SIZE = "size";
    public static final String COLOR = "color";
    public static final String DISTRICT = "district";
    public static final String EVENT_DATE = "eventDate";
    public static final String DESCRIPTION = "description";
    public static final String CONTACT = "contact";

    public static final int DESCRIPTION_MIN = 10;
    public static final int DESCRIPTION_MAX = 500;
    public static final int CONTACT_MIN = 3;
    public static final int CONTACT_MAX = 80;
}
