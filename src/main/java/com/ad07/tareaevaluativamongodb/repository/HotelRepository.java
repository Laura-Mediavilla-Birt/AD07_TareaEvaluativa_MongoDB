package com.ad07.tareaevaluativamongodb.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ad07.tareaevaluativamongodb.model.Hotel;

public interface HotelRepository extends MongoRepository<Hotel, String> {

}