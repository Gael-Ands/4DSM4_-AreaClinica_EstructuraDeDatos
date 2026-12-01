// Paquete al que pertenece esta clase dentro de la carpeta Daniel.
package Daniel;

// Autor: Cristian Juárez Millán
// Equipo: Equipo 5 - Recetas y servicio
// Historia: HU-A03 - Validación de reglas de negocio de recetas

// ==========================================
// 1. IMPORTACIONES
// ==========================================

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clase encargada de validar las reglas de negocio
 * relacionadas con las recetas médicas.
 *
 * Aquí se comprueba si un medicamento puede recetarse,
 * se generan folios y se validan las áreas médicas.
 */
public class ValidadorReceta {

    // ==========================================
    // 2. ATRIBUTOS DE LA CLASE
    // ==========================================

    private static int consecutivo = 0;
    private static LocalDate fechaActual = LocalDate.now();

    // ==========================================
    // 3. REGLA RN-A04: VALIDAR MEDICAMENTO
    // ==========================================

    /**
     * Comprueba si un medicamento puede recetarse.
     */
    public static boolean puedeRecetarse(
            Medicamento medicamento, int cantidad) {

        if (medicamento == null) {
            return false;
        }

        if (cantidad <= 0) {
            return false;
        }

        if (medicamento.getExistencia() < cantidad) {
            return false;
        }

        return true;
    }

    // ==========================================
    // 4. REGLA RN-A05: GENERAR FOLIO
    // ==========================================

    /**
     * Genera un folio único dentro de esta instancia
     * de la aplicación durante el día.
     *
     * Formato:
     * R-AAAAMMDD-###
     *
     * Ejemplo:
     * R-20261119-001
     */
    public static synchronized String generarFolio() {

        LocalDate hoy = LocalDate.now();

        if (!hoy.equals(fechaActual)) {
            fechaActual = hoy;
            consecutivo = 0;
        }

        consecutivo++;

        String fecha = hoy.format(
                DateTimeFormatter.BASIC_ISO_DATE
        );

        return String.format(
                "R-%s-%03d", fecha, consecutivo
        );
    }

    // ==========================================
    // 5. REGLA RN-A06: VALIDAR ÁREA MÉDICA
    // ==========================================

    /**
     * Comprueba si el área médica proporcionada es válida.
     *
     * Áreas permitidas:
     * URG = Urgencias
     * MG  = Medicina General
     * MP  = Medicina Preventiva
     */
    public static boolean esAreaValida(String area) {

        if (area == null) {
            return false;
        }

        String areaNormalizada = area.trim().toUpperCase();

        return areaNormalizada.equals("URG")
                || areaNormalizada.equals("MG")
                || areaNormalizada.equals("MP");
    }
}