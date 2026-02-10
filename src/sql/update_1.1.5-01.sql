# Dump of table Notification
# ------------------------------------------------------------

CREATE TABLE `Notification` (
  `id` bigint(20) NOT NULL auto_increment,
  `message` varchar(4096) NOT NULL,
  `sentAt` datetime default NULL,
  `from_id` int(11) NOT NULL,
  `subject` varchar(256) default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK2D45DD0BD1EBB03B` (`from_id`),
  CONSTRAINT `FK2D45DD0BD1EBB03B` FOREIGN KEY (`from_id`) REFERENCES `User` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table NotificationContainer
# ------------------------------------------------------------

CREATE TABLE `NotificationContainer` (
  `id` bigint(20) NOT NULL auto_increment,
  `unreadCount` bigint(20) default NULL,
  PRIMARY KEY  (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table SiteNotification
# ------------------------------------------------------------

CREATE TABLE `SiteNotification` (
  `id` bigint(20) NOT NULL,
  `owner_id` int(11) NOT NULL,
  `publicNotification` bit(1) default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK9CC04DF2D2BF78A6` (`id`),
  KEY `FK9CC04DF25879000E` (`owner_id`),
  CONSTRAINT `FK9CC04DF25879000E` FOREIGN KEY (`owner_id`) REFERENCES `Site` (`id`),
  CONSTRAINT `FK9CC04DF2D2BF78A6` FOREIGN KEY (`id`) REFERENCES `Notification` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table SiteNotificationContainer
# ------------------------------------------------------------

CREATE TABLE `SiteNotificationContainer` (
  `id` bigint(20) NOT NULL,
  `owner_id` int(11) default NULL,
  PRIMARY KEY  (`id`),
  KEY `FK1EA6AEAF893CDA51` (`id`),
  KEY `FK1EA6AEAF5879000E` (`owner_id`),
  CONSTRAINT `FK1EA6AEAF5879000E` FOREIGN KEY (`owner_id`) REFERENCES `Site` (`id`),
  CONSTRAINT `FK1EA6AEAF893CDA51` FOREIGN KEY (`id`) REFERENCES `NotificationContainer` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table SiteNotificationContainer_Notification
# ------------------------------------------------------------

CREATE TABLE `SiteNotificationContainer_Notification` (
  `SiteNotificationContainer_id` bigint(20) NOT NULL,
  `sentNotifications_id` bigint(20) NOT NULL,
  UNIQUE KEY `sentNotifications_id` (`sentNotifications_id`),
  KEY `FK34A62C9B686EDEF5` (`sentNotifications_id`),
  KEY `FK34A62C9B5213B47A` (`SiteNotificationContainer_id`),
  CONSTRAINT `FK34A62C9B5213B47A` FOREIGN KEY (`SiteNotificationContainer_id`) REFERENCES `SiteNotificationContainer` (`id`),
  CONSTRAINT `FK34A62C9B686EDEF5` FOREIGN KEY (`sentNotifications_id`) REFERENCES `Notification` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table SiteNotificationContainer_receivedNotifications
# ------------------------------------------------------------

CREATE TABLE `SiteNotificationContainer_receivedNotifications` (
  `SiteNotificationContainer_id` bigint(20) NOT NULL,
  `readStatus` bit(1) default NULL,
  `notification` bigint(20) NOT NULL,
  PRIMARY KEY  (`SiteNotificationContainer_id`,`notification`),
  KEY `FKA5D2E2F7F639F476` (`notification`),
  KEY `FKA5D2E2F75213B47A` (`SiteNotificationContainer_id`),
  CONSTRAINT `FKA5D2E2F75213B47A` FOREIGN KEY (`SiteNotificationContainer_id`) REFERENCES `SiteNotificationContainer` (`id`),
  CONSTRAINT `FKA5D2E2F7F639F476` FOREIGN KEY (`notification`) REFERENCES `Notification` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;

# Dump of table SiteNotification_Site
# ------------------------------------------------------------

CREATE TABLE `SiteNotification_Site` (
  `SiteNotification_id` bigint(20) NOT NULL,
  `destinataries_id` int(11) NOT NULL,
  PRIMARY KEY  (`SiteNotification_id`,`destinataries_id`),
  KEY `FK62BEA594F538233A` (`SiteNotification_id`),
  KEY `FK62BEA59494A58495` (`destinataries_id`),
  CONSTRAINT `FK62BEA59494A58495` FOREIGN KEY (`destinataries_id`) REFERENCES `Site` (`id`),
  CONSTRAINT `FK62BEA594F538233A` FOREIGN KEY (`SiteNotification_id`) REFERENCES `SiteNotification` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_spanish_ci;
