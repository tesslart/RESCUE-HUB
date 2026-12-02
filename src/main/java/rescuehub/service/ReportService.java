package rescuehub.service;

import rescuehub.model.DashboardStats;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.model.ReportFilter;
import rescuehub.model.ReportInput;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.repository.MatchRepository;
import rescuehub.repository.ReportRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Объявления: проверка полей, создание, редактирование, архивирование, каталог и показатели. */
public class ReportService {

    public static final int DESCRIPTION_MIN = ReportInput.DESCRIPTION_MIN;
    public static final int DESCRIPTION_MAX = ReportInput.DESCRIPTION_MAX;
    public static final int CONTACT_MIN = ReportInput.CONTACT_MIN;
    public static final int CONTACT_MAX = ReportInput.CONTACT_MAX;

    private final TransactionManager tx;
    private final ReportRepository reports;
    private final MatchRepository matches;
    private final MatchService matchService;
    private final Clock clock;

    public ReportService(TransactionManager tx, ReportRepository reports, MatchRepository matches,
                         MatchService matchService, Clock clock) {
        this.tx = tx;
        this.reports = reports;
        this.matches = matches;
        this.matchService = matchService;
        this.clock = clock;
    }

    /**
     * Проверяет ввод и возвращает нормализованное объявление (пробелы по краям убраны, статус OPEN).
     * @throws ValidationException с сообщением для каждого ошибочного поля
     */
    public Report validate(ReportInput in) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (in.kind() == null) {
            errors.put(ValidationException.KIND, "Выберите тип объявления.");
        }
        if (in.species() == null) {
            errors.put(ValidationException.SPECIES, "Выберите вид животного.");
        }
        if (in.size() == null) {
            errors.put(ValidationException.SIZE, "Выберите размер.");
        }
        if (in.color() == null) {
            errors.put(ValidationException.COLOR, "Выберите окрас.");
        }
        if (in.district() == null) {
            errors.put(ValidationException.DISTRICT, "Выберите район.");
        }

        LocalDate date = null;
        String dateText = in.eventDate() == null ? "" : in.eventDate().strip();
        if (dateText.isEmpty()) {
            errors.put(ValidationException.EVENT_DATE, "Укажите дату происшествия.");
        } else {
            try {
                date = LocalDate.parse(dateText);
                if (date.isAfter(LocalDate.now(clock))) {
                    errors.put(ValidationException.EVENT_DATE, "Дата не может быть позже сегодняшней.");
                }
            } catch (DateTimeParseException e) {
                errors.put(ValidationException.EVENT_DATE, "Дата должна быть в формате ГГГГ-ММ-ДД, например 2025-11-10.");
            }
        }

        String description = in.description() == null ? "" : in.description().strip();
        if (description.isEmpty()) {
            errors.put(ValidationException.DESCRIPTION, "Описание не может быть пустым.");
        } else if (description.length() < DESCRIPTION_MIN || description.length() > DESCRIPTION_MAX) {
            errors.put(ValidationException.DESCRIPTION, "Описание: от " + DESCRIPTION_MIN + " до "
                    + DESCRIPTION_MAX + " символов (сейчас " + description.length() + ").");
        }

        String contact = in.contact() == null ? "" : in.contact().strip();
        if (contact.isEmpty()) {
            errors.put(ValidationException.CONTACT, "Укажите учебный контакт.");
        } else if (contact.length() < CONTACT_MIN || contact.length() > CONTACT_MAX) {
            errors.put(ValidationException.CONTACT, "Контакт: от " + CONTACT_MIN + " до "
                    + CONTACT_MAX + " символов (сейчас " + contact.length() + ").");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new Report(null, in.kind(), in.species(), in.size(), in.color(), in.district(),
                date, description, contact, ReportStatus.OPEN,
                LocalDateTime.now(clock).format(MatchService.TIMESTAMP));
    }

    /** Новое объявление; статус при создании всегда OPEN. */
    public Report create(ReportInput input) {
        Report report = validate(input);
        return tx.inTransaction(c -> report.withId(reports.insert(c, report)));
    }

    /**
     * Изменение признаков активного объявления. Тип (LOST/FOUND) и статус не меняются.
     * Связанные PENDING-пары пересчитываются в той же транзакции.
     */
    public Report update(long id, ReportInput input) {
        return tx.inTransaction(c -> {
            Report current = reports.findById(c, id)
                    .orElseThrow(() -> new ServiceException("Объявление №" + id + " не найдено."));
            if (!current.isOpen()) {
                throw new ServiceException("Завершённое объявление доступно только для просмотра.");
            }
            Report validated = validate(new ReportInput(current.kind(), input.species(), input.size(),
                    input.color(), input.district(), input.eventDate(), input.description(), input.contact()));
            Report updated = new Report(id, current.kind(), validated.species(), validated.size(),
                    validated.color(), validated.district(), validated.eventDate(), validated.description(),
                    validated.contact(), current.status(), current.createdAt());
            if (reports.updateAttributes(c, updated) != 1) {
                throw new ServiceException("Объявление уже не активно — изменения не сохранены.");
            }
            matchService.recalculatePending(c, id);
            return updated;
        });
    }

    /** Архивирование: объявление → ARCHIVED, все его ожидающие пары → REJECTED (одна транзакция). */
    public void archive(long id) {
        tx.inTransaction(c -> {
            if (reports.updateStatus(c, id, ReportStatus.OPEN, ReportStatus.ARCHIVED) != 1) {
                throw new ServiceException("Архивировать можно только активное объявление.");
            }
            matchService.rejectAllPendingFor(c, id);
            return null;
        });
    }

    public Report get(long id) {
        return tx.read(c -> reports.findById(c, id)
                .orElseThrow(() -> new ServiceException("Объявление №" + id + " не найдено.")));
    }

    public List<Report> list(ReportFilter filter) {
        return tx.read(c -> reports.find(c, filter));
    }

    public DashboardStats stats() {
        return tx.read(c -> new DashboardStats(
                reports.count(c, ReportKind.LOST, ReportStatus.OPEN),
                reports.count(c, ReportKind.FOUND, ReportStatus.OPEN),
                matches.count(c, MatchStatus.PENDING),
                matches.count(c, MatchStatus.CONFIRMED)));
    }
}
