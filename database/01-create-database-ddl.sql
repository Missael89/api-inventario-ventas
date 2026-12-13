CREATE DATABASE IF NOT EXISTS inventario_ventas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'inventario'@'%' IDENTIFIED BY 'inventario_dev';
GRANT ALL PRIVILEGES ON inventario_ventas.* TO 'inventario'@'%';