package rescuehub.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Объявление о потерянном или найденном животном.
 * Неизменяемый объект данных, не зависит от графического интерфейса.
 *
 * @param id        идентификатор (null для ещё не сохранённого объявления)
 * @param createdAt дата и время создания в формате "YYYY-MM-DD HH:MM:SS"
 */
public record Report(
        Long id,
        ReportKind kind,
        Species species,
        AnimalSize size,
        AnimalColor color,
        District district,
        LocalDate eventDate,
        String description,
        String contact,
        ReportStatus status,
        String createdAt) {

    public Report {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(species, "species");
        Objects.requireNonNull(size, "size");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(district, "district");
        Objects.requireNonNull(eventDate, "eventDate");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(contact, "contact");
        Objects.requireNonNull(status, "status");
    }

    public boolean isOpen() {
        return status == ReportStatus.OPEN;
    }

    public Report withId(long newId) {
        return new Report(newId, kind, species, size, color, district, eventDate,
                description, contact, status, createdAt);
    }

    /** Короткая подпись для списков и диалогов: «№3 Кошка, серый, Центральный, 2025-11-10». */
    public String shortTitle() {
        return "№" + id + " " + species.label() + ", " + color.label().toLowerCase()
                + ", " + district.label() + ", " + eventDate;
    }
}
