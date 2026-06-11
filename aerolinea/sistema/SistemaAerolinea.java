package aerolinea.sistema;

import aerolinea.modelo.Pasajero;
import aerolinea.modelo.Reserva;
import aerolinea.modelo.Vuelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Clase principal del sistema de aerolínea
 *
 * Administra:
 * - List<Vuelo> vuelos -→ Lista de todos los vuelos registrados.
 * - Deque<Reserva> historial -→ Pila de operaciones (usada como Stack para
 * "Deshacer").
 * - int contadorPasajeros -→ Contador para asignar IDs a los a pasajeros
 *
 */
public class SistemaAerolinea {

    // ATRIBUTOS PRINCIPALES

    /** Lista global de vuelos (ArrayList) */
    private List<Vuelo> vuelos;

    /**
     * Pila de historial de operaciones implementada con Deque.
     * Se usa push() para agregar al tope y pop() para deshacer.
     * Deque es la forma moderna y recomendada de implementar una pila en Java.
     */
    private Deque<Reserva> historial;

    /** Contador autoincrementable para el ID de cada pasajero */
    private int contadorPasajeros;

    // CONSTRUCTOR

    public SistemaAerolinea() {
        this.vuelos = new ArrayList<>();
        this.historial = new ArrayDeque<>();
        this.contadorPasajeros = 1;
    }

    //GESTIÓN DE VUELOS

    /**
     * Registra un nuevo vuelo en la lista que es global.
     *
     * @param codigoVuelo     Código único del vuelo.
     * @param origen          Ciudad de origen.
     * @param destino         Ciudad de destino.
     * @param capacidadMaxima Número máximo de asientos.
     * @return Mensaje indicando si se registró correctamente o ya existía.
     */
    public String registrarVuelo(String codigoVuelo, String origen, String destino, int capacidadMaxima) {
        // Verificar que no exista un vuelo con el mismo código
        if (buscarVueloPorCodigo(codigoVuelo) != null) {
            return "x Ya existe un vuelo con el código: " + codigoVuelo;
        }
        Vuelo nuevo = new Vuelo(codigoVuelo, origen, destino, capacidadMaxima);
        vuelos.add(nuevo);
        return " Vuelo " + codigoVuelo + " (" + origen + " → " + destino + ") registrado con éxito.";
    }

    /**
     * Retorna una cadena con todos los vuelos registrados.
     *
     * @return Texto con la lista de vuelos o mensaje de que la lista está lista vacía.
     */
    public String listarVuelos() {
        if (vuelos.isEmpty()) {
            return "  No hay vuelos registrados.";
        }
        StringBuilder sb = new StringBuilder();

        sb.append("\nLISTA DE VUELOS \n");

        for (int i = 0; i < vuelos.size(); i++) {
            sb.append((i + 1)).append(". ").append(vuelos.get(i)).append("\n");
        }
        return sb.toString();
    }

    // GESTIÓN DE PASAJEROS Y RESERVAS

    /**
     * Registra un pasajero en un vuelo.
     * - Si hay cupo, se agrega directamente a la lista de pasajeros confirmados
     * - Si el vuelo está lleno, el pasajero pasa a la cola de espera
     *
     * @param codigoVuelo  Código del vuelo.
     * @param nombre       Nombre del pasajero.
     * @param documento    Documento de identidad del pasajero.
     * @param nacionalidad Nacionalidad del pasajero.
     * @return Mensaje con el resultado de la operación.
     */
    public String registrarPasajero(String codigoVuelo, String nombre, String documento, String nacionalidad) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return "x No existe un vuelo con código: " + codigoVuelo;
        }

        // Verificar que el pasajero no esté ya reservado en ese vuelo previamente
        if (vuelo.buscarPasajeroPorDocumento(documento) != null) {
            return "x El pasajero con documento " + documento + " ya tiene reserva en este vuelo.";
        }

        Pasajero nuevo = new Pasajero(contadorPasajeros++, nombre, documento, nacionalidad);

        if (!vuelo.estaLleno()) {
            // Hay cupo: reserva confirmada
            vuelo.agregarPasajeroConfirmado(nuevo);
            Reserva operacion = new Reserva("RESERVA", nuevo, codigoVuelo);
            historial.push(operacion); // Se agrega al final de la pila
            return " Reserva confirmada para " + nombre + " en vuelo " + codigoVuelo + ".";
        } else {
            // Sin cupo: va a la lista de espera
            vuelo.agregarAListaEspera(nuevo);
            Reserva operacion = new Reserva("ESPERA", nuevo, codigoVuelo);
            historial.push(operacion);
            return " Vuelo " + codigoVuelo + " está lleno. " + nombre + " fue agregado a la lista de espera.";
        }
    }

    /**
     * Cancela la reserva de un pasajero en un vuelo
     * Si hay pasajeros en la lista de espera, el primero pasa a reserva confirmada
     *
     * @param codigoVuelo Código del vuelo.
     * @param documento   Documento del pasajero a cancelar.
     * @return Mensaje con el resultado de la operación.
     */
    public String cancelarReserva(String codigoVuelo, String documento) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return "x No existe un vuelo con código: " + codigoVuelo;
        }

        Pasajero pasajero = vuelo.buscarPasajeroPorDocumento(documento);
        if (pasajero == null) {
            return "x No se encontró pasajero con documento " + documento + " en el vuelo " + codigoVuelo + ".";
        }

        vuelo.eliminarPasajeroConfirmado(pasajero);
        Reserva operacion = new Reserva("CANCELACION", pasajero, codigoVuelo);
        historial.push(operacion); // Registrar en la pila

        StringBuilder resultado = new StringBuilder();
        resultado.append(" Reserva de ").append(pasajero.getNombre())
                .append(" en vuelo ").append(codigoVuelo).append(" cancelada.\n");

        // Procesar lista de espera automáticamente
        resultado.append(procesarEspera(vuelo));

        return resultado.toString();
    }

    /**
     * Mueve al primer pasajero de la cola de espera a la lista confirmada,
     * si hay un cupo disponible
     *
     * @param vuelo El vuelo al que se le procesa la espera
     * @return Mensaje informando si se movió un pasajero o si la cola ya estaba vacía
     */
    public String procesarEspera(Vuelo vuelo) {
        if (vuelo.getListaEspera().isEmpty()) {
            return "ℹ  No hay pasajeros en lista de espera para el vuelo " + vuelo.getCodigoVuelo() + ".";
        }
        Pasajero siguiente = vuelo.tomarDeLaEspera(); // Dequeue (sacar el primero de la cola)
        vuelo.agregarPasajeroConfirmado(siguiente);
        Reserva operacion = new Reserva("RESERVA", siguiente, vuelo.getCodigoVuelo());
        historial.push(operacion);
        return " Cupo liberado: " + siguiente.getNombre() +
                " pasó de la lista de espera a reserva confirmada en vuelo " + vuelo.getCodigoVuelo() + ".";
    }

    /**
     * Muestra la lista de pasajeros confirmados de un vuelo.
     *
     * @param codigoVuelo Código del vuelo.
     * @return Texto con la lista de pasajeros o mensaje de error.
     */
    public String mostrarPasajerosDeVuelo(String codigoVuelo) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return " No existe un vuelo con código: " + codigoVuelo;
        }
        if (vuelo.getListaPasajeros().isEmpty()) {
            return "  El vuelo " + codigoVuelo + " no tiene pasajeros aún";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pasajeros confirmados en vuelo ").append(codigoVuelo).append(":\n");
        for (Pasajero p : vuelo.getListaPasajeros()) {
            sb.append("  --→ ").append(p).append("\n");
        }
        return sb.toString();
    }

    /**
     * Muestra la lista de espera (cola) de un vuelo
     *
     * @param codigoVuelo Código del vuelo
     * @return Texto con la cola de espera
     */
    public String mostrarListaEspera(String codigoVuelo) {
        Vuelo vuelo = buscarVueloPorCodigo(codigoVuelo);
        if (vuelo == null) {
            return " No existe un vuelo con código: " + codigoVuelo;
        }
        if (vuelo.getListaEspera().isEmpty()) {
            return " No hay pasajeros en lista de espera para el vuelo " + codigoVuelo + ".";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Lista de espera del vuelo ").append(codigoVuelo)
                .append(" (orden de llegada):\n");
        int posicion = 1;
        for (Pasajero p : vuelo.getListaEspera()) {
            sb.append("  ").append(posicion++).append(". ").append(p).append("\n");
        }
        return sb.toString();
    }

    // HISTORIAL Y PILA (UNDO)

    /**
     * Muestra el historial completo de operaciones almacenado en la pila
     * El tope de la pila (última operación) se muestra primero
     *
     * @return Cadena con el historial de operaciones
     */
    public String mostrarHistorial() {
        if (historial.isEmpty()) {
            return "El historial está vacío. No se han realizado operaciones.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\n       HISTORIAL DE OPERACIONES           \n");

        sb.append("(más reciente → más antigua)\n\n");
        int i = 1;
        for (Reserva r : historial) {
            sb.append(i++).append(". ").append(r).append("\n");
        }
        return sb.toString();
    }

    /**
     * Quita la última operación registrada en la pila
     *
     * Lógica del deshacer:
     * - Si la última operación fue "RESERVA", se cancela esa reserva
     * - Si la última operación fue "CANCELACION", se vuelve a añadir el pasajero
     * - Si la última operación fue "ESPERA", se elimina al pasajero de la cola
     *
     * @return Mensaje indicando qué operación fue revertida.
     */
    public String deshacerUltimaOperacion() {
        if (historial.isEmpty()) {
            return "No hay operaciones para deshacer.";
        }

        // Sacar el limite de la pila (última operación)
        Reserva ultima = historial.pop();
        Vuelo vuelo = buscarVueloPorCodigo(ultima.getCodigoVuelo());

        if (vuelo == null) {
            return "No se pudo deshacer: el vuelo " + ultima.getCodigoVuelo() + " ya no existe.";
        }

        String tipo = ultima.getTipoOperacion();
        Pasajero pasajero = ultima.getPasajero();

        switch (tipo) {
            case "RESERVA":
                // Deshacer reserva = cancelar la reserva confirmada
                vuelo.eliminarPasajeroConfirmado(pasajero);
                return "Deshacer RESERVA: Se canceló la reserva de " +
                        pasajero.getNombre() + " en vuelo " + vuelo.getCodigoVuelo() + ".";

            case "CANCELACION":
                // Deshacer cancelación = volver a agregar al pasajero
                if (!vuelo.estaLleno()) {
                    vuelo.agregarPasajeroConfirmado(pasajero);
                    return "Deshacer CANCELACIÓN: " + pasajero.getNombre() +
                            " fue reincorporado a vuelo " + vuelo.getCodigoVuelo() + ".";
                } else {
                    return "No se pudo reincorporar a " + pasajero.getNombre() +
                            ": el vuelo " + vuelo.getCodigoVuelo() + " está lleno.";
                }

            case "ESPERA":
                // Deshacer espera = quitar al pasajero de la cola
                vuelo.getListaEspera().remove(pasajero);
                return "Deshacer ESPERA: " + pasajero.getNombre() +
                        " fue retirado de la lista de espera del vuelo " + vuelo.getCodigoVuelo() + ".";

            default:
                return "Tipo de operación desconocido: " + tipo;
        }
    }

    // GETTERS

    public List<Vuelo> getVuelos() {
        return vuelos;
    }

    public Vuelo getVueloPorCodigo(String codigo) {
        return buscarVueloPorCodigo(codigo);
    }


    // MÉTODOS RECURSIVOS LINEALES
    // Se documento el CASO BASE y el CASO RECURSIVO en cada uno.


    /**
     * MÉTODO RECURSIVO 1:
     * Busca un vuelo en la lista global por su código.
     *
     * Caso base: Si el índice llega al tamaño de la lista --→ el vuelo no existe
     * (retorna null)
     * Caso recursivo: Si el vuelo en la posición actual NO coincide -→ busca en la
     * siguiente posición
     *
     * @param codigoVuelo El código a buscar
     * @param indice      Posición actual en la lista (llamada inicial: 0)
     * @return El Vuelo encontrado, o null si no existe.
     */
    public Vuelo buscarVueloPorCodigoRecursivo(String codigoVuelo, int indice) {
        // CASO BASE: Se llegó al final de la lista sin encontrar el vuelo
        if (indice >= vuelos.size()) {
            return null;
        }
        // Si el vuelo en la posición actual tiene el código buscado --→ encontrado
        if (vuelos.get(indice).getCodigoVuelo().equalsIgnoreCase(codigoVuelo)) {
            return vuelos.get(indice);
        }
        // CASO RECURSIVO: Avanzar al siguiente elemento de la lista
        return buscarVueloPorCodigoRecursivo(codigoVuelo, indice + 1);



    }



    /**
     * Método auxiliar no recursivo que llama al recursivo con índice 0.
     * Se usa internamente para una mejor simplicidad.
     */
    private Vuelo buscarVueloPorCodigo(String codigoVuelo) {
        return buscarVueloPorCodigoRecursivo(codigoVuelo, 0);
    }

    /**
     * MÉTODO RECURSIVO 2:
     * Cuenta la cantidad de pasajeros en la lista confirmada de un vuelo
     *
     * Caso base: Si el índice llega al tamaño de la lista --→ retorna 0
     * Caso recursivo: Suma 1 por cada elemento que encontramos avanzando en la
     * lista.
     *
     * @param listaPasajeros La lista de pasajeros del vuelo
     * @param indice         Posición actual (llamada inicial: 0)
     * @return Total de pasajeros contados
     */
    public int contarPasajerosRecursivo(List<Pasajero> listaPasajeros, int indice) {
        // CASO BASE: Llegamos al final de la lista
        if (indice >= listaPasajeros.size()) {
            return 0;
        }
        // CASO RECURSIVO: 1 (este pasajero) + los que siguen
        return 1 + contarPasajerosRecursivo(listaPasajeros, indice + 1);


    }

    /**
     * MÉTODO RECURSIVO 3:
     * Cuenta cuántos pasajeros en TOTAL viajan a un destino dado,
     * recorriendo todos los vuelos de la lista global
     *
     * Caso base: Si el índice llega al tamaño limite de la lista de vuelos --→ retorna 0
     * Caso recursivo: Suma los pasajeros del vuelo actual (si coincide el destino)
     * más los del llamado recursivo al siguiente vuelo
     *
     * @param destino El destino a buscar
     * @param indice  Posición actual en la lista de vuelos (llamada inicial: 0)
     * @return Total de pasajeros a ese destino en todos los vuelos
     */
    public int contarPasajerosPorDestinoRecursivo(String destino, int indice) {
        // CASO BASE: No quedan más vuelos por revisar
        if (indice >= vuelos.size()) {
            return 0;
        }
        Vuelo vueloActual = vuelos.get(indice);
        int pasajerosDeEsteVuelo = 0;

        // Si este vuelo va al destino pedido, contamos sus pasajeros
        if (vueloActual.getDestino().equalsIgnoreCase(destino)) {
            pasajerosDeEsteVuelo = vueloActual.getListaPasajeros().size();
        }
        // CASO RECURSIVO: sumar los del vuelo actual + los de los vuelos restantes
        return pasajerosDeEsteVuelo + contarPasajerosPorDestinoRecursivo(destino, indice + 1);




    }

    /**
     * MÉTODO RECURSIVO 4:
     * Busca un pasajero por su documento recorriendo todos los vuelos
     * y las listas de pasajeros de cada uno
     *
     * Caso base 1 (nivel del vuelo): Si el índice de vuelo llega al final --→ retorna null.
     * Caso base 2(este es dentro del vuelo): Si se encontró al pasajero --> retorna el vuelo.
     * Caso recursivo: Si no está en el vuelo actual --→ busca en el siguiente vuelo.
     *
     * @param documento   El documento del pasajero a buscar
     * @param indiceVuelo Posición actual en la lista de vuelos (llamada inicial:
     *                    0)
     * @return El Vuelo donde se encontró al pasajero, o null si no existe
     */
    public Vuelo buscarPasajeroPorDocumentoRecursivo(String documento, int indiceVuelo) {
        // CASO BASE: Se recorrieron todos los vuelos y no se encontró el pasajero
        if (indiceVuelo >= vuelos.size()) {
            return null;
        }
        Vuelo vueloActual = vuelos.get(indiceVuelo);

        // Verificar si el pasajero está en el vuelo actual
        if (vueloActual.buscarPasajeroPorDocumento(documento) != null) {
            return vueloActual; // CASO BASE: encontrado
        }
        // CASO RECURSIVO: buscar en el siguiente vuelo
        return buscarPasajeroPorDocumentoRecursivo(documento, indiceVuelo + 1);



    }
}
