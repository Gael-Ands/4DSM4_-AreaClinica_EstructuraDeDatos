// Paquete al que pertenece esta clase dentro de la carpeta Daniel.
package Daniel;

// Autor de la clase: Godinez Garcia Zayra (adaptado al estilo HttpURLConnection + Gson del proyecto)
// Equipo: Equipo 5 - Recetas y servicio
// Historia: HU-A03 - Consulta y almacenamiento del catálogo de medicamentos

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServicioCatalogo {

    private static final String URL_CATALOGO =
            "https://servicios-proyecto-ed.vercel.app/api/v1/catalogo_medicamentos";

    private static final int TIMEOUT_MS = 10000;

    private final Map<String, Medicamento> catalogo = new HashMap<>();

    public boolean cargarCatalogo() {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(URL_CATALOGO).openConnection();
            conexion.setRequestMethod("GET");
            conexion.setConnectTimeout(TIMEOUT_MS);
            conexion.setReadTimeout(TIMEOUT_MS);

            int codigoRespuesta = conexion.getResponseCode();
            if (codigoRespuesta != HttpURLConnection.HTTP_OK) {
                System.out.println("Error HTTP: " + codigoRespuesta);
                return false;
            }

            try (Reader lector = new InputStreamReader(
                    conexion.getInputStream(), StandardCharsets.UTF_8)) {

                JsonElement raiz = JsonParser.parseReader(lector);
                if (raiz == null || !raiz.isJsonObject()) {
                    System.out.println("La respuesta del catálogo no es un objeto JSON válido.");
                    return false;
                }

                JsonElement elementoDatos = raiz.getAsJsonObject().get("datos");
                if (elementoDatos == null || !elementoDatos.isJsonArray()) {
                    System.out.println("La respuesta no contiene un arreglo datos válido.");
                    return false;
                }

                JsonArray datos = elementoDatos.getAsJsonArray();
                Map<String, Medicamento> nuevoCatalogo = new HashMap<>();

                for (JsonElement elemento : datos) {
                    if (elemento == null || !elemento.isJsonObject()) {
                        continue;
                    }

                    JsonObject registro = elemento.getAsJsonObject();
                    Medicamento medicamento = Medicamento.desdeJSON(registro);

                    String clave = medicamento.getClaveMedicamento();
                    if (clave == null || clave.trim().isEmpty()) {
                        System.out.println("Se encontró un medicamento sin clave.");
                        continue;
                    }

                    nuevoCatalogo.put(clave.trim(), medicamento);
                }

                if (nuevoCatalogo.isEmpty()) {
                    System.out.println("El catálogo recibido no contiene medicamentos válidos.");
                    return false;
                }

                synchronized (this) {
                    catalogo.clear();
                    catalogo.putAll(nuevoCatalogo);
                }

                System.out.println("Catálogo cargado correctamente. Total: " + nuevoCatalogo.size());
                return true;
            }
        } catch (JsonParseException | IllegalStateException ex) {
            System.out.println("El catálogo devolvió un JSON inválido: " + ex.getMessage());
            return false;
        } catch (IOException ex) {
            System.out.println("Error de conexión al cargar catálogo: " + ex.getMessage());
            return false;
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    public Medicamento buscarMedicamento(String clave) {
       if (clave == null || clave.trim().isEmpty())  {
            return null;
        }

        List<Medicamento> medicamentos;
        synchronized (this) {
            medicamentos = new ArrayList<>(catalogo.values());
        }

        List<Medicamento> ordenados = BusquedaBinaria.ordenar(medicamentos);
        return BusquedaBinaria.buscar(ordenados, clave.trim());
    }

    public synchronized HashMap<String, Medicamento> getCatalogo() {
        return new HashMap<>(catalogo);
    }

    public static String obtenerTexto(JsonObject objeto, String propiedad) {
        if (objeto == null || propiedad == null || !objeto.has(propiedad)) {
            return "";
        }
        JsonElement valor = objeto.get(propiedad);
        if (valor == null || valor.isJsonNull() || valor.isJsonObject() || valor.isJsonArray()) {
            return "";
        }
        return valor.getAsString().trim();
    }
}