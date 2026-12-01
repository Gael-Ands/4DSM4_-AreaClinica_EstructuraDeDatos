package Daniel;

// Autor: Martínez Santiago Leslie

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

// ==========================================
// 2. CONFIGURACIÓN DEL SERVLET
// ==========================================

@WebServlet(name = "CatalogoServlet",
        urlPatterns = {"/catalogo_medicamentos"})
public class CatalogoServlet extends HttpServlet {

    // ==========================================
    // 3. CONEXIÓN CON SERVICIOCATALOGO
    // ==========================================

    private final ServicioCatalogo servicio = new ServicioCatalogo();

    // ==========================================
    // 4. MÉTODO DOGET
    // ==========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // ==========================================
        // 4.1 CONFIGURACIÓN DE LA RESPUESTA
        // ==========================================

        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        // ==========================================
        // 4.2 CARGAR EL CATÁLOGO
        // ==========================================

        boolean cargado = servicio.cargarCatalogo();

        if (!cargado) {
            response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);

            JsonObject errorJSON = new JsonObject();
            errorJSON.addProperty(
                    "mensaje",
                    "No fue posible consultar el catálogo externo."
            );

            response.getWriter().write(errorJSON.toString());
            return;
        }

        // ==========================================
        // 4.3 OBTENER LA CLAVE DEL MEDICAMENTO
        // ==========================================

        String clave = request.getParameter("clave");

        // ==========================================
        // 5. BUSCAR UN MEDICAMENTO POR SU CLAVE
        // ==========================================

        if (clave != null && !clave.trim().isEmpty()) {

            Medicamento medicamento = servicio.buscarMedicamento(clave);

            if (medicamento == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);

                JsonObject errorJSON = new JsonObject();
                errorJSON.addProperty("mensaje", "Medicamento no encontrado");
                errorJSON.addProperty("clave_medicamento", clave.trim());

                response.getWriter().write(errorJSON.toString());
                return;
            }

            JsonObject medicamentoJSON = medicamento.aJSON();
            response.getWriter().write(medicamentoJSON.toString());
            return;
        }

        // ==========================================
        // 6. CONSULTAR TODO EL CATÁLOGO
        // ==========================================

        JsonArray medicamentosJSON = new JsonArray();

        for (Medicamento medicamento : servicio.getCatalogo().values()) {
            medicamentosJSON.add(medicamento.aJSON());
        }

        // ==========================================
        // 7. CONSTRUIR LA RESPUESTA DEL CATÁLOGO
        // ==========================================

        JsonObject respuestaJSON = new JsonObject();
        respuestaJSON.addProperty("total", medicamentosJSON.size());
        respuestaJSON.add("datos", medicamentosJSON);

        // ==========================================
        // 8. ENVIAR LA RESPUESTA AL NAVEGADOR
        // ==========================================

        response.getWriter().write(respuestaJSON.toString());
    }
}