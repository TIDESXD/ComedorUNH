import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorComedor gestor = new GestorComedor();
        int opcion = 0;

        do {
            System.out.println("\n===== COMEDOR UNIVERSITARIO UNH =====");
            System.out.println("1. Registrar estudiante");
            System.out.println("2. Listar estudiantes");
            System.out.println("3. Buscar estudiante por codigo");
            System.out.println("4. Poner estudiante en cola");
            System.out.println("5. Atender siguiente en cola");
            System.out.println("6. Ver historial de comidas");
            System.out.println("7. Salir");
            System.out.print("Elige una opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Error: ingresa un numero valido.");
                continue;
            }

            switch (opcion) {
                case 1:
                    System.out.print("Codigo UNH: ");
                    String cod = sc.nextLine().trim();
                    System.out.print("Nombre completo: ");
                    String nom = sc.nextLine().trim();
                    System.out.print("Carrera: ");
                    String car = sc.nextLine().trim();
                    System.out.print("Beneficio (Regular/Beca): ");
                    String ben = sc.nextLine().trim();

                    Estudiante nuevo = new Estudiante(cod, nom, car, ben);
                    if (gestor.registrarEstudiante(nuevo)) {
                        System.out.println("Estudiante guardado correctamente.");
                    } else {
                        System.out.println("Ese codigo ya esta registrado.");
                    }
                    break;

                case 2:
                    ArrayList<Estudiante> lista = gestor.listarEstudiantes();
                    if (lista.isEmpty()) {
                        System.out.println("No hay estudiantes registrados.");
                    } else {
                        System.out.println("\n--- Lista de Estudiantes ---");
                        for (Estudiante e : lista) {
                            System.out.println(e);
                        }
                    }
                    break;

                case 3:
                    System.out.print("Ingresa el codigo a buscar: ");
                    String codBuscar = sc.nextLine().trim();
                    Estudiante encontrado = gestor.buscarEstudiante(codBuscar);
                    if (encontrado != null) {
                        System.out.println("Encontrado: " + encontrado);
                    } else {
                        System.out.println("No se encontro al estudiante.");
                    }
                    break;

                case 4:
                    System.out.print("Codigo del estudiante que llega a la fila: ");
                    String codCola = sc.nextLine().trim();
                    if (gestor.buscarEstudiante(codCola) != null) {
                        gestor.encolarEstudiante(codCola);
                        System.out.println("Agregado a la cola. En espera: " + gestor.cantidadEnCola());
                    } else {
                        System.out.println("Primero debe estar registrado.");
                    }
                    break;

                case 5:
                    if (gestor.cantidadEnCola() == 0) {
                        System.out.println("La cola esta vacia.");
                    } else {
                        System.out.print("Turno (Desayuno/Almuerzo/Cena): ");
                        String turno = sc.nextLine().trim();
                        String fecha = LocalDate.now().toString();
                        String atendido = gestor.atenderSiguiente(turno, fecha);
                        System.out.println("Se atendio al estudiante con codigo: " + atendido);
                    }
                    break;

                case 6:
                    ArrayList<RegistroComida> registros = gestor.listarRegistros();
                    if (registros.isEmpty()) {
                        System.out.println("Aun no hay registros de comida.");
                    } else {
                        System.out.println("\n--- Historial de Comidas ---");
                        for (RegistroComida r : registros) {
                            System.out.println(r);
                        }
                    }
                    break;

                case 7:
                    System.out.println("Saliendo del sistema...");
                    break;

                default:
                    System.out.println("Opcion no valida.");
            }
        } while (opcion != 7);

        sc.close();
    }
}
