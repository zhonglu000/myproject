-- 修改vip_orders表的price字段类型为DECIMAL(10,2)
ALTER TABLE vip_orders MODIFY COLUMN price DECIMAL(10,2) NOT NULL; 