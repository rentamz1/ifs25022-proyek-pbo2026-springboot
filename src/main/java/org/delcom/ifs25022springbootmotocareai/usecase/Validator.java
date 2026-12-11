package org.delcom.ifs25022springbootmotocareai.usecase;

import org.delcom.ifs25022springbootmotocareai.domain.exception.ValidationException;

final class Validator {

    private Validator() {
    }

    static void check(boolean valid, String message) throws ValidationException {
        if (!valid) {
            throw new ValidationException(message);
        }
    }

    static String required(String value, String label) throws ValidationException {
        check(value != null && !value.isBlank(), label + " wajib diisi");
        return value.strip();
    }

    static void password(String value) throws ValidationException {
        check(value != null && value.length() >= 8, "Password minimal 8 karakter");
    }
}
