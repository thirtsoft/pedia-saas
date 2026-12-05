package com.wokite.net.vaccination.domain.exception;

import com.wokite.net.shared.web.error.ResourceNotFoundException;

public class VaccinationPatientNotFoundException extends ResourceNotFoundException {

    public VaccinationPatientNotFoundException(String message) {
        super(message);
    }
}