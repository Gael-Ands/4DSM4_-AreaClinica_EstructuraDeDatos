package Daniel;


// Historia: HU-A11 y HU-A14 (adaptado a javax.servlet y Gson)

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

import com.google.gson.JsonObject;

@WebServlet(name = "RecetasServlet", urlPatterns = {"/recetas"})
public class RecetasServlet extends HttpServlet {

    // Servicios compartidos durante la vida del Servlet.
    private final ServicioCatalogo servicioCatalogo =
            new ServicioCatalogo();

    private final ServicioRecetas servicioRecetas =
            new ServicioRecetas();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        JsonObject resultado = new JsonObject();

        resultado.addProperty("mensaje", "Servicio de recetas disponible");
        resultado.addProperty("pendientes",
                servicioRecetas.getPendientes().size());

        response.getWriter().write(resultado.toString());
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        JsonObject resultado = new JsonObject();

        try {
            String nss = request.getParameter("nss");
            String area = request.getParameter("area");
            String clave = request.getParameter("clave");
            String cantidadTexto = request.getParameter("cantidad");
            String indicaciones = request.getParameter("indicaciones");

            // Validar campos obligatorios.
            if (nss == null || nss.trim().isEmpty()
                    || area == null || area.trim().isEmpty()
                    || clave == null || clave.trim().isEmpty()
                    || cantidadTexto == null || cantidadTexto.trim().isEmpty()
                    || indicaciones == null || indicaciones.trim().isEmpty()) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resultado.addProperty("exito", false);
                resultado.addProperty("mensaje",
                        "Todos los campos son obligatorios.");

                response.getWriter().write(resultado.toString());
                return;
            }

            // Validar cantidad.
            int cantidad;

            try {
                cantidad = Integer.parseInt(cantidadTexto.trim());
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resultado.addProperty("exito", false);
                resultado.addProperty("mensaje",
                        "La cantidad debe ser un número entero.");

                response.getWriter().write(resultado.toString());
                return;
            }

            // Validar área médica.
            if (!ValidadorReceta.esAreaValida(area)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resultado.addProperty("exito", false);
                resultado.addProperty("mensaje", "El área médica no es válida.");

                response.getWriter().write(resultado.toString());
                return;
            }

            // Consultar el medicamento en el catálogo.
            if (!servicioCatalogo.cargarCatalogo()) {
                response.setStatus(
                        HttpServletResponse.SC_BAD_GATEWAY);

                resultado.addProperty("exito", false);
                resultado.addProperty("mensaje",
                        "No fue posible consultar el catálogo.");

                response.getWriter().write(resultado.toString());
                return;
            }

            Medicamento medicamento =
                    servicioCatalogo.buscarMedicamento(clave);

            // Validar existencia y cantidad disponible.
            if (!ValidadorReceta.puedeRecetarse(
                    medicamento, cantidad)) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resultado.addProperty("exito", false);
                resultado.addProperty("mensaje",
                        "Medicamento inexistente o existencia insuficiente.");

                response.getWriter().write(resultado.toString());
                return;
            }

            // Generar folio y construir la receta.
            String folio = ValidadorReceta.generarFolio();
            String fecha = LocalDate.now().toString();

            Receta receta = new Receta(
                    folio,
                    fecha,
                    nss.trim(),
                    area.trim().toUpperCase(),
                    medicamento.getClaveMedicamento(),
                    cantidad,
                    indicaciones.trim()
            );

            // Enviar la receta mediante POST.
            boolean enviada = servicioRecetas.enviarReceta(receta);

            resultado.addProperty("exito", enviada);
            resultado.addProperty("folio_receta", folio);
            resultado.add("receta", receta.aJSON());
            resultado.addProperty("pendientes",
                    servicioRecetas.getPendientes().size());

            if (enviada) {
                resultado.addProperty("mensaje",
                        "Receta emitida y enviada correctamente.");
            } else {
                resultado.addProperty("mensaje",
                        "Receta creada, pero quedó pendiente de envío.");
            }

            response.getWriter().write(resultado.toString());

        } catch (Exception e) {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            resultado.addProperty("exito", false);
            resultado.addProperty("mensaje",
                    "Ocurrió un error al procesar la receta.");

            response.getWriter().write(resultado.toString());
        }
    }
}