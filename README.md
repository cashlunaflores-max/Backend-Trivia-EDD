# Trivia Challenge API (Java / Spring Boot)

Proyecto final de **SIS-211 Estructuras de Datos**. Juego de preguntas y respuestas (individual y multijugador)
con API REST. La página web consume esta API.

## Qué aplica de la materia

| Estructura / algoritmo | Dónde se usa |
|---|---|
| Tabla hash (`TablaHash`) | Índice de preguntas por id; agregación del ranking por jugador |
| Árbol binario de búsqueda (`ArbolBinarioBusqueda`) | Preguntas organizadas por categoría (recorrido inorden recursivo) |
| Cola (`Cola`) | Preguntas pendientes de cada partida; eventos pendientes de guardar en la BD |
| Cola circular (`ColaCircular`) | Turnos de los jugadores en la modalidad por turnos |
| Lista enlazada (`ListaEnlazada`) | Preguntas ya jugadas, respuestas dadas, historial reciente |
| Pila (`Pila`) | Ver las respuestas de una partida de la última a la primera |
| MergeSort (recursivo, O(n log n)) | Clasificación final de cada partida y ranking global |
| QuickSort (recursivo, O(n log n) promedio) | Preguntas más falladas |

Código en `src/main/java/com/trivia/estructuras` y `.../algoritmos`.

## Requisitos

- Java 17, Maven 3.9+
- MySQL 8 (o Docker: `docker compose up -d`)

## Base de datos

```sql
CREATE DATABASE trivia_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'samuel'@'localhost' IDENTIFIED BY 'tu_contraseña';
GRANT ALL PRIVILEGES ON trivia_db.* TO 'samuel'@'localhost';
```

Las tablas (`preguntas`, `partidas`, `participaciones`, `respuestas`) las crea Hibernate al arrancar y las
preguntas iniciales se cargan solas.

## Ejecutar

Variables de entorno (no se guardan secretos en el repositorio):

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/trivia_db?...` |
| `DB_USER` | `samuel` |
| `DB_PASSWORD` | (vacía) |
| `TRIVIA_ADMIN_KEY` | (vacía: los endpoints de admin responden 401) |

```bash
mvn spring-boot:run     # API en http://localhost:8080
mvn test                # pruebas unitarias
```

## Endpoints nuevos

- `GET /api/ranking?dificultad=&tipo=&limite=`
- `GET /api/jugadores/{nombre}/estadisticas`
- `GET /api/partidas/{id}/respuestas?orden=cronologico|reciente`
- `GET /api/estadisticas/preguntas?limite=`
- `GET /api/preguntas/estructuras` (cabecera `X-Admin-Key`)

Los endpoints anteriores no cambiaron.

## Cómo se guardan los resultados sin frenar la API

Las partidas en curso viven en memoria. Al terminar, se encola un evento (`Cola`) y un hilo aparte lo guarda en
MySQL; la petición HTTP no espera a la base de datos. Si la BD falla, se reintenta.

## Arquitectura

`controller` → `service` → `repository` → MySQL, con `model` (entidades y estado de partida), `dto`,
`estructuras` y `algoritmos` (implementaciones propias).
