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
    public boolean estaEnCola(String codigo) {
        return colaAtencion.contains(codigo);
    }
    public void encolarEstudiante(String codigo) {
        colaAtencion.add(codigo);
    }

    public String verSiguienteEnCola() {
        return colaAtencion.peek();
    }
    public ArrayList<String> obtenerCola() {
        return new ArrayList<>(colaAtencion);
    }

    public int cantidadEnCola() {
        return colaAtencion.size();
    }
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