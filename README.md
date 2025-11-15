# Proyecto Gasolineras - Plataforma de Análisis de Estaciones de Servicio

![Banner](https://cdn-icons-png.flaticon.com/512/1156/1156984.png)

---

## Descripción

Este proyecto implementa un sistema para gestionar y analizar datos de estaciones de servicio terrestres y marítimas en España.  
Los datos se obtienen de fuentes oficiales públicas, integrándose información de empresas, ubicaciones y precios de combustibles.

---

## Funcionalidades

- Ingesta automática de datos desde:
  - API REST del Ministerio (estaciones terrestres).
  - Fichero Excel oficial (estaciones marítimas).
- Base de datos PostgreSQL con esquema relacional normalizado.
- Consultas SQL para:
  - Empresas con más estaciones terrestres y marítimas.
  - Estaciones con precios más bajos y más altos según combustible.
  - Filtrado práctico por ubicación.

---

## Arquitectura y Tecnología

- Lenguaje: Java 17  
- Base de Datos: PostgreSQL 16 (usada con Docker o local)  
- Librerías: Gson, Apache POI, JDBC  
- IDE y gestión de proyecto: IntelliJ IDEA  

---

## Esquema Relacional y Relaciones

                     +---------------------+
                     |      empresa        |
                     |---------------------|
                     | PK id               |
                     | UNIQUE nombre       |
                     +----------+----------+
                                |
                                | 1
                                | 
                                | N
                     +----------v----------+
                     |      estacion       |
                     |---------------------|
                     | PK id               |
                     | tipo                |
                     | direccion           |
                     | codigo_postal       |
                     | localidad           |
                     | margen              |
                     | latitud             |
                     | longitud            |
                     | horario             |
                     | FK id_empresa       |
                     | FK id_municipio     |
                     +----------+----------+
                                |
                                | 1
                                |
                                | N
                     +----------v----------+
                     |       precio        |
                     |---------------------|
                     | PK id               |
                     | FK id_estacion      |
                     | combustible         |
                     | precio              |
                     +---------------------+

                     +---------------------+
                     |      municipio      |
                     |---------------------|
                     | PK id               |
                     | nombre              |
                     | FK id_provincia     |
                     +----------+----------+
                                |
                                | 1
                                |
                                | N
                     +----------v----------+
                     |      provincia      |
                     |---------------------|
                     | PK id               |
                     | nombre              |
                     +---------------------+


---

## Cómo ejecutar

1. Levanta PostgreSQL (Docker o local).  
2. Abre este proyecto en IntelliJ IDEA.  
3. Ejecuta `CargaDatos` para descargar y cargar datos automáticamente.  
4. Ejecuta `Consultas` para ver resultados.

---

## Resultados destacables

| Consulta                                    | Resultado                              |
|---------------------------------------------|--------------------------------------|
| Empresa con más estaciones terrestres      | REPSOL (2,729 estaciones)             |
| Empresa con más estaciones marítimas       | MARITIMA (138 estaciones)             |
| Gasolina 95 E5 más barata en Madrid        | BALLENOIL (Getafe), 1.309 €/L         |
| Gasóleo A más barato por localidad en Albacete | (Sin resultados exactos)             |
| Gasolina 95 E5 más cara en estación marítima| Alicante, 1.45 €/L                    |

---

## Notas finales

- Algunas consultas con filtros estrictos en provincia o municipio pueden no devolver resultados por cómo se obtienen los datos originales.  
- Se recomienda el uso práctico de filtros por localidad (campo textual).  
- El proyecto está documentado y estructurado para facilitar ampliación o integración de nuevas fuentes.

---