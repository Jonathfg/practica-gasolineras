-- Tabla empresa
CREATE TABLE IF NOT EXISTS empresa (
                                       id SERIAL PRIMARY KEY,
                                       nombre VARCHAR(255) UNIQUE NOT NULL
    );

-- Tabla provincia
CREATE TABLE IF NOT EXISTS provincia (
                                         id INTEGER PRIMARY KEY,
                                         nombre VARCHAR(255) NOT NULL
    );

-- Tabla municipio
CREATE TABLE IF NOT EXISTS municipio (
                                         id INTEGER PRIMARY KEY,
                                         nombre VARCHAR(255) NOT NULL,
    id_provincia INTEGER REFERENCES provincia(id)
    );

-- Tabla estacion
CREATE TABLE IF NOT EXISTS estacion (
                                        id INTEGER PRIMARY KEY,
                                        tipo VARCHAR(20) NOT NULL,
    direccion TEXT,
    codigo_postal VARCHAR(10),
    localidad VARCHAR(255),
    margen VARCHAR(50),
    latitud DOUBLE PRECISION,
    longitud DOUBLE PRECISION,
    horario TEXT,
    id_empresa INTEGER REFERENCES empresa(id),
    id_municipio INTEGER REFERENCES municipio(id)
    );

-- Tabla precio
CREATE TABLE IF NOT EXISTS precio (
                                      id SERIAL PRIMARY KEY,
                                      id_estacion INTEGER REFERENCES estacion(id),
    combustible VARCHAR(255) NOT NULL,
    precio DOUBLE PRECISION NOT NULL
    );