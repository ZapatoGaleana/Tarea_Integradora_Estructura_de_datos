/**
 * =================================================================
 * ARCHIVO: app2.js
 * DESCRIPCIÓN: Este archivo maneja todo lo relacionado con las citas médicas
 *              - Registrar nuevas citas
 *              - Ver todas las citas
 *              - Eliminar citas
 * =================================================================
 */

// Esta es la dirección donde está nuestro servidor (el backend)
// Todas las peticiones van a esta dirección
const API_URL_CITAS = 'http://localhost:8080/api/citas';

// Aquí guardamos referencias a los elementos de la página HTML
// Así podemos leer y escribir en ellos fácilmente
const formRegistrarCita = document.getElementById('formRegistrarCita');

// IDs flexibles para diferentes páginas
const selectPacienteCita = document.getElementById('paciente'); // Selector de paciente (admin)
const inputNombreCita = document.getElementById('nombre'); // Input de nombre (paciente)
const inputEmailCita = document.getElementById('email');
const inputTelefonoCita = document.getElementById('telefono');
const inputFechaCita = document.getElementById('fecha');
const inputHoraCita = document.getElementById('hora'); // Para capturar la hora del input HTML (opcional)
const inputMotivoCita = document.getElementById('motivo');
const inputUrgenciaCita = document.getElementById('urgencia');

// Elementos de la página de GESTIÓN (citas.html)
const bodyTableCitas = document.getElementById('bodyTableCitas');

/**
 * =================================================================
 * FUNCIONALIDAD DE REGISTRO DE CITAS
 * =================================================================
 * Cuando alguien llena el formulario y hace clic en "Registrar",
 * esta función toma todos los datos y los envía al servidor
 */

if (formRegistrarCita) {
    // Escuchamos cuando alguien envía el formulario
    formRegistrarCita.addEventListener('submit', async (event) => {
        // Esto evita que la página se recargue cuando se envía el formulario
        // Queremos manejar todo con JavaScript, no con el comportamiento normal del HTML
        event.preventDefault();

        // Primero obtenemos el ID del paciente
        // Puede venir de un selector (si es admin) o de un input (si es paciente)
        let pacienteId = '';
        if (selectPacienteCita) {
            // Si hay un selector, tomamos el valor seleccionado (que es el ID del paciente)
            pacienteId = selectPacienteCita.value;
        } else if (inputNombreCita) {
            // Si hay un input de nombre, usamos ese valor
            pacienteId = inputNombreCita.value;
        }
        
        // Ahora creamos un objeto con todos los datos de la cita
        // Este objeto es lo que vamos a enviar al servidor
        const cita = {
            nombrePaciente: pacienteId, // El ID del paciente
            email: inputEmailCita ? inputEmailCita.value : '',
            telefono: inputTelefonoCita ? inputTelefonoCita.value : '',
            fecha: inputFechaCita ? inputFechaCita.value : '',           
            motivo: inputMotivoCita ? inputMotivoCita.value : '',
            // La urgencia: 1 es Alta (muy urgente), 2 es Media, 3 es Baja (poco urgente)
            urgencia: inputUrgenciaCita ? parseInt(inputUrgenciaCita.value) : 2,
            estado: "Pendiente" // Todas las citas nuevas empiezan como "Pendiente"
        };

        // Intentamos enviar los datos al servidor
        try {
            // Hacemos una petición al servidor para crear la cita
            const respuesta = await fetch(API_URL_CITAS, {
                method: 'POST', // POST significa "crear algo nuevo"
                headers: { 'Content-Type': 'application/json' }, // Le decimos que enviamos datos en formato JSON
                body: JSON.stringify(cita) // Convertimos nuestro objeto a texto JSON
            });

            // Si todo salió bien, mostramos un mensaje y redirigimos
            if (respuesta.ok) {
                alert('Cita registrada exitosamente. Redirigiendo...');
                formRegistrarCita.reset(); // Limpiamos el formulario
                // Dependiendo de dónde estemos, vamos a una página u otra
                const currentPath = window.location.pathname;
                if (currentPath.includes('admin')) {
                    window.location.href = 'citas.html'; // Si es admin, va a la lista de citas
                } else {
                    window.location.href = '../HTML/mis-citas.html'; // Si es paciente, va a sus citas
                } 
            } else {
                // Si algo salió mal, mostramos un error
                console.error('Error de registro de cita. Código:', respuesta.status);
                const errorBody = await respuesta.text();
                console.error('Cuerpo de error (Backend):', errorBody);
                alert('Error al registrar la cita. Revisa la consola del servidor (Spring Boot).');
            }
        } catch (error) {
            // Si ni siquiera pudimos conectarnos al servidor, mostramos este error
            console.error('Error de conexión (Frontend):', error);
            alert('Hubo un error de conexión con el servidor. ¿Está ejecutándose Spring Boot?');
        }
    });
}

/**
 * =================================================================
 * FUNCIONALIDAD DE GESTIÓN DE CITAS
 * =================================================================
 * Estas funciones permiten ver todas las citas y eliminarlas
 */

// Esta función pide al servidor todas las citas y las muestra en una tabla
async function listarCitas() {
    if (!bodyTableCitas) return; 

    try {
        const respuesta = await fetch(API_URL_CITAS, { method: 'GET' });

        if (!respuesta.ok) {
            throw new Error('Error al cargar citas: ' + respuesta.statusText);
        }

        const citas = await respuesta.json(); 
        bodyTableCitas.innerHTML = ''; // Limpiar la tabla

        if (citas.length === 0) {
            bodyTableCitas.innerHTML = `<tr><td colspan="6" class="text-center">No hay citas médicas registradas.</td></tr>`;
            return;
        }

        // Llenar la tabla con los datos
        citas.forEach((cita, index) => {
            // Formateo de la fecha (timestamp de Java a formato legible)
            const fechaObjeto = new Date(cita.fecha);
            const fechaFormateada = fechaObjeto.toLocaleDateString('es-ES');
            
            // Mapear urgencia numérica a texto
            let urgenciaTexto = 'Media';
            let urgenciaBadge = 'bg-warning';
            if (cita.urgencia === 1) {
                urgenciaTexto = 'Alta';
                urgenciaBadge = 'bg-danger';
            } else if (cita.urgencia === 3) {
                urgenciaTexto = 'Baja';
                urgenciaBadge = 'bg-info';
            }
            
            let html = `
                <tr>
                    <td>${index + 1}</td>
                    <td>${cita.nombrePaciente || 'N/D'}</td>
                    <td>${fechaFormateada}</td>
                    <td><span class="badge ${urgenciaBadge}">${urgenciaTexto}</span></td>
                    <td>${cita.motivo || 'N/D'}</td>
                    <td>${cita.estado || 'Pendiente'}</td>
                    <td>
                        <button class="btn btn-sm btn-danger btn-action" 
                                onclick="eliminarCita('${cita.idCita}')">Eliminar</button>
                    </td>
                </tr>
            `;
            bodyTableCitas.innerHTML += html;
        });

    } catch (error) {
        console.error('Error en listarCitas:', error);
        bodyTableCitas.innerHTML = `<tr><td colspan="6" class="text-center">Error al conectar con el servidor. ¿Está corriendo Spring Boot?</td></tr>`;
    }
}

// Esta función elimina una cita del sistema
// Se llama cuando alguien hace clic en el botón "Eliminar" de una fila
async function eliminarCita(id) {
    if (!confirm('¿Está seguro de que desea eliminar esta cita?')) {
        return;
    }
    
    try {
        const respuesta = await fetch(`${API_URL_CITAS}/${id}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });

        if (respuesta.ok) {
            alert('Cita eliminada correctamente.');
            listarCitas(); // Recargar la lista
        } else {
            alert('Error al eliminar la cita. Código: ' + respuesta.status);
        }
    } catch (error) {
        console.error('Error al intentar eliminar la cita:', error);
        alert('Hubo un error de conexión al eliminar la cita.');
    }
}

// Hacer la función eliminarCita accesible globalmente
window.eliminarCita = eliminarCita; 

/**
 * =================================================================
 * 4. INICIALIZACIÓN
 * =================================================================
 */

// Esta función carga todos los pacientes en el selector (el menú desplegable)
// Solo se usa en la página de admin cuando se va a crear una cita
async function cargarPacientesEnSelector() {
    if (!selectPacienteCita) {
        console.log('Selector de pacientes no encontrado en esta página');
        return;
    }
    
    console.log('Cargando pacientes en el selector...');
    
    try {
        const respuesta = await fetch('http://localhost:8080/api/pacientes', { method: 'GET' });
        if (!respuesta.ok) {
            throw new Error('Error al cargar pacientes: ' + respuesta.status);
        }
        
        const pacientes = await respuesta.json();
        console.log('Pacientes recibidos:', pacientes);
        
        // Limpiar selector
        selectPacienteCita.innerHTML = '<option value="">Seleccione un paciente...</option>';
        
        // Verificar que hay pacientes
        if (!pacientes || pacientes.length === 0) {
            selectPacienteCita.innerHTML = '<option value="">No hay pacientes registrados</option>';
            console.log('No hay pacientes registrados');
            return;
        }
        
        // Agregar cada paciente al selector
        // Solo mostramos el nombre del paciente, el ID se guarda en el value pero no se muestra
        pacientes.forEach(paciente => {
            const option = document.createElement('option');
            option.value = paciente.idPaciente; // El ID se guarda aquí para enviarlo al backend
            option.textContent = paciente.nombre; // Solo mostramos el nombre, sin el ID
            selectPacienteCita.appendChild(option);
        });
        
        console.log('Pacientes cargados correctamente en el selector');
    } catch (error) {
        console.error('Error al cargar pacientes:', error);
        selectPacienteCita.innerHTML = '<option value="">Error al cargar pacientes. Verifica que Spring Boot esté ejecutándose.</option>';
    }
}

// Cargar la lista de citas automáticamente si estamos en la página de gestión
document.addEventListener('DOMContentLoaded', () => {
    console.log('DOM cargado, inicializando...');
    
    if (bodyTableCitas) {
        console.log('Cargando lista de citas...');
        listarCitas();
    }
    
    // Cargar pacientes en el selector si existe
    if (selectPacienteCita) {
        console.log('Selector de pacientes encontrado, cargando...');
        cargarPacientesEnSelector();
    } else {
        console.log('Selector de pacientes NO encontrado en esta página');
    }
});