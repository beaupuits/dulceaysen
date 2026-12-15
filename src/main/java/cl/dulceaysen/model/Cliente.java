package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.Validaciones;
import cl.dulceaysen.util.ValidadorRut;

import java.util.Objects;

/**
 * Cliente de la pastelería (regla C4). Un cliente puede tener varios encargos;
 * el RUT es único y no se modifica una vez registrado.
 */
public class Cliente {

    private final String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        this.rut = ValidadorRut.validar(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        Validaciones.validarRango(nombre, 3, 80, "Nombre completo");
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        String limpio = telefono == null ? null : telefono.trim();
        Validaciones.validarTelefono(limpio);
        this.telefono = limpio;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
