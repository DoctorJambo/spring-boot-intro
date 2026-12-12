INSERT INTO books (id, title, author, isbn, price, description, cover_image, is_deleted)
VALUES (4, 'Deleted History Book', 'Ghost', '978-0000000004', 10.00, NULL, NULL, true);

INSERT INTO books_categories (book_id, category_id)
VALUES (4, 1);
