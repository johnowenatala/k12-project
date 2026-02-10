USE `k12bd`;

CREATE TABLE `Message` (                                                                   
           `id` bigint(20) NOT NULL auto_increment,                                                 
           `body` varchar(4096) collate utf8_spanish_ci default NULL,                               
           `sentAt` datetime default NULL,                                                          
           `subject` varchar(255) collate utf8_spanish_ci NOT NULL,                                 
           `from_id` int(11) NOT NULL,                                                              
           `replyOf_id` bigint(20) default NULL,                                                    
           PRIMARY KEY  (`id`),                                                                     
           KEY `FK9C2397E7D1EBB03B` (`from_id`),                                                    
           KEY `FK9C2397E73FAA2940` (`replyOf_id`),                                                 
           CONSTRAINT `FK9C2397E73FAA2940` FOREIGN KEY (`replyOf_id`) REFERENCES `Message` (`id`),  
           CONSTRAINT `FK9C2397E7D1EBB03B` FOREIGN KEY (`from_id`) REFERENCES `User` (`id`)         
         ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci ;
 
 CREATE TABLE `MessageDestiny` (                                                        
          `message` bigint(20) NOT NULL,                                                       
          `readed` bit(1) default NULL,                                                        
          `destiny` int(11) NOT NULL,                                                          
          PRIMARY KEY  (`message`,`destiny`),                                                  
          KEY `FK54301C2B9875F96E` (`message`),                                                
          KEY `FK54301C2B522BEC7D` (`destiny`),                                                
          CONSTRAINT `FK54301C2B522BEC7D` FOREIGN KEY (`destiny`) REFERENCES `User` (`id`),    
          CONSTRAINT `FK54301C2B9875F96E` FOREIGN KEY (`message`) REFERENCES `Message` (`id`)  
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci  ;