INSERT INTO productos (id,nombre,categoria,precio,stock_actual,version) VALUES
(1,'Yerba mate 1 kg','Infusiones',4200,30,0),
(2,'Arroz largo fino 1 kg','Almacén',1800,45,0),
(3,'Aceite girasol 900 ml','Almacén',2900,18,0),
(4,'Café molido 250 g','Infusiones',5400,12,0);
INSERT INTO promociones (producto_id,precio_promocional,activa) VALUES
(1,3600,TRUE),(2,1500,TRUE),(4,4900,FALSE);
