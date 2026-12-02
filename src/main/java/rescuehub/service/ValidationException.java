package rescuehub.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Ошибки проверки полей формы: имя поля → понятное сообщение. */
public class ValidationException extends RuntimeException {

    public static final String KIND = "kind";
    public static final String SPECIES = "species";
    public static final String SIZE = "size";
    public static final String COLOR = "color";
    public static final String DISTRICT = "district";
    public static final String EVENT_DATE = "eventDate";
    public static final String DESCRIPTION = "description";
    public static final String CONTACT = "contact";

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super(fieldErrors.values().stream().collect(Collectors.joining("\n")));
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }
}
