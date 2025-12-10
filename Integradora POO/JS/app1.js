/**
 * =================================================================
 * 1. VARIABLES GLOBALES Y ENDPOINT BASE
 * =================================================================
 */

// Endpoint base para el API de pacientes
const API_URL = 'http://localhost:8080/api/pacientes';

// Elementos de la página de REGISTRO (crear-paciente.html)
const formRegistrarPaciente = document.getElementById('formRegistrarPaciente');
const inputNombre = document.getElementById('nombre');
const inputEdad = document.getElementById('edad');
const inputEmail = document.getElementById('email'); 
const inputTelefono = document.getElementById('telefono');
const inputDireccion = document.getElementById('direccion');

// Elementos de la página de GESTIÓN (gestionar-paciente.html)
const bodyTablePacientes = document.getElementById('bodyTablePacientes');

/**
 * =================================================================
 * 2. FUNCIONALIDAD DE GESTIÓN (Para gestionar-paciente.html)
 * =================================================================
 */

// Función para obtener y mostrar todos los pacientes
async function listarPacientes() {
    // Solo intentar listar si estamos en la página que tiene el cuerpo de la tabla
    if (!bodyTablePacientes) return; 

    try {
        const respuesta = await fetch(API_URL, { method: 'GET' });

        if (!respuesta.ok) {
            throw new Error('Error al cargar pacientes: ' + respuesta.statusText);
        }

        const pacientes = await respuesta.json(); 
        console.log('Pacientes cargados:', pacientes);

        bodyTablePacientes.innerHTML = ''; // Limpiar la tabla

        // Llenar la tabla con los datos
        pacientes.forEach((paciente, index) => {
            // Nota: Se asume que tu modelo en Java tiene 'nombre', 'edad', 'telefono'
            let html = `
                <tr>
                    <td>${index + 1}</td>
                    <td>${paciente.nombre}</td>
                    <td>${paciente.edad}</td>
                    <td>${paciente.email || 'N/A'}</td> 
                    <td>${paciente.telefono}</td>
                    <td>
                        <button class="btn btn-sm btn-danger btn-action" 
                                onclick="eliminarPaciente('${paciente.idPaciente}')">Eliminar</button>
                    </td>
                </tr>
            `;
            bodyTablePacientes.innerHTML += html;
        });

    } catch (error) {
        console.error('Error en listarPacientes:', error);
        bodyTablePacientes.innerHTML = `<tr><td colspan="5">Error al conectar con el servidor. ¿Está corriendo Spring Boot?</td></tr>`;
    }
}

// Función para eliminar paciente
async function eliminarPaciente(id) {
    if (!confirm('¿Está seguro de que desea eliminar este paciente?')) {
        return;
    }
    
    try {
        // Asumiendo que tu backend usa DELETE /api/pacientes/{id}
        const respuesta = await fetch(`${API_URL}/${id}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });

        if (respuesta.ok) {
            alert('Paciente eliminado correctamente.');
            listarPacientes(); // Recargar la lista
        } else {
            alert('Error al eliminar el paciente. Código: ' + respuesta.status);
        }
    } catch (error) {
        console.error('Error al intentar eliminar:', error);
        alert('Hubo un error de conexión al eliminar el paciente.');
    }
}

// Hacer la función eliminarPaciente accesible globalmente
window.eliminarPaciente = eliminarPaciente; 

/**
 * =================================================================
 * 3. FUNCIONALIDAD DE REGISTRO (Para crear-paciente.html)
 * =================================================================
 */

if (formRegistrarPaciente) {
    formRegistrarPaciente.addEventListener('submit', async (event) => {
        event.preventDefault();

        // 🚨 Crear el objeto paciente con todos los campos esperados
        const paciente = {
            nombre: inputNombre.value,
            edad: inputEdad.value,
            email: inputEmail.value, // Asegúrate de incluirlo
            telefono: inputTelefono.value,
            direccion: inputDireccion.value
            // Nota: idPaciente NO se envía, debe ser generado en Java
        };

        try {
            const respuesta = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(paciente)
            });

            if (respuesta.ok) {
                alert('Paciente registrado exitosamente');
                formRegistrarPaciente.reset();
                // Redirigir a la página de gestión después del registro
                window.location.href = 'gestion-paciente.html'; 
            } else {
                const errorData = await respuesta.json();
                console.error('Error de registro:', errorData);
                alert('Error al registrar. Revisa la consola y el modelo de Java.');
            }
        } catch (error) {
            console.error('Error de conexión:', error);
            alert('Hubo un error de conexión con el servidor. ¿Está ejecutándose Spring Boot?');
        }
    });
}

/**
 * =================================================================
 * 4. INICIALIZACIÓN
 * =================================================================
 */

// Cargar la lista de pacientes automáticamente si estamos en la página de gestión
document.addEventListener('DOMContentLoaded', () => {
    if (bodyTablePacientes) {
        listarPacientes();
    }
});