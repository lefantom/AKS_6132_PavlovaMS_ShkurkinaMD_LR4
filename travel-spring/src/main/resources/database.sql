
-- Пользователи
CREATE TABLE users (
                       id SERIAL PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       email VARCHAR(150) NOT NULL
);

-- Поездки пользователей
CREATE TABLE trips (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(150) NOT NULL,
                       country VARCHAR(100),
                       city VARCHAR(100),
                       user_id INTEGER NOT NULL,
                       CONSTRAINT fk_user
                           FOREIGN KEY (user_id)
                               REFERENCES users(id)
                               ON DELETE CASCADE
);

-- Воспоминания о поездках
CREATE TABLE memories (
                          id SERIAL PRIMARY KEY,
                          title VARCHAR(200) NOT NULL,
                          description TEXT,
                          latitude NUMERIC(9, 6),
                          longitude NUMERIC(9, 6),
                          rating INTEGER,
                          hashtags VARCHAR(255),
                          trip_id INTEGER NOT NULL,
                          CONSTRAINT fk_trip
                              FOREIGN KEY (trip_id)
                                  REFERENCES trips(id)
                                  ON DELETE CASCADE
);

-- Тестовый пользователь
INSERT INTO users (username, email)
VALUES ('maria', 'maria@example.com');

-- Тестовая поездка
INSERT INTO trips (name, country, city, user_id)
VALUES ('Поездка в Париж', 'Франция', 'Париж', 1);

-- Тестовые воспоминания
INSERT INTO memories
(title, description, latitude, longitude, rating, hashtags, trip_id)
VALUES
    ('Завтрак в кофейне', 'Круассаны и кофе',
     48.8566, 2.3522, 5, 'еда,кофейня', 1),

    ('Прогулка у Эйфелевой башни', 'Красивый вид',
     48.8584, 2.2945, 5,
     'достопримечательности,прогулка', 1);

CREATE TABLE IF NOT EXISTS audit_log (
                                         id BIGSERIAL PRIMARY KEY,
                                         operation VARCHAR(20) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id INTEGER NOT NULL,
    old_values TEXT,
    new_values TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
                             );
