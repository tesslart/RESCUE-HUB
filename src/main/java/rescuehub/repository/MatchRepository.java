package rescuehub.repository;

import rescuehub.model.Match;
import rescuehub.model.MatchStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL-доступ к таблице matches. Connection передаётся сервисом (управление транзакцией — в сервисе). */
public class MatchRepository {

    private static final String COLUMNS = "id, lost_id, found_id, score, status, created_at, decided_at";

    public Optional<Match> findById(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM matches WHERE id = ?")) {
            ps.setLong(1, id);
            return single(ps);
        }
    }

    public Optional<Match> findByPair(Connection c, long lostId, long foundId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT " + COLUMNS + " FROM matches WHERE lost_id = ? AND found_id = ?")) {
            ps.setLong(1, lostId);
            ps.setLong(2, foundId);
            return single(ps);
        }
    }

    /** Новая запись PENDING. Повтор той же пары невозможен из-за UNIQUE(lost_id, found_id). */
    public long insertPending(Connection c, long lostId, long foundId, int score, String createdAt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO matches (lost_id, found_id, score, status, created_at) VALUES (?, ?, ?, 'PENDING', ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, lostId);
            ps.setLong(2, foundId);
            ps.setInt(3, score);
            ps.setString(4, createdAt);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Не получен id нового совпадения");
                }
                return keys.getLong(1);
            }
        }
    }

    public int updatePendingScore(Connection c, long id, int score) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE matches SET score = ? WHERE id = ? AND status = 'PENDING' AND score <> ?")) {
            ps.setInt(1, score);
            ps.setLong(2, id);
            ps.setInt(3, score);
            return ps.executeUpdate();
        }
    }

    /** Удаляет только ещё не рассмотренную запись PENDING. */
    public int deletePending(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM matches WHERE id = ? AND status = 'PENDING'")) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    /** PENDING → REJECTED/CONFIRMED. Возвращает 0, если решение по паре уже было принято. */
    public int decide(Connection c, long id, MatchStatus decision, String decidedAt) throws SQLException {
        if (decision == MatchStatus.PENDING) {
            throw new IllegalArgumentException("Решение не может быть PENDING");
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE matches SET status = ?, decided_at = ? WHERE id = ? AND status = 'PENDING'")) {
            ps.setString(1, decision.name());
            ps.setString(2, decidedAt);
            ps.setLong(3, id);
            return ps.executeUpdate();
        }
    }

    /** Отклоняет все PENDING-пары, где участвует объявление reportId (кроме exceptMatchId). */
    public int rejectPendingFor(Connection c, long reportId, long exceptMatchId, String decidedAt) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE matches SET status = 'REJECTED', decided_at = ? "
                        + "WHERE status = 'PENDING' AND id <> ? AND (lost_id = ? OR found_id = ?)")) {
            ps.setString(1, decidedAt);
            ps.setLong(2, exceptMatchId);
            ps.setLong(3, reportId);
            ps.setLong(4, reportId);
            return ps.executeUpdate();
        }
    }

    public List<Match> findPendingFor(Connection c, long reportId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT " + COLUMNS + " FROM matches WHERE status = 'PENDING' AND (lost_id = ? OR found_id = ?) ORDER BY id")) {
            ps.setLong(1, reportId);
            ps.setLong(2, reportId);
            return list(ps);
        }
    }

    public List<Match> findByStatus(Connection c, MatchStatus status) throws SQLException {
        String order = status == MatchStatus.PENDING
                ? "score DESC, found_id ASC, lost_id ASC"
                : "decided_at DESC, id DESC";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT " + COLUMNS + " FROM matches WHERE status = ? ORDER BY " + order)) {
            ps.setString(1, status.name());
            return list(ps);
        }
    }

    public int count(Connection c, MatchStatus status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM matches WHERE status = ?")) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Optional<Match> single(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        }
    }

    private static List<Match> list(PreparedStatement ps) throws SQLException {
        List<Match> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private static Match map(ResultSet rs) throws SQLException {
        return new Match(
                rs.getLong("id"),
                rs.getLong("lost_id"),
                rs.getLong("found_id"),
                rs.getInt("score"),
                MatchStatus.valueOf(rs.getString("status")),
                rs.getString("created_at"),
                rs.getString("decided_at"));
    }
}
