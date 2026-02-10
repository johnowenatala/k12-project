ALTER TABLE `k12bd`.`RealFile`     ADD COLUMN `filename` VARCHAR(255) NULL AFTER `owner_id`;
UPDATE RealFile rf SET filename = (SELECT rfd.name FROM RealFileData rfd WHERE rfd.id = rf.id);