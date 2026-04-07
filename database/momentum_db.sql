-- Momentum: Sistema Modular de Productividad y Gestión Personal
-- Base de datos MySQL
-- Universidad CENFOTEC - Diseño y Construcción de Componentes

CREATE DATABASE IF NOT EXISTS momentum_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE momentum_db;

-- Tabla de Tareas (Componente de Tareas)

CREATE TABLE IF NOT EXISTS tasks (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200)                        NOT NULL,
    description TEXT,
    priority    ENUM('ALTA','MEDIA','BAJA')          NOT NULL DEFAULT 'MEDIA',
    category    VARCHAR(100),
    due_date    DATE,
    completed   BOOLEAN                             NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP                           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tasks_completed (completed),
    INDEX idx_tasks_priority  (priority),
    INDEX idx_tasks_due_date  (due_date)
) ENGINE=InnoDB;

-- Tabla de Hábitos (Componente de Hábitos)

CREATE TABLE IF NOT EXISTS habits (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200)  NOT NULL,
    description TEXT,
    active      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_habits_active (active)
) ENGINE=InnoDB;

-- Registro diario de cumplimiento de hábitos

CREATE TABLE IF NOT EXISTS habit_logs (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    habit_id  INT     NOT NULL,
    log_date  DATE    NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uq_habit_date (habit_id, log_date),
    FOREIGN KEY (habit_id) REFERENCES habits(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabla de Sesiones de Enfoque (Componente de Enfoque)

CREATE TABLE IF NOT EXISTS focus_sessions (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    duration_minutes INT          NOT NULL,
    start_time       TIMESTAMP    NULL,
    end_time         TIMESTAMP    NULL,
    completed        BOOLEAN      NOT NULL DEFAULT FALSE,
    notes            VARCHAR(500),
    session_date     DATE         NOT NULL DEFAULT (CURDATE()),
    INDEX idx_focus_date      (session_date),
    INDEX idx_focus_completed (completed)
) ENGINE=InnoDB;

-- Datos de ejemplo

INSERT INTO tasks (title, description, priority, category, due_date, completed) VALUES
('Estudiar para el examen de componentes', 'Repasar MVC y patrones de diseño', 'ALTA', 'Universidad', DATE_ADD(CURDATE(), INTERVAL 3 DAY), FALSE),
('Hacer ejercicio', 'Cardio 30 minutos', 'MEDIA', 'Salud', CURDATE(), FALSE),
('Leer capítulo 5 del libro', 'Software Architecture in Practice', 'BAJA', 'Lectura', DATE_ADD(CURDATE(), INTERVAL 7 DAY), FALSE);

INSERT INTO habits (name, description, active) VALUES
('Ejercicio diario', 'Al menos 30 minutos de actividad física', TRUE),
('Leer 20 minutos', 'Lectura educativa o de entretenimiento', TRUE),
('Meditar', '10 minutos de meditación matutina', TRUE);
