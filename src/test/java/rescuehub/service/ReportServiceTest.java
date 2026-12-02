package rescuehub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.model.ReportFilter;
import rescuehub.model.ReportInput;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rescuehub.model.AnimalColor.GRAY;
import static rescuehub.model.AnimalSize.MEDIUM;
import static rescuehub.model.District.CENTRAL;
import static rescuehub.model.Species.CAT;

class ReportServiceTest {

    @TempDir
    Path tempDir;

    private TestApp app;

    @BeforeEach
    void setUp() {
        app = new TestApp(tempDir.resolve("test.db"));
    }

    @Test
    @DisplayName("Пустой и пробельный ввод отклоняется с сообщениями по полям")
    void blankInputIsRejected() {
        ReportInput blank = new ReportInput(null, null, null, null, null, "   ", "     ", "  \t ");
        ValidationException e = assertThrows(ValidationException.class, () -> app.reports.create(blank));
        assertEquals(8, e.fieldErrors().size());
        assertTrue(e.fieldErrors().get(ValidationException.DESCRIPTION).contains("пуст"));
    }

    @Test
    @DisplayName("Будущая дата и неверный формат даты отклоняются")
    void futureOrMalformedDateIsRejected() {
        ValidationException future = assertThrows(ValidationException.class, () ->
                app.reports.create(TestReports.input(ReportKind.LOST, CAT, CENTRAL, GRAY, MEDIUM, "2025-12-02")));
        assertTrue(future.fieldErrors().containsKey(ValidationException.EVENT_DATE));

        ValidationException malformed = assertThrows(ValidationException.class, () ->
                app.reports.create(TestReports.input(ReportKind.LOST, CAT, CENTRAL, GRAY, MEDIUM, "2025-02-30")));
        assertTrue(malformed.fieldErrors().containsKey(ValidationException.EVENT_DATE));
    }

    @Test
    @DisplayName("Пробелы по краям описания и контакта убираются, статус при создании — OPEN")
    void inputIsTrimmedAndStatusIsOpen() {
        Report created = app.reports.create(new ReportInput(ReportKind.LOST, CAT, MEDIUM, GRAY, CENTRAL,
                " 2025-12-01 ", "   Серая кошка с зелёными глазами   ", "  Анна 000  "));
        Report stored = app.reports.get(created.id());
        assertEquals("Серая кошка с зелёными глазами", stored.description());
        assertEquals("Анна 000", stored.contact());
        assertEquals(ReportStatus.OPEN, stored.status());
    }

    @Test
    @DisplayName("Длина описания и контакта проверяется по границам 10–500 и 3–80")
    void lengthLimits() {
        ReportInput shortDescription = new ReportInput(ReportKind.LOST, CAT, MEDIUM, GRAY, CENTRAL,
                "2025-11-10", "123456789", "Анна");
        assertThrows(ValidationException.class, () -> app.reports.create(shortDescription));
        ReportInput shortContact = new ReportInput(ReportKind.LOST, CAT, MEDIUM, GRAY, CENTRAL,
                "2025-11-10", "1234567890", "Ан");
        assertThrows(ValidationException.class, () -> app.reports.create(shortContact));
        ReportInput ok = new ReportInput(ReportKind.LOST, CAT, MEDIUM, GRAY, CENTRAL,
                "2025-11-10", "1234567890", "Ann");
        assertEquals(ReportStatus.OPEN, app.reports.create(ok).status());
    }

    @Test
    @DisplayName("Архивирование отклоняет ожидающие пары; повторное архивирование и правка запрещены")
    void archiveRejectsPendingAndIsFinal() {
        Report lost = app.reports.create(TestReports.input(ReportKind.LOST, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-10"));
        Report found = app.reports.create(TestReports.input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        assertEquals(1, app.matches.findMatches(lost.id()).size());

        app.reports.archive(found.id());

        assertEquals(ReportStatus.ARCHIVED, app.reports.get(found.id()).status());
        assertEquals(ReportStatus.OPEN, app.reports.get(lost.id()).status());
        assertEquals(0, app.matches.listPending().size());
        assertEquals(1, app.matches.listByStatus(MatchStatus.REJECTED).size());
        assertThrows(ServiceException.class, () -> app.reports.archive(found.id()));
        assertThrows(ServiceException.class, () -> app.reports.update(found.id(),
                TestReports.input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11")));
    }

    @Test
    @DisplayName("Каталог: фильтры, поиск по описанию без учёта регистра, сортировка по дате")
    void catalogFiltering() {
        app.database.loadSeed();
        assertEquals(15, app.reports.list(ReportFilter.all(ReportKind.LOST)).size());
        var cats = app.reports.list(new ReportFilter(ReportKind.LOST, "КОШКА", null, CAT, null, true));
        assertTrue(cats.size() >= 2);
        assertTrue(cats.stream().allMatch(r -> r.species() == CAT));
        for (int i = 1; i < cats.size(); i++) {
            assertTrue(!cats.get(i).eventDate().isAfter(cats.get(i - 1).eventDate()), "сортировка по убыванию даты");
        }
    }
}
