/*
 * Portal de Gestión de Eventos
 *
 * Proyecto desarrollado como parte del Trabajo de Fin de Estudios (TFE)
 * del Grado en Ingeniería Informática de la
 * Universidad Internacional de La Rioja (UNIR).
 *
 * Licencia: MIT
 */
package com.unir.tfg.gestioneventos.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(
            Exception exception,
            HttpServletRequest request,
            Model model) {

        model.addAttribute("status", 500);

        model.addAttribute(
                "message",
                "Se ha producido un error inesperado. " +
                        "Por favor, inténtalo de nuevo más tarde."
        );

        model.addAttribute(
                "error",
                exception.getClass().getSimpleName()
        );

        model.addAttribute(
                "path",
                request.getRequestURI()
        );

        return "error";
    }
}
