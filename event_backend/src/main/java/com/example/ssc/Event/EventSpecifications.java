package com.example.ssc.Event;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EventSpecifications {

    public static Specification<Event> buildSpecs(Map<String, String> filters) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filters == null) return cb.and(predicates.toArray(new Predicate[0]));

            // ---------- FILTER BY CITY ----------
            if (filters.containsKey("city")) {
                String city = filters.get("city").trim().toLowerCase();
                predicates.add(cb.like(
                        cb.lower(root.get("stage").get("city")),
                        "%" + city + "%"
                ));
            }

            // ---------- FILTER BY COUNTRY ----------
            if (filters.containsKey("country")) {
                String country = filters.get("country").trim().toLowerCase();
                predicates.add(cb.like(
                        cb.lower(root.get("stage").get("country")),
                        "%" + country + "%"
                ));
            }

            // ---------- (FUTURE) FILTER BY CATEGORY ----------
            if (filters.containsKey("category")) {
                String category = filters.get("category").trim().toLowerCase();
                predicates.add(cb.like(
                        cb.lower(root.get("category")),
                        "%" + category + "%"
                ));
            }

            // ---------- COMBINED SEARCH: NAME OR CITY OR COUNTRY ----------
            if (filters.containsKey("q")) {
                String q = filters.get("q").trim().toLowerCase();

                Predicate nameMatch = cb.like(cb.lower(root.get("name")), "%" + q + "%");
                Predicate cityMatch = cb.like(cb.lower(root.get("stage").get("city")), "%" + q + "%");
                Predicate countryMatch = cb.like(cb.lower(root.get("stage").get("country")), "%" + q + "%");

                // match ANY
                predicates.add(cb.or(nameMatch, cityMatch, countryMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
