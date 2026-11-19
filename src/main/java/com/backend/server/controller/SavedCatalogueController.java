package com.backend.server.controller;

import com.backend.server.model.SavedCatalogue;
import com.backend.server.repository.SavedCatalogueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/saved-catalogues")
public class SavedCatalogueController {

    @Autowired
    SavedCatalogueRepository repo;

    /** Upsert: an id present in the body updates that catalogue, a blank one creates a new one. */
    @PostMapping("/add")
    public ResponseEntity<SavedCatalogue> add(@RequestBody SavedCatalogue catalogue) {
        long now = System.currentTimeMillis();
        boolean isNew = catalogue.getId() == null || catalogue.getId().isBlank();
        if (isNew) {
            catalogue.setId(null);
            catalogue.setCreatedAt(now);
        }
        catalogue.setUpdatedAt(now);
        SavedCatalogue saved = repo.save(catalogue);
        return new ResponseEntity<>(saved, isNew ? HttpStatus.CREATED : HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseEntity<List<SavedCatalogue>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavedCatalogue> getById(@PathVariable String id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }
}
