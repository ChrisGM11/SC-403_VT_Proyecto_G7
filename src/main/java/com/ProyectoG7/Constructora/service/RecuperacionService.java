package com.ProyectoG7.Constructora.service;

public interface RecuperacionService {

    /** Nunca revela si el correo existe. */
    void solicitarRecuperacion(String correo);

    boolean tokenValido(String token);

    /** @return true si se actualizó la contraseña; false si el token es inválido/expirado. */
    boolean restablecerPassword(String token, String nuevaPassword);
}