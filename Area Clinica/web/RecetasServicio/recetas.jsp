<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recetas y Catálogo de Medicamentos - Equipo 5</title>
    <link rel="stylesheet" href="Interfaz/estilo.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <h1>Módulo de Recetas y Catálogo</h1>
        <p class="subtitulo">Área Clínica — Equipo 5 (Recetas y Servicio)</p>
    </div>

    <div class="grid">
        <!-- Consulta y búsqueda en el catálogo -->
        <div class="tarjeta">
            <h2>Consultar Catálogo / Buscar por Clave</h2>
            <div class="campo">
                <label for="claveBusqueda">Clave del medicamento (opcional)</label>
                <input type="text" id="claveBusqueda" placeholder="Ej. MED-001">
            </div>
            <div class="fila-botones">
                <button type="button" onclick="buscarPorClave()">Buscar clave</button>
                <button type="button" class="secundario" onclick="cargarTodoCatalogo()">Ver todo el catálogo</button>
            </div>
            <div id="msgCatalogo" class="mensaje"></div>
        </div>

        <!-- Registro y envío de receta -->
        <div class="tarjeta">
            <h2>Emitir Receta Médica</h2>
            <form id="formReceta" onsubmit="enviarReceta(event)">
                <div class="campo">
                    <label for="nss">NSS</label>
                    <input type="text" id="nss" name="nss" required placeholder="Ej. 12345678901">
                </div>
                <div class="campo">
                    <label for="area">Área médica</label>
                    <select id="area" name="area" required>
                        <option value="MG">MG - Medicina General</option>
                        <option value="URG">URG - Urgencias</option>
                        <option value="MP">MP - Medicina Preventiva</option>
                    </select>
                </div>
                <div class="campo">
                    <label for="clave">Clave del medicamento</label>
                    <input type="text" id="clave" name="clave" required placeholder="Ej. MED-001">
                </div>
                <div class="campo">
                    <label for="cantidad">Cantidad</label>
                    <input type="number" id="cantidad" name="cantidad" min="1" required placeholder="Ej. 2">
                </div>
                <div class="campo">
                    <label for="indicaciones">Indicaciones médicas</label>
                    <textarea id="indicaciones" name="indicaciones" required placeholder="Ej. Tomar 1 tableta cada 8 horas por 5 días"></textarea>
                </div>
                <button type="submit">Registrar y enviar receta</button>
            </form>
            <div id="msgReceta" class="mensaje"></div>
        </div>
    </div>

    <!-- Resultados del catálogo -->
    <div class="tarjeta">
        <h2>Resultados del Catálogo</h2>
        <div id="resumenCatalogo">Aún no se ha consultado el catálogo.</div>
        <table>
            <thead>
                <tr>
                    <th>Clave</th>
                    <th>Nombre / Descripción</th>
                    <th>Existencia</th>
                </tr>
            </thead>
            <tbody id="tablaCatalogo"></tbody>
        </table>
    </div>
</div>

<script>
    const ctx = "<%= request.getContextPath() %>";

    function mostrarMensaje(id, texto, esError) {
        const el = document.getElementById(id);
        el.textContent = texto;
        el.className = "mensaje " + (esError ? "error" : "ok");
    }

    function renderizarMedicamentos(lista) {
        const tbody = document.getElementById("tablaCatalogo");
        tbody.innerHTML = "";

        if (!lista || lista.length === 0) {
            tbody.innerHTML = "<tr><td colspan='3'>Sin registros para mostrar.</td></tr>";
            return;
        }

        lista.forEach(med => {
            const clave = med.clave_medicamento || med.claveMedicamento || med.clave || "";
            const nombre = med.nombre || med.descripcion || med.medicamento || JSON.stringify(med);
            const existencia = med.existencia !== undefined ? med.existencia : (med.stock !== undefined ? med.stock : "-");

            const tr = document.createElement("tr");
            tr.innerHTML =
                "<td>" + clave + "</td>" +
                "<td>" + nombre + "</td>" +
                "<td>" + existencia + "</td>";
            tbody.appendChild(tr);
        });
    }

    async function buscarPorClave() {
        const clave = document.getElementById("claveBusqueda").value.trim();
        if (!clave) {
            mostrarMensaje("msgCatalogo", "Escribe una clave para buscar o usa 'Ver todo el catálogo'.", true);
            return;
        }

        try {
            const resp = await fetch(ctx + "/catalogo_medicamentos?clave=" + encodeURIComponent(clave));
            const data = await resp.json();

            if (!resp.ok) {
                mostrarMensaje("msgCatalogo", data.mensaje || "No se encontró el medicamento.", true);
                renderizarMedicamentos([]);
                document.getElementById("resumenCatalogo").textContent = "Sin resultados.";
                return;
            }

            mostrarMensaje("msgCatalogo", "Medicamento encontrado.", false);
            document.getElementById("resumenCatalogo").textContent = "Mostrando 1 resultado.";
            renderizarMedicamentos([data]);
        } catch (err) {
            mostrarMensaje("msgCatalogo", "Error al consultar /catalogo_medicamentos.", true);
        }
    }

    async function cargarTodoCatalogo() {
        try {
            const resp = await fetch(ctx + "/catalogo_medicamentos");
            const data = await resp.json();

            if (!resp.ok) {
                mostrarMensaje("msgCatalogo", data.mensaje || "Error al cargar el catálogo.", true);
                return;
            }

            const lista = Array.isArray(data.datos) ? data.datos : [];
            mostrarMensaje("msgCatalogo", "Catálogo cargado correctamente.", false);
            document.getElementById("resumenCatalogo").textContent = "Total de medicamentos: " + (data.total ?? lista.length);
            renderizarMedicamentos(lista);
        } catch (err) {
            mostrarMensaje("msgCatalogo", "Error de conexión con /catalogo_medicamentos.", true);
        }
    }

    async function enviarReceta(event) {
        event.preventDefault();

        const params = new URLSearchParams();
        params.append("nss", document.getElementById("nss").value.trim());
        params.append("area", document.getElementById("area").value);
        params.append("clave", document.getElementById("clave").value.trim());
        params.append("cantidad", document.getElementById("cantidad").value.trim());
        params.append("indicaciones", document.getElementById("indicaciones").value.trim());

        try {
            const resp = await fetch(ctx + "/recetas", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
                body: params.toString()
            });
            const data = await resp.json();

            if (!resp.ok && !data.folio_receta) {
                mostrarMensaje("msgReceta", data.mensaje || "No se pudo procesar la receta.", true);
                return;
            }

            const folioInfo = data.folio_receta ? " | Folio: " + data.folio_receta : "";
            mostrarMensaje("msgReceta", (data.mensaje || "Operación completada") + folioInfo, !data.exito && !data.folio_receta);

            if (data.exito) {
                document.getElementById("formReceta").reset();
            }
        } catch (err) {
            mostrarMensaje("msgReceta", "Error al comunicarse con /recetas.", true);
        }
    }
</script>
</body>
</html>