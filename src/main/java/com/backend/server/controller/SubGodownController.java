package com.backend.server.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.backend.server.model.Product;
import com.backend.server.repository.ProductRepository;
import com.backend.server.service.AuditLogService;

/**
 * Bulk "Move to sub-godown" for godowns that are split into sub-godowns
 * (Kishangarh: Showroom / Main Godown / Small Godown). Changes only each
 * product's subGodown — nothing else on the record — and writes one audit-log
 * entry per product, the same as an edit through the form would.
 *
 * Keep SUB_GODOWNS in step with the frontend's src/app/model/godowns.ts.
 */
@RestController
@CrossOrigin(origins = "*")
public class SubGodownController {

    static final Map<String, List<String>> SUB_GODOWNS = Map.of(
        "kishangarh", List.of("Showroom", "Main Godown", "Small Godown")
    );

    /** Body of POST /products/sub-godown. subGodown "" clears it. */
    public record MoveRequest(List<String> ids, String subGodown) {}

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/products/sub-godown")
    public ResponseEntity<?> move(
            @RequestBody MoveRequest request,
            @RequestHeader(value = "X-Employee-Name", required = false) String performedBy) {
        if (request == null || request.ids() == null || request.ids().isEmpty()) {
            return ResponseEntity.badRequest().body("Select at least one item to move.");
        }
        String target = request.subGodown() == null ? "" : request.subGodown().trim();

        // Two separate loads, so the audit log can compare before / after.
        Map<String, Product> before = productRepository.findAllById(request.ids()).stream()
            .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Product> toSave = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        for (Product p : productRepository.findAllById(request.ids())) {
            String location = p.getGodownLocation() == null ? "" : p.getGodownLocation().trim().toLowerCase();
            List<String> allowed = SUB_GODOWNS.get(location);
            // Only into a sub-godown of the product's own godown.
            if (allowed == null || (!target.isEmpty() && !allowed.contains(target))) {
                skipped.add(p.getSlabNumber() != null && !p.getSlabNumber().isBlank() ? p.getSlabNumber() : p.getProductCode());
                continue;
            }
            p.setSubGodown(target);
            toSave.add(p);
        }

        List<Product> saved = productRepository.saveAll(toSave);
        for (Product after : saved) {
            // As in ProductService: audit logging must never fail the move itself.
            try {
                auditLogService.recordProductChange("UPDATE", before.get(after.getId()), after, performedBy);
            } catch (Exception e) {
                System.err.println("Audit logging failed: " + e.getMessage());
            }
        }
        return ResponseEntity.ok(Map.of("moved", saved.size(), "skipped", skipped));
    }
}
