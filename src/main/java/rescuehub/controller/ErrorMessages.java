package rescuehub.controller;

import rescuehub.repository.DataAccessException;
import rescuehub.service.ServiceException;
import rescuehub.service.ValidationException;

/** Понятный пользователю текст ошибки. */
final class ErrorMessages {

    private ErrorMessages() {
    }

    static String describe(Throwable error) {
        if (error instanceof ValidationException || error instanceof ServiceException) {
            return error.getMessage();
        }
        if (error instanceof DataAccessException) {
            return error.getMessage() + "\nПроверьте, что файл базы доступен, и повторите попытку.";
        }
        return "Непредвиденная ошибка: " + error;
    }
}
