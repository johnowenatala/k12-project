create table `k12bd`.`Version`(     
`name` varchar(50) NOT NULL ,     
`value` varchar(50) NOT NULL ,     
PRIMARY KEY (`name`)  )  ;

INSERT INTO `k12bd`.`Version`(`name`,`value`) VALUES ('k12bd','1.1.5-01');

UPDATE `k12bd`.`Version` SET `value`= '1.1.5-02' WHERE `name` = 'k12bd';