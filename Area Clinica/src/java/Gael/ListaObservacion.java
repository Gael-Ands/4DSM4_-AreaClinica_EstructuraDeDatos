package gael;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import rogelio.Paciente;

public final class ListaObservacion {

    private Nodo primero;
    private Nodo ultimo;

    public synchronized boolean insertar(Paciente paciente) {
        if (paciente == null || paciente.getNss() == null
                || paciente.getNss().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El paciente debe tener un NSS."
            );
        }

        String nss = paciente.getNss().trim();
        for (Nodo actual = primero; actual != null; actual = actual.siguiente) {
            if (nss.equals(actual.paciente.getNss().trim())) {
                return false;
            }
        }

        Nodo nuevo = new Nodo(paciente);
        if (primero == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        return true;
    }

    public synchronized boolean eliminarPorNss(String nss) {
        if (nss == null || nss.trim().isEmpty()) {
            return false;
        }

        String nssBuscado = nss.trim();
        Nodo anterior = null;
        Nodo actual = primero;
        while (actual != null
                && !nssBuscado.equals(actual.paciente.getNss().trim())) {
            anterior = actual;
            actual = actual.siguiente;
        }
        if (actual == null) {
            return false;
        }

        if (anterior == null) {
            primero = actual.siguiente;
        } else {
            anterior.siguiente = actual.siguiente;
        }
        if (actual == ultimo) {
            ultimo = anterior;
        }
        return true;
    }

    public synchronized List<Paciente> recorrer() {
        List<Paciente> pacientes = new ArrayList<>();
        for (Nodo actual = primero; actual != null; actual = actual.siguiente) {
            pacientes.add(actual.paciente);
        }
        return Collections.unmodifiableList(pacientes);
    }

    private static final class Nodo {

        private final Paciente paciente;
        private Nodo siguiente;

        private Nodo(Paciente paciente) {
            this.paciente = paciente;
        }
    }
}
