package service;

/**
 * Exceção personalizada para representar violações de regras de negócio no sistema.
 */
public class BusinessException extends Exception {
    public BusinessException(String message) {
        super(message);
    }
}
