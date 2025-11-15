DROP TABLE IF EXISTS precio CASCADE;
DROP TABLE IF EXISTS estacion CASCADE;
DROP TABLE IF EXISTS municipio CASCADE;
DROP TABLE IF EXISTS provincia CASCADE;
DROP TABLE IF EXISTS empresa CASCADE;

CREATE TABLE empresa (
                         id SERIAL PRIMARY KEY,
                         nombre VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE provincia (
                           id INTEGER PRIMARY KEY,
                           nombre VARCHAR(255) NOT NULL
);

CREATE TABLE municipio (
                           id INTEGER PRIMARY KEY,
                           nombre VARCHAR(255) NOT NULL,
                           id_provincia INTEGER NOT NULL,
                           FOREIGN KEY (id_provincia) REFERENCES provincia(id) ON DELETE CASCADE
);

CREATE TABLE estacion (
                          id INTEGER PRIMARY KEY,
                          tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('TERRESTRE', 'MARITIMA')),
                          direccion TEXT,
                          codigo_postal VARCHAR(10),
                          localidad VARCHAR(255),
                          margen VARCHAR(50),
                          latitud DOUBLE PRECISION,
                          longitud DOUBLE PRECISION,
                          horario TEXT,
                          id_empresa INTEGER NOT NULL,
                          id_municipio INTEGER NOT NULL,
                          FOREIGN KEY (id_empresa) REFERENCES empresa(id) ON DELETE CASCADE,
                          FOREIGN KEY (id_municipio) REFERENCES municipio(id) ON DELETE CASCADE
);

CREATE TABLE precio (
                        id SERIAL PRIMARY KEY,
                        id_estacion INTEGER NOT NULL,
                        combustible VARCHAR(255) NOT NULL,
                        precio DOUBLE PRECISION NOT NULL CHECK (precio >= 0),
                        FOREIGN KEY (id_estacion) REFERENCES estacion(id) ON DELETE CASCADE
);
