package cl.dulceaysen;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del modelo: jerarquía, reglas de precio (C2), interfaz Personalizable (C3) y validaciones. */
class ModeloTest {

    private static Cliente cliente;

    @BeforeAll
    static void crearCliente() throws ValidacionException {
        cliente = new Cliente("12.345.678-5", "Fernando Muñoz Soto", "987654321");
    }

    @Test
    void precioTortaSegunEjemploDelCaso() throws ValidacionException {
        Torta torta = new Torta("TOR-0125", Sabor.LUCUMA, 7, cliente, 20, 2, "Feliz cumple Profe Fernando");
        assertEquals(56_000, torta.calcularPrecio());
    }

    @Test
    void precioCupcakesConFondantSegunEjemploDelCaso() throws ValidacionException {
        Cupcakes cupcakes = new Cupcakes("CUP-0310", Sabor.VAINILLA, 3, cliente, 12, Cobertura.FONDANT);
        assertEquals(27_600, cupcakes.calcularPrecio());
    }

    @Test
    void precioCupcakesSinFondantNoLlevaRecargo() throws ValidacionException {
        Cupcakes cupcakes = new Cupcakes("CUP-0311", Sabor.LIMON, 3, cliente, 12, Cobertura.GANACHE);
        assertEquals(21_600, cupcakes.calcularPrecio());
    }

    @Test
    void precioGalletasSegunTamano() throws ValidacionException {
        assertEquals(43_200, new GalletasDecoradas("GAL-0042", Sabor.VAINILLA, 8, cliente, 24,
                TamanoGalleta.MEDIANA, Tematica.BAUTIZO).calcularPrecio());
        assertEquals(14_400, new GalletasDecoradas("GAL-0043", Sabor.VAINILLA, 8, cliente, 12,
                TamanoGalleta.PEQUENA, Tematica.BAUTIZO).calcularPrecio());
        assertEquals(30_000, new GalletasDecoradas("GAL-0044", Sabor.VAINILLA, 8, cliente, 12,
                TamanoGalleta.GRANDE, Tematica.BAUTIZO).calcularPrecio());
    }

    @Test
    void tortaDeUnPisoNoCobraPisoAdicional() throws ValidacionException {
        Torta torta = new Torta("TOR-0001", Sabor.CHOCOLATE, 5, cliente, 8, 1, "Hola");
        assertEquals(18_000 + 8 * 1_500, torta.calcularPrecio());
    }

    @Test
    void polimorfismoSobreColeccionDeSubtipos() throws ValidacionException {
        List<Encargo> encargos = new ArrayList<>();
        encargos.add(new Torta("TOR-0125", Sabor.LUCUMA, 7, cliente, 20, 2, "Feliz cumple"));
        encargos.add(new Cupcakes("CUP-0310", Sabor.VAINILLA, 3, cliente, 12, Cobertura.FONDANT));
        encargos.add(new GalletasDecoradas("GAL-0042", Sabor.VAINILLA, 8, cliente, 24,
                TamanoGalleta.MEDIANA, Tematica.BAUTIZO));
        int total = 0;
        for (Encargo encargo : encargos) {
            total += encargo.calcularPrecio();
        }
        assertEquals(56_000 + 27_600 + 43_200, total);
    }

    @Test
    void soloTortaYGalletasSonPersonalizables() throws ValidacionException {
        Encargo torta = new Torta("TOR-0125", Sabor.LUCUMA, 7, cliente, 20, 2, "Feliz cumple Profe Fernando");
        Encargo galletas = new GalletasDecoradas("GAL-0042", Sabor.VAINILLA, 8, cliente, 24,
                TamanoGalleta.MEDIANA, Tematica.BAUTIZO);
        Encargo cupcakes = new Cupcakes("CUP-0310", Sabor.VAINILLA, 3, cliente, 12, Cobertura.FONDANT);

        assertTrue(torta instanceof Personalizable);
        assertTrue(galletas instanceof Personalizable);
        assertFalse(cupcakes instanceof Personalizable);
        assertEquals("Mensaje: \"Feliz cumple Profe Fernando\"", ((Personalizable) torta).getDetallePersonalizacion());
        assertEquals("Temática: bautizo", ((Personalizable) galletas).getDetallePersonalizacion());
    }

    @Test
    void codigoDebeTenerFormatoYPrefijoDelTipo() {
        assertThrows(ValidacionException.class,
                () -> new Torta("TOR-125", Sabor.LUCUMA, 7, cliente, 20, 2, "Hola"));
        assertThrows(ValidacionException.class,
                () -> new Torta("CUP-0310", Sabor.LUCUMA, 7, cliente, 20, 2, "Hola"));
        assertThrows(ValidacionException.class,
                () -> new Torta("tor-0125", Sabor.LUCUMA, 7, cliente, 20, 2, "Hola"));
    }

    @Test
    void rangosDeTorta() {
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 7, cliente, 7, 1, "Hola"));
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 7, cliente, 61, 1, "Hola"));
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 7, cliente, 20, 5, "Hola"));
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 7, cliente, 20, 1, "Hi"));
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 0, cliente, 20, 1, "Hola"));
        assertThrows(ValidacionException.class, () -> new Torta("TOR-0001", Sabor.LIMON, 31, cliente, 20, 1, "Hola"));
    }

    @Test
    void rangosDeCupcakesYGalletas() {
        assertThrows(ValidacionException.class,
                () -> new Cupcakes("CUP-0001", Sabor.LIMON, 3, cliente, 5, Cobertura.GANACHE));
        assertThrows(ValidacionException.class,
                () -> new Cupcakes("CUP-0001", Sabor.LIMON, 3, cliente, 49, Cobertura.GANACHE));
        assertThrows(ValidacionException.class, () -> new GalletasDecoradas("GAL-0001", Sabor.LIMON, 3, cliente,
                11, TamanoGalleta.GRANDE, Tematica.BAUTIZO));
        assertThrows(ValidacionException.class, () -> new GalletasDecoradas("GAL-0001", Sabor.LIMON, 3, cliente,
                121, TamanoGalleta.GRANDE, Tematica.BAUTIZO));
    }

    @Test
    void encargoNuevoQuedaSolicitadoYSoloAvanzaHaciaAdelante() throws ValidacionException {
        Encargo encargo = new Cupcakes("CUP-0001", Sabor.LIMON, 3, cliente, 12, Cobertura.GANACHE);
        assertEquals(EstadoEncargo.SOLICITADO, encargo.getEstado());
        encargo.avanzarEstado();
        assertEquals(EstadoEncargo.EN_ELABORACION, encargo.getEstado());
        encargo.avanzarEstado();
        assertEquals(EstadoEncargo.DECORADO, encargo.getEstado());
        encargo.avanzarEstado();
        assertEquals(EstadoEncargo.ENTREGADO, encargo.getEstado());
        assertThrows(ValidacionException.class, encargo::avanzarEstado);
    }

    @Test
    void validacionesDeCliente() {
        assertThrows(ValidacionException.class, () -> new Cliente("12.345.678-9", "Ana Pérez", "987654321"));
        assertThrows(ValidacionException.class, () -> new Cliente("12345678-5", "Ana Pérez", "987654321"));
        assertThrows(ValidacionException.class, () -> new Cliente("12.345.678-5", "Ana Pérez", "887654321"));
        assertThrows(ValidacionException.class, () -> new Cliente("12.345.678-5", "Ana Pérez", "98765432"));
        assertThrows(ValidacionException.class, () -> new Cliente("12.345.678-5", "  ", "987654321"));
    }
}
