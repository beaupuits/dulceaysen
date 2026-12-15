package cl.dulceaysen.util;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.TipoEncargo;

import java.util.regex.Pattern;

/**
 * Validaciones reutilizables por el modelo y por los controladores. Todas lanzan
 * {@link ValidacionException} con un mensaje que indica qué debe corregir el usuario.
 */
public final class Validaciones {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^9\\d{8}$");

    private Validaciones() {
    }

    /** Valida que un número esté dentro de [min, max]. */
    public static void validarRango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException(campo + ": ingresa un valor entre " + min + " y " + max
                    + " (ingresaste " + valor + ").");
        }
    }

    /** Sobrecarga: valida que el largo de un texto esté dentro de [min, max] caracteres. */
    public static void validarRango(String texto, int min, int max, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + ": es un campo obligatorio.");
        }
        int largo = texto.trim().length();
        if (largo < min || largo > max) {
            throw new ValidacionException(campo + ": debe tener entre " + min + " y " + max
                    + " caracteres (tiene " + largo + ").");
        }
    }

    /** Convierte un texto a entero informando qué campo está mal si no es un número. */
    public static int parsearEntero(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + ": es un campo obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + ": debe ser un número entero (ingresaste \"" + texto.trim() + "\").");
        }
    }

    /** Código con formato AAA-0000 cuyo prefijo corresponde al tipo de encargo (regla C5). */
    public static void validarCodigo(String codigo, TipoEncargo tipo) throws ValidacionException {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo).matches()) {
            throw new ValidacionException("El código debe tener tres letras mayúsculas, un guion y cuatro dígitos "
                    + "(ejemplo: " + tipo.getPrefijo() + "-0125).");
        }
        if (!codigo.startsWith(tipo.getPrefijo() + "-")) {
            throw new ValidacionException("El prefijo del código no corresponde al tipo \"" + tipo.getEtiqueta()
                    + "\": debe comenzar con " + tipo.getPrefijo() + "-.");
        }
    }

    /** Teléfono de 9 dígitos que comienza con 9 (regla C4). */
    public static void validarTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !PATRON_TELEFONO.matcher(telefono).matches()) {
            throw new ValidacionException("El teléfono debe tener 9 dígitos y comenzar con 9 (ejemplo: 987654321).");
        }
    }
}
