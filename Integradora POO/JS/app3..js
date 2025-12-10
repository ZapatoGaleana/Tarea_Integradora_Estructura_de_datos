/**
 * =================================================================
 * ARCHIVO: app3..js
 * DESCRIPCIÓN: Este archivo maneja todo lo relacionado con el historial médico
 *              - Ver todos los historiales
 *              - Eliminar historiales
 *              - Las funciones de "Ver última acción" y "Deshacer" están en historial-medico.html
 * =================================================================
 */

// Esta es la dirección donde está nuestro servidor (el backend)
const API_URL_HISTORIALES = 'http://localhost:8080/api/historiales'; 

// Aquí guardamos referencias a los elementos de la página HTML
const formRegistrarHistorial = document.getElementById('formRegistrarHistorial');
const bodyTableHistoriales = document.getElementById('bodyTableHistoriales'); 

// Inputs del formulario (IDs del crear-historial.html)
const selectPacienteHistorial = document.getElementById('paciente'); // Ahora es un selector
const inputFecha = document.getElementById('fecha');
const inputDiagnostico = document.getElementById('diagnostico');
const inputTratamiento = document.getElementById('tratamiento');
const inputNotas = document.getElementById('notas');

let idHistorialEnEdicion = null; 

/**
 * =================================================================
 * FUNCIÓN DE REGISTRO DE HISTORIAL
 * =================================================================
 * Esta función ya no se usa mucho porque los historiales se crean
 * automáticamente cuando se atiende una cita, pero la dejamos por si acaso
 */

async function registrarHistorial() {
    // Obtenemos el ID del paciente que está seleccionado en el menú desplegable
    let pacienteId = '';
    if (selectPacienteHistorial) {
        const selectedOption = selectPacienteHistorial.options[selectPacienteHistorial.selectedIndex];
        // El valor del option es el ID del paciente
        pacienteId = selectedOption ? selectedOption.value : '';
    }
    
    const historial = {
        pacienteId: pacienteId, // CAMBIO: Usar pacienteId en lugar de paciente
        fecha: inputFecha.value,
        diagnostico: inputDiagnostico.value,
        tratamiento: inputTratamiento.value,
        notas: inputNotas.value,
    };

    try {
        const respuesta = await fetch(API_URL_HISTORIALES, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(historial)
        });

        if (respuesta.ok) {
            alert('Historial registrado exitosamente.');
            formRegistrarHistorial.reset();
            window.location.href = 'historial-medico.html'; 
        } else {
            console.error('Error de registro:', respuesta.status, await respuesta.text());
            alert('Error al registrar. Revisa la consola y el servidor.');
        }
    } catch (error) {
        console.error('Error de conexión (POST):', error);
        alert('Error de conexión con el servidor.');
    }
}

// FUNCIÓN DE ACTUALIZACIÓN (PUT)

async function actualizarHistorial() {
    if (!idHistorialEnEdicion) return;

    // Obtener el ID del paciente desde el selector
    let pacienteId = '';
    if (selectPacienteHistorial) {
        const selectedOption = selectPacienteHistorial.options[selectPacienteHistorial.selectedIndex];
        pacienteId = selectedOption ? selectedOption.value : '';
    }

    const historialActualizado = {
        idHistorial: idHistorialEnEdicion, 
        pacienteId: pacienteId, // CAMBIO: Usar pacienteId en lugar de paciente
        fecha: inputFecha.value,
        diagnostico: inputDiagnostico.value,
        tratamiento: inputTratamiento.value,
        notas: inputNotas.value,
    };

    try {
        const respuesta = await fetch(`${API_URL_HISTORIALES}/${idHistorialEnEdicion}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(historialActualizado)
        });

        if (respuesta.ok) {
            alert('Historial actualizado exitosamente.');
            localStorage.removeItem('editIdHistorial'); // Limpiar después de actualizar
            idHistorialEnEdicion = null; 
            window.location.href = 'historial-medico.html'; 
        } else {
            console.error('Error de actualización:', respuesta.status, await respuesta.text());
            alert('Error al actualizar historial. Revisa el servidor.');
        }

    } catch (error) {
        console.error('Error de conexión (PUT):', error);
        alert('Error de conexión con el servidor.');
    }
}

// FUNCIÓN DE CARGA PARA EDICIÓN (GET por ID)

async function cargarDatosParaEdicion(id) {
    idHistorialEnEdicion = id; // Establecer el modo edición
    try {
        const respuesta = await fetch(`${API_URL_HISTORIALES}/${id}`, { method: 'GET' });
        if (!respuesta.ok) throw new Error('Error al cargar datos para edición. Estado: ' + respuesta.status);

        const historial = await respuesta.json();
        
        // 1. Rellenar Inputs
        // Cargar pacientes primero si no están cargados
        if (selectPacienteHistorial && selectPacienteHistorial.options.length <= 1) {
            await cargarPacientesEnSelectorHistorial();
        }
        if (selectPacienteHistorial && historial.paciente) {
            // Buscar el option que coincida con el paciente
            for (let i = 0; i < selectPacienteHistorial.options.length; i++) {
                if (selectPacienteHistorial.options[i].value === historial.paciente || 
                    selectPacienteHistorial.options[i].text.includes(historial.paciente)) {
                    selectPacienteHistorial.selectedIndex = i;
                    break;
                }
            }
        }
        inputDiagnostico.value = historial.diagnostico || '';
        inputTratamiento.value = historial.tratamiento || '';
        inputNotas.value = historial.notas || '';
        
        // 2. Formato de Fecha
        const fechaObjeto = new Date(historial.fecha);
        const yyyy = fechaObjeto.getFullYear();
        const mm = String(fechaObjeto.getMonth() + 1).padStart(2, '0');
        const dd = String(fechaObjeto.getDate()).padStart(2, '0');
        inputFecha.value = `${yyyy}-${mm}-${dd}`;
        
        // 3. Cambiar Botón de envío
        const botonSubmit = document.querySelector('#formRegistrarHistorial button[type="submit"]');
        if (botonSubmit) {
            botonSubmit.textContent = 'Actualizar Historial';
            botonSubmit.classList.remove('btn-primary');
            botonSubmit.classList.add('btn-warning');
        }
        console.log(`Datos del historial ${id} cargados para edición.`);

    } catch (error) {
        console.error('Error al cargar datos para edición:', error);
        alert('No se pudieron cargar los datos del historial (Revisa el servidor y la consola).');
    }
}

// FUNCIÓN DEL BOTÓN EDITAR EN LA TABLA

//función que SÓLO guarda la ID y redirige
function redirigirParaEdicion(id) {
    localStorage.setItem('editIdHistorial', id);
    window.location.href = 'crear-historial.html'; 
}

/**
 * =================================================================
 * FUNCIÓN DE LISTADO DE HISTORIALES
 * =================================================================
 * Esta función pide al servidor todos los historiales médicos
 * y los muestra en una tabla bonita
 */

async function listarHistoriales() {
    if (!bodyTableHistoriales) return; 

    try {
        const respuesta = await fetch(API_URL_HISTORIALES, { method: 'GET' });
        if (!respuesta.ok) throw new Error('Error al cargar historiales.');

        const historiales = await respuesta.json(); 
        bodyTableHistoriales.innerHTML = ''; 

        if (historiales.length === 0) {
            bodyTableHistoriales.innerHTML = `<tr><td colspan="7" class="text-center">No hay registros de historial clínico.</td></tr>`;
            return;
        }

        historiales.forEach((historial, index) => {
            const fechaObjeto = new Date(historial.fecha);
            const fechaFormateada = fechaObjeto.toLocaleDateString('es-ES');
            
            bodyTableHistoriales.innerHTML += `
                <tr>
                    <td>${index + 1}</td>
                    <td>${historial.paciente || 'N/D'}</td>
                    <td>${fechaFormateada}</td>
                    <td>${historial.diagnostico || 'N/D'}</td>
                    <td>${historial.tratamiento || 'N/D'}</td>
                    <td>${historial.notas || 'N/D'}</td>
                    <td>
                        <button class="btn btn-sm btn-danger btn-action" 
                                onclick="eliminarHistorial('${historial.idHistorial}')">Eliminar</button>
                    </td>
                </tr>
            `;
        });

    } catch (error) {
        bodyTableHistoriales.innerHTML = `<tr><td colspan="7" class="text-center">Error al conectar con el servidor. ¿Está corriendo Spring Boot?</td></tr>`;
    }
}

// FUNCIÓN DE ELIMINACIÓN (DELETE)

async function eliminarHistorial(id) {
    if (!confirm('¿Está seguro de que desea eliminar este registro de historial?')) return;
    try {
        const respuesta = await fetch(`${API_URL_HISTORIALES}/${id}`, { method: 'DELETE' });
        if (respuesta.ok) {
            alert('Registro eliminado correctamente.');
            listarHistoriales(); 
        } else {
            alert('Error al eliminar el registro.');
        }
    } catch (error) {
        alert('Hubo un error de conexión al eliminar.');
    }
}

// INICIALIZACIÓN Y MANEJO DE EVENTOS

// Manejador del SUBMIT (para el formulario en crear-historial.html)
if (formRegistrarHistorial) {
    formRegistrarHistorial.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (idHistorialEnEdicion) {
            await actualizarHistorial();
        } else {
            await registrarHistorial();
        }
    });

    // Carga inicial para el modo Edición si se redirigió desde el listado
    const editId = localStorage.getItem('editIdHistorial');
    if (editId) {
        // Si hay una ID en localStorage, la usamos para cargar los datos en el formulario
        cargarDatosParaEdicion(editId);
    }
}

// Inicialización de funciones globales y carga de datos
window.eliminarHistorial = eliminarHistorial; 
window.redirigirParaEdicion = redirigirParaEdicion; // Hacer la nueva función accesible

// Función para cargar pacientes en el selector de historiales
async function cargarPacientesEnSelectorHistorial() {
    if (!selectPacienteHistorial) return;
    
    try {
        const respuesta = await fetch('http://localhost:8080/api/pacientes', { method: 'GET' });
        if (!respuesta.ok) throw new Error('Error al cargar pacientes');
        
        const pacientes = await respuesta.json();
        selectPacienteHistorial.innerHTML = '<option value="">Seleccione un paciente...</option>';
        
        pacientes.forEach(paciente => {
            const option = document.createElement('option');
            option.value = paciente.idPaciente; // El ID se guarda aquí para enviarlo al backend
            option.textContent = paciente.nombre; // Solo mostramos el nombre, sin el ID
            selectPacienteHistorial.appendChild(option);
        });
    } catch (error) {
        console.error('Error al cargar pacientes:', error);
        selectPacienteHistorial.innerHTML = '<option value="">Error al cargar pacientes</option>';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    // Carga los historiales si estamos en la página de listado
    if (bodyTableHistoriales) {
        listarHistoriales();
    }
    // Cargar pacientes en el selector si existe
    if (selectPacienteHistorial) {
        cargarPacientesEnSelectorHistorial();
    }
});