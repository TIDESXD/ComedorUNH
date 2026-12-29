# Sistema de Control de Comedor Universitario (UNH)

**Carrera:** Ingeniería de Sistemas - 2do Ciclo  
**Tecnologías:** Java, NeoDatis ODB, Git/GitHub  

## ¿Qué problema resuelve?
Antes el control de ingreso al comedor se llevaba en papel, lo que hacía lento buscar a un alumno o saber quién ya comió. Con este programa se registran los estudiantes, se respeta el orden de llegada con una cola (`Queue` FIFO) y se guarda todo en una base de datos orientada a objetos (`comedor.neodatis`).

## Estructura del Proyecto
- `src/Estudiante.java` — Clase modelo del alumno.
- `src/RegistroComida.java` — Clase modelo de cada atención de comida.
- `src/GestorComedor.java` — Conexión a NeoDatis, `ArrayList` y `Queue`.
- `src/Main.java` — Menú principal por consola.
- `src/PruebasComedor.java` — Pruebas básicas de registro, duplicados, búsqueda y cola.
- `lib/` — Carpeta para colocar el archivo `neodatis-odb-1.9.30.jar`.

## Cómo ejecutarlo
1. Coloca `neodatis-odb-1.9.30.jar` dentro de la carpeta `lib/`.
2. Abre la carpeta `ComedorUNH` en NetBeans, IntelliJ, Eclipse o VS Code y agrega el `.jar` a las librerías del proyecto.
3. Ejecuta `PruebasComedor.java` para validar las pruebas.
4. Ejecuta `Main.java` para usar el menú del comedor.