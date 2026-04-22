INSERT INTO drivers (first_name, last_name, phone, email, license_number, hire_date, status)
VALUES ('Сергей', 'Водилов', '+375296789012', 'sergey.vodilov@delivery.com', 'AB1234567', '2023-02-01', 'свободен'),
       ('Дмитрий', 'Шоферов', '+375297890123', 'dmitry.shoferov@delivery.com', 'CD7654321', '2023-03-15', 'свободен'),
       ('Андрей', 'Петров', '+375298901234', 'andrey.petrov@delivery.com', 'EF9876543', '2023-04-10',
        'свободен') ON CONFLICT (phone) DO NOTHING;

