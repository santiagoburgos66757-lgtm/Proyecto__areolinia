package aerolinea.modelo;

/**
 * Esta Clase  representa a un pasajero dentro del sistema de aerolínea,
 * Contiene los datos personales básicos del pasajero.
 */
public class Pasajero {

    // Atributos del pasajero
    private int id;
    private String nombre;
    private String documento;
    private String nacionalidad;

    /**
     * Constructor que inicializa todos los atributos del pasajero
     *
     * @param id          Como se identifica del pasajero
     * @param nombre      Nombre completo del pasajero
     * @param documento   Número de documento de identidad
     * @param nacionalidad País de nacionalidad del pasajero
     */
    public Pasajero(int id, String nombre, String documento, String nacionalidad) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.nacionalidad = nacionalidad;
    }

    //GETTERS

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    /**
     * Retorna una representación en texto del pasajero.
     */
    @Override
    public String toString() {
        return "[ID: " + id + "] " + nombre +
               " | Doc: " + documento +
               " | Nacionalidad: " + nacionalidad;
    }
}
