package rescuehub.repository;

import rescuehub.model.AnimalColor;
import rescuehub.model.AnimalSize;
import rescuehub.model.District;
import rescuehub.model.Report;
import rescuehub.model.ReportFilter;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.model.Species;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * SQL-доступ к таблице reports. Все методы получают Connection снаружи,
 * чтобы сервис мог объединить несколько операций в одну транзакцию.
 */
public class ReportRepository {

    private static final String COLUMNS =
            "id, kind, species, size, color, district, event_date, description, contact, status, created_at";

    public long insert(Connection c, Report r) throws SQLException {
        String sql = "INSERT INTO reports (kind, species, size, color, district, event_date, description, contact, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.kind().name());
            ps.setString(2, r.species().name());
            ps.setString(3, r.size().name());
            ps.setString(4, r.color().name());
            ps.setString(5, r.district().name());
            ps.setString(6, r.eventDate().toString());
            ps.setString(7, r.description());
            ps.setString(8, r.contact());
            ps.setString(9, r.status().name());
            ps.setString(10, r.createdAt());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Не получен id нового объявления");
                }
                return keys.getLong(1);
            }
        }
    }

    /** Обновляет признаки только активного объявления. Возвращает число изменённых строк (0 или 1). */
    public int updateAttributes(Connection c, Report r) throws SQLException {
        String sql = "UPDATE reports SET species = ?, size = ?, color = ?, district = ?, event_date = ?, "
                + "description = ?, contact = ? WHERE id = ? AND status = 'OPEN'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.species().name());
            ps.setString(2, r.size().name());
            ps.setString(3, r.color().name());
            ps.setString(4, r.district().name());
            ps.setString(5, r.eventDate().toString());
            ps.setString(6, r.description());
            ps.setString(7, r.contact());
            ps.setLong(8, r.id());
            return ps.executeUpdate();
        }
    }

    /** Переход статуса с проверкой ожидаемого текущего значения. Возвращает 1 при успехе, 0 если статус уже другой. */
    public int updateStatus(Connection c, long id, ReportStatus expected, ReportStatus newStatus) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE reports SET status = ? WHERE id = ? AND status = ?")) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, id);
            ps.setString(3, expected.name());
            return ps.executeUpdate();
        }
    }

    public Optional<Report> findById(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM reports WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Report> find(Connection c, ReportFilter f) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM reports WHERE kind = ?");
        List<String> params = new ArrayList<>();
        params.add(f.kind().name());
        if (f.district() != null) {
            sql.append(" AND district = ?");
            params.add(f.district().name());
        }
        if (f.species() != null) {
            sql.append(" AND species = ?");
            params.add(f.species().name());
        }
        if (f.status() != null) {
            sql.append(" AND status = ?");
            params.add(f.status().name());
        }
        String direction = f.newestFirst() ? "DESC" : "ASC";
        sql.append(" ORDER BY event_date ").append(direction).append(", id ").append(direction);

        List<Report> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        // Встроенные LIKE/lower() в SQLite не учитывают регистр кириллицы,
        // поэтому поиск по подстроке описания выполняется после выборки.
        String query = f.query() == null ? "" : f.query().strip().toLowerCase(Locale.ROOT);
        if (!query.isEmpty()) {
            result.removeIf(r -> !r.description().toLowerCase(Locale.ROOT).contains(query));
        }
        return result;
    }

    public List<Report> findOpen(Connection c, ReportKind kind, Species species) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM reports WHERE kind = ? AND species = ? AND status = 'OPEN' ORDER BY id";
        List<Report> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kind.name());
            ps.setString(2, species.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public List<Long> findOpenIds(Connection c, ReportKind kind) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM reports WHERE kind = ? AND status = 'OPEN' ORDER BY id")) {
            ps.setString(1, kind.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong(1));
                }
            }
        }
        return ids;
    }

    public int count(Connection c, ReportKind kind, ReportStatus status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM reports WHERE kind = ? AND status = ?")) {
            ps.setString(1, kind.name());
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Report map(ResultSet rs) throws SQLException {
        return new Report(
                rs.getLong("id"),
                ReportKind.valueOf(rs.getString("kind")),
                Species.valueOf(rs.getString("species")),
                AnimalSize.valueOf(rs.getString("size")),
                AnimalColor.valueOf(rs.getString("color")),
                District.valueOf(rs.getString("district")),
                LocalDate.parse(rs.getString("event_date")),
                rs.getString("description"),
                rs.getString("contact"),
                ReportStatus.valueOf(rs.getString("status")),
                rs.getString("created_at"));
    }
}
