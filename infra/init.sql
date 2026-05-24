-- init.sql: Modelo de datos para Telemonitoreo VIH
-- Basado en el Diagrama de Clases Persistentes (Figura 3)

CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) UNIQUE NOT NULL -- PACIENTE, MEDICO, ADMIN
);

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol_id INT REFERENCES roles(id) ON DELETE RESTRICT
);

CREATE TABLE medicos (
    id SERIAL PRIMARY KEY,
    usuario_id INT UNIQUE REFERENCES usuarios(id) ON DELETE CASCADE,
    nombre_completo VARCHAR(255) NOT NULL,
    cedula_profesional VARCHAR(50) UNIQUE NOT NULL,
    especialidad VARCHAR(100)
);

CREATE TABLE pacientes (
    id SERIAL PRIMARY KEY,
    usuario_id INT UNIQUE REFERENCES usuarios(id) ON DELETE CASCADE,
    medico_id INT REFERENCES medicos(id) ON DELETE SET NULL, -- Relación agregada (Opción A)
    nombre_completo VARCHAR(255) NOT NULL,
    nss VARCHAR(50) UNIQUE NOT NULL,
    fecha_diagnostico DATE,
    estado_tratamiento VARCHAR(50)
);

CREATE TABLE expedientes_clinicos (
    id SERIAL PRIMARY KEY,
    paciente_id INT UNIQUE REFERENCES pacientes(id) ON DELETE CASCADE,
    folio VARCHAR(100) UNIQUE NOT NULL,
    grupo_sanguineo VARCHAR(10),
    habitos TEXT,
    contacto_emergencia VARCHAR(255),
    consentimiento BOOLEAN DEFAULT FALSE,
    alergias TEXT
);

CREATE TABLE tratamientos (
    id SERIAL PRIMARY KEY,
    paciente_id INT REFERENCES pacientes(id) ON DELETE CASCADE,
    tipo_medicamento VARCHAR(150) NOT NULL,
    dosis VARCHAR(100) NOT NULL,
    frecuencia VARCHAR(100) NOT NULL,
    hora_toma TIME,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE,
    indicaciones TEXT,
    efectos_secundarios TEXT
);

CREATE TABLE tomas_medicamentos (
    id SERIAL PRIMARY KEY,
    tratamiento_id INT REFERENCES tratamientos(id) ON DELETE CASCADE,
    fecha_hora_toma TIMESTAMP NOT NULL,
    tomado BOOLEAN DEFAULT FALSE,
    sincronizado BOOLEAN DEFAULT TRUE -- Usado para operaciones Edge
);

CREATE TABLE exploraciones_fisicas (
    id SERIAL PRIMARY KEY,
    paciente_id INT REFERENCES pacientes(id) ON DELETE CASCADE,
    fecha TIMESTAMP NOT NULL,
    peso DECIMAL(5,2),
    talla DECIMAL(5,2),
    presion_arterial VARCHAR(20),
    frecuencia_cardiaca INT,
    temperatura DECIMAL(4,2),
    sincronizado BOOLEAN DEFAULT TRUE
);

CREATE TABLE registros_laboratorios (
    id SERIAL PRIMARY KEY,
    paciente_id INT REFERENCES pacientes(id) ON DELETE CASCADE,
    fecha TIMESTAMP NOT NULL,
    tipo_examen VARCHAR(100) NOT NULL, -- ej. CARGA_VIRAL
    resultados_texto TEXT,
    observaciones TEXT
);

CREATE TABLE alertas_riesgo (
    id SERIAL PRIMARY KEY,
    paciente_id INT REFERENCES pacientes(id) ON DELETE CASCADE,
    tipo_alerta VARCHAR(100) NOT NULL,
    nivel_riesgo VARCHAR(50) NOT NULL,
    fecha_generacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leida BOOLEAN DEFAULT FALSE,
    mensaje TEXT NOT NULL
);

-- 1. Insertar roles por defecto
INSERT INTO roles (nombre) VALUES ('ADMIN'), ('MEDICO'), ('PACIENTE');

-- 2. Insertar usuarios (El password_hash es 'password123' encriptado con BCrypt)
-- Hash: $2a$10$w8.1Uu1A3k98yX4OQ8O3Q.r75N6mUvR1qUu0z1eY7hI.tYmN9/Oti
INSERT INTO usuarios (username, password_hash, rol_id) VALUES 
('admin', '$2a$10$w8.1Uu1A3k98yX4OQ8O3Q.r75N6mUvR1qUu0z1eY7hI.tYmN9/Oti', (SELECT id FROM roles WHERE nombre = 'ADMIN')),
('medico1', '$2a$10$w8.1Uu1A3k98yX4OQ8O3Q.r75N6mUvR1qUu0z1eY7hI.tYmN9/Oti', (SELECT id FROM roles WHERE nombre = 'MEDICO')),
('paciente1', '$2a$10$w8.1Uu1A3k98yX4OQ8O3Q.r75N6mUvR1qUu0z1eY7hI.tYmN9/Oti', (SELECT id FROM roles WHERE nombre = 'PACIENTE'));

-- 3. Insertar perfil del médico
INSERT INTO medicos (usuario_id, nombre_completo, cedula_profesional, especialidad) VALUES
((SELECT id FROM usuarios WHERE username = 'medico1'), 'Dr. Juan Pérez', 'CED-12345', 'Infectología');

-- 4. Insertar perfil del paciente (asignado al médico anterior)
INSERT INTO pacientes (usuario_id, medico_id, nombre_completo, nss, fecha_diagnostico, estado_tratamiento) VALUES
((SELECT id FROM usuarios WHERE username = 'paciente1'), (SELECT id FROM medicos WHERE cedula_profesional = 'CED-12345'), 'Carlos Gómez', 'NSS-987654321', '2024-01-15', 'ACTIVO');
