mysqldump: [Warning] Using a password on the command line interface can be insecure.
-- MySQL dump 10.13  Distrib 9.5.0, for macos15 (arm64)
--
-- Host: localhost    Database: rentmate_db
-- ------------------------------------------------------
-- Server version	9.5.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `documents`
--

DROP TABLE IF EXISTS `documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `documents` (
  `document_id` bigint NOT NULL AUTO_INCREMENT,
  `lease_id` bigint DEFAULT NULL,
  `property_id` bigint DEFAULT NULL,
  `uploaded_by` bigint NOT NULL,
  `document_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `document_type` enum('LEASE_AGREEMENT','INVOICE','RECEIPT','INSPECTION_REPORT','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `document_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `mime_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`document_id`),
  KEY `fk_document_property` (`property_id`),
  KEY `fk_document_uploader` (`uploaded_by`),
  KEY `idx_document_type` (`document_type`),
  KEY `idx_document_lease` (`lease_id`),
  CONSTRAINT `fk_document_lease` FOREIGN KEY (`lease_id`) REFERENCES `lease_agreements` (`lease_id`),
  CONSTRAINT `fk_document_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `fk_document_uploader` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `documents`
--

LOCK TABLES `documents` WRITE;
/*!40000 ALTER TABLE `documents` DISABLE KEYS */;
/*!40000 ALTER TABLE `documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorites`
--

DROP TABLE IF EXISTS `favorites`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorites` (
  `favorite_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `property_id` bigint NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`favorite_id`),
  UNIQUE KEY `idx_user_property_favorite` (`user_id`,`property_id`),
  KEY `fk_favorite_property` (`property_id`),
  CONSTRAINT `fk_favorite_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorites`
--

LOCK TABLES `favorites` WRITE;
/*!40000 ALTER TABLE `favorites` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorites` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lease_agreements`
--

DROP TABLE IF EXISTS `lease_agreements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lease_agreements` (
  `lease_id` bigint NOT NULL AUTO_INCREMENT,
  `property_id` bigint NOT NULL,
  `tenant_id` bigint NOT NULL,
  `landlord_id` bigint NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `monthly_rent` decimal(10,2) NOT NULL,
  `security_deposit` decimal(10,2) NOT NULL,
  `payment_due_day` int NOT NULL,
  `lease_status` enum('ACTIVE','EXPIRED','TERMINATED','PENDING') COLLATE utf8mb4_unicode_ci DEFAULT 'PENDING',
  `terms_and_conditions` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`lease_id`),
  KEY `fk_lease_property` (`property_id`),
  KEY `fk_lease_tenant` (`tenant_id`),
  KEY `fk_lease_landlord` (`landlord_id`),
  KEY `idx_lease_status` (`lease_status`),
  KEY `idx_lease_dates` (`start_date`,`end_date`),
  CONSTRAINT `fk_lease_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_lease_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `fk_lease_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lease_agreements`
--

LOCK TABLES `lease_agreements` WRITE;
/*!40000 ALTER TABLE `lease_agreements` DISABLE KEYS */;
INSERT INTO `lease_agreements` VALUES (1,2,3,1,'2024-06-01','2025-05-31',1800.00,3600.00,1,'ACTIVE','Standard 12-month lease agreement. No pets allowed. Quiet hours 10pm-8am.','2025-12-23 10:55:47','2025-12-23 10:55:47'),(2,5,4,2,'2024-09-01','2025-08-31',5000.00,10000.00,1,'ACTIVE','Standard 12-month lease agreement. Up to 2 pets allowed with deposit. Tenant responsible for lawn maintenance.','2025-12-23 10:55:47','2025-12-23 10:55:47');
/*!40000 ALTER TABLE `lease_agreements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance_images`
--

DROP TABLE IF EXISTS `maintenance_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_images` (
  `image_id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `image_description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `uploaded_by` bigint NOT NULL,
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`),
  KEY `fk_maintenance_image_user` (`uploaded_by`),
  KEY `idx_request_images` (`request_id`),
  CONSTRAINT `fk_maintenance_image_request` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`request_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_maintenance_image_user` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance_images`
--

LOCK TABLES `maintenance_images` WRITE;
/*!40000 ALTER TABLE `maintenance_images` DISABLE KEYS */;
INSERT INTO `maintenance_images` VALUES (1,13,'src/main/resources/img/uploads/717813ee-e03a-40ce-8459-eefa040df5c6.png','Attached images for maintenance request',3,'2026-01-03 05:40:49'),(2,13,'src/main/resources/img/uploads/6c58d4af-73e9-421b-b0ce-4ca3ed185aa3.png','Attached images for maintenance request',3,'2026-01-03 05:40:49'),(3,13,'src/main/resources/img/uploads/91cdde42-44a6-4682-a7d2-f4ee89c844ca.png','Attached images for maintenance request',3,'2026-01-03 05:40:49'),(4,13,'src/main/resources/img/uploads/96066ccc-d5f1-4315-b9e9-149e91c96ac4.png','Attached images for maintenance request',3,'2026-01-03 05:40:49'),(5,13,'src/main/resources/img/uploads/cef9e280-c813-4747-b579-df0c06f080ae.png','Attached images for maintenance request',3,'2026-01-03 05:40:49'),(6,14,'src/main/resources/img/uploads/7ae352aa-60a3-41c0-8428-bcfa82af488c.png','Attached images for maintenance request',3,'2026-01-03 05:55:17'),(7,14,'src/main/resources/img/uploads/f9f5f5a7-8338-4069-abad-42950222e025.png','Attached images for maintenance request',3,'2026-01-03 05:55:17'),(8,14,'src/main/resources/img/uploads/a0922545-5bb3-433f-bd63-e83da04186a9.png','Attached images for maintenance request',3,'2026-01-03 05:55:17'),(9,14,'src/main/resources/img/uploads/489db5a2-8285-4d17-b7c8-2e2ea702e80f.png','Attached images for maintenance request',3,'2026-01-03 05:55:17'),(10,14,'src/main/resources/img/uploads/e928c48a-e07d-4a3a-a2fa-240a96150a54.png','Attached images for maintenance request',3,'2026-01-03 05:55:17'),(11,15,'src/main/resources/img/uploads/11aa07e2-17d4-4481-aee4-d40b7f0d45ad.png','Attached images for maintenance request',3,'2026-01-03 06:11:22'),(12,15,'src/main/resources/img/uploads/6b6613be-b2fa-4261-b0ba-09ebd268b354.png','Attached images for maintenance request',3,'2026-01-03 06:11:22'),(13,16,'src/main/resources/img/uploads/eaa8aff8-f03b-487a-893a-5fd3c927d85e.png','Attached images for maintenance request',3,'2026-01-03 06:33:43'),(14,16,'src/main/resources/img/uploads/02352332-e68e-436c-9ce4-64a40c86eb66.png','Attached images for maintenance request',3,'2026-01-03 06:33:43'),(15,16,'src/main/resources/img/uploads/5b5f39d1-a3ed-4293-8de6-c84e830fa16f.png','Attached images for maintenance request',3,'2026-01-03 06:33:43'),(16,16,'src/main/resources/img/uploads/077d7fdb-bf86-4175-8ebe-89fae7690fdc.png','Attached images for maintenance request',3,'2026-01-03 06:33:43'),(17,17,'src/main/resources/img/uploads/37eeeb9b-65b7-4522-b7ad-cb424e10ad0c.png','Attached images for maintenance request',3,'2026-01-03 06:55:58'),(18,18,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/217306da-a064-473b-ad1a-64fab50cd109.png','Attached images for maintenance request',3,'2026-01-03 07:05:35'),(19,19,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/c8097311-4bac-44c0-b0ab-b87ceaab85ea.png','Attached images for maintenance request',3,'2026-01-03 07:06:20'),(20,19,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/1e270c3e-cf29-40af-b6f4-5feb2e7f2296.png','Attached images for maintenance request',3,'2026-01-03 07:06:20'),(21,19,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/87503eba-bfde-47e2-82fb-9ad6bc16d916.png','Attached images for maintenance request',3,'2026-01-03 07:06:20'),(22,19,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/b318096b-e1e0-47ed-99c6-69e66757b845.png','Attached images for maintenance request',3,'2026-01-03 07:06:20'),(23,20,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/8e11e422-3d4b-4b06-92da-8b66d7dbb0a7.png','Attached images for maintenance request',3,'2026-01-03 07:54:09'),(24,20,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/b32a2f14-ebf7-4377-bd71-251f5dc1d2a3.png','Attached images for maintenance request',3,'2026-01-03 07:54:09'),(25,20,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/9778e00d-1c56-473f-9afe-a90e7f923cfd.png','Attached images for maintenance request',3,'2026-01-03 07:54:09'),(26,20,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/0622432e-b132-4947-88ec-749bfbf775fd.png','Attached images for maintenance request',3,'2026-01-03 07:54:09'),(27,20,'/Users/creasic/team-project-group-7/src/main/resources/img/uploads/2bcc93b7-b207-40c8-bbe1-a94ea8da6b81.png','Attached images for maintenance request',3,'2026-01-03 07:54:09');
/*!40000 ALTER TABLE `maintenance_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance_reminders`
--

DROP TABLE IF EXISTS `maintenance_reminders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_reminders` (
  `reminder_id` bigint NOT NULL AUTO_INCREMENT,
  `created_by` bigint NOT NULL,
  `request_id` bigint DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `message` text,
  `reminder_date` timestamp NOT NULL,
  `is_sent` tinyint(1) DEFAULT '0',
  `sent_at` timestamp NULL DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reminder_id`),
  KEY `idx_reminder_user` (`created_by`),
  KEY `idx_reminder_active` (`is_active`,`is_sent`,`reminder_date`),
  KEY `idx_reminder_request` (`request_id`),
  CONSTRAINT `fk_reminder_request` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`request_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_reminder_user` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance_reminders`
--

LOCK TABLES `maintenance_reminders` WRITE;
/*!40000 ALTER TABLE `maintenance_reminders` DISABLE KEYS */;
/*!40000 ALTER TABLE `maintenance_reminders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance_requests`
--

DROP TABLE IF EXISTS `maintenance_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_requests` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `property_id` bigint NOT NULL,
  `tenant_id` bigint NOT NULL,
  `landlord_id` bigint NOT NULL,
  `assigned_to` bigint DEFAULT NULL,
  `title` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `priority` enum('LOW','MEDIUM','HIGH','URGENT') COLLATE utf8mb4_unicode_ci DEFAULT 'MEDIUM',
  `category` enum('PLUMBING','ELECTRICAL','HVAC','APPLIANCE','STRUCTURAL','OTHER') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('SUBMITTED','IN_PROGRESS','COMPLETED','CANCELLED') COLLATE utf8mb4_unicode_ci DEFAULT 'SUBMITTED',
  `submitted_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `started_date` timestamp NULL DEFAULT NULL,
  `completed_date` timestamp NULL DEFAULT NULL,
  `estimated_cost` decimal(10,2) DEFAULT NULL,
  `actual_cost` decimal(10,2) DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`request_id`),
  KEY `fk_maintenance_property` (`property_id`),
  KEY `fk_maintenance_tenant` (`tenant_id`),
  KEY `fk_maintenance_landlord` (`landlord_id`),
  KEY `fk_maintenance_assigned` (`assigned_to`),
  KEY `idx_maintenance_status` (`status`),
  KEY `idx_maintenance_priority` (`priority`),
  CONSTRAINT `fk_maintenance_assigned` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_maintenance_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_maintenance_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `fk_maintenance_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance_requests`
--

LOCK TABLES `maintenance_requests` WRITE;
/*!40000 ALTER TABLE `maintenance_requests` DISABLE KEYS */;
INSERT INTO `maintenance_requests` VALUES (1,1,3,1,NULL,'Leaking faucet','Kitchen faucet is dripping constantly','MEDIUM','PLUMBING','COMPLETED','2025-12-23 04:44:30','2025-12-23 04:44:57','2025-12-27 00:37:11',NULL,NULL,'[2025-12-23T18:44:57.278484] Scheduled for repair tomorrow\n[2025-12-27T14:36:54.487923] [2025-12-23T18:44:57.278484] Scheduled for repair tomorrow hihihi\n[2025-12-27T14:37:10.821836] [2025-12-23T18:44:57.278484] Scheduled for repair tomorrow\n[2025-12-27T14:36:54.487923] [2025-12-23T18:44:57.278484] Scheduled for repair tomorrow hihihi','2025-12-23 04:44:30','2025-12-27 00:37:11'),(2,1,3,1,NULL,'testdocument','ples test','URGENT','ELECTRICAL','COMPLETED','2025-12-23 04:46:25','2025-12-23 04:47:00','2025-12-23 04:48:04',NULL,NULL,'[2025-12-23T18:46:59.722685] hihihi\n[2025-12-23T18:48:04.404799] completed already sucka','2025-12-23 04:46:25','2025-12-23 04:48:04'),(3,1,3,1,NULL,'Nothing','Nothing too','MEDIUM','ELECTRICAL','CANCELLED','2025-12-26 03:46:32','2025-12-26 03:48:13',NULL,NULL,NULL,'[2025-12-27T14:33:10.183772] Cancelled by landlord','2025-12-26 03:46:32','2025-12-27 00:33:10'),(4,1,3,1,NULL,'hhhh','hhh','MEDIUM','PLUMBING','COMPLETED','2025-12-27 00:33:56','2025-12-27 00:34:23','2025-12-27 00:34:37',NULL,NULL,'[2025-12-27T14:34:18.438623] hhhhhihihihi\n[2025-12-27T14:34:22.786855] hhhhhihihihi\n[2025-12-27T14:34:30.604480] [2025-12-27T14:34:18.438623] hhhhhihihihi\n[2025-12-27T14:34:22.786855] hhhhhihihihi\n[2025-12-27T14:34:37.101372] [2025-12-27T14:34:18.438623] hhhhhihihihi\n[2025-12-27T14:34:22.786855] hhhhhihihihi\n[2025-12-27T14:34:30.604480] [2025-12-27T14:34:18.438623] hhhhhihihihi\n[2025-12-27T14:34:22.786855] hhhhhihihihi','2025-12-27 00:33:56','2025-12-27 00:34:37'),(5,1,3,1,NULL,'nonon','nonono','HIGH','PLUMBING','COMPLETED','2025-12-27 00:40:50','2025-12-27 00:41:13','2025-12-27 00:41:34',NULL,NULL,'[2025-12-27T14:41:10.535308] nuninununu\n[2025-12-27T14:41:12.882716] nuninununu\n[2025-12-27T14:41:34.244913] [2025-12-27T14:41:10.535308] nuninununu\n[2025-12-27T14:41:12.882716] nuninununu','2025-12-27 00:40:50','2025-12-27 00:41:34'),(6,1,3,1,NULL,'111111','1111111','MEDIUM','PLUMBING','COMPLETED','2025-12-27 00:46:57','2025-12-27 00:47:14','2025-12-27 01:00:22',NULL,NULL,'[2025-12-27T14:47:14.009892] 1111\n[2025-12-27T15:00:22.171623] Work completed','2025-12-27 00:46:57','2025-12-27 01:00:22'),(7,1,3,1,NULL,'123','1234','MEDIUM','PLUMBING','COMPLETED','2025-12-27 07:51:27','2025-12-27 07:52:01','2025-12-27 07:52:30',NULL,NULL,'[2025-12-27T21:51:57.544005] aweqwer\n[2025-12-27T21:52:01.076398] aweqwer\n[2025-12-27T21:52:30.478874] Work completed','2025-12-27 07:51:27','2025-12-27 07:52:30'),(9,1,3,1,NULL,'Test Notification Request','Testing notification system','HIGH','PLUMBING','COMPLETED','2026-01-03 04:40:36','2026-01-03 04:41:16','2026-01-03 05:21:37',NULL,NULL,'[2026-01-03T18:41:15.556162] Started working on the issue\n[2026-01-03T19:21:36.636445] Work completed','2026-01-03 04:40:36','2026-01-03 05:21:37'),(10,1,3,1,NULL,'hihi','nunu','HIGH','PLUMBING','COMPLETED','2026-01-03 05:02:34','2026-01-03 05:03:31','2026-01-03 05:21:39',NULL,NULL,'[2026-01-03T19:03:31.126266] Work started\n[2026-01-03T19:21:39.334306] Work completed','2026-01-03 05:02:34','2026-01-03 05:21:39'),(11,1,3,1,NULL,'1','brubrubrub','HIGH','HVAC','COMPLETED','2026-01-03 05:05:34','2026-01-03 05:21:45','2026-01-03 05:21:48',NULL,NULL,'[2026-01-03T19:21:45.110315] Work started\n[2026-01-03T19:21:47.546293] Work completed','2026-01-03 05:05:34','2026-01-03 05:21:48'),(12,1,3,1,NULL,'feefe','fefeee','HIGH','PLUMBING','COMPLETED','2026-01-03 05:21:12','2026-01-03 05:58:43','2026-01-03 05:58:46',NULL,NULL,'[2026-01-03T19:58:42.837189] Work started\n[2026-01-03T19:58:46.499701] Work completed','2026-01-03 05:21:12','2026-01-03 05:58:47'),(13,1,3,1,NULL,'123test','123test','URGENT','PLUMBING','COMPLETED','2026-01-03 05:40:49','2026-01-03 05:58:51','2026-01-03 05:59:02',NULL,NULL,'[2026-01-03T19:58:50.558228] Work started\n[2026-01-03T19:58:54.810763] hihiih[2026-01-03T19:58:50.558228] Work started\n[2026-01-03T19:59:02.000518] Work completed','2026-01-03 05:40:49','2026-01-03 05:59:02'),(14,1,3,1,NULL,'1111','111111111','HIGH','PLUMBING','COMPLETED','2026-01-03 05:55:17','2026-01-03 05:59:07','2026-01-03 05:59:20',NULL,NULL,'[2026-01-03T19:59:06.812618] bcctcrsutff\n[2026-01-03T19:59:11.288973] y8ffygucugf[2026-01-03T19:59:06.812618] bcctcrsutff\n[2026-01-03T19:59:20.495387] Work completed','2026-01-03 05:55:17','2026-01-03 05:59:20'),(15,1,3,1,NULL,'hasdufhaohfd','asdoifaibdf','HIGH','PLUMBING','COMPLETED','2026-01-03 06:11:21','2026-01-03 06:20:04','2026-01-03 06:21:17',NULL,NULL,'[2026-01-03T20:19:57.090116] hiashdfiahsf\n[2026-01-03T20:20:04.214064] hiashdfiahsf\n[2026-01-03T20:20:08.402742] asdofhoahsdofha[2026-01-03T20:19:57.090116] hiashdfiahsf\n[2026-01-03T20:20:04.214064] hiashdfiahsf\n[2026-01-03T20:21:16.613334] Work completed','2026-01-03 06:11:21','2026-01-03 06:21:17'),(16,1,3,1,NULL,'sfqwefwq','weqrqwr','MEDIUM','OTHER','SUBMITTED','2026-01-03 06:33:43',NULL,NULL,NULL,NULL,NULL,'2026-01-03 06:33:43','2026-01-03 06:33:43'),(17,1,3,1,9,'testsatsdtatsd','teasdfasdf','MEDIUM','OTHER','COMPLETED','2026-01-03 06:55:58','2026-01-07 00:31:30','2026-01-07 00:32:08',NULL,NULL,'[2026-01-07T14:31:29.561058] Work started','2026-01-03 06:55:58','2026-01-07 00:32:08'),(18,1,3,1,9,'ergwgw','gegqgq','MEDIUM','OTHER','COMPLETED','2026-01-03 07:05:35','2026-01-05 06:40:31','2026-01-05 06:51:29',NULL,NULL,'[2026-01-05T20:40:43.299418] gu','2026-01-03 07:05:35','2026-01-05 06:51:29'),(19,1,3,1,NULL,'qwerqwrqwr','qwerqwerqwerqew','MEDIUM','OTHER','IN_PROGRESS','2026-01-03 07:06:20','2026-01-03 08:08:04',NULL,NULL,NULL,'[2026-01-03T22:08:04.100895] Work started','2026-01-03 07:06:20','2026-01-03 08:08:04'),(20,1,3,1,NULL,'13test','asfasdfasf','URGENT','HVAC','COMPLETED','2026-01-03 07:54:09','2026-01-03 07:55:16','2026-01-03 07:56:11',NULL,NULL,'[2026-01-03T21:55:15.685232] Work started\n[2026-01-03T21:55:23.036782] asdfasfdaf[2026-01-03T21:55:15.685232] Work started\n[2026-01-03T21:56:11.462729] Work completed','2026-01-03 07:54:09','2026-01-03 07:56:11');
/*!40000 ALTER TABLE `maintenance_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `messages`
--

DROP TABLE IF EXISTS `messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `messages` (
  `message_id` bigint NOT NULL AUTO_INCREMENT,
  `sender_id` bigint NOT NULL,
  `receiver_id` bigint NOT NULL,
  `property_id` bigint DEFAULT NULL,
  `subject` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `message_body` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `is_read` tinyint(1) DEFAULT '0',
  `read_at` timestamp NULL DEFAULT NULL,
  `sent_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`),
  KEY `fk_message_property` (`property_id`),
  KEY `idx_message_receiver` (`receiver_id`,`is_read`),
  KEY `idx_message_conversation` (`sender_id`,`receiver_id`),
  CONSTRAINT `fk_message_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `fk_message_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_message_sender` FOREIGN KEY (`sender_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `messages`
--

LOCK TABLES `messages` WRITE;
/*!40000 ALTER TABLE `messages` DISABLE KEYS */;
/*!40000 ALTER TABLE `messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `notification_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `message` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `related_id` bigint DEFAULT NULL,
  `related_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_read` tinyint(1) DEFAULT '0',
  `read_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `idx_user_notifications` (`user_id`,`is_read`),
  KEY `idx_notification_type` (`notification_type`),
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (22,1,'MAINTENANCE_UPDATE','New Maintenance Request','New maintenance request \'sfqwefwq\' has been submitted by Mike Davis for property at 123 Main Street. Priority: MEDIUM',16,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 06:33:43'),(23,1,'MAINTENANCE_UPDATE','New Maintenance Request','New maintenance request \'testsatsdtatsd\' has been submitted by Mike Davis for property at 123 Main Street. Priority: MEDIUM',17,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 06:55:58'),(24,1,'MAINTENANCE_UPDATE','New Maintenance Request','New maintenance request \'ergwgw\' has been submitted by Mike Davis for property at 123 Main Street. Priority: MEDIUM',18,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 07:05:35'),(25,1,'MAINTENANCE_UPDATE','New Maintenance Request','New maintenance request \'qwerqwrqwr\' has been submitted by Mike Davis for property at 123 Main Street. Priority: MEDIUM',19,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 07:06:20'),(27,3,'MAINTENANCE_UPDATE','Maintenance Update: 13test','Your maintenance request \'13test\' status has been updated from SUBMITTED to IN_PROGRESS. Work has started on your request.',20,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 07:55:16'),(28,3,'MAINTENANCE_UPDATE','Maintenance Update: 13test','Your maintenance request \'13test\' status has been updated from IN_PROGRESS to COMPLETED. The work has been completed.',20,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 07:56:11'),(29,3,'MAINTENANCE_UPDATE','Maintenance Update: qwerqwrqwr','Your maintenance request \'qwerqwrqwr\' status has been updated from SUBMITTED to IN_PROGRESS. Work has started on your request.',19,'MAINTENANCE_REQUEST',0,NULL,'2026-01-03 08:08:04'),(30,3,'MAINTENANCE_UPDATE','Maintenance Update: ergwgw','Your maintenance request \'ergwgw\' status has been updated from SUBMITTED to IN_PROGRESS. Work has started on your request.',18,'MAINTENANCE_REQUEST',0,NULL,'2026-01-05 06:40:31'),(31,3,'MAINTENANCE_UPDATE','Maintenance Update: ergwgw','Your maintenance request \'ergwgw\' status has been updated from IN_PROGRESS to COMPLETED. The work has been completed.',18,'MAINTENANCE_REQUEST',0,NULL,'2026-01-05 06:51:29'),(32,3,'MAINTENANCE_UPDATE','Maintenance Update: testsatsdtatsd','Your maintenance request \'testsatsdtatsd\' status has been updated from SUBMITTED to IN_PROGRESS. Work has started on your request.',17,'MAINTENANCE_REQUEST',0,NULL,'2026-01-07 00:31:30'),(33,3,'MAINTENANCE_UPDATE','Maintenance Update: testsatsdtatsd','Your maintenance request \'testsatsdtatsd\' status has been updated from IN_PROGRESS to COMPLETED. The work has been completed.',17,'MAINTENANCE_REQUEST',0,NULL,'2026-01-07 00:32:08'),(34,9,'MAINTENANCE_UPDATE','New Maintenance Assignment','You have been assigned to maintenance request Test Request at 123 Main Street. Priority: HIGH. Please review and take action.',16,'MAINTENANCE_REQUEST',0,NULL,'2026-01-07 07:49:34'),(35,9,'MAINTENANCE_UPDATE','Urgent: HVAC Issue Assigned','You have been assigned to maintenance request 13test at 123 Main Street. Priority: URGENT. Submitted by tenant: Mike Davis. Please review and take action.',20,'MAINTENANCE_REQUEST',0,NULL,'2026-01-07 06:51:48'),(36,9,'MAINTENANCE_UPDATE','Plumbing Issue Assigned','You have been assigned to maintenance request sfqwefwq at 123 Main Street. Priority: MEDIUM. Submitted by tenant: Mike Davis. Please review and take action.',16,'MAINTENANCE_REQUEST',1,NULL,'2026-01-05 07:51:48');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` bigint NOT NULL AUTO_INCREMENT,
  `lease_id` bigint NOT NULL,
  `tenant_id` bigint NOT NULL,
  `landlord_id` bigint NOT NULL,
  `payment_amount` decimal(10,2) NOT NULL,
  `payment_date` date DEFAULT NULL,
  `payment_due_date` date NOT NULL,
  `payment_method` enum('CASH','BANK_TRANSFER','CREDIT_CARD','CHECK','OTHER') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `payment_status` enum('PAID','PENDING','LATE','FAILED') COLLATE utf8mb4_unicode_ci DEFAULT 'PENDING',
  `transaction_reference` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `proof_of_payment_url` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`payment_id`),
  KEY `fk_payment_lease` (`lease_id`),
  KEY `fk_payment_tenant` (`tenant_id`),
  KEY `fk_payment_landlord` (`landlord_id`),
  KEY `idx_payment_status` (`payment_status`),
  KEY `idx_payment_dates` (`payment_due_date`,`payment_date`),
  CONSTRAINT `fk_payment_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_payment_lease` FOREIGN KEY (`lease_id`) REFERENCES `lease_agreements` (`lease_id`),
  CONSTRAINT `fk_payment_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (13,1,3,1,1800.00,'2025-10-01','2025-10-01','BANK_TRANSFER','PAID','TXN-OCT-2025-001','October rent - paid on time','2026-01-05 14:38:30','2026-01-05 14:38:30',NULL),(14,1,3,1,1800.00,'2025-11-05','2025-11-01','CREDIT_CARD','PAID','TXN-NOV-2025-001','November rent - paid 4 days late','2026-01-05 14:38:30','2026-01-05 14:38:30',NULL),(15,1,3,1,1800.00,'2025-12-01','2025-12-01','BANK_TRANSFER','PAID','TXN-DEC-2025-001','December rent - paid on time','2026-01-05 14:38:30','2026-01-05 14:38:30',NULL),(16,1,3,1,1800.00,'2026-01-05','2026-01-01',NULL,'PAID','MANUAL-1767626465307','January rent - due','2026-01-05 14:38:30','2026-01-05 08:21:05',NULL),(17,1,3,1,1800.00,'2026-01-05','2026-02-01',NULL,'PAID','MANUAL-1767626458927','February rent - upcoming','2026-01-05 14:38:30','2026-01-05 08:20:59',NULL);
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `properties`
--

DROP TABLE IF EXISTS `properties`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `properties` (
  `property_id` bigint NOT NULL AUTO_INCREMENT,
  `landlord_id` bigint NOT NULL,
  `property_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `property_type` enum('APARTMENT','HOUSE','CONDO','STUDIO','TOWNHOUSE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `address_line1` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `address_line2` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `city` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `state_province` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `postal_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `country` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `latitude` decimal(10,8) DEFAULT NULL,
  `longitude` decimal(11,8) DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `number_of_bedrooms` int DEFAULT NULL,
  `number_of_bathrooms` decimal(3,1) DEFAULT NULL,
  `square_footage` decimal(10,2) DEFAULT NULL,
  `monthly_rent` decimal(10,2) NOT NULL,
  `security_deposit` decimal(10,2) DEFAULT NULL,
  `availability_status` enum('AVAILABLE','RENTED','MAINTENANCE','UNAVAILABLE') COLLATE utf8mb4_unicode_ci DEFAULT 'AVAILABLE',
  `available_from` date DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  `primary_image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`property_id`),
  KEY `fk_landlord` (`landlord_id`),
  KEY `idx_availability` (`availability_status`),
  KEY `idx_location` (`city`,`state_province`),
  KEY `idx_rent_range` (`monthly_rent`),
  CONSTRAINT `fk_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `properties`
--

LOCK TABLES `properties` WRITE;
/*!40000 ALTER TABLE `properties` DISABLE KEYS */;
INSERT INTO `properties` VALUES (1,1,'Sunny Downtown Apartment','APARTMENT','123 Main Street','Apt 4B','New York','NY','10001','USA',40.71280000,-74.00600000,'Beautiful sunny apartment in the heart of downtown. Modern finishes, great views, and close to public transportation.',2,1.0,850.00,2500.00,5000.00,'AVAILABLE','2025-01-01',1,NULL,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(2,1,'Cozy Studio Loft','STUDIO','456 Oak Avenue','Unit 12','New York','NY','10002','USA',40.72000000,-73.99500000,'Charming studio loft with exposed brick and high ceilings. Perfect for young professionals.',0,1.0,500.00,1800.00,3600.00,'RENTED','2024-06-01',1,NULL,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(3,1,'Modern Townhouse','TOWNHOUSE','789 Elm Street',NULL,'Brooklyn','NY','11201','USA',40.68920000,-73.98570000,'Spacious townhouse with private backyard. Three floors of living space with modern kitchen.',3,2.5,1800.00,4500.00,9000.00,'AVAILABLE','2025-02-01',1,NULL,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(4,2,'Luxury Condo with View','CONDO','100 Park Avenue','PH 1','Manhattan','NY','10016','USA',40.74840000,-73.98570000,'Stunning penthouse condo with panoramic city views. High-end finishes throughout.',3,2.0,2200.00,6500.00,13000.00,'AVAILABLE','2025-01-15',1,NULL,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(5,2,'Family House with Garden','HOUSE','555 Maple Drive',NULL,'Queens','NY','11375','USA',40.72820000,-73.83170000,'Perfect family home with large backyard, garage, and quiet neighborhood near good schools.',4,3.0,2800.00,5000.00,10000.00,'RENTED','2024-09-01',1,NULL,'2025-12-23 10:55:47','2025-12-23 10:55:47');
/*!40000 ALTER TABLE `properties` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_amenities`
--

DROP TABLE IF EXISTS `property_amenities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `property_amenities` (
  `amenity_id` bigint NOT NULL AUTO_INCREMENT,
  `property_id` bigint NOT NULL,
  `amenity_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `amenity_category` enum('UTILITY','APPLIANCE','FACILITY','OUTDOOR','OTHER') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`amenity_id`),
  KEY `idx_property_amenities` (`property_id`),
  CONSTRAINT `fk_amenity_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_amenities`
--

LOCK TABLES `property_amenities` WRITE;
/*!40000 ALTER TABLE `property_amenities` DISABLE KEYS */;
INSERT INTO `property_amenities` VALUES (1,1,'Central Air Conditioning','UTILITY'),(2,1,'In-unit Washer/Dryer','APPLIANCE'),(3,1,'Dishwasher','APPLIANCE'),(4,1,'Gym Access','FACILITY'),(5,1,'Rooftop Deck','OUTDOOR'),(6,2,'Window AC','UTILITY'),(7,2,'Shared Laundry','FACILITY'),(8,2,'Bike Storage','FACILITY'),(9,3,'Central Heating','UTILITY'),(10,3,'Private Backyard','OUTDOOR'),(11,3,'Garage','FACILITY'),(12,3,'Modern Kitchen Appliances','APPLIANCE'),(13,4,'Central HVAC','UTILITY'),(14,4,'Concierge Service','FACILITY'),(15,4,'Pool','FACILITY'),(16,4,'Balcony','OUTDOOR'),(17,5,'Central Air','UTILITY'),(18,5,'Large Backyard','OUTDOOR'),(19,5,'Two-car Garage','FACILITY'),(20,5,'Full Appliance Package','APPLIANCE');
/*!40000 ALTER TABLE `property_amenities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_images`
--

DROP TABLE IF EXISTS `property_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `property_images` (
  `image_id` bigint NOT NULL AUTO_INCREMENT,
  `property_id` bigint NOT NULL,
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `image_description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `display_order` int DEFAULT '0',
  `is_primary` tinyint(1) DEFAULT '0',
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`),
  KEY `idx_property_images` (`property_id`),
  CONSTRAINT `fk_property_images` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_images`
--

LOCK TABLES `property_images` WRITE;
/*!40000 ALTER TABLE `property_images` DISABLE KEYS */;
INSERT INTO `property_images` VALUES (1,1,'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800','Living room with city view',1,1,'2025-12-23 10:55:47'),(2,1,'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800','Modern kitchen',2,0,'2025-12-23 10:55:47'),(3,1,'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=800','Master bedroom',3,0,'2025-12-23 10:55:47'),(4,2,'https://images.unsplash.com/photo-1536376072261-38c75010e6c9?w=800','Studio overview',1,1,'2025-12-23 10:55:47'),(5,3,'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=800','Townhouse exterior',1,1,'2025-12-23 10:55:47'),(6,4,'https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=800','Luxury condo living area',1,1,'2025-12-23 10:55:47'),(7,5,'https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800','House front view',1,1,'2025-12-23 10:55:47');
/*!40000 ALTER TABLE `property_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `first_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `last_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone_number` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_type` enum('LANDLORD','TENANT','PROPERTY_MANAGER','ADMIN') COLLATE utf8mb4_unicode_ci NOT NULL,
  `profile_image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_email` (`email`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'landlord@test.com','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','John','Smith','+1-555-0101','LANDLORD','https://ui-avatars.com/api/?name=John+Smith&background=random',1,'2025-12-23 10:55:47','2025-12-23 11:31:00'),(2,'landlord2@test.com','$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6','Sarah','Johnson','+1-555-0102','LANDLORD','https://ui-avatars.com/api/?name=Sarah+Johnson&background=random',1,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(3,'tenant@test.com','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','Mike','Davis','+1-555-0201','TENANT','https://ui-avatars.com/api/?name=Mike+Davis&background=random',1,'2025-12-23 10:55:47','2025-12-23 11:31:00'),(4,'tenant2@test.com','$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6','Emily','Wilson','+1-555-0202','TENANT','https://ui-avatars.com/api/?name=Emily+Wilson&background=random',1,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(5,'tenant3@test.com','$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6','David','Brown','+1-555-0203','TENANT','https://ui-avatars.com/api/?name=David+Brown&background=random',1,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(6,'manager@test.com','$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6','Lisa','Anderson','+1-555-0301','PROPERTY_MANAGER','https://ui-avatars.com/api/?name=Lisa+Anderson&background=random',1,'2025-12-23 10:55:47','2025-12-23 10:55:47'),(7,'testlogin@test.com','$2a$10$etfS3KO1p.UI6WkAzoCkbu9ywURwaqLDosFTACido3rWPLTgAglYe','Test','User',NULL,'TENANT',NULL,1,'2025-12-23 04:31:25','2025-12-23 04:31:25'),(8,'hieucreasic@gmail.com','$2a$10$qN0ux0FdmkpR2PPVt8Ub8ubpgFuGmLOjYE3FQcp5z9RuGvkgHVZHO','Hieu','Dang','1234567889','LANDLORD',NULL,1,'2025-12-23 04:32:41','2025-12-23 04:32:41'),(9,'propertymanager@test.com','$2a$10$4vbNPsuJGR.MZn7fzU2g.uLTtbvic/UZF2d.Yl0nIZVnOYVH1/coi','bele','bele','090909112','PROPERTY_MANAGER',NULL,1,'2026-01-05 05:59:05','2026-01-05 05:59:05');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-07 14:52:06
