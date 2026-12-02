package rescuehub.service;

import rescuehub.model.AnimalColor;
import rescuehub.model.AnimalSize;
import rescuehub.model.District;
import rescuehub.model.Report;
import rescuehub.model.ReportInput;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.model.Species;

import java.time.LocalDate;

/** Фабрика тестовых объявлений. */
final class TestReports {

    private TestReports() {
    }

    static Report report(long id, ReportKind kind, Species species, District district, AnimalColor color,
                         AnimalSize size, String date) {
        return new Report(id, kind, species, size, color, district, LocalDate.parse(date),
                "Тестовое описание животного", "Тест 000", ReportStatus.OPEN, "2025-11-01 00:00:00");
    }

    static Report lost(long id, Species species, District district, AnimalColor color, AnimalSize size, String date) {
        return report(id, ReportKind.LOST, species, district, color, size, date);
    }

    static Report found(long id, Species species, District district, AnimalColor color, AnimalSize size, String date) {
        return report(id, ReportKind.FOUND, species, district, color, size, date);
    }

    static ReportInput input(ReportKind kind, Species species, District district, AnimalColor color,
                             AnimalSize size, String date) {
        return new ReportInput(kind, species, size, color, district, date,
                "Учебное описание животного для теста", "Учебный контакт");
    }
}
