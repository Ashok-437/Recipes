package com.data.RecipeCollection.controller;


import com.data.RecipeCollection.dtos.RecipeDTO;
import com.data.RecipeCollection.entity.Recipe;
import com.data.RecipeCollection.service.RecipeService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/recipes")
@AllArgsConstructor
public class RecipeController {


    private final RecipeService service;

    // GET /api/recipes?page=1&limit=10  -> sorted by rating desc
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        if (page < 1) page = 1;
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Recipe> p = service.getAll(pageable);
        Map<String, Object> resp = new HashMap<>();
        resp.put("page", page);
        resp.put("limit", limit);
        resp.put("total", p.getTotalElements());
        resp.put("data", p.getContent().stream().map(service::toDto).toList());
        return ResponseEntity.ok(resp);
    }

    // GET /api/recipes/search?calories=<=400&title=pie&rating=>=4.5
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String rating,
            @RequestParam(required = false, name = "total_time") String totalTime,
            @RequestParam(required = false) String calories) {

        // parse operator/value strings
        var ratingParsed = parseOpValueDouble(rating);
        var totalParsed = parseOpValueInt(totalTime);
        var calParsed = parseOpValueInt(calories);

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"));

        List<RecipeDTO> result = service.search(
                pageable,
                title,
                cuisine,
                ratingParsed.operator, ratingParsed.value,
                totalParsed.operator, totalParsed.value,
                calParsed.operator, calParsed.value
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("data", result);
        return ResponseEntity.ok(resp);
    }

    record ParsedDouble(String operator, Double value) {}
    record ParsedInt(String operator, Integer value) {}

    private ParsedDouble parseOpValueDouble(String input) {
        if (input == null || input.isBlank()) return new ParsedDouble(null, null);
        Pattern p = Pattern.compile("^(<=|>=|<|>|=)?\\s*(\\d+(\\.\\d+)?)$");
        Matcher m = p.matcher(input.trim());
        if (m.find()) {
            String op = m.group(1) == null ? "=" : m.group(1);
            Double val = Double.valueOf(m.group(2));
            return new ParsedDouble(op, val);
        }
        return new ParsedDouble(null, null);
    }

    private ParsedInt parseOpValueInt(String input) {
        if (input == null || input.isBlank()) return new ParsedInt(null, null);
        Pattern p = Pattern.compile("^(<=|>=|<|>|=)?\\s*(\\d+)$");
        Matcher m = p.matcher(input.trim());
        if (m.find()) {
            String op = m.group(1) == null ? "=" : m.group(1);
            Integer val = Integer.valueOf(m.group(2));
            return new ParsedInt(op, val);
        }
        return new ParsedInt(null, null);
    }
}

