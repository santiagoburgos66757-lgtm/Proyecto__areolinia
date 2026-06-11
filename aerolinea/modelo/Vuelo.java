package aerolinea.modelo;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Clase que representa un vuelo dentro del sistema de aerolínea.
 *
 * Estructuras de datos utilizadas:
 * - listaPasajeros : ArrayList<Pasajero> -→ Lista de pasajeros con reserva
 * confirmada.
 * - listaEspera : Queue<Pasajero> -→ Cola de pasajeros en espera (FIFO)
 * Se usa LinkedList como implementación del Queue
 */
public class Vuelo {

    private String codigoVuelo;
    private String origen;
    private String destino;
    private int capacidadMaxima;

    // Lista de pasajeros con reserva confirmada (usa ArrayList)
    private List<Pasajero> listaPasajeros;

    // Cola de espera: el primero en entrar será el primero en obtener un cupo
    // (FIFO)
    private Queue<Pasajero> listaEspera;

    /**
     * Constructor del vuelo.
     *
     * @param codigoVuelo     Código único del vuelo (ej: "BOG-MDE-01").
     * @param origen          Ciudad de origen.
     * @param destino         Ciudad de destino.
     * @param capacidadMaxima Número máximo de pasajeros con reserva confirmada.
     */
    public Vuelo(String codigoVuelo, String origen, String destino, int capacidadMaxima) {
        this.codigoVuelo = codigoVuelo;
        this.origen = origen;
        this.destino = destino;
        this.capacidadMaxima = capacidadMaxima;
        this.listaPasajeros = new ArrayList<>();
        this.listaEspera = new LinkedList<>();
    }

    // MÉTODOS

    /**
     * Indica si el vuelo ya tiene todos sus cupos ocupados.
     *
     * @return true si la cantidad de pasajeros es igual a la capacidad máxima.
     */
    public boolean estaLleno() {
        return listaPasajeros.size() >= capacidadMaxima;
    }

    /**
     * Agrega un pasajero a la lista de reservas confirmadas.
     * Solo debe llamarse si el vuelo NO está lleno (verificar con estaLleno()).
     *
     * @param pasajero El pasajero a agregar.
     */
    public void agregarPasajeroConfirmado(Pasajero pasajero) {
        listaPasajeros.add(pasajero);
    }

    /**
     * Elimina un pasajero de la lista de reservas confirmadas
     *
     * @param pasajero El pasajero a eliminar
     * @return true si el pasajero fue encontrado y eliminado, false si no estaba
     */
    public boolean eliminarPasajeroConfirmado(Pasajero pasajero) {
        return listaPasajeros.remove(pasajero);
    }

    /**
     * Agrega un pasajero al final de la cola de espera
     *
     * @param pasajero El pasajero que pasará a esperar
     */
    public void agregarAListaEspera(Pasajero pasajero) {
        listaEspera.offer(pasajero);
    }

    /**
     * Retorna y elimina al primer pasajero en la cola de espera
     * Cuando se libera un cupo, este pasajero tiene prioridad
     *
     * @return El primer pasajero en espera, o null si la cola está vacía
     */
    public Pasajero tomarDeLaEspera() {
        return listaEspera.poll();
    }

    /**
     * Busca un pasajero en la lista confirmada por su número de documento
     *
     * @param documento El número documento a buscar
     * @return El Pasajero encontrado, o null si no está en este vuelo
     */
    public Pasajero buscarPasajeroPorDocumento(String documento) {
        for (Pasajero p : listaPasajeros) {
            if (p.getDocumento().equalsIgnoreCase(documento)) {
                return p;
            }
        }
        return null;
    }

    //GETTERS

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public List<Pasajero> getListaPasajeros() {
        return listaPasajeros;
    }

    public Queue<Pasajero> getListaEspera() {
        return listaEspera;
    }

    /**
     * Representa el vuelo en formato de texto.
     * Ejemplo: [BOG-MDE-01] Bogotá -→ Medellín | Cap: 50 | Pasajeros: 12 | En
     * espera: 3
     */
    @Override
    public String toString() {
        return "[" + codigoVuelo + "] " + origen + " --→ " + destino +
                " | Cap: " + capacidadMaxima +
                " | Pasajeros: " + listaPasajeros.size() +
                " | En espera: " + listaEspera.size();
    }
}
