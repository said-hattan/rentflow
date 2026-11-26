package ma.rentflow.exception;

/**
 * Exception métier pour le module Locations.
 * Lancée par LocationService pour tout problème de règle métier
 * (chevauchement, période invalide, véhicule introuvable, etc.).
 * Les messages sont rédigés en français pour l'affichage à l'utilisateur.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
