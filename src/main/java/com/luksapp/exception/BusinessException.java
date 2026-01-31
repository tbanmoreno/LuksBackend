package com.luksapp.exception;

// Excepción para reglas de negocio (Saldo insuficiente, Usuario ya existe, etc.)
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}