package com.example.demo.Exception;

// Levée quand une règle métier n'est pas respectée (email déjà utilisé, stock insuffisant...) -> HTTP 400/409
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
