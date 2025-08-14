-- Companies
insert into company(id,name) values (1,'Helios Medical'), (2,'Northstar Labs');

-- Products
insert into product(id,sku,name,description,price) values
  (1,'EXO-100','Exosome Kit A','Base exosome research kit',199.00),
  (2,'EXO-200','Exosome Kit B','Clinical-grade exosome kit',399.00),
  (3,'EXO-300','Exosome Storage Vials','Cryo-safe vials',29.00);

-- CompanyProduct
insert into company_product(id,company_id,product_id) values
  (1,1,1),(2,1,3),(3,2,2),(4,2,3);
