package com.chitra.guvava.handsonProject.repository;

import com.chitra.guvava.handsonProject.entities.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {

}
