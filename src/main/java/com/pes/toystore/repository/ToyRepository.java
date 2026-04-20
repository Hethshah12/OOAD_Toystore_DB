package com.pes.toystore.repository;

import com.pes.toystore.model.Toy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ToyRepository – data-access layer for the Toy entity.
 */
@Repository
public interface ToyRepository extends JpaRepository<Toy, Long> {

    /** Top 5 highest-rated toys – used for "Deals of the Day" */
    List<Toy> findTop5ByOrderByRatingDesc();

    /** Name-based search (case-insensitive LIKE) */
    List<Toy> findByNameContainingIgnoreCase(String name);

    /** Search + sort by price ascending */
    List<Toy> findByNameContainingIgnoreCaseOrderByPriceAsc(String name);

    /** Search + sort by price descending */
    List<Toy> findByNameContainingIgnoreCaseOrderByPriceDesc(String name);

    /** Search + sort by rating descending (popularity) */
    List<Toy> findByNameContainingIgnoreCaseOrderByRatingDesc(String name);

    /** All toys sorted by price ascending */
    List<Toy> findAllByOrderByPriceAsc();

    /** All toys sorted by price descending */
    List<Toy> findAllByOrderByPriceDesc();

    /** All toys sorted by rating descending (popularity) */
    List<Toy> findAllByOrderByRatingDesc();
}
