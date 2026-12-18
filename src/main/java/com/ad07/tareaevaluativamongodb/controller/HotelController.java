package com.ad07.tareaevaluativamongodb.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ad07.tareaevaluativamongodb.model.Hotel;

@RestController
@RequestMapping("/hotels")
public class HotelController {

    private final MongoTemplate mongoTemplate;

    public HotelController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // 1. Obtener todos los hoteles
    // También permite filtrar por territorio mediante un parámetro.
    @GetMapping
    public ResponseEntity<List<Hotel>> listarHoteles() {

        List<Hotel> hoteles = mongoTemplate.findAll(Hotel.class);

        return ResponseEntity.ok(hoteles);
    }

    // 2. Buscar hoteles por territorio
    // Ejemplo: /hotels?territory=Gipuzkoa
    @GetMapping(params = "territory")
    public ResponseEntity<?> buscarPorTerritorio(
            @RequestParam String territory) {

        if (territory == null || territory.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El territorio no puede estar vacío"));
        }

        Query query = new Query(
                Criteria.where("properties.territory")
                        .regex("^" + Pattern.quote(territory.trim()) + "$", "i")
        );

        List<Hotel> hoteles = mongoTemplate.find(query, Hotel.class);

        return ResponseEntity.ok(hoteles);
    }

    // 3. Buscar un hotel por su identificador
    // Ejemplo: /hotels/123
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        Query query = new Query(Criteria.where("id").is(id));

        Hotel hotel = mongoTemplate.findOne(query, Hotel.class);

        if (hotel == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(hotel);
    }

    // 4. Obtener el número de hoteles por territorio
    // Ejemplo: /hotels/stats/territories
    @GetMapping("/stats/territories")
    public ResponseEntity<List<Map<String, Object>>> contarPorTerritorio() {

        Aggregation aggregation = Aggregation.newAggregation(

                Aggregation.match(
                        Criteria.where("properties.territory")
                                .exists(true)
                                .ne(null)
                ),

                Aggregation.group("properties.territory")
                        .count()
                        .as("total"),

                Aggregation.sort(Sort.Direction.ASC, "_id")
        );

        List<Document> resultados = mongoTemplate.aggregate(
                aggregation,
                "hotels",
                Document.class
        ).getMappedResults();

        List<Map<String, Object>> estadisticas = new ArrayList<>();

        for (Document resultado : resultados) {

            Map<String, Object> dato = new LinkedHashMap<>();

            dato.put("territory", resultado.get("_id"));
            dato.put("total", resultado.get("total"));

            estadisticas.add(dato);
        }

        return ResponseEntity.ok(estadisticas);
    }
}