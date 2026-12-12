INSERT INTO books (id, title, author, isbn, price, description, cover_image, is_deleted)
VALUES (5, 'Historical Fiction', 'Mixed', '978-0000000005', 25.00, NULL, NULL, false);

INSERT INTO books_categories (book_id, category_id)
VALUES (5, 1),
       (5, 2);
