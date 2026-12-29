import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;
import org.neodatis.odb.Objects;
import org.neodatis.odb.core.query.IQuery;
import org.neodatis.odb.core.query.criteria.Where;
import org.neodatis.odb.impl.core.query.criteria.CriteriaQuery;

public class GestorComedor {
    private final String ARCHIVO_BD = "comedor.neodatis";
    private final Queue<String> colaAtencion = new LinkedList<>();

    // Guardar un estudiante nuevo
    public boolean registrarEstudiante(Estudiante est) {
        if (buscarEstudiante(est.getCodigo()) != null) {
            return false;
        }
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            odb.store(est);
            return true;
        } finally {
            if (odb != null) odb.close();
        }
    }

    // Buscar estudiante por su codigo
    public Estudiante buscarEstudiante(String codigo) {
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            IQuery query = new CriteriaQuery(Estudiante.class, Where.equal("codigo", codigo));
            Objects<Estudiante> resultados = odb.getObjects(query);
            if (resultados.hasNext()) {
                return resultados.getFirst();
            }
            return null;
        } finally {
            if (odb != null) odb.close();
        }
    }

    // Eliminar estudiante por codigo
    public boolean eliminarEstudiante(String codigo) {
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            IQuery query = new CriteriaQuery(Estudiante.class, Where.equal("codigo", codigo));
            Objects<Estudiante> resultados = odb.getObjects(query);
            if (resultados.hasNext()) {
                odb.delete(resultados.getFirst());
                colaAtencion.remove(codigo);
                return true;
            }
            return false;
        } finally {
            if (odb != null) odb.close();
        }
    }

    // Listar todos usando un ArrayList
    public ArrayList<Estudiante> listarEstudiantes() {
        ArrayList<Estudiante> lista = new ArrayList<>();
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<Estudiante> objetos = odb.getObjects(Estudiante.class);
            while (objetos.hasNext()) {
                lista.add(objetos.next());
            }
        } finally {
            if (odb != null) odb.close();
        }
        return lista;
    }

    // Verificar si ya esta en la cola
    public boolean estaEnCola(String codigo) {
        return colaAtencion.contains(codigo);
    }

    // Agregar estudiante a la cola del comedor (FIFO)
    public void encolarEstudiante(String codigo) {
        colaAtencion.add(codigo);
    }

    // Ver quien sigue primero sin sacarlo de la cola
    public String verSiguienteEnCola() {
        return colaAtencion.peek();
    }

    // Obtener copia de la cola para mostrarla en pantalla
    public ArrayList<String> obtenerCola() {
        return new ArrayList<>(colaAtencion);
    }

    public int cantidadEnCola() {
        return colaAtencion.size();
    }

    // Verificar si el estudiante ya comio en ese turno y fecha
    public boolean yaComioEnTurno(String codigo, String turno, String fecha) {
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<RegistroComida> objetos = odb.getObjects(RegistroComida.class);
            while (objetos.hasNext()) {
                RegistroComida r = objetos.next();
                if (r.getCodigoEstudiante().equals(codigo)
                        && r.getTurno().equalsIgnoreCase(turno)
                        && r.getFecha().equals(fecha)) {
                    return true;
                }
            }
            return false;
        } finally {
            if (odb != null) odb.close();
        }
    }

    // Atender al primero de la cola y guardar su asistencia
    public String atenderSiguiente(String turno, String fecha) {
        if (colaAtencion.isEmpty()) {
            return null;
        }
        String codigo = colaAtencion.poll();
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            RegistroComida reg = new RegistroComida(codigo, turno, fecha);
            odb.store(reg);
        } finally {
            if (odb != null) odb.close();
        }
        return codigo;
    }

    // Ver historial de comidas
    public ArrayList<RegistroComida> listarRegistros() {
        ArrayList<RegistroComida> lista = new ArrayList<>();
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<RegistroComida> objetos = odb.getObjects(RegistroComida.class);
            while (objetos.hasNext()) {
                lista.add(objetos.next());
            }
        } finally {
            if (odb != null) odb.close();
        }
        return lista;
    }

    // Contar cuantos comieron por turno en una fecha: [0]=Desayuno, [1]=Almuerzo, [2]=Cena
    public int[] contarPorTurno(String fecha) {
        int[] conteo = new int[3];
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<RegistroComida> objetos = odb.getObjects(RegistroComida.class);
            while (objetos.hasNext()) {
                RegistroComida r = objetos.next();
                if (r.getFecha().equals(fecha)) {
                    if (r.getTurno().equalsIgnoreCase("Desayuno")) conteo[0]++;
                    else if (r.getTurno().equalsIgnoreCase("Almuerzo")) conteo[1]++;
                    else if (r.getTurno().equalsIgnoreCase("Cena")) conteo[2]++;
                }
            }
        } finally {
            if (odb != null) odb.close();
        }
        return conteo;
    }

    // Vaciar la cola y borrar solo las comidas del dia (conserva estudiantes)
    public void resetearAtencionDia(String fecha) {
        colaAtencion.clear();
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<RegistroComida> objetos = odb.getObjects(RegistroComida.class);
            ArrayList<RegistroComida> aBorrar = new ArrayList<>();
            while (objetos.hasNext()) {
                RegistroComida r = objetos.next();
                if (r.getFecha().equals(fecha)) {
                    aBorrar.add(r);
                }
            }
            for (RegistroComida r : aBorrar) {
                odb.delete(r);
            }
        } finally {
            if (odb != null) odb.close();
        }
    }

    // Borrar absolutamente todo: cola, registros y estudiantes
    public void resetearTodo() {
        colaAtencion.clear();
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            Objects<RegistroComida> regs = odb.getObjects(RegistroComida.class);
            ArrayList<RegistroComida> regsBorrar = new ArrayList<>();
            while (regs.hasNext()) {
                regsBorrar.add(regs.next());
            }
            for (RegistroComida r : regsBorrar) {
                odb.delete(r);
            }

            Objects<Estudiante> ests = odb.getObjects(Estudiante.class);
            ArrayList<Estudiante> estsBorrar = new ArrayList<>();
            while (ests.hasNext()) {
                estsBorrar.add(ests.next());
            }
            for (Estudiante e : estsBorrar) {
                odb.delete(e);
            }
        } finally {
            if (odb != null) odb.close();
        }
    }
}