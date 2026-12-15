package cl.dulceaysen;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.ValidadorRut;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorRutTest {

    @Test
    void calculaDigitoVerificador() {
        assertEquals('5', ValidadorRut.calcularDv(12_345_678));
        assertEquals('0', ValidadorRut.calcularDv(20_456_123));
        assertEquals('K', ValidadorRut.calcularDv(1_000_005));
    }

    @Test
    void aceptaRutValidosYNormalizaLaK() throws ValidacionException {
        assertEquals("12.345.678-5", ValidadorRut.validar("12.345.678-5"));
        assertEquals("9.876.543-3", ValidadorRut.validar("9.876.543-3"));
        assertEquals("1.000.005-K", ValidadorRut.validar("1.000.005-k"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertThrows(ValidacionException.class, () -> ValidadorRut.validar("12.345.678-4"));
    }

    @Test
    void rechazaFormatosIncorrectos() {
        assertThrows(ValidacionException.class, () -> ValidadorRut.validar("12345678-5"));
        assertThrows(ValidacionException.class, () -> ValidadorRut.validar("12.345.678"));
        assertThrows(ValidacionException.class, () -> ValidadorRut.validar(""));
        assertThrows(ValidacionException.class, () -> ValidadorRut.validar(null));
    }
}
