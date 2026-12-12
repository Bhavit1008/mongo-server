package com.backend.server.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Slim product list for the main dashboard.
 *
 * The dashboard only shows counts, sqft totals and status charts, but used to
 * download /getAllProducts — every field of every product (photo URLs, the
 * pieces grid, costs, descriptions …), about 3 MB. This returns just the
 * handful of fields the dashboard reads, with each slab's pieces grid
 * pre-summed into piecesCount / piecesSqft, so MongoDB reads, the server
 * serialises and the browser parses roughly 16x less.
 */
@RestController
@CrossOrigin(origins = "*")
public class DashboardController {

    /** Plain fields copied through as-is (skipped when null / empty). */
    private static final String[] FIELDS = {
        "category", "productCode", "godownLocation", "subGodown", "productQuality", "status",
        "quantity", "gridQuantity", "size", "soldDate", "partyName", "sellingCost",
        "catalogueItemId", "createdAt",
    };

    @Autowired
    private MongoTemplate mongoTemplate;

    @GetMapping("/dashboard-products")
    public List<Map<String, Object>> dashboardProducts() {
        Query query = new Query();
        for (String f : FIELDS) query.fields().include(f);
        // Only the two area values of each piece — not the whole grid row.
        query.fields().include("pieces.totalArea").include("pieces.recheckedTotalArea");

        List<Document> docs = mongoTemplate.find(query, Document.class, "Product");
        List<Map<String, Object>> out = new ArrayList<>(docs.size());
        for (Document d : docs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", String.valueOf(d.get("_id")));
            for (String f : FIELDS) {
                Object v = d.get(f);
                if (v != null && !"".equals(v)) row.put(f, v);
            }

            Object pieces = d.get("pieces");
            if (pieces instanceof List<?> list && !list.isEmpty()) {
                double sqft = 0;
                for (Object o : list) {
                    if (!(o instanceof Document pc)) continue;
                    // Same rule as Slab Inventory: the rechecked area when there is one, else the measured area.
                    double rechecked = num(pc.get("recheckedTotalArea"));
                    sqft += rechecked != 0 ? rechecked : num(pc.get("totalArea"));
                }
                row.put("piecesCount", list.size());
                row.put("piecesSqft", sqft);
            }
            out.add(row);
        }
        return out;
    }

    private static double num(Object o) {
        return o instanceof Number n ? n.doubleValue() : 0;
    }
}
