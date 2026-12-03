package com.wokite.net.rendezvous.domain.exception;

import com.wokite.net.shared.web.error.ResourceNotFoundException;

public class RendezVousNotFoundException extends ResourceNotFoundException {

    public RendezVousNotFoundException(String message) {
        super(message);
    }
}