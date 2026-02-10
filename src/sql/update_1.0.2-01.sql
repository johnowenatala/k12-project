drop table `MessageDestiny`;

CREATE TABLE `MessageDestiny` (                                                           
                  `message` bigint(20) NOT NULL,                                                          
                  `readed` bit(1) default NULL,                                                           
                  `destinataries` int(11) NOT NULL,                                                       
                  PRIMARY KEY  (`message`,`destinataries`),                                               
                  KEY `FK54301C2B9875F96E` (`message`),                                                   
                  KEY `FK54301C2B72E81F7` (`destinataries`),                                              
                  CONSTRAINT `FK54301C2B72E81F7` FOREIGN KEY (`destinataries`) REFERENCES `User` (`id`),  
                  CONSTRAINT `FK54301C2B9875F96E` FOREIGN KEY (`message`) REFERENCES `Message` (`id`)     
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;