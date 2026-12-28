public class Estudiante {
    private String codigo;
    private String nombre;
    private String carrera;
    private String tipoBeneficio; // Regular o Beca

    public Estudiante(String codigo, String nombre, String carrera, String tipoBeneficio) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.carrera = carrera;
        this.tipoBeneficio = tipoBeneficio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getTipoBeneficio() {
        return tipoBeneficio;
    }

    @Override
    public String toString() {
        return "Codigo: " + codigo + " | Nombre: " + nombre
                + " | Carrera: " + carrera + " | Tipo: " + tipoBeneficio;
    }
}
