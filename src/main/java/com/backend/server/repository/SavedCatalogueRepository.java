package com.backend.server.repository;

import com.backend.server.model.SavedCatalogue;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavedCatalogueRepository extends MongoRepository<SavedCatalogue, String> {
}
