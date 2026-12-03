package com.wokite.net.referentiel.domain.exception;

import com.wokite.net.shared.web.error.ResourceNotFoundException;

public class EtatNotFoundException extends ResourceNotFoundException {

    public EtatNotFoundException(String message) {
        super(message);
    }
}