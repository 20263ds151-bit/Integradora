import java.util.Scanner;

public class SistemaHotel {
    static Scanner entrada = new Scanner(System.in);

    static final int[] HAB_POR_PISO = {4, 6, 5};
    static final int[] PRECIO_PISO = {800, 1200, 2000};
    static final String[] TIPO_PISO = {"Sencilla", "Doble", "Suite"};
    static final int MAX_NOCHES = 15;
    static final int NOCHES_DESCUENTO = 5;
    static final double DESCUENTO = 0.10;
    static final double IVA = 0.16;
    static final int LIBRE = 0;
    static final int OCUPADA = 1;
    static final int MAX_SERVICIOS = 20;
    static int[][] estado = new int[3][6];
    static String[][] huesped = new String[3][6];
    static int[][] noches = new int[3][6];
    static double[][] cargoHabitacion = new double[3][6];
    static double[][] gastoServicios = new double[3][6];
    static String[][] detalleServicios = new String[3][6];
    static int[] claves = new int[MAX_SERVICIOS];
    static String[] nombresServicio = new String[MAX_SERVICIOS];
    static double[] preciosServicio = new double[MAX_SERVICIOS];
    static int cantidadServicios = 0;
    static int entradas = 0;
    static int salidas = 0;
    static double dineroGenerado = 0;
    static int pisoElegido;
    static int habElegida;

    public static void main(String[] args) {

        int opcion;

        do {
            mostrarMenu();
            opcion = pedirEntero("Opción", 1, 8);

            switch (opcion) {
                case 1:
                    registrarHuesped();
                    break;
                case 2:
                    mostrarMapa();
                    break;
                case 3:
                    buscarHuesped();
                    break;
                case 4:
                    agregarServicio();
                    break;
                case 5:
                    listarServicios();
                    break;
                case 6:
                    cargarServicio();
                    break;
                case 7:
                    checkOut();
                    break;
                case 8:
                    mostrarEstadisticas();
                    System.out.println("¡Hasta luego!");
                    break;
            }

        } while (opcion != 8);
    }
    public static void mostrarMenu() {
        System.out.println();
        System.out.println("=== RECEPCIÓN DEL HOTEL ===");
        System.out.println("1. Registrar huésped");
        System.out.println("2. Mapa del hotel");
        System.out.println("3. Buscar huésped");
        System.out.println("4. Agregar servicio al hotel");
        System.out.println("5. Ver servicios del hotel");
        System.out.println("6. Cargar servicio a un huésped");
        System.out.println("7. Check-out");
        System.out.println("8. Salir");
    }
    public static void mostrarEncabezado(String titulo) {
        System.out.println();
        System.out.println("--------------------------------");
        System.out.println("  " + titulo);
        System.out.println("--------------------------------");
    }
    public static void registrarHuesped() {
        mostrarEncabezado("REGISTRAR HUÉSPED");

        pedirHabitacion();
        int piso = pisoElegido;
        int hab = habElegida;

        if (estado[piso][hab] == OCUPADA) {
            System.out.println("Lo sentimos, la habitación " + numeroHabitacion(piso, hab) + " ya está ocupada por " + huesped[piso][hab]);
            return;
        }

        String nombre = pedirNombre();
        int cantidadNoches = pedirEntero("Noches", 1, MAX_NOCHES);

        estado[piso][hab] = OCUPADA;
        huesped[piso][hab] = nombre;
        noches[piso][hab] = cantidadNoches;
        cargoHabitacion[piso][hab] = cantidadNoches * PRECIO_PISO[piso];
        gastoServicios[piso][hab] = 0;
        detalleServicios[piso][hab] = "";
        entradas++;

        System.out.println("Registrado: " + nombre);
        System.out.println("Habitación: " + numeroHabitacion(piso, hab) + " (" + TIPO_PISO[piso] + ")");
        System.out.println("Noches: " + cantidadNoches);
        System.out.println("Cargo por hospedaje: " + dinero(cargoHabitacion[piso][hab]));
        System.out.println("(Si viaja con acompañante, solo se registra a quien pidió la habitación)");
    }
    public static void mostrarMapa() {
        mostrarEncabezado("MAPA DEL HOTEL");

        for (int piso = 0; piso < 3; piso++) {
            System.out.println("PISO " + (piso + 1) + " - " + TIPO_PISO[piso] + "s ($"
                    + PRECIO_PISO[piso] + " por noche)");

            for (int hab = 0; hab < HAB_POR_PISO[piso]; hab++) {
                if (estado[piso][hab] == LIBRE) {
                    System.out.println("  " + numeroHabitacion(piso, hab) + "  [LIBRE]");
                } else {
                    System.out.println("  " + numeroHabitacion(piso, hab) + "  [OCUPADA] "
                            + huesped[piso][hab] + " (" + noches[piso][hab] + " noches)");
                }
            }
            System.out.println();
        }
    }

    public static void buscarHuesped() {
        mostrarEncabezado("BUSCAR HUÉSPED");
        System.out.print("Nombre de la persona que desea buscar: ");
        String texto = entrada.nextLine().toLowerCase();
        boolean encontrado = false;
        for (int piso = 0; piso < 3; piso++) {
            for (int hab = 0; hab < HAB_POR_PISO[piso]; hab++) {
                if (estado[piso][hab] == OCUPADA && huesped[piso][hab].toLowerCase().contains(texto)) {
                    System.out.println(huesped[piso][hab] + " -> habitación " + numeroHabitacion(piso, hab));
                    encontrado = true;
                }
            }
        }

        if (!encontrado) {
            System.out.println("No se encontró ningún huésped con ese nombre.");
        }
    }

    public static void agregarServicio() {
        mostrarEncabezado("AGREGAR SERVICIO");
        if (cantidadServicios == MAX_SERVICIOS) {
            System.out.println("Ya no hay espacio para más servicios.");
            return;
        }
        int clave = pedirEntero("Clave de 3 dígitos", 100, 999);
        if (buscarServicio(clave) != -1) {
            System.out.println("La clave " + clave + " ya existe, no se puede repetir.");
            return;
        }
        System.out.print("Nombre del servicio: ");
        String nombre = entrada.nextLine();
        while (nombre.equals("")) {
            System.out.print("El nombre no puede estar vacío: ");
            nombre = entrada.nextLine();
        }
        double precio = pedirPrecio("Precio por uso: $");
        claves[cantidadServicios] = clave;
        nombresServicio[cantidadServicios] = nombre;
        preciosServicio[cantidadServicios] = precio;
        cantidadServicios++;
        System.out.println("Servicio agregado: " + clave + " - " + nombre + " (" + dinero(precio) + ")");
    }

    public static void listarServicios() {
        mostrarEncabezado("SERVICIOS DEL HOTEL");
        if (cantidadServicios == 0) {
            System.out.println("No hay servicios registrados.");
            return;
        }
        for (int i = 0; i < cantidadServicios; i++) {
            System.out.println(claves[i] + " - " + nombresServicio[i] + " (" + dinero(preciosServicio[i]) + ")");
        }
    }


    public static int buscarServicio(int clave) {
        for (int i = 0; i < cantidadServicios; i++) {
            if (claves[i] == clave) {
                return i;
            }
        }
        return -1;
    }

    public static void cargarServicio() {
        mostrarEncabezado("CARGAR SERVICIO A HUÉSPED");

        if (cantidadServicios == 0) {
            System.out.println("No hay servicios registrados. Primero agregue uno (opción 4).");
            return;
        }
        pedirHabitacion();
        int piso = pisoElegido;
        int hab = habElegida;
        if (estado[piso][hab] == LIBRE) {
            System.out.println("La habitación " + numeroHabitacion(piso, hab) + " no está ocupada.");
            return;
        }
        System.out.println("Huésped: " + huesped[piso][hab]);
        for (int i = 0; i < cantidadServicios; i++) {
            System.out.println("  " + claves[i] + " - " + nombresServicio[i] + " (" + dinero(preciosServicio[i]) + ")");
        }
        int clave = pedirEntero("Clave del servicio", 100, 999);
        int indice = buscarServicio(clave);
        if (indice == -1) {
            System.out.println("No existe un servicio con la clave " + clave);
            return;
        }
        int veces = pedirEntero("Veces que lo utilizó", 1, 99);
        double cobro = veces * preciosServicio[indice];
        gastoServicios[piso][hab] = gastoServicios[piso][hab] + cobro;
        detalleServicios[piso][hab] = detalleServicios[piso][hab]
                + "  " + nombresServicio[indice] + " x" + veces + " = " + dinero(cobro) + "\n";
        System.out.println("Cargado a " + huesped[piso][hab] + ": " + nombresServicio[indice]
                + " x" + veces + " = " + dinero(cobro));
    }

    public static void checkOut() {
        mostrarEncabezado("CHECK-OUT");
        pedirHabitacion();
        int piso = pisoElegido;
        int hab = habElegida;
        if (estado[piso][hab] == LIBRE) {
            System.out.println("La habitación " + numeroHabitacion(piso, hab) + " no está ocupada.");
            return;
        }
        double hospedaje = cargoHabitacion[piso][hab];
        double descuento = 0;
        if (noches[piso][hab] >= NOCHES_DESCUENTO) {
            descuento = hospedaje * DESCUENTO;   // el descuento es solo del hospedaje
        }
        double subtotal = hospedaje - descuento + gastoServicios[piso][hab];
        double iva = subtotal * IVA;
        double total = subtotal + iva;
        System.out.println();
        System.out.println("CUENTA DE: " + huesped[piso][hab]);
        System.out.println("Habitación: " + numeroHabitacion(piso, hab) + " (" + TIPO_PISO[piso] + ")");
        System.out.println();
        System.out.println("HOSPEDAJE");
        System.out.println("  " + noches[piso][hab] + " noches x " + dinero(PRECIO_PISO[piso])
                + " = " + dinero(hospedaje));
        if (descuento > 0) {
            System.out.println("  Descuento 10%: -" + dinero(descuento));
        }
        System.out.println("SERVICIOS");
        if (detalleServicios[piso][hab].equals("")) {
            System.out.println("  (ninguno)");
        } else {
            System.out.print(detalleServicios[piso][hab]);
        }
        System.out.println();
        System.out.println("Subtotal:      " + dinero(subtotal));
        System.out.println("IVA (16%):     " + dinero(iva));
        System.out.println("TOTAL A PAGAR: " + dinero(total));
        estado[piso][hab] = LIBRE;
        huesped[piso][hab] = null;
        noches[piso][hab] = 0;
        cargoHabitacion[piso][hab] = 0;
        gastoServicios[piso][hab] = 0;
        detalleServicios[piso][hab] = "";
        salidas++;
        dineroGenerado = dineroGenerado + total;
        System.out.println();
        System.out.println("Check-out realizado. ¡Gracias por su visita!");
    }

    public static void mostrarEstadisticas() {
        mostrarEncabezado("ESTADÍSTICAS DEL DÍA");
        System.out.println("Entradas: " + entradas);
        System.out.println("Salidas: " + salidas);
        System.out.println("Dinero generado: " + dinero(dineroGenerado));
    }

    public static int pedirEntero(String mensaje, int minimo, int maximo) {
        int numero;
        boolean valido;
        do {
            System.out.print(mensaje + " (" + minimo + "-" + maximo + "): ");
            while (!entrada.hasNextInt()) {
                entrada.next();
                System.out.print("Debe escribir un número. " + mensaje + ": ");
            }
            numero = entrada.nextInt();
            valido = numero >= minimo && numero <= maximo;
            if (!valido) {
                System.out.println("Valor fuera de rango, debe ser del " + minimo + " al " + maximo + ".");
            }
        } while (!valido);
        entrada.nextLine();
        return numero;
    }

    public static double pedirPrecio(String mensaje) {
        double precio;
        System.out.print(mensaje);
        while (!entrada.hasNextDouble()) {
            entrada.next();
            System.out.print("Debe escribir un precio válido: $");
        }
        precio = entrada.nextDouble();
        while (precio <= 0) {
            System.out.print("El precio debe ser mayor a 0: $");
            while (!entrada.hasNextDouble()) {
                entrada.next();
                System.out.print("Debe escribir un precio válido: $");
            }
            precio = entrada.nextDouble();
        }
        entrada.nextLine();
        return precio;
    }

    public static String pedirNombre() {
        System.out.print("Nombre del huésped: ");
        String nombre = entrada.nextLine();
        while (nombre.equals("")) {
            System.out.println("El nombre no puede estar vacío");
            System.out.print("Nombre del huésped: ");
            nombre = entrada.nextLine();
        }
        return nombre;
    }

    public static void pedirHabitacion() {
        pisoElegido = pedirEntero("Piso", 1, 3) - 1;
        habElegida = pedirEntero("Habitación del piso", 1, HAB_POR_PISO[pisoElegido]) - 1;
    }

    public static int numeroHabitacion(int piso, int hab) {
        return (piso + 1) * 100 + (hab + 1);
    }

    public static String dinero(double monto) {
        return "$" + Math.round(monto * 100) / 100.0;
    }
}
