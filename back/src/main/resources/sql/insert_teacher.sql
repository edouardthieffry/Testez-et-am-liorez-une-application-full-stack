INSERT INTO teachers (last_name, first_name)
SELECT 'Doe', 'Jane'
WHERE NOT EXISTS (
    SELECT 1 FROM teachers WHERE last_name = 'Doe' AND first_name = 'Jane'
);

INSERT INTO teachers (last_name, first_name)
SELECT 'Smith', 'John'
WHERE NOT EXISTS (
    SELECT 1 FROM teachers WHERE last_name = 'Smith' AND first_name = 'John'
);

INSERT INTO teachers (last_name, first_name)
SELECT 'Martin', 'Sophie'
WHERE NOT EXISTS (
    SELECT 1 FROM teachers WHERE last_name = 'Martin' AND first_name = 'Sophie'
);
