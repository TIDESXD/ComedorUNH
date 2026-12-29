import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorComedor gestor = new GestorComedor();
        String hoy = LocalDate.now().toString();
        int opcion = 0;

        do {
            mostrarMenu(hoy, gestor.cantidadEnCola());
            System.out.print(" > Elige una opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("\n [X] Error: ingresa un numero valido.");
                pausar(sc);
                continue;
            }

            switch (opcion) {
                case 1:
                    titulo("REGISTRAR NUEVO ESTUDIANTE");
                    System.out.print(" Codigo UNH      : ");
                    String cod = sc.nextLine().trim();
                    if (cod.isEmpty()) {
                        System.out.println(" [X] El codigo no puede estar vacio.");
                        break;
                    }
                    System.out.print(" Nombre completo : ");
                    String nom = sc.nextLine().trim();
                    System.out.print(" Carrera         : ");
                    String car = sc.nextLine().trim();
                    System.out.println(" Beneficio       : [1] Regular   [2] Beca");
                    System.out.print(" Elige (1 o 2)   : ");
                    String benOpc = sc.nextLine().trim();
                    String ben = benOpc.equals("2") ? "Beca" : "Regular";

                    Estudiante nuevo = new Estudiante(cod, nom, car, ben);
                    if (gestor.registrarEstudiante(nuevo)) {
                        System.out.println("\n [OK] Estudiante guardado en NeoDatis correctamente.");
                    } else {
                        System.out.println("\n [!] Ese codigo ya esta registrado.");
                    }
                    pausar(sc);
                    break;

                case 2:
                    titulo("LISTA DE ESTUDIANTES REGISTRADOS");
                    ArrayList<Estudiante> lista = gestor.listarEstudiantes();
                    if (lista.isEmpty()) {
                        System.out.println(" [!] No hay estudiantes registrados todavia.");
                    } else {
                        System.out.printf(" %-10s | %-24s | %-20s | %-8s%n",
                                "CODIGO", "NOMBRE", "CARRERA", "TIPO");
                        System.out.println(" ------------------------------------------------------------------------");
                        for (Estudiante e : lista) {
                            System.out.printf(" %-10s | %-24s | %-20s | %-8s%n",
                                    e.getCodigo(),
                                    recortar(e.getNombre(), 24),
                                    recortar(e.getCarrera(), 20),
                                    e.getTipoBeneficio());
                        }
                        System.out.println(" ------------------------------------------------------------------------");
                        System.out.println(" Total registrados: " + lista.size());
                    }
                    pausar(sc);
                    break;

                case 3:
                    titulo("BUSCAR ESTUDIANTE");
                    System.out.print(" Ingresa el codigo a buscar: ");
                    String codBuscar = sc.nextLine().trim();
                    Estudiante encontrado = gestor.buscarEstudiante(codBuscar);
                    if (encontrado != null) {
                        System.out.println("\n [OK] Estudiante encontrado:");
                        System.out.println("      Codigo    : " + encontrado.getCodigo());
                        System.out.println("      Nombre    : " + encontrado.getNombre());
                        System.out.println("      Carrera   : " + encontrado.getCarrera());
                        System.out.println("      Beneficio : " + encontrado.getTipoBeneficio());
                    } else {
                        System.out.println("\n [X] No se encontro ningun estudiante con ese codigo.");
                    }
                    pausar(sc);
                    break;

                case 4:
                    titulo("ELIMINAR ESTUDIANTE");
                    System.out.print(" Codigo del estudiante a eliminar: ");
                    String codEliminar = sc.nextLine().trim();
                    Estudiante porBorrar = gestor.buscarEstudiante(codEliminar);
                    if (porBorrar == null) {
                        System.out.println("\n [X] No se encontro ese codigo.");
                    } else {
                        System.out.print(" Seguro que deseas eliminar a " + porBorrar.getNombre() + "? (S/N): ");
                        if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                            gestor.eliminarEstudiante(codEliminar);
                            System.out.println(" [OK] Estudiante eliminado de NeoDatis.");
                        } else {
                            System.out.println(" [!] Operacion cancelada.");
                        }
                    }
                    pausar(sc);
                    break;

                case 5:
                    titulo("INGRESAR ESTUDIANTE A LA COLA (FIFO)");
                    System.out.print(" Codigo del estudiante que llega: ");
                    String codCola = sc.nextLine().trim();
                    Estudiante estCola = gestor.buscarEstudiante(codCola);
                    if (estCola == null) {
                        System.out.println("\n [X] El estudiante debe registrarse primero.");
                    } else if (gestor.estaEnCola(codCola)) {
                        System.out.println("\n [!] " + estCola.getNombre() + " ya esta haciendo fila.");
                    } else {
                        gestor.encolarEstudiante(codCola);
                        System.out.println("\n [OK] " + estCola.getNombre() + " agregado a la cola.");
                        System.out.println("      Posicion en fila: " + gestor.cantidadEnCola());
                    }
                    pausar(sc);
                    break;

                case 6:
                    titulo("COLA DE ESPERA ACTUAL");
                    ArrayList<String> cola = gestor.obtenerCola();
                    if (cola.isEmpty()) {
                        System.out.println(" [!] La cola esta vacia.");
                    } else {
                        int pos = 1;
                        for (String c : cola) {
                            Estudiante e = gestor.buscarEstudiante(c);
                            String nombre = (e != null) ? e.getNombre() : "(Sin nombre)";
                            String tag = (pos == 1) ? " <-- SIGUIENTE" : "";
                            System.out.printf(" %d. [%s] %s%s%n", pos, c, nombre, tag);
                            pos++;
                        }
                    }
                    pausar(sc);
                    break;

                case 7:
                    titulo("ATENDER SIGUIENTE EN COLA");
                    if (gestor.cantidadEnCola() == 0) {
                        System.out.println(" [!] No hay estudiantes en espera.");
                        pausar(sc);
                        break;
                    }
                    String sigCod = gestor.verSiguienteEnCola();
                    Estudiante sigEst = gestor.buscarEstudiante(sigCod);
                    System.out.println(" Siguiente en fila: " + sigCod + " - "
                            + (sigEst != null ? sigEst.getNombre() : ""));
                    System.out.println(" Turno: [1] Desayuno   [2] Almuerzo   [3] Cena");
                    System.out.print(" Elige (1, 2 o 3): ");
                    String tOpc = sc.nextLine().trim();
                    String turno;
                    if (tOpc.equals("1")) turno = "Desayuno";
                    else if (tOpc.equals("2")) turno = "Almuerzo";
                    else if (tOpc.equals("3")) turno = "Cena";
                    else {
                        System.out.println("\n [X] Turno no valido.");
                        pausar(sc);
                        break;
                    }

                    if (gestor.yaComioEnTurno(sigCod, turno, hoy)) {
                        gestor.atenderSiguiente(turno, hoy); // Lo retira sin duplicar si deseas, o solo avisa
                        System.out.println("\n [!] Atencion: ese alumno ya registro " + turno + " hoy.");
                    } else {
                        String atendido = gestor.atenderSiguiente(turno, hoy);
                        System.out.println("\n [OK] Comida entregada a: " + atendido
                                + " (" + turno + " | " + hoy + ")");
                    }
                    pausar(sc);
                    break;

                case 8:
                    titulo("HISTORIAL DE COMIDAS ATENDIDAS");
                    ArrayList<RegistroComida> registros = gestor.listarRegistros();
                    if (registros.isEmpty()) {
                        System.out.println(" [!] Aun no hay registros de comida.");
                    } else {
                        System.out.printf(" %-12s | %-10s | %-10s%n", "FECHA", "TURNO", "CODIGO");
                        System.out.println(" ----------------------------------------");
                        for (RegistroComida r : registros) {
                            System.out.printf(" %-12s | %-10s | %-10s%n",
                                    r.getFecha(), r.getTurno(), r.getCodigoEstudiante());
                        }
                        System.out.println(" ----------------------------------------");
                        System.out.println(" Total de raciones entregadas: " + registros.size());
                    }
                    pausar(sc);
                    break;

                case 9:
                    titulo("REPORTE DEL DIA (" + hoy + ")");
                    int[] conteo = gestor.contarPorTurno(hoy);
                    int total = conteo[0] + conteo[1] + conteo[2];
                    System.out.printf(" %-12s : %d%n", "Desayunos", conteo[0]);
                    System.out.printf(" %-12s : %d%n", "Almuerzos", conteo[1]);
                    System.out.printf(" %-12s : %d%n", "Cenas", conteo[2]);
                    System.out.println(" ----------------------");
                    System.out.printf(" %-12s : %d%n", "TOTAL HOY", total);
                    pausar(sc);
                    break;

                case 10:
                    System.out.println("\n [OK] Saliendo del sistema. Hasta pronto!");
                    break;

                default:
                    System.out.println("\n [X] Opcion no valida. Elige del 1 al 10.");
                    pausar(sc);
            }
        } while (opcion != 10);

        sc.close();
    }

    private static void mostrarMenu(String fecha, int enCola) {
        System.out.println();
        System.out.println(" ==========================================");
        System.out.println("     COMEDOR UNIVERSITARIO - UNH");
        System.out.printf("     Fecha: %-10s | En cola: %d%n", fecha, enCola);
        System.out.println(" ==========================================");
        System.out.println("  --- GESTION DE ESTUDIANTES ---");
        System.out.println("  [1] Registrar estudiante");
        System.out.println("  [2] Listar estudiantes (Tabla)");
        System.out.println("  [3] Buscar estudiante por codigo");
        System.out.println("  [4] Eliminar estudiante");
        System.out.println("  --- ATENCION Y COLA (FIFO) ---");
        System.out.println("  [5] Poner estudiante en cola");
        System.out.println("  [6] Ver cola de espera actual");
        System.out.println("  [7] Atender siguiente en cola");
        System.out.println("  --- REPORTES ---");
        System.out.println("  [8] Ver historial de comidas");
        System.out.println("  [9] Reporte de raciones de hoy");
        System.out.println(" ------------------------------------------");
        System.out.println("  [10] Salir");
        System.out.println(" ==========================================");
    }

    private static void titulo(String texto) {
        System.out.println("\n --- " + texto + " ---");
    }

    private static void pausar(Scanner sc) {
        System.out.print("\n Presiona Enter para volver al menu...");
        sc.nextLine();
    }

    private static String recortar(String texto, int max) {
        if (texto == null) return "";
        if (texto.length() <= max) return texto;
        return texto.substring(0, max - 3) + "...";
    }
}
