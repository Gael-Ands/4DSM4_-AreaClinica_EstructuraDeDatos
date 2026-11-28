package Daniel;


// Historia: HU-A14 - Envío y actualización de recetas (adaptado a HttpURLConnection y Gson)

import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ServicioRecetas {

    private static final String BASE_URL =
            "https://servicios-proyecto-ed.vercel.app/api/v1";

    private static final int TIMEOUT_MS = 10000;

    // Representa una receta pendiente y su operación original.
    private static class Pendiente {

        private Receta receta;
        private boolean esActualizacion;

        public Pendiente(Receta receta, boolean esActualizacion) {
            this.receta = receta;
            this.esActualizacion = esActualizacion;
        }
    }

    // Lista de operaciones pendientes.
    private final List<Pendiente> pendientes = new ArrayList<>();

    /**
     * Envía una receta mediante POST usando HttpURLConnection y Gson.
     */
    public boolean enviarReceta(Receta receta) {
        if (receta == null) {
            System.out.println("La receta no puede ser null.");
            return false;
        }

        JsonObject jsonReceta = receta.aJSON();
        String cuerpo = jsonReceta.toString();

        int codigo = ejecutarPeticionJson(BASE_URL + "/recetas", "POST", cuerpo);
        if (codigo >= 200 && codigo < 300) {
            System.out.println("Receta enviada correctamente.");
            return true;
        }

        System.out.println("No se pudo enviar la receta. HTTP: " + codigo);
        agregarPendiente(receta, false);
        return false;
    }

    /**
     * Actualiza una receta mediante PUT usando HttpURLConnection y Gson.
     */
    public boolean actualizarReceta(Receta receta) {
        if (receta == null) {
            System.out.println("La receta no puede ser null.");
            return false;
        }

        String folio = receta.getFolioReceta();
        if (folio == null || folio.trim().isEmpty()) {
            System.out.println("El folio no es válido.");
            return false;
        }

        JsonObject jsonReceta = receta.aJSON();
        String cuerpo = jsonReceta.toString();

        int codigo = ejecutarPeticionJson(
                BASE_URL + "/recetas/" + folio.trim(),
                "PUT",
                cuerpo
        );
        if (codigo >= 200 && codigo < 300) {
            System.out.println("Receta actualizada correctamente.");
            return true;
        }

        System.out.println("No se pudo actualizar la receta. HTTP: " + codigo);
        agregarPendiente(receta, true);
        return false;
    }

    private int ejecutarPeticionJson(String urlTexto, String metodo, String cuerpoJson) {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(urlTexto).openConnection();
            conexion.setRequestMethod(metodo);
            conexion.setConnectTimeout(TIMEOUT_MS);
            conexion.setReadTimeout(TIMEOUT_MS);
            conexion.setDoOutput(true);
            conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conexion.setRequestProperty("Accept", "application/json");

            byte[] bytesCuerpo = cuerpoJson.getBytes(StandardCharsets.UTF_8);
            conexion.setFixedLengthStreamingMode(bytesCuerpo.length);

            try (OutputStream salida = conexion.getOutputStream()) {
                salida.write(bytesCuerpo);
                salida.flush();
            }

            return conexion.getResponseCode();
        } catch (IOException e) {
            System.out.println("Error de conexión (" + metodo + "): " + e.getMessage());
            return -1;
        } catch (Exception e) {
            System.out.println("Error al procesar (" + metodo + "): " + e.getMessage());
            return -1;
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    /**
     * Guarda una operación pendiente.
     * Evita duplicados por folio.
     */
    private synchronized void agregarPendiente(
            Receta receta, boolean esActualizacion) {

        for (Pendiente pendiente : pendientes) {
            if (pendiente.receta.getFolioReceta().equals(
                    receta.getFolioReceta())) {
                pendiente.receta = receta;
                return;
            }
        }

        pendientes.add(new Pendiente(receta, esActualizacion));
    }

    /**
     * Devuelve las recetas pendientes.
     */
    public synchronized List<Receta> getPendientes() {
        List<Receta> copia = new ArrayList<>();

        for (Pendiente pendiente : pendientes) {
            copia.add(pendiente.receta);
        }

        return copia;
    }

    /**
     * Reintenta cada operación usando POST o PUT,
     * según corresponda.
     */
    public void reintentarPendientes() {
        List<Pendiente> copiaPendientes;

        synchronized (this) {
            copiaPendientes = new ArrayList<>(pendientes);
        }

        System.out.println("Recetas pendientes: " + copiaPendientes.size());

        for (Pendiente pendiente : copiaPendientes) {
            boolean resultado;

            if (pendiente.esActualizacion) {
                resultado = actualizarReceta(pendiente.receta);
            } else {
                resultado = enviarReceta(pendiente.receta);
            }

            if (resultado) {
                synchronized (this) {
                    pendientes.remove(pendiente);
                }
            }
        }

        System.out.println("Pendientes restantes: " + getPendientes().size());
    }
}