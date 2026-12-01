//  al que pertenece esta clase dentro de la carpeta Daniel.
package Daniel;


import com.google.gson.JsonObject;


public class Receta {

    // Folio único de la receta.
    private String folioReceta;

    // Fecha de emisión de la receta.
    private String fecha;

    // Número de seguridad social de prueba.
    private String nss;

    // Área médica: URG, MG o MP.
    private String area;

    // Clave del medicamento recetado.
    private String claveMedicamento;

    // Cantidad de unidades solicitadas.
    private int cantidad;

    // Indicaciones médicas.
    private String indicaciones;

    // Constructor de la receta.
    public Receta(
            String folioReceta,
            String fecha,
            String nss,
            String area,
            String claveMedicamento,
            int cantidad,
            String indicaciones) {

        this.folioReceta = folioReceta;
        this.fecha = fecha;
        this.nss = nss;
        this.area = area;
        this.claveMedicamento = claveMedicamento;
        this.cantidad = cantidad;
        this.indicaciones = indicaciones;
    }

    // Convierte la receta a JsonObject de Gson para enviarla a la API.
    public JsonObject aJSON() {
        JsonObject json = new JsonObject();

        json.addProperty("folio_receta", folioReceta);
        json.addProperty("fecha", fecha);
        json.addProperty("nss", nss);
        json.addProperty("area", area);
        json.addProperty("clave_medicamento", claveMedicamento);
        json.addProperty("cantidad", cantidad);
        json.addProperty("indicaciones", indicaciones);

        return json;
    }

    // Métodos getters para consultar los atributos.

    public String getFolioReceta() {
        return folioReceta;
    }

    public String getFecha() {
        return fecha;
    }

    public String getNss() {
        return nss;
    }

    public String getArea() {
        return area;
    }

    public String getClaveMedicamento() {
        return claveMedicamento;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getIndicaciones() {
        return indicaciones;
    }
}