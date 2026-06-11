package aerolinea;

import aerolinea.modelo.Vuelo;
import aerolinea.sistema.SistemaAerolinea;

import java.util.Scanner;

/**

  SISTEMA DE GESTIÓN DE AEROLÍNEA

  El sistema usa:
 - ArrayList para la lista de vuelos y pasajeros confirmados.
 - LinkedList (Queue) para la cola de espera de cada vuelo.
 - ArrayDeque (Stack) para el historial de operaciones (undo).
 - 4 métodos recursivos lineales en SistemaAerolinea.
 */

public class Main {


    private static final Scanner sc = new Scanner(System.in);


    private static final SistemaAerolinea sistema = new SistemaAerolinea();

    public static void main(String[] args) {

        System.out.println("BIENVENIDO AL SISTEMA DE AEROLÍNIA");

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenuPrincipal();
            int opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1 -> menuGestionVuelos();
                case 2 -> menuGestionPasajeros();
                case 3 -> menuListasEspera();
                case 4 -> menuHistorialPila();
                case 5 -> menuReportes();
                case 0 -> {
                    System.out.println("\n Gracias por usar el Sistema de Aerolínea.\n");
                    ejecutando = false;
                }
                default -> System.out.println(" Opción no válida. Intente de nuevo.");
            }
        }
        sc.close();
    }

    // MENÚ PRINCIPAL

    private static void mostrarMenuPrincipal() {

        System.out.println("        MENÚ PRINCIPAL              ");
        System.out.println(" 1. Gestionar Vuelos                ");
        System.out.println("  2. Gestionar Pasajeros y Reservas ");
        System.out.println("  3. Listas de Espera (Colas) ");
        System.out.println("  4. Historial y Deshacer Operaciones (Pilas) ");
        System.out.println("  5. Reportes (Recursividad) ");
        System.out.println("  0. Salir ");
        System.out.println();
    }

    // MENÚ 1: VUELOS

    private static void menuGestionVuelos() {
        boolean volver = false;
        while (!volver) {

            System.out.println("\n       1. GESTIONAR VUELOS        ");
            System.out.println("  1.1  Registrar nuevo vuelo      ");
            System.out.println("  1.2  Listar todos los vuelos    ");
            System.out.println("  1.3  Buscar vuelo por código    ");
            System.out.println("   0   Volver al menú principal   ");


            int op = leerEntero("Seleccione: ");
            switch (op) {
                case 1 -> registrarVuelo();
                case 2 -> System.out.println(sistema.listarVuelos());
                case 3 -> buscarVueloPorCodigo();
                case 0 -> volver = true;
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    private static void registrarVuelo() {
        System.out.println("\nRegistrar Nuevo Vuelo");
        String codigo = leerTexto("Código del vuelo (ej: BOG-MDE-01): ");
        String origen = leerTexto("Ciudad de origen: ");
        String destino = leerTexto("Ciudad de destino: ");
        int capacidad = leerEntero("Capacidad máxima de pasajeros: ");
        System.out.println(sistema.registrarVuelo(codigo, origen, destino, capacidad));
    }

    private static void buscarVueloPorCodigo() {
        System.out.println("\n Buscar Vuelo por Código (Recursivo) ");
        String codigo = leerTexto("Ingrese el código del vuelo: ");

        // Llamado al método recursivo con índice inicial 0

        Vuelo encontrado = sistema.buscarVueloPorCodigoRecursivo(codigo, 0);
        if (encontrado != null) {
            System.out.println(" Vuelo encontrado: " + encontrado);
        } else {
            System.out.println(" No se encontró ningún vuelo con código: " + codigo);
        }
    }

    // MENÚ 2: PASAJEROS Y RESERVAS

    private static void menuGestionPasajeros() {
        boolean volver = false;
        while (!volver) {

            System.out.println("\n    2. GESTIONAR PASAJEROS Y RESERVAS      ");
            System.out.println("  2.1  Registrar pasajero en un vuelo      ");
            System.out.println("  2.2  Cancelar reserva de un pasajero     ");
            System.out.println("  2.3  Ver pasajeros de un vuelo           ");
            System.out.println("  2.4  Ver lista de espera de un vuelo     ");
            System.out.println("   0   Volver al menú principal            ");


            int op = leerEntero("Seleccione: ");
            switch (op) {
                case 1 -> registrarPasajero();
                case 2 -> cancelarReserva();
                case 3 -> verPasajerosDeVuelo();
                case 4 -> verListaEspera();
                case 0 -> volver = true;
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    private static void registrarPasajero() {
        System.out.println("\n  Registrar Pasajero en un Vuelo ");
        String codigo = leerTexto("Código del vuelo: ");
        String nombre = leerTexto("Nombre completo del pasajero: ");
        String documento = leerTexto("Número de documento: ");
        String nacionalidad = leerTexto("Nacionalidad: ");
        System.out.println(sistema.registrarPasajero(codigo, nombre, documento, nacionalidad));
    }

    private static void cancelarReserva() {
        System.out.println("\n  Cancelar Reserva de Pasajero ");
        String codigo = leerTexto("Código del vuelo: ");
        String documento = leerTexto("Documento del pasajero a cancelar: ");
        System.out.println(sistema.cancelarReserva(codigo, documento));
    }

    private static void verPasajerosDeVuelo() {
        System.out.println("\n  Pasajeros Confirmados de un Vuelo ");
        String codigo = leerTexto("Código del vuelo: ");
        System.out.println(sistema.mostrarPasajerosDeVuelo(codigo));
    }

    private static void verListaEspera() {
        System.out.println("\n  Lista de Espera de un Vuelo ");
        String codigo = leerTexto("Código del vuelo: ");
        System.out.println(sistema.mostrarListaEspera(codigo));
    }

    // MENÚ 3: LISTAS DE ESPERA

    private static void menuListasEspera() {
        boolean volver = false;
        while (!volver) {

            System.out.println("\n      3. LISTAS DE ESPERA (COLAS)            ");
            System.out.println("  3.1  Agregar pasajero a lista de espera    ");
            System.out.println("  3.2  Procesar lista de espera de un vuelo  ");
            System.out.println("   0   Volver al menú principal              ");
            System.out.println();

            int op = leerEntero("Seleccione: ");
            switch (op) {
                case 1 -> {
                    // Agregar pasajero: si hay cupo --> confirmado, si no que espere (automático)
                    System.out.println("  Use la opción 2.1 para registrar un pasajero.");
                    System.out.println("    Si el vuelo está lleno, automáticamente irá a la lista de espera.");
                }
                case 2 -> procesarEspera();
                case 0 -> volver = true;
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    private static void procesarEspera() {
        System.out.println("\n  Procesar Lista de Espera  ");
        String codigo = leerTexto("Código del vuelo: ");
        Vuelo vuelo = sistema.getVueloPorCodigo(codigo);
        if (vuelo == null) {
            System.out.println(" No existe un vuelo con código: " + codigo);
            return;
        }
        if (vuelo.estaLleno()) {
            System.out.println("  El vuelo sigue lleno, Primero cancele una reserva.");
            return;
        }
        System.out.println(sistema.procesarEspera(vuelo));
    }

    // MENÚ 4: HISTORIAL Y PILA DE OPERACIONES

    private static void menuHistorialPila() {
        boolean volver = false;
        while (!volver) {

            System.out.println("\n    4. HISTORIAL Y DESHACER (PILAS)      ");
            System.out.println("  4.1  Ver historial de operaciones       ");
            System.out.println("  4.2  Deshacer última operación (Undo)   ");
            System.out.println("   0   Volver al menú principal           ");


            int op = leerEntero("Seleccione: ");
            switch (op) {
                case 1 -> System.out.println(sistema.mostrarHistorial());
                case 2 -> System.out.println(sistema.deshacerUltimaOperacion());
                case 0 -> volver = true;
                default -> System.out.println(" Opción no válida.");
            }
        }
    }

    // MENÚ 5: REPORTES CON RECURSIVIDAD

    private static void menuReportes() {
        boolean volver = false;
        while (!volver) {

            System.out.println("\n        5. REPORTES (USANDO RECURSIVIDAD)              ");
            System.out.println("  5.1  Contar pasajeros de un vuelo");
            System.out.println("  5.2  Contar pasajeros por destino");
            System.out.println("  5.3  Buscar pasajero por documento");
            System.out.println("   0   Volver al menú principal");


            int op = leerEntero("Seleccione: ");
            switch (op) {
                case 1 -> contarPasajerosDeVuelo();
                case 2 -> contarPorDestino();
                case 3 -> buscarPasajeroPorDocumento();
                case 0 -> volver = true;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    private static void contarPasajerosDeVuelo() {
        System.out.println("\n Reporte 5.1: Contar Pasajeros de un Vuelo");
        String codigo = leerTexto("Código del vuelo: ");
        Vuelo vuelo = sistema.getVueloPorCodigo(codigo);
        if (vuelo == null) {
            System.out.println(" No existe un vuelo con código: " + codigo);
            return;
        }
        // Llamado al método recursivo con índice inicial 0
        int total = sistema.contarPasajerosRecursivo(vuelo.getListaPasajeros(), 0);
        System.out.println(" El vuelo " + codigo + " tiene " + total +
                " pasajero(s) con reserva confirmada.");
    }

    private static void contarPorDestino() {
        System.out.println("\n Reporte 5.2: Contar Pasajeros por Destino");

        String destino = leerTexto("Ciudad de destino a buscar: ");

        // Llamado al método recursivo con índice inicial 0 (recorre todos los vuelos)
        int total = sistema.contarPasajerosPorDestinoRecursivo(destino, 0);
        System.out.println(" Total de pasajeros con destino a '" + destino + "': " + total);
    }

    private static void buscarPasajeroPorDocumento() {
        System.out.println("\nReporte 5.3: Buscar Pasajero por Documento en Todos los Vuelos");
        String documento = leerTexto("Número de documento: ");

        // Llamado al método recursivo con índice inicial 0 (recorre todos los vuelos)

        Vuelo vueloEncontrado = sistema.buscarPasajeroPorDocumentoRecursivo(documento, 0);
        if (vueloEncontrado != null) {
            System.out.println(" Pasajero encontrado en vuelo: " + vueloEncontrado);

            // Mostrar datos del pasajero

            System.out.println("   Datos: " + vueloEncontrado.buscarPasajeroPorDocumento(documento));
        } else {
            System.out.println(" No se encontró ningún pasajero con documento: " + documento);
        }
    }

    // PARA LA LECTURA

    /**
     * Solicita al usuario un número entero y valida que lo ingrese correctamente.
     * En caso de error, vuelve a pedir este dato.
     *
     * @param mensaje El mensaje que se mostrará al usuario.
     * @return El entero ingresado por el usuario.
     */
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(sc.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  Por favor ingrese un número entero válido.");
            }
        }
    }

    /**
     * Solicita al usuario una cadena de texto no vacía.
     *
     * @param mensaje El mensaje que se mostrará al usuario.
     * @return El texto ingresador
     */
    private static String leerTexto(String mensaje) {
        String entrada = "";
        while (entrada.isEmpty()) {
            System.out.print(mensaje);
            entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                System.out.println("  Este campo no puede estar vacío.");
            }
        }
        return entrada;
    }
}
