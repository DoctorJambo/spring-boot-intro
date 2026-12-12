INSERT INTO categories (id, name, description, is_deleted)
VALUES (1, 'History', 'History books', false),
       (2, 'Fiction', 'Fiction books', false),
       (3, 'Science', 'Category without books', false);

INSERT INTO books (id, title, author, isbn, price, description, cover_image, is_deleted)
VALUES (1, 'History of Ukraine', 'Tobby', '978-0000000001', 45.99, NULL, NULL, false),
       (2, 'World History', 'Anna', '978-0000000002', 30.50, NULL, NULL, false),
       (3, 'Dune', 'Frank Herbert', '978-0000000003', 20.00, NULL, NULL, false);

INSERT INTO books_categories (book_id, category_id)
VALUES (1, 1),
       (2, 1),
       (3, 2);
