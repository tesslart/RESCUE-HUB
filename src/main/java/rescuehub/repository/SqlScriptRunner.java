package rescuehub.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Выполняет SQL-скрипт из ресурсов (schema.sql, seed.sql), корректно обрабатывая блоки триггеров. */
public final class SqlScriptRunner {

    private SqlScriptRunner() {
    }

    public static String readResource(String resource) {
        try (InputStream in = SqlScriptRunner.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Ресурс не найден: " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + resource, e);
        }
    }

    /** Разбивает скрипт на операторы. Строки-комментарии «--» пропускаются, точка с запятой внутри BEGIN…END не разделяет. */
    static List<String> split(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inTrigger = false;
        for (String rawLine : script.split("\\R")) {
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("--")) {
                continue;
            }
            if (current.isEmpty() && line.toUpperCase(Locale.ROOT).startsWith("CREATE TRIGGER")) {
                inTrigger = true;
            }
            current.append(rawLine).append('\n');
            boolean statementEnds = inTrigger
                    ? line.toUpperCase(Locale.ROOT).equals("END;")
                    : line.endsWith(";");
            if (statementEnds) {
                statements.add(current.toString().trim());
                current.setLength(0);
                inTrigger = false;
            }
        }
        if (!current.toString().isBlank()) {
            statements.add(current.toString().trim());
        }
        return statements;
    }

    public static void run(Connection connection, String script) throws SQLException {
        try (Statement st = connection.createStatement()) {
            for (String sql : split(script)) {
                st.execute(sql);
            }
        }
    }
}
