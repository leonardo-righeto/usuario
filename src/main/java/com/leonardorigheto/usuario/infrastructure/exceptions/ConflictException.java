package com.leonardorigheto.usuario.infrastructure.exceptions;

public class ConflictException extends RuntimeException {
    public ConflictException(String menssagem) {
        super(menssagem);
    }

    public ConflictException(String mensagem, Throwable causa) {
        super(mensagem);
    }
}
