-- Таблица истории изменений доставки
CREATE TABLE IF NOT EXISTS delivery_history (
                                                id BIGSERIAL PRIMARY KEY,
                                                delivery_id BIGINT NOT NULL REFERENCES deliveries(id) ON DELETE CASCADE,
    old_status VARCHAR(20),
    new_status VARCHAR(20),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT
    );

CREATE INDEX IF NOT EXISTS idx_delivery_history_delivery_id ON delivery_history(delivery_id);
CREATE INDEX IF NOT EXISTS idx_delivery_history_changed_at ON delivery_history(changed_at);

-- Функция для обновления updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

-- Функция для логирования изменений статуса доставки
CREATE OR REPLACE FUNCTION log_delivery_status_change()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.status IS DISTINCT FROM NEW.status THEN
        INSERT INTO delivery_history (delivery_id, old_status, new_status, notes)
        VALUES (NEW.id, OLD.status, NEW.status, NEW.notes);
END IF;
RETURN NEW;
END;
$$ language 'plpgsql';

-- Триггеры
DROP TRIGGER IF EXISTS update_drivers_updated_at ON drivers;
CREATE TRIGGER update_drivers_updated_at BEFORE UPDATE ON drivers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_deliveries_updated_at ON deliveries;
CREATE TRIGGER update_deliveries_updated_at BEFORE UPDATE ON deliveries
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS delivery_status_change_trigger ON deliveries;
CREATE TRIGGER delivery_status_change_trigger
    AFTER UPDATE OF status ON deliveries
    FOR EACH ROW
    EXECUTE FUNCTION log_delivery_status_change();