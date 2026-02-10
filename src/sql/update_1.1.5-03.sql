ALTER TABLE DeliveryData ADD COLUMN anonymousName varchar(256) NULL AFTER id, ADD COLUMN anonymousEmail varchar(256) NULL AFTER anonymousName;
ALTER TABLE FormBox ADD COLUMN allowAnonymousDeliveries bit(1) NOT NULL AFTER title;

UPDATE `k12bd`.`Version` SET `value`= '1.1.5-03' WHERE `name` = 'k12bd';