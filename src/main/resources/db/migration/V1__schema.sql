CREATE TABLE productos (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    categoria VARCHAR(80) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    stock_actual INT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_producto_precio CHECK (precio > 0),
    CONSTRAINT ck_producto_stock CHECK (stock_actual >= 0),
    INDEX ix_producto_categoria (categoria)
);
CREATE TABLE promociones (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL UNIQUE,
    precio_promocional DECIMAL(12,2) NOT NULL,
    activa BOOLEAN NOT NULL,
    CONSTRAINT fk_promocion_producto FOREIGN KEY (producto_id) REFERENCES productos(id),
    CONSTRAINT ck_promocion_precio CHECK (precio_promocional > 0)
);
CREATE TABLE ordenes_promo (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    creada_en TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_orden_producto FOREIGN KEY (producto_id) REFERENCES productos(id),
    CONSTRAINT ck_orden_cantidad CHECK (cantidad > 0),
    INDEX ix_orden_producto (producto_id)
);
