INSERT INTO address (id, creation, content, author)
SELECT 1, CURRENT_TIMESTAMP(), '1 place de la Mairie, Paris', 'author 1'
    WHERE NOT EXISTS (SELECT 1 FROM address WHERE id = 1);

INSERT INTO address (id, creation, content, author)
SELECT 2, CURRENT_TIMESTAMP(), '1 place de la Comedie, Montpellier', 'author 2'
    WHERE NOT EXISTS (SELECT 1 FROM address WHERE id = 2);

INSERT INTO address (id, creation, content, author)
SELECT 3, CURRENT_TIMESTAMP(), '1 place Bellecour, Lyon', 'author 3'
    WHERE NOT EXISTS (SELECT 1 FROM address WHERE id = 3);
