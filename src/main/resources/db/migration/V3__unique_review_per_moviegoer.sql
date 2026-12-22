-- V3: one review per moviegoer (by email) per movie
ALTER TABLE reviews
    ADD CONSTRAINT uq_reviews_movie_email UNIQUE (movie_id, author_email);
