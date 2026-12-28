public class RegistroComida {
    private String codigoEstudiante;
    private String turno; // Desayuno, Almuerzo o Cena
    private String fecha;

    public RegistroComida(String codigoEstudiante, String turno, String fecha) {
        this.codigoEstudiante = codigoEstudiante;
        this.turno = turno;
        this.fecha = fecha;
    }

    public String getCodigoEstudiante() {
        return codigoEstudiante;
    }

    public String getTurno() {
        return turno;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return "Fecha: " + fecha + " | Turno: " + turno + " | Codigo: " + codigoEstudiante;
    }
}
