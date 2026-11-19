# Arquitectura del proyecto GestionEstudio

## Tecnologías
- Android Studio
- Java
- SQLite

## Organización por capas

- controller: gestiona las pantallas y la interacción con el usuario.
- model: contiene los modelos Asignatura y Tarea.
- service: contiene las validaciones y reglas de negocio.
- DatabaseHelper: gestiona la persistencia de datos mediante SQLite.

## Flujo de datos
La interfaz envía las operaciones a la capa de servicios.
Los servicios validan los datos y utilizan DatabaseHelper para
realizar las operaciones CRUD en SQLite.
