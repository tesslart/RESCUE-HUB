package rescuehub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rescuehub.model.Report;
import rescuehub.model.ReportStatus;
import rescuehub.model.ScoreBreakdown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rescuehub.model.AnimalColor.BLACK;
import static rescuehub.model.AnimalColor.GRAY;
import static rescuehub.model.AnimalSize.MEDIUM;
import static rescuehub.model.AnimalSize.SMALL;
import static rescuehub.model.District.CENTRAL;
import static rescuehub.model.District.NORTH;
import static rescuehub.model.Species.CAT;
import static rescuehub.model.Species.DOG;
import static rescuehub.service.TestReports.found;
import static rescuehub.service.TestReports.lost;

class MatchScorerTest {

    private final MatchScorer scorer = new MatchScorer();

    /** Потерянная кошка из раздела 13: район А, серая, средняя, 10 ноября. */
    private final Report lostCat = lost(1, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-10");

    @Test
    @DisplayName("Одинаковые признаки и даты — 100 баллов")
    void identicalAttributesGive100() {
        Report foundCat = found(2, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-10");
        assertTrue(scorer.isEligible(lostCat, foundCat));
        assertEquals(100, scorer.score(lostCat, foundCat).total());
    }

    @Test
    @DisplayName("Контрольный пример: 35 + 30 + 20 + 0 = 85, все четыре компонента")
    void controlExampleGives85() {
        Report foundCat = found(2, CAT, CENTRAL, GRAY, SMALL, "2025-11-13");
        ScoreBreakdown b = scorer.score(lostCat, foundCat);
        assertEquals(35, b.districtPoints());
        assertEquals(30, b.colorPoints());
        assertEquals(20, b.datePoints());
        assertEquals(0, b.sizePoints());
        assertEquals(3, b.daysBetween());
        assertEquals(85, b.total());
        assertTrue(scorer.isCandidate(lostCat, foundCat));
    }

    @Test
    @DisplayName("Другой район — 50 баллов, кандидат сохраняется (граница порога)")
    void differentDistrictGives50AndStaysCandidate() {
        Report foundCat = found(2, CAT, NORTH, GRAY, SMALL, "2025-11-13");
        assertEquals(50, scorer.score(lostCat, foundCat).total());
        assertTrue(scorer.isCandidate(lostCat, foundCat));
    }

    @Test
    @DisplayName("Другой район и окрас — 20 баллов, кандидат не отображается")
    void differentDistrictAndColorGives20AndIsNotCandidate() {
        Report foundCat = found(2, CAT, NORTH, BLACK, SMALL, "2025-11-13");
        assertEquals(20, scorer.score(lostCat, foundCat).total());
        assertFalse(scorer.isCandidate(lostCat, foundCat));
    }

    @Test
    @DisplayName("Найденная собака вместо кошки — пара исключается до подсчёта")
    void differentSpeciesIsExcluded() {
        Report foundDog = found(2, DOG, CENTRAL, GRAY, MEDIUM, "2025-11-13");
        assertFalse(scorer.isEligible(lostCat, foundDog));
        assertFalse(scorer.isCandidate(lostCat, foundDog));
    }

    @Test
    @DisplayName("Дата нахождения раньше даты пропажи — пара исключается")
    void foundBeforeLostIsExcluded() {
        Report foundCat = found(2, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-09");
        assertFalse(scorer.isEligible(lostCat, foundCat));
    }

    @Test
    @DisplayName("Граница: 7 дней дают 20 баллов за дату, 8 дней — 0")
    void dateWindowBoundary() {
        Report after7 = found(2, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-17");
        Report after8 = found(3, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-18");
        assertEquals(20, scorer.score(lostCat, after7).datePoints());
        assertEquals(0, scorer.score(lostCat, after8).datePoints());
        assertEquals(80, scorer.score(lostCat, after8).total());
    }

    @Test
    @DisplayName("Сравниваются только активные объявления противоположного типа")
    void onlyOpenOppositeKindsAreEligible() {
        Report anotherLost = lost(2, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-12");
        assertFalse(scorer.isEligible(lostCat, anotherLost), "LOST + LOST");

        Report foundCat = found(3, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-12");
        assertFalse(scorer.isEligible(foundCat, lostCat), "перепутаны роли LOST/FOUND");

        Report archived = new Report(4L, foundCat.kind(), foundCat.species(), foundCat.size(), foundCat.color(),
                foundCat.district(), foundCat.eventDate(), foundCat.description(), foundCat.contact(),
                ReportStatus.ARCHIVED, foundCat.createdAt());
        assertFalse(scorer.isEligible(lostCat, archived), "архивное объявление");
    }
}
