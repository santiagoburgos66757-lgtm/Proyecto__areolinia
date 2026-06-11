package aerolinea.modelo;

/**
 * Clase que representa una operación de reserva o cancelación
 * Se usa para almacenar el historial de operaciones en la pila (Stack)
 * lo que permite implementar la función "Deshacer última operación"

 * Tipos de operaciones encontradas:
 * - "RESERVA" : Un pasajero fue agregado a un vuelo
 * - "CANCELACION" : Un pasajero fue retirado de un vuelo
 * - "ESPERA" : Un pasajero fue agregado a la lista de espera
 */
public class Reserva {

    // Tipo de operación: "RESERVA", "CANCELACION" o "ESPERA"
    private String tipoOperacion;

    // El pasajero involucrado en la operación
    private Pasajero pasajero;

    // El código del vuelo al que aplica la operación
    private String codigoVuelo;

    /**
     * Constructor de la clase Reserva.
     *
     * @param tipoOperacion Tipo de operación ("RESERVA", "CANCELACION", "ESPERA").
     * @param pasajero      El pasajero afectado por la operación.
     * @param codigoVuelo   El código del vuelo involucrado.
     */
    public Reserva(String tipoOperacion, Pasajero pasajero, String codigoVuelo) {
        this.tipoOperacion = tipoOperacion;
        this.pasajero = pasajero;
        this.codigoVuelo = codigoVuelo;
    }

    //GETTERS

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public Pasajero getPasajero() {
        return pasajero;
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    /**
     * Retorna una descripción legible de la operación.
     * Ejemplo: "RESERVA: Juan Perez en vuelo BOG-MDE-01"
     */
    @Override
    public String toString() {
        return tipoOperacion + ": " + pasajero.getNombre() +
                " (doc: " + pasajero.getDocumento() + ")" +
                " en vuelo " + codigoVuelo;
    }
}
