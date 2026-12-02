package rescuehub.service;

import rescuehub.model.ReportInput;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Ошибки проверки полей формы: имя поля → понятное сообщение. */
public class ValidationException extends RuntimeException {

    public static final String KIND = ReportInput.KIND;
    public static final String SPECIES = ReportInput.SPECIES;
    public static final String SIZE = ReportInput.SIZE;
    public static final String COLOR = ReportInput.COLOR;
    public static final String DISTRICT = ReportInput.DISTRICT;
    public static final String EVENT_DATE = ReportInput.EVENT_DATE;
    public static final String DESCRIPTION = ReportInput.DESCRIPTION;
    public static final String CONTACT = ReportInput.CONTACT;

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super(fieldErrors.values().stream().collect(Collectors.joining("\n")));
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }
}
