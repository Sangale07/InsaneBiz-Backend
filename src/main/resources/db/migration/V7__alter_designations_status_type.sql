-- V7__alter_designations_status_type.sql
-- Alter designations.status column from VARCHAR to ENUM to match entity definition

ALTER TABLE designations 
MODIFY COLUMN status ENUM('ACTIVE', 'INACTIVE', 'EXPIRED', 'PENDING') NOT NULL DEFAULT 'ACTIVE';
