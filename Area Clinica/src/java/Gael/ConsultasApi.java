package gael;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class ConsultasApi {

    private static final String URL_BASE =
            "https://servicios-proyecto-ed.vercel.app/api/v1/expedientes/";
    private static final int TIMEOUT_MS = 10000;

    private ConsultasApi() {
    }

    public static void registrarConsulta(String nss, String motivo,
            String diagnostico, String indicaciones, String autor)
            throws IOException {
        JsonObject consulta = new JsonObject();
        consulta.addProperty("motivo", motivo);
        consulta.addProperty("diagnostico", diagnostico);
        if (indicaciones != null && !indicaciones.trim().isEmpty()) {
            consulta.addProperty("indicaciones", indicaciones.trim());
        }
        consulta.addProperty("autor", autor);

        byte[] cuerpo = consulta.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conexion = (HttpURLConnection) new URL(
                URL_BASE + nss + "/consulta"
        ).openConnection();
        conexion.setRequestMethod("POST");
        conexion.setConnectTimeout(TIMEOUT_MS);
        conexion.setReadTimeout(TIMEOUT_MS);
        conexion.setDoOutput(true);
        conexion.setRequestProperty(
                "Content-Type", "application/json; charset=UTF-8"
        );
        conexion.setRequestProperty("Accept", "application/json");
        conexion.setFixedLengthStreamingMode(cuerpo.length);

        try {
            try (OutputStream salida = conexion.getOutputStream()) {
                salida.write(cuerpo);
            }

            int codigoRespuesta = conexion.getResponseCode();
            if (codigoRespuesta < 200 || codigoRespuesta >= 300) {
                throw new IOException(
                        "La API de consultas respondió con HTTP "
                        + codigoRespuesta + "."
                );
            }
        } finally {
            conexion.disconnect();
        }
    }
}
