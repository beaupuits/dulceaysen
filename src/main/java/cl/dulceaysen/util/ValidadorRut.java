package cl.dulceaysen.util;

import cl.dulceaysen.exception.ValidacionException;

import java.util.regex.Pattern;

/** Validación del RUT chileno con formato 12.345.678-5 y dígito verificador (módulo 11). */
public final class ValidadorRut {

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{1,2}\\.\\d{3}\\.\\d{3}-[0-9Kk]$");

    private ValidadorRut() {
    }

    /**
     * Calcula el dígito verificador de la parte numérica del RUT.
     *
     * @return '0'-'9' o 'K'
     */
    public static char calcularDv(int cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        int restante = cuerpo;
        while (restante > 0) {
            suma += (restante % 10) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
            restante /= 10;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    /**
     * Valida formato y dígito verificador.
     *
     * @return el RUT normalizado (con la K en mayúscula)
     * @throws ValidacionException si el formato o el dígito verificador son incorrectos
     */
    public static String validar(String rut) throws ValidacionException {
        if (rut == null || !PATRON_RUT.matcher(rut.trim()).matches()) {
            throw new ValidacionException("El RUT debe tener el formato 12.345.678-5 (con puntos y guion).");
        }
        String normalizado = rut.trim().toUpperCase();
        int guion = normalizado.indexOf('-');
        int cuerpo = Integer.parseInt(normalizado.substring(0, guion).replace(".", ""));
        char dvIngresado = normalizado.charAt(guion + 1);
        if (calcularDv(cuerpo) != dvIngresado) {
            throw new ValidacionException("El dígito verificador del RUT no es válido.");
        }
        return normalizado;
    }
}
