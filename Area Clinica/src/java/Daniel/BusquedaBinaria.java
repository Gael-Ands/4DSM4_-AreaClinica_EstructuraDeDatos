package Daniel;

// Equipo: Equipo 5 - Recetas y servicio
// Historia: HU-A11 - Búsqueda binaria de medicamentos

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BusquedaBinaria {

    // Ordena los medicamentos por su clave (ignorando mayúsculas/minúsculas y manejando nulos de forma segura).
    public static List<Medicamento> ordenar(List<Medicamento> medicamentos) {
        if (medicamentos == null || medicamentos.isEmpty()) {
            return Collections.emptyList();
        }

        List<Medicamento> ordenados = new ArrayList<>(medicamentos);

        ordenados.sort(Comparator.comparing(
                med -> med != null && med.getClaveMedicamento() != null
                        ? med.getClaveMedicamento().trim()
                        : "",
                String.CASE_INSENSITIVE_ORDER
        ));

        return ordenados;
    }

    // Busca un medicamento mediante el algoritmo de búsqueda binaria.
    public static Medicamento buscar(List<Medicamento> medicamentos, String clave) {
        if (medicamentos == null || medicamentos.isEmpty()
                || clave == null || clave.trim().isEmpty()) {
            return null;
        }

        String claveBuscada = clave.trim();
        int inicio = 0;
        int fin = medicamentos.size() - 1;

        // Repetimos mientras existan elementos por revisar.
        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            Medicamento actual = medicamentos.get(medio);

            if (actual == null || actual.getClaveMedicamento() == null) {
                fin = medio - 1;
                continue;
            }

            // Comparamos la clave buscada con la clave central.
            int comparacion = claveBuscada.compareToIgnoreCase(
                    actual.getClaveMedicamento().trim()
            );

            if (comparacion == 0) {
                return actual;
            } else if (comparacion < 0) {
                fin = medio - 1;
            } else {
                inicio = medio + 1;
            }
        }

        return null;
    }
}