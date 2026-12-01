// Autor: García González Angel Daniel
// Equipo: Equipo 5 - Recetas y servicio
// Historia: HU-A03 - Modelo de datos Medicamento y conversión JSON con Gson

package Daniel;

// Importamos JsonObject de la librería Gson (com.google.gson).
import com.google.gson.JsonObject;

// Clase Medicamento: representa un medicamento dentro de nuestro sistema.
public class Medicamento {

    // ==========================================
    // 1. ATRIBUTOS DE LA CLASE
    // ==========================================

    private String claveMedicamento; // Clave única del medicamento.
    private String nombre;           // Nombre comercial o genérico.
    private String categoria;        // Categoría del medicamento.
    private String presentacion;     // Presentación: tabletas, cápsulas, etc.
    private int existencia;          // Cantidad disponible en inventario.

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public Medicamento(String claveMedicamento, String nombre,
                       String categoria, String presentacion,
                       int existencia) {
        this.claveMedicamento = claveMedicamento;
        this.nombre = nombre;
        this.categoria = categoria;
        this.presentacion = presentacion;
        this.existencia = existencia;
    }

    // ==========================================
    // 3. CONVERSIÓN DE JSON A JAVA (GSON)
    // ==========================================

    // Recibe un JsonObject de Gson y crea un objeto Medicamento.
    public static Medicamento desdeJSON(JsonObject json) {
        String clave = json.has("clave_medicamento") && !json.get("clave_medicamento").isJsonNull()
                ? json.get("clave_medicamento").getAsString()
                : "";
        String nombre = json.has("nombre") && !json.get("nombre").isJsonNull()
                ? json.get("nombre").getAsString()
                : "";
        String categoria = json.has("categoria") && !json.get("categoria").isJsonNull()
                ? json.get("categoria").getAsString()
                : "";
        String presentacion = json.has("presentacion") && !json.get("presentacion").isJsonNull()
                ? json.get("presentacion").getAsString()
                : "";
        int existencia = json.has("existencia") && !json.get("existencia").isJsonNull()
                ? json.get("existencia").getAsInt()
                : 0;

        return new Medicamento(clave, nombre, categoria, presentacion, existencia);
    }

    // ==========================================
    // 4. CONVERSIÓN DE JAVA A JSON (GSON)
    // ==========================================

    // Convierte este objeto Medicamento en un JsonObject de Gson.
    public JsonObject aJSON() {
        JsonObject json = new JsonObject();
        json.addProperty("clave_medicamento", this.claveMedicamento);
        json.addProperty("nombre", this.nombre);
        json.addProperty("categoria", this.categoria);
        json.addProperty("presentacion", this.presentacion);
        json.addProperty("existencia", this.existencia);
        return json;
    }

    // ==========================================
    // 5. MÉTODOS GETTERS
    // ==========================================

    public String getClaveMedicamento() {
        return claveMedicamento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public int getExistencia() {
        return existencia;
    }
}