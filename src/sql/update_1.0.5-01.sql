Alter table `Site` add column webTrackingCode varchar(255) DEFAULT NULL AFTER id;

alter table Site add unique key webTrackingCode (webTrackingCode);

alter table Site drop column googleAnalyticsTrackingCode;