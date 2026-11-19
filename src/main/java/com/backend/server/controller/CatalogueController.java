package com.backend.server.controller;

import com.backend.server.model.CatalogueItem;
import com.backend.server.repository.CatalogueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/catalogue")
public class CatalogueController {

    @Autowired
    CatalogueRepository catalogueRepo;

    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody CatalogueItem item) {
        String error = validateRequired(item);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }
        try {
            validateUniqueAbbreviation(item);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        item.setCreatedAt(System.currentTimeMillis());
        return new ResponseEntity<>(catalogueRepo.save(item), HttpStatus.CREATED);
    }

    /**
     * Mirrors the mandatory (*) fields on the Add Marble form:
     * Product Code, Stone Family, Country.
     */
    private String validateRequired(CatalogueItem item) {
        if (isBlank(item.getItemCode()))     return "Product Code is required";
        if (isBlank(item.getStoneFamily()))  return "Stone Family is required";
        if (isBlank(item.getCountry()))      return "Country is required";
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Trade Name Abbreviation feeds directly into every marble's (and its
     * slabs') generated code, so two marbles sharing one would produce
     * colliding codes — it must be unique across the whole catalogue. Blank
     * is exempt (the field is optional) and a marble is always allowed to
     * keep its own existing abbreviation when just being updated.
     */
    private void validateUniqueAbbreviation(CatalogueItem item) {
        String abbreviation = item.getAlternateTradeNameAbbreviation();
        if (isBlank(abbreviation)) return;

        boolean inUse = catalogueRepo.findByAlternateTradeNameAbbreviationIgnoreCase(abbreviation.trim())
                .stream()
                .anyMatch(existing -> !existing.getId().equals(item.getId()));
        if (inUse) {
            throw new IllegalArgumentException(
                "Trade Name Abbreviation \"" + abbreviation.trim().toUpperCase() + "\" is already used by another marble."
            );
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<CatalogueItem>> getAll() {
        return ResponseEntity.ok(catalogueRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogueItem> getById(@PathVariable String id) {
        return catalogueRepo.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody CatalogueItem item) {
        if (!catalogueRepo.existsById(id)) return ResponseEntity.notFound().build();
        String error = validateRequired(item);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }
        item.setId(id);
        try {
            validateUniqueAbbreviation(item);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
        return ResponseEntity.ok(catalogueRepo.save(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!catalogueRepo.existsById(id)) return ResponseEntity.notFound().build();
        catalogueRepo.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }

    @GetMapping("/filter")
    public ResponseEntity<List<CatalogueItem>> filter(
            @RequestParam(required = false) String stoneFamily,
            @RequestParam(required = false) String origin) {

        List<CatalogueItem> all = catalogueRepo.findAll();
        return ResponseEntity.ok(all.stream()
            .filter(i -> stoneFamily == null || stoneFamily.isBlank() || stoneFamily.equalsIgnoreCase(i.getStoneFamily()))
            .filter(i -> origin      == null || origin.isBlank()      || origin.equalsIgnoreCase(i.getCountry()))
            .toList());
    }
}
