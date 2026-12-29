import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GestorComedorTest {
    private GestorComedor gestor;
    private final String CODIGO_PRUEBA = "TEST999";

    @BeforeEach
    void setUp() {
        gestor = new GestorComedor();
        gestor.eliminarEstudiante(CODIGO_PRUEBA);
    }

    @AfterEach
    void tearDown() {
        gestor.eliminarEstudiante(CODIGO_PRUEBA);
    }

    @Test
    void testRegistrarEstudiante() {
        Estudiante est = new Estudiante(CODIGO_PRUEBA, "Alumno Prueba", "Ing. de Sistemas", "Residencia");
        assertTrue(gestor.registrarEstudiante(est));
    }

    @Test
    void testEvitarDuplicado() {
        Estudiante est = new Estudiante(CODIGO_PRUEBA, "Alumno Prueba", "Ing. de Sistemas", "Residencia");
        assertTrue(gestor.registrarEstudiante(est));
        assertFalse(gestor.registrarEstudiante(est));
    }

    @Test
    void testBuscarEstudiante() {
        Estudiante est = new Estudiante(CODIGO_PRUEBA, "Alumno Prueba", "Ing. de Sistemas", "Regular");
        gestor.registrarEstudiante(est);

        Estudiante encontrado = gestor.buscarEstudiante(CODIGO_PRUEBA);
        assertNotNull(encontrado);
        assertEquals("Alumno Prueba", encontrado.getNombre());
    }

    @Test
    void testColaFIFO() {
        Estudiante e1 = new Estudiante(CODIGO_PRUEBA, "Primero", "Sistemas", "Regular");
        gestor.registrarEstudiante(e1);

        gestor.encolarEstudiante(CODIGO_PRUEBA);
        assertTrue(gestor.estaEnCola(CODIGO_PRUEBA));

        String atendido = gestor.atenderSiguiente("Almuerzo", "2026-12-28");
        assertEquals(CODIGO_PRUEBA, atendido);
    }
}