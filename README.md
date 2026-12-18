# AD07_TareaEvaluativa_MongoDB

API REST desarrollada con Spring Boot y Spring Data MongoDB para consultar información pública de hoteles y alojamientos turísticos de Euskadi.

## 1. Tecnologías

- Java 21.
- Spring Boot.
- Spring Web.
- Spring Data MongoDB.
- MongoDB Community Server.
- MongoDB Compass.
- Maven.
- Postman para probar los endpoints.

## 2. Origen de los datos

Se utiliza el conjunto público **Hoteles de Euskadi**, publicado por Open Data Euskadi y cuya fuente es el Gobierno Vasco:

https://opendata.euskadi.eus/catalogo/-/hoteles-de-euskadi/

El portal ofrece los datos en varios formatos, entre ellos GeoJSON. Para esta práctica se utilizó el fichero `hoteles.geojson`.

## 3. Base de datos y colección

La información se importó en una instancia local de MongoDB con la siguiente configuración:

- Base de datos: `ad07_hoteles`
- Colección: `hotels`
- Servidor local: `mongodb://localhost:27017`
- Documentos importados en la versión utilizada para la práctica: **764**

El conjunto de datos publicado puede actualizarse en Open Data Euskadi; por ello, el número de documentos de una descarga posterior puede ser distinto.

### Importar los datos con MongoDB Compass

1. Descargar el fichero GeoJSON desde la ficha de [Hoteles de Euskadi](https://opendata.euskadi.eus/catalogo/-/hoteles-de-euskadi/).
2. Abrir MongoDB Compass y conectarse a `mongodb://localhost:27017`.
3. Crear la base de datos `ad07_hoteles` y la colección `hotels`.
4. Abrir la colección `hotels` y seleccionar **Add Data → Import File**.
5. Seleccionar el fichero `hoteles.geojson` y realizar la importación como JSON, según el formato del fichero.
6. Comprobar que los documentos aparecen en la colección. En la importación realizada para esta práctica se cargaron 764 documentos.

Si la copia de MongoDB Compass utilizada no reconoce la extensión `.geojson`, se puede guardar una copia con extensión `.json`, manteniendo el contenido original, y seleccionar esa copia en la importación.

Se recomienda incluir en el repositorio el fichero utilizado, por ejemplo en `datos/hoteles.geojson`, o mantener en este README el enlace oficial para poder descargarlo de nuevo.

## 4. Estructura de los documentos y campos utilizados

Los documentos proceden de datos geográficos en formato GeoJSON. Entre sus campos se encuentran:

- `id`: identificador numérico del registro original. Se utiliza para buscar un hotel concreto.
- `type`: tipo de elemento geográfico.
- `geometry`: contiene el tipo de geometría y las coordenadas geográficas. En los puntos, las coordenadas se expresan como longitud y latitud.
- `properties`: contiene los datos descriptivos del alojamiento. Para esta API se utiliza `properties.territory`, que identifica el territorio histórico.

La búsqueda individual se realiza sobre el campo `id` del documento original, no sobre el identificador interno `_id` generado por MongoDB.

Ejemplo orientativo de la estructura utilizada (los valores son ilustrativos):

```json
{
  "id": 123,
  "type": "Feature",
  "geometry": {
    "type": "Point",
    "coordinates": [-2.0, 43.0]
  },
  "properties": {
    "territory": "Gipuzkoa"
  }
}
```

## 5. Configuración de la aplicación

En `src/main/resources/application.properties` se configura la conexión local a MongoDB y el puerto de la API:

```properties
spring.application.name=AD07_TareaEvaluativa_MongoDB
spring.mongodb.uri=mongodb://localhost:27017/ad07_hoteles
server.port=8082
```

Esta configuración corresponde a una instancia local sin credenciales. Si se utiliza una instancia protegida o remota, no se deben publicar usuarios, contraseñas ni cadenas de conexión privadas en GitHub.

## 6. Puesta en marcha

Antes de iniciar la aplicación, comprobar que MongoDB está instalado y que el servicio está en ejecución, y que la base de datos `ad07_hoteles` contiene la colección `hotels`.

### Desde Eclipse

1. Importar el proyecto como **Existing Maven Project**.
2. Comprobar la configuración de `application.properties`.
3. Ejecutar el proyecto mediante **Run As → Spring Boot App**.
4. La API queda disponible en `http://localhost:8082`.

### Desde una terminal

Desde la carpeta del proyecto, ejecutar:

```bash
mvn clean package
mvn spring-boot:run
```

Si se utiliza Maven Wrapper en Windows, se pueden ejecutar `mvnw.cmd clean package` y `mvnw.cmd spring-boot:run`.

## 7. Endpoints REST

Todas las rutas utilizan el prefijo `/hotels` (no se utiliza `/api` en este controlador). Las respuestas se devuelven en formato JSON.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/hotels` | Lista todos los hoteles. Endpoint que ya existía en la tarea AD07_TA03 y se conserva. |
| GET | `/hotels?territory=Gipuzkoa` | Filtra los hoteles por territorio. La búsqueda no distingue mayúsculas y minúsculas. |
| GET | `/hotels/{id}` | Busca un hotel por su identificador numérico original (`id`). |
| GET | `/hotels/stats/territories` | Agrupa los hoteles por territorio y devuelve el número de registros de cada uno. |

Ejemplos completos para ejecutar en Postman:

```text
GET http://localhost:8082/hotels
GET http://localhost:8082/hotels?territory=Gipuzkoa
GET http://localhost:8082/hotels/123
GET http://localhost:8082/hotels/stats/territories
```

## 8. Comprobaciones realizadas con Postman

Durante las pruebas de la aplicación se comprobaron, entre otros, los siguientes resultados:

| Prueba | Petición | Resultado esperado/obtenido |
|---|---|---|
| Filtrar por territorio | `GET /hotels?territory=Gipuzkoa` | `200 OK`, lista de hoteles del territorio. |
| Buscar por ID existente | `GET /hotels/123` | `200 OK`, datos del hotel. |
| Estadísticas por territorio | `GET /hotels/stats/territories` | `200 OK`, recuento agrupado por territorio. |
| Buscar ID inexistente | `GET /hotels/999999` | `404 Not Found`. |
| Territorio sin coincidencias | `GET /hotels?territory=TerritorioInexistente` | `200 OK`, lista vacía. |
| Parámetro de territorio vacío | `GET /hotels?territory=` | `400 Bad Request`. |

En la importación utilizada para las pruebas, el endpoint de estadísticas devolvió 97 hoteles en Araba/Álava, 290 en Bizkaia y 377 en Gipuzkoa (764 en total).

## 9. Paquetes principales

El código Java se organiza bajo el paquete `com.ad07.tareaevaluativamongodb`:

- `controller`: contiene `HotelController`, que expone los endpoints REST.
- `model`: contiene `Hotel` y `Geometry`, que representan los documentos y su geometría.
- `repository`: contiene `HotelRepository`, utilizado para el acceso a los documentos mediante Spring Data MongoDB.

## 10. Observaciones

- No se necesita un frontend para utilizar esta API.
- La colección debe estar importada antes de realizar las consultas.
- El puerto `8082` se utiliza para mantener este proyecto separado de la API JPA/Oracle, que utiliza el puerto `8086`.
