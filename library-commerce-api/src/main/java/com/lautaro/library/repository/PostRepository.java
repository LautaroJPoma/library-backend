package com.lautaro.library.repository;

import com.lautaro.library.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface PostRepository extends JpaRepository<Post, Long> {


    Page<Post> findByActiveTrueAndFeaturedTrue(Pageable pageable);

    @Query(""" 
SELECT p FROM Post p
WHERE p.active = true
AND (:categoryId IS NULL OR p.book.category.id = :categoryId)
AND (:genreId IS NULL OR p.book.genre.id = :genreId)
""")
    Page<Post> findFiltered(Long categoryId, Long genreId, Pageable pageable);
}
