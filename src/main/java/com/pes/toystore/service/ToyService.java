package com.pes.toystore.service;

import com.pes.toystore.model.Toy;
import com.pes.toystore.repository.ToyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * ToyService – business-logic layer for toy operations.
 */
@Service
public class ToyService {

    private final ToyRepository toyRepository;

    public ToyService(ToyRepository toyRepository) {
        this.toyRepository = toyRepository;
    }

    // ── Catalogue ────────────────────────────────────────────────────────────

    public List<Toy> findAll() {
        return toyRepository.findAll();
    }

    public Optional<Toy> findById(Long id) {
        return toyRepository.findById(id);
    }

    /** Top 5 highest-rated toys – shown as "Today's Deals" on the homepage */
    public List<Toy> findDealsOfTheDay() {
        return toyRepository.findTop5ByOrderByRatingDesc();
    }



    public List<Toy> searchByName(String query) {
        return toyRepository.findByNameContainingIgnoreCase(query);
    }

    /**
     * Searches toys by name with an optional sort parameter.
     *
     * @param query the search keyword (matched case-insensitively)
     * @param sort  one of: "price_asc", "price_desc", "popularity" (default: relevance)
     * @return sorted list of matching toys
     */
    public List<Toy> searchByName(String query, String sort) {
        if (sort == null) return searchByName(query);

        return switch (sort) {
            case "price_asc"  -> toyRepository.findByNameContainingIgnoreCaseOrderByPriceAsc(query);
            case "price_desc" -> toyRepository.findByNameContainingIgnoreCaseOrderByPriceDesc(query);
            case "popularity" -> toyRepository.findByNameContainingIgnoreCaseOrderByRatingDesc(query);
            default           -> searchByName(query);
        };
    }



    /**
     * Returns all toys with optional sorting.
     *
     * @param sort one of: "price_asc", "price_desc", "popularity" (default: no sort)
     */
    public List<Toy> findAll(String sort) {
        if (sort == null) return findAll();

        return switch (sort) {
            case "price_asc"  -> toyRepository.findAllByOrderByPriceAsc();
            case "price_desc" -> toyRepository.findAllByOrderByPriceDesc();
            case "popularity" -> toyRepository.findAllByOrderByRatingDesc();
            default           -> findAll();
        };
    }
}
