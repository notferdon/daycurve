DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS subproject;
DROP TABLE IF EXISTS project_capacity;
DROP TABLE IF EXISTS project;
DROP TABLE IF EXISTS competency;
DROP TABLE IF EXISTS app_user;

CREATE TABLE competency (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE project (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date   DATE NOT NULL,
    CONSTRAINT project_window CHECK (end_date >= start_date)
);

CREATE TABLE project_capacity (
    project_id    INT NOT NULL,
    competency_id INT NOT NULL,
    hours_per_day DECIMAL(6, 2) NOT NULL,
    PRIMARY KEY (project_id, competency_id),
    CONSTRAINT capacity_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE RESTRICT,
    CONSTRAINT capacity_competency FOREIGN KEY (competency_id) REFERENCES competency (id) ON DELETE RESTRICT,
    CONSTRAINT capacity_positive CHECK (hours_per_day > 0)
);

CREATE TABLE subproject (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    name       VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date   DATE NOT NULL,
    CONSTRAINT subproject_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE RESTRICT,
    CONSTRAINT subproject_window CHECK (end_date >= start_date)
);

CREATE TABLE task (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    subproject_id   INT NOT NULL,
    competency_id   INT NOT NULL,
    name            VARCHAR(100) NOT NULL,
    estimated_hours DECIMAL(8, 2) NOT NULL,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    CONSTRAINT task_subproject FOREIGN KEY (subproject_id) REFERENCES subproject (id) ON DELETE RESTRICT,
    CONSTRAINT task_competency FOREIGN KEY (competency_id) REFERENCES competency (id) ON DELETE RESTRICT,
    CONSTRAINT task_hours_positive CHECK (estimated_hours > 0),
    CONSTRAINT task_window CHECK (end_date >= start_date)
);

CREATE TABLE app_user (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(60) NOT NULL,
    role          VARCHAR(10) NOT NULL,
    CONSTRAINT user_role CHECK (role IN ('EDITOR', 'VIEWER'))
);
