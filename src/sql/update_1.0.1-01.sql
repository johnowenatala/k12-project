USE `k12bd`;

CREATE TABLE `ContactForm` (
  `description` varchar(255) collate utf8_spanish_ci default NULL,
  `destinationEmail` varchar(255) collate utf8_spanish_ci default NULL,
  `title` varchar(255) collate utf8_spanish_ci default NULL,
  `id` bigint(20) NOT NULL,
  PRIMARY KEY  (`id`),
  KEY `FK65D33CE4990B03C9` (`id`),
  CONSTRAINT `FK65D33CE4990B03C9` FOREIGN KEY (`id`) REFERENCES `Resource` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

CREATE TABLE `SchoolInformation` (
  `id` int(11) NOT NULL auto_increment,
  `code` varchar(7) collate utf8_spanish_ci default NULL,
  `detailType` varchar(255) collate utf8_spanish_ci default NULL,
  `type` varchar(255) collate utf8_spanish_ci default NULL,
  `site_id` int(11) default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK554B10F87282DAFA` (`site_id`),
  CONSTRAINT `FK554B10F87282DAFA` FOREIGN KEY (`site_id`) REFERENCES `Site` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

