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
    // Cola para atender en orden de llegada (FIFO)
    private Queue<String> colaAtencion = new LinkedList<>();

    // Guardar un estudiante nuevo en NeoDatis
    public boolean registrarEstudiante(Estudiante est) {
        if (buscarEstudiante(est.getCodigo()) != null) {
            return false; // Ya existe
        }
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            odb.store(est);
            return true;
        } finally {
            if (odb != null) {
                odb.close();
            }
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
            if (odb != null) {
                odb.close();
            }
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
            if (odb != null) {
                odb.close();
            }
        }
        return lista;
    }

    // Agregar estudiante a la cola del comedor
    public void encolarEstudiante(String codigo) {
        colaAtencion.add(codigo);
    }

    // Atender al primero de la cola y guardar su asistencia
    public String atenderSiguiente(String turno, String fecha) {
        if (colaAtencion.isEmpty()) {
            return null;
        }
        String codigo = colaAtencion.poll(); // Saca al primero
        ODB odb = null;
        try {
            odb = ODBFactory.open(ARCHIVO_BD);
            RegistroComida reg = new RegistroComida(codigo, turno, fecha);
            odb.store(reg);
        } finally {
            if (odb != null) {
                odb.close();
            }
        }
        return codigo;
    }

    public int cantidadEnCola() {
        return colaAtencion.size();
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
            if (odb != null) {
                odb.close();
            }
        }
        return lista;
    }
}
