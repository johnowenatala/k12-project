CREATE TABLE `DeliveryData` (
  `id` bigint(20) NOT NULL auto_increment,
  `observations` longtext,
  `file_id` bigint(20) default NULL,
  `user_id` int(11) default NULL,
  `deliveredAt` datetime default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK3269B9DE7DE009A6` (`file_id`),
  KEY `FK3269B9DEEC935C7A` (`user_id`),
  CONSTRAINT `FK3269B9DE7DE009A6` FOREIGN KEY (`file_id`) REFERENCES `EmbeddedFile` (`id`),
  CONSTRAINT `FK3269B9DEEC935C7A` FOREIGN KEY (`user_id`) REFERENCES `User` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `FormBox` (
  `instructions` longtext NOT NULL,
  `title` varchar(255) default NULL,
  `id` bigint(20) NOT NULL,
  `file_id` bigint(20) default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK3AD72A477DE009A6` (`file_id`),
  KEY `FK3AD72A47990B03C9` (`id`),
  CONSTRAINT `FK3AD72A477DE009A6` FOREIGN KEY (`file_id`) REFERENCES `EmbeddedFile` (`id`),
  CONSTRAINT `FK3AD72A47990B03C9` FOREIGN KEY (`id`) REFERENCES `Resource` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `FormBoxData` (
  `formbox_id` bigint(20) NOT NULL,
  `deliveries_id` bigint(20) NOT NULL,
  UNIQUE KEY `deliveries_id` (`deliveries_id`),
  KEY `FK4B3B129127F352BB` (`formbox_id`),
  KEY `FK4B3B129161A444C5` (`deliveries_id`),
  CONSTRAINT `FK4B3B129127F352BB` FOREIGN KEY (`formbox_id`) REFERENCES `FormBox` (`id`),
  CONSTRAINT `FK4B3B129161A444C5` FOREIGN KEY (`deliveries_id`) REFERENCES `DeliveryData` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;
