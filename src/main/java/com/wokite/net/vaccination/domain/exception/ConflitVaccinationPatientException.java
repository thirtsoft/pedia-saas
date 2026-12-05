package com.wokite.net.vaccination.domain.exception;

import com.wokite.net.shared.web.error.ConflictException;

public class ConflitVaccinationPatientException extends ConflictException {

    public ConflitVaccinationPatientException(String message) {
        super(message);
    }
}