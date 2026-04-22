-- Demo seed for delivery-service local development.
-- Safe to run multiple times.

INSERT INTO drivers (first_name, last_name, phone, email, license_number, hire_date, status)
VALUES
    ('Сергей', 'Водилов', '+375296789012', 'sergey.vodilov@delivery.com', 'AB1234567', '2023-02-01', 'свободен'),
    ('Дмитрий', 'Шоферов', '+375297890123', 'dmitry.shoferov@delivery.com', 'CD7654321', '2023-03-15', 'свободен')
ON CONFLICT (phone) DO NOTHING;

INSERT INTO deliveries (order_id, driver_id, status, started_at, completed_at, notes)
SELECT 1, d.id, 'delivered', CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours 30 minutes', 'Тестовая завершенная доставка'
FROM drivers d
WHERE d.phone = '+375296789012'
  AND NOT EXISTS (
      SELECT 1 FROM deliveries x WHERE x.order_id = 1
  );

INSERT INTO deliveries (order_id, driver_id, status, started_at, completed_at, notes)
SELECT 2, d.id, 'assigned', NULL, NULL, 'Тестовая назначенная доставка'
FROM drivers d
WHERE d.phone = '+375297890123'
  AND NOT EXISTS (
      SELECT 1 FROM deliveries x WHERE x.order_id = 2
  );
