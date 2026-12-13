

-- NO TOCAR --

DROP DATABASE IF EXISTS concesionaria;
CREATE DATABASE concesionaria CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE concesionaria;


CREATE TABLE tipo_vehiculo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_vehiculo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_vehiculo_descripcion UNIQUE (descripcion)
);


CREATE TABLE sucursal (
    codigo_sucursal  VARCHAR(10)   NOT NULL,
    nombre           VARCHAR(100)  NOT NULL,
    direccion        VARCHAR(150)  NOT NULL,
    telefono         VARCHAR(9)    NOT NULL,
    CONSTRAINT pk_sucursal PRIMARY KEY (codigo_sucursal),
    CONSTRAINT ck_sucursal_codigo CHECK (codigo_sucursal REGEXP '^SUC-[0-9]{2}$'),
    CONSTRAINT ck_sucursal_nombre CHECK (TRIM(nombre) <> ''),
    CONSTRAINT ck_sucursal_direccion CHECK (TRIM(direccion) <> ''),
    CONSTRAINT ck_sucursal_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);


CREATE TABLE vehiculo (
    id                       INT           NOT NULL AUTO_INCREMENT,
    id_tipo                  INT           NOT NULL,
    codigo_sucursal          VARCHAR(10)   NOT NULL,
    patente                  VARCHAR(7)    NOT NULL,
    marca                    VARCHAR(30)   NOT NULL,
    modelo                   VARCHAR(50)   NOT NULL,
    anio_fabricacion         INT           NOT NULL,
    precio_base              INT           NOT NULL,
    estado                   VARCHAR(20)   NOT NULL DEFAULT 'Disponible',
    garantia_extendida       INT           NULL,
    tipo_motor               VARCHAR(20)   NULL,
    incluye_seguro           BOOLEAN       NULL,
    kilometraje              INT           NULL,
    certificado_unico_dueno  BOOLEAN       NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id),
    CONSTRAINT uq_vehiculo_patente UNIQUE (patente),
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo (id_tipo),
    CONSTRAINT fk_vehiculo_sucursal FOREIGN KEY (codigo_sucursal) REFERENCES sucursal (codigo_sucursal),
    CONSTRAINT ck_vehiculo_patente CHECK (patente REGEXP '^[A-Z]{4}-[0-9]{2}$'),
    CONSTRAINT ck_vehiculo_marca CHECK (marca IN ('Toyota', 'Hyundai', 'Kia', 'Mazda', 'Chevrolet', 'Suzuki')),
    CONSTRAINT ck_vehiculo_modelo CHECK (TRIM(modelo) <> ''),
    CONSTRAINT ck_vehiculo_anio CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
    CONSTRAINT ck_vehiculo_precio_base CHECK (precio_base BETWEEN 1000000 AND 10000000),
    CONSTRAINT ck_vehiculo_estado CHECK (estado IN ('Disponible', 'Reservado', 'Entregado')),
    CONSTRAINT ck_vehiculo_garantia CHECK (garantia_extendida IS NULL OR garantia_extendida BETWEEN 1 AND 5),
    CONSTRAINT ck_vehiculo_motor CHECK (tipo_motor IS NULL OR tipo_motor IN ('Gasolina', 'Híbrido', 'Eléctrico')),
    CONSTRAINT ck_vehiculo_kilometraje CHECK (kilometraje IS NULL OR kilometraje BETWEEN 100 AND 100000)
);


INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (1, 'VehiculoNuevo');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (2, 'VehiculoUsado');

INSERT INTO sucursal (codigo_sucursal, nombre, direccion, telefono) VALUES
('SUC-01', 'Casa Matriz', 'Av. Vicuña Mackenna 4860, Macul', '223540100'),
('SUC-02', 'Sucursal Norte', 'Av. Américo Vespucio 1501, Huechuraba', '223540200'),
('SUC-03', 'Sucursal Sur', 'Gran Avenida 7890, La Cisterna', '223540300');