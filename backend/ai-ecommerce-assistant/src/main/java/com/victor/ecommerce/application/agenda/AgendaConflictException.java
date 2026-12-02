package com.victor.ecommerce.application.agenda;

public class AgendaConflictException extends RuntimeException {
    public AgendaConflictException() {
        super("Agenda item conflicts with an existing item");
    }
}
