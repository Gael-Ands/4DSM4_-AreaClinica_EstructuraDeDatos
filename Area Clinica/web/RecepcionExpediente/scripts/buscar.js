/**
- Archivo: buscar.js
- Responsables: Sevilla Lopez Kevin Giovanni [Integrante 2]
 */

let diccionarioPadron = new Map();      // NSS -> Datos del alumno asegurado
let diccionarioExpedientes = new Map(); // NSS -> Lista (Array) de atenciones cerradas

function cargarExpedientesLocales() {
    try {
        const guardado = JSON.parse(localStorage.getItem("expedientesClinicos")) || [];
        diccionarioExpedientes = new Map(guardado);
    } catch (error) {
        console.error("Error al leer expedientes locales:", error);
        diccionarioExpedientes = new Map();
    }
}

function guardarExpedientesLocales() {
    try {
        localStorage.setItem(
            "expedientesClinicos",
            JSON.stringify(Array.from(diccionarioExpedientes.entries()))
        );
    } catch (error) {
        console.error("Error al guardar expedientes locales:", error);
    }
}

async function cargarPadron() {
    const estadoDiv = document.getElementById("estadoServicio");
    let conectadoRemoto = false;

    try {
        if (typeof BASE === "undefined" || !BASE) {
            throw new Error("La URL base (confi.js) no está definida.");
        }

        const respuesta = await fetch(`${BASE}/padron_asegurados`, {
            method: "GET",
            headers: { "Accept": "application/json" }
        });

        if (!respuesta.ok) {
            throw new Error(`El servidor respondió con Error HTTP ${respuesta.status}`);
        }

        const json = await respuesta.json();

        // validacion de que el JSON traiga el arreglo esperado
        const listaRegistros = Array.isArray(json.datos) ? json.datos : (Array.isArray(json) ? json : null);
        if (!listaRegistros) {
            throw new Error("Formato de datos inesperado en la respuesta del servidor.");
        }

        diccionarioPadron = new Map(
            listaRegistros.map(registro => [String(registro.nss).trim(), registro])
        );

        conectadoRemoto = true;

        if (estadoDiv) {
            estadoDiv.innerHTML = `
                <strong>Servicio conectado correctamente</strong><br>
                Total de registros recibidos: <strong>${json.total ?? diccionarioPadron.size}</strong> | 
                Guardados en diccionario: <strong>${diccionarioPadron.size}</strong>
            `;
        }

    } catch (error) {
        console.warn("Fallo al conectar con el servicio remoto:", error);
        if (estadoDiv) {
            estadoDiv.innerHTML = `
                <strong>Aviso:</strong> El servicio remoto no está disponible (${error.message}).<br>
                <em>Operando en modo de respaldo local.</em>
            `;
        }
    }

    try {
        const pacientesLocales = JSON.parse(localStorage.getItem("padronPacientes")) || [];
        pacientesLocales.forEach(p => {
            const nssLocal = String(p.nss || p.numero || "").trim();
            if (nssLocal && !diccionarioPadron.has(nssLocal)) {
                diccionarioPadron.set(nssLocal, {
                    nss: nssLocal,
                    nombre: p.nombre || `${p.nombres || ""} ${p.apellidos || ""}`.trim() || "Sin nombre",
                    matricula: p.matricula || "N/A",
                    carrera: p.carrera || "N/A",
                    vigente: p.vigente || "N"
                });
            }
        });
    } catch (errorLocal) {
        console.error("Error al procesar el respaldo local de pacientes:", errorLocal);
    }

    if (diccionarioPadron.size > 0) {
        const primerNss = diccionarioPadron.keys().next().value;
        const inputNss = document.getElementById("numero");
        if (inputNss) {
            inputNss.placeholder = `Ej. ${primerNss}`;
        }
    }
}

function buscarPaciente() {
    try {
        const inputNumero = document.getElementById("numero");
        const numero = inputNumero ? inputNumero.value.trim() : "";
        const divEncontrado = document.getElementById("encontrado");
        const divNoEncontrado = document.getElementById("noEncontrado");

        if (divEncontrado) divEncontrado.classList.add("oculto");
        if (divNoEncontrado) divNoEncontrado.classList.add("oculto");

        if (numero === "") {
            alert("Ingresa el número de seguridad social");
            return;
        }

        const paciente = diccionarioPadron.get(numero);

        if (paciente) {
            const esVigente = paciente.vigente && String(paciente.vigente).toUpperCase() === "S";
            const estatusSeguro = esVigente
                ? "Asegurado (Vigente)"
                : "Seguro No Vigente (Atención como Particular)";

            if (divEncontrado) divEncontrado.classList.remove("oculto");

            const datosPacienteEl = document.getElementById("datosPaciente");
            if (datosPacienteEl) {
                datosPacienteEl.textContent =
                    `NSS: ${paciente.nss} | Nombre: ${paciente.nombre} | ` +
                    `Matrícula: ${paciente.matricula} | Carrera: ${paciente.carrera} | ` +
                    `Estatus: ${estatusSeguro}`;
            }

            if (document.getElementById("nss")) document.getElementById("nss").value = paciente.nss || "";
            if (document.getElementById("nombre")) document.getElementById("nombre").value = paciente.nombre || "";
            if (document.getElementById("matricula")) document.getElementById("matricula").value = paciente.matricula || "";
            if (document.getElementById("carrera")) document.getElementById("carrera").value = paciente.carrera || "";
            if (document.getElementById("estatus")) document.getElementById("estatus").value = estatusSeguro;

            sessionStorage.setItem("pacienteVerificado", numero);
            sessionStorage.setItem("datosPacienteActual", JSON.stringify({
                ...paciente,
                esVigente,
                estatusSeguro
            }));

        } else {
            if (divNoEncontrado) divNoEncontrado.classList.remove("oculto");
            sessionStorage.removeItem("pacienteVerificado");
            sessionStorage.removeItem("datosPacienteActual");
        }
    } catch (error) {
        console.error("Error inesperado al buscar paciente:", error);
        alert("Ocurrió un error al procesar la búsqueda del paciente.");
    }
}

function registrarAtencionEnExpediente(nss, fecha, area, diagnostico, foliosReceta) {
    try {
        cargarExpedientesLocales();
        const nssLimpio = String(nss).trim();
        const areasValidas = ["URG", "MG", "MP"];

        if (!areasValidas.includes(area)) {
            console.error("Área no válida para el expediente (RN-A06):", area);
            return false;
        }

        if (!diccionarioExpedientes.has(nssLimpio)) {
            diccionarioExpedientes.set(nssLimpio, []);
        }

        const nuevaAtencion = {
            fecha: fecha,
            area: area,
            diagnostico: diagnostico,
            folios_receta: foliosReceta || []
        };

        diccionarioExpedientes.get(nssLimpio).push(nuevaAtencion);
        guardarExpedientesLocales();
        return true;
    } catch (error) {
        console.error("Error al registrar atención en expediente:", error);
        return false;
    }
}

function consultarExpediente(nss) {
    try {
        cargarExpedientesLocales();
        const inputNumero = document.getElementById("numero");
        const nssLimpio = nss ? String(nss).trim() : (inputNumero ? inputNumero.value.trim() : "");
        const cajaExpediente = document.getElementById("cajaExpediente");

        if (!nssLimpio) {
            alert("Ingresa un NSS para consultar su expediente.");
            return [];
        }

        const historial = diccionarioExpedientes.get(nssLimpio) || [];

        if (cajaExpediente) {
            cajaExpediente.classList.remove("oculto");
            if (historial.length === 0) {
                cajaExpediente.innerHTML = `<p>El paciente con NSS <strong>${nssLimpio}</strong> no tiene atenciones previas registradas.</p>`;
            } else {
                let html = `<h3>Expediente Clínico - NSS: ${nssLimpio}</h3><ul>`;
                historial.forEach((atencion, index) => {
                    const recetasTexto = Array.isArray(atencion.folios_receta) && atencion.folios_receta.length > 0
                        ? atencion.folios_receta.join(", ")
                        : "Sin receta";
                    html += `
                        <li>
                            <strong>Atención #${index + 1} (${atencion.fecha})</strong> - Área: ${atencion.area}<br>
                            Diagnóstico: ${atencion.diagnostico}<br>
                            Recetas emitidas: ${recetasTexto}
                        </li>
                    `;
                });
                html += `</ul>`;
                cajaExpediente.innerHTML = html;
            }
        }

        return historial;
    } catch (error) {
        console.error("Error al consultar expediente:", error);
        alert("No se pudo cargar el expediente clínico.");
        return [];
    }
}

// INICIALIZACIÓN Y EVENTOS DEL DOM
document.addEventListener("DOMContentLoaded", async function() {
    try {
        cargarExpedientesLocales();
        await cargarPadron();

        const btnBuscar = document.getElementById("btnBuscar");
        if (btnBuscar) {
            btnBuscar.addEventListener("click", buscarPaciente);
        }

        const btnExpediente = document.getElementById("btnExpediente");
        if (btnExpediente) {
            btnExpediente.addEventListener("click", () => consultarExpediente());
        }

        const btnRegistro = document.getElementById("btnRegistro");
        if (btnRegistro) {
            btnRegistro.addEventListener("click", function() {
                window.location.href = "registro.html";
            });
        }

        const btnContinuar = document.getElementById("btnContinuar");
        if (btnContinuar) {
            btnContinuar.addEventListener("click", function() {
                try {
                    const numero = document.getElementById("numero").value.trim();
                    const verificado = sessionStorage.getItem("pacienteVerificado");

                    if (!verificado || verificado !== numero) {
                        alert("Primero verifica al paciente");
                        return;
                    }

                    const tipo = document.getElementById("tipo").value;
                    const altura = document.getElementById("altura").value;
                    const peso = document.getElementById("peso").value;
                    const sangre = document.getElementById("sangre").value;
                    const descripcion = document.getElementById("descripcion").value;

                    if (!tipo || !altura || !peso || !sangre || !descripcion.trim()) {
                        alert("Completa todos los datos de atención");
                        return;
                    }

                    if (Number(altura) <= 0 || Number(peso) <= 0) {
                        alert("Ingresa valores válidos mayores a 0 para altura y peso");
                        return;
                    }

                    const paginas = {
                        urgencias: "urgencias.html",
                        consultas: "consultas.html",
                        vacunacion: "vacunacion.html"
                    };

                    if (!paginas[tipo]) {
                        alert("Selecciona un tipo de atención válido");
                        return;
                    }

                    const pacienteActual = JSON.parse(sessionStorage.getItem("datosPacienteActual")) || {};

                    const datosAtencion = {
                        numero: numero,
                        paciente: pacienteActual,
                        tipo: tipo,
                        altura: altura,
                        peso: peso,
                        sangre: sangre,
                        descripcion: descripcion.trim()
                    };

                    sessionStorage.setItem("datosAtencion", JSON.stringify(datosAtencion));

                    window.location.href = `${paginas[tipo]}?nss=${encodeURIComponent(numero)}`;
                } catch (errContinuar) {
                    console.error("Error al procesar los datos para continuar:", errContinuar);
                    alert("Ocurrió un error al guardar los datos de la atención.");
                }
            });
        }

        const parametros = new URLSearchParams(window.location.search);
        if (parametros.has("numero") && document.getElementById("numero")) {
            document.getElementById("numero").value = parametros.get("numero");
            buscarPaciente();
        }
    } catch (errorInit) {
        console.error("Error crítico en la inicialización de la página:", errorInit);
    }
});