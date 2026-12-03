package com.wokite.net.rendezvous.domain.exception;

import com.wokite.net.shared.web.error.ConflictException;

public class ConflitRendezVousException extends ConflictException {

    public ConflitRendezVousException(String message) {
        super(message);
    }
}