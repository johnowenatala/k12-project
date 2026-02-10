CREATE TABLE `MessageBox` (
  `id` bigint(20) NOT NULL auto_increment,
  `owner_id` int(11) NOT NULL,
  PRIMARY KEY  (`id`),
  UNIQUE KEY `owner_id` (`owner_id`),
  KEY `FK120B1064587A0C92` (`owner_id`),
  CONSTRAINT `FK120B1064587A0C92` FOREIGN KEY (`owner_id`) REFERENCES `User` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `MessageBoxInbox` (
  `messagebox` bigint(20) NOT NULL,
  `readed` bit(1) default NULL,
  `message` bigint(20) NOT NULL,
  PRIMARY KEY  (`messagebox`,`message`),
  KEY `FK793BC0829875F96E` (`message`),
  KEY `FK793BC0828CFEB48` (`messagebox`),
  CONSTRAINT `FK793BC0828CFEB48` FOREIGN KEY (`messagebox`) REFERENCES `MessageBox` (`id`),
  CONSTRAINT `FK793BC0829875F96E` FOREIGN KEY (`message`) REFERENCES `Message` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `MessageBoxSentMessage` (
  `messagebox` bigint(20) NOT NULL,
  `sent_id` bigint(20) NOT NULL,
  UNIQUE KEY `sent_id` (`sent_id`),
  KEY `FKEF82BE4BD5955489` (`sent_id`),
  KEY `FKEF82BE4B8CFEB48` (`messagebox`),
  CONSTRAINT `FKEF82BE4B8CFEB48` FOREIGN KEY (`messagebox`) REFERENCES `MessageBox` (`id`),
  CONSTRAINT `FKEF82BE4BD5955489` FOREIGN KEY (`sent_id`) REFERENCES `Message` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `MessageDestinataries` (
  `Message_id` bigint(20) NOT NULL,
  `destinataries_id` int(11) NOT NULL,
  PRIMARY KEY  (`Message_id`,`destinataries_id`),
  KEY `FK573FFAE594A69119` (`destinataries_id`),
  KEY `FK573FFAE5FAC499BA` (`Message_id`),
  CONSTRAINT `FK573FFAE5FAC499BA` FOREIGN KEY (`Message_id`) REFERENCES `Message` (`id`),
  CONSTRAINT `FK573FFAE594A69119` FOREIGN KEY (`destinataries_id`) REFERENCES `User` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;




