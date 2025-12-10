package Group.com.utez.config_hospital.util;

/**
 * Clase utilitaria para generar identificadores únicos secuenciales.
 * Genera IDs simples como 1, 2, 3... con un prefijo corto (PAC-1, CIT-1, etc.)
 * Implementación propia sin usar clases de bibliotecas de Java como UUID.
 */
public class GeneradorId {
    
    // Contadores separados para cada tipo de entidad
    private static int contadorPacientes = 0;
    private static int contadorCitas = 0;
    private static int contadorHistoriales = 0;
    
    /**
     * Genera un identificador único secuencial simple.
     * El formato es solo un número: "1", "2", "3", etc.
     * 
     * @return String con un identificador único simple
     */
    public static String generarId() {
        // Contador general que se incrementa siempre
        contadorPacientes++;
        return String.valueOf(contadorPacientes);
    }
    
    /**
     * Genera un identificador único con un prefijo personalizado.
     * El formato es: "PREFIJO-NUMERO" (ej: "PAC-1", "CIT-2", "HIS-3")
     * 
     * @param prefijo Prefijo para el identificador (ej: "PAC", "CIT", "HIS")
     * @return String con un identificador único con el prefijo especificado
     */
    public static String generarIdConPrefijo(String prefijo) {
        int contador = 0;
        
        // Usar el contador correspondiente según el prefijo
        if (prefijo.equals("PAC")) {
            contadorPacientes++;
            contador = contadorPacientes;
        } else if (prefijo.equals("CIT")) {
            contadorCitas++;
            contador = contadorCitas;
        } else if (prefijo.equals("HIS")) {
            contadorHistoriales++;
            contador = contadorHistoriales;
        } else {
            // Si es otro prefijo, usar el contador general
            contadorPacientes++;
            contador = contadorPacientes;
        }
        
        return prefijo + "-" + contador;
    }
}


