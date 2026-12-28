public class PruebasComedor {
    public static void main(String[] args) {
        GestorComedor gestor = new GestorComedor();

        System.out.println("--- INICIO DE PRUEBAS ---");

        // Prueba 1: Registrar estudiante nuevo
        Estudiante e1 = new Estudiante("2026001", "Luis Quispe", "Ing. de Sistemas", "Beca");
        boolean r1 = gestor.registrarEstudiante(e1);
        System.out.println("Prueba 1 (Registro): " + (r1 ? "OK" : "FALLO o ya existia"));

        // Prueba 2: Evitar duplicado
        boolean r2 = gestor.registrarEstudiante(e1);
        System.out.println("Prueba 2 (No duplicar): " + (!r2 ? "OK" : "FALLO"));

        // Prueba 3: Buscar existente
        Estudiante buscado = gestor.buscarEstudiante("2026001");
        System.out.println("Prueba 3 (Busqueda): " + (buscado != null ? "OK - " + buscado.getNombre() : "FALLO"));

        // Prueba 4: Cola FIFO
        gestor.encolarEstudiante("2026001");
        String atendido = gestor.atenderSiguiente("Almuerzo", "2026-12-27");
        System.out.println("Prueba 4 (Cola FIFO): " + ("2026001".equals(atendido) ? "OK" : "FALLO"));

        System.out.println("--- FIN DE PRUEBAS ---");
    }
}
