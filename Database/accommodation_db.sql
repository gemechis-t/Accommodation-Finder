CREATE DATABASE  IF NOT EXISTS `accommodation_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `accommodation_db`;
-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: accommodation_db
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `agent_messages`
--

DROP TABLE IF EXISTS `agent_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agent_messages` (
  `message_id` int NOT NULL AUTO_INCREMENT,
  `sender_id` int NOT NULL,
  `receiver_id` int NOT NULL,
  `property_id` int NOT NULL,
  `rental_request_id` int DEFAULT NULL,
  `message` text NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`),
  KEY `idx_agent_messages_receiver` (`receiver_id`,`is_read`),
  KEY `idx_agent_messages_property` (`property_id`),
  KEY `sender_id` (`sender_id`),
  KEY `rental_request_id` (`rental_request_id`),
  CONSTRAINT `agent_messages_ibfk_1` FOREIGN KEY (`sender_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `agent_messages_ibfk_2` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `agent_messages_ibfk_3` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `agent_messages_ibfk_4` FOREIGN KEY (`rental_request_id`) REFERENCES `rental_requests` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agent_messages`
--

LOCK TABLES `agent_messages` WRITE;
/*!40000 ALTER TABLE `agent_messages` DISABLE KEYS */;
/*!40000 ALTER TABLE `agent_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `agent_property_assignments`
--

DROP TABLE IF EXISTS `agent_property_assignments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agent_property_assignments` (
  `assignment_id` int NOT NULL AUTO_INCREMENT,
  `property_id` int NOT NULL,
  `owner_id` int NOT NULL,
  `agent_id` int NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `assigned_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assignment_id`),
  UNIQUE KEY `unique_property_agent` (`property_id`,`agent_id`),
  KEY `idx_agent_assignment` (`agent_id`,`status`),
  KEY `idx_owner_assignment` (`owner_id`,`status`),
  CONSTRAINT `agent_property_assignments_ibfk_1` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `agent_property_assignments_ibfk_2` FOREIGN KEY (`owner_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `agent_property_assignments_ibfk_3` FOREIGN KEY (`agent_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agent_property_assignments`
--

LOCK TABLES `agent_property_assignments` WRITE;
/*!40000 ALTER TABLE `agent_property_assignments` DISABLE KEYS */;
INSERT INTO `agent_property_assignments` VALUES (1,4,1,5,'ACTIVE','2026-12-20 10:26:26');
/*!40000 ALTER TABLE `agent_property_assignments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorites`
--

DROP TABLE IF EXISTS `favorites`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorites` (
  `favorite_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `property_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`favorite_id`),
  UNIQUE KEY `user_id` (`user_id`,`property_id`),
  KEY `property_id` (`property_id`),
  CONSTRAINT `favorites_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `favorites_ibfk_2` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorites`
--

LOCK TABLES `favorites` WRITE;
/*!40000 ALTER TABLE `favorites` DISABLE KEYS */;
INSERT INTO `favorites` VALUES (7,2,2,'2026-12-18 16:04:19'),(9,2,4,'2026-12-19 20:27:16'),(10,6,5,'2026-12-20 13:09:24');
/*!40000 ALTER TABLE `favorites` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inquiries`
--

DROP TABLE IF EXISTS `inquiries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inquiries` (
  `inquiry_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `property_id` int NOT NULL,
  `message` text NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `owner_reply` text,
  `replied_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`inquiry_id`),
  KEY `user_id` (`user_id`),
  KEY `property_id` (`property_id`),
  CONSTRAINT `inquiries_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `inquiries_ibfk_2` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inquiries`
--

LOCK TABLES `inquiries` WRITE;
/*!40000 ALTER TABLE `inquiries` DISABLE KEYS */;
INSERT INTO `inquiries` VALUES (1,2,2,'hello i am interested in this property and i want to know more about the property','2026-12-19 16:59:06','what....','2026-12-19 18:30:52');
/*!40000 ALTER TABLE `inquiries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `title` varchar(150) NOT NULL,
  `message` text NOT NULL,
  `notification_type` varchar(50) NOT NULL,
  `related_id` int DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `idx_notification_user` (`user_id`),
  KEY `idx_notification_read` (`user_id`,`is_read`),
  KEY `idx_notification_date` (`created_at`),
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,1,'New Rental Request','A seeker has submitted a rental request for your property (Property ID: 4).','RENTAL_REQUEST',4,0,'2026-12-20 10:48:49'),(2,1,'New Rental Request','A seeker has submitted a rental request for your property (Property ID: 4).','RENTAL_REQUEST',4,0,'2026-12-20 11:01:47'),(3,1,'New Rental Request','A seeker has submitted a rental request for your property (Property ID: 4).','RENTAL_REQUEST',4,1,'2026-12-20 11:02:49'),(4,7,'Rental Request Rejected','Your rental request for Modern Apartment in Bole has been rejected because the property is no longer available or the owner declined your request.','RENTAL_STATUS',4,0,'2026-12-20 11:03:36'),(5,7,'Rental Request Accepted','Congratulations! Your rental request for Modern Apartment in Bole has been accepted by the owner.','RENTAL_STATUS',4,0,'2026-12-20 11:03:36'),(6,2,'Rental Request Rejected','Your rental request for Modern Apartment in Bole has been rejected because the property is no longer available or the owner declined your request.','RENTAL_STATUS',4,0,'2026-12-20 11:03:36'),(7,2,'Rental Request Rejected','Your rental request for Modern Apartment in Bole has been rejected because the property is no longer available or the owner declined your request.','RENTAL_STATUS',4,0,'2026-12-20 11:03:36'),(8,1,'New Rental Request','A seeker has submitted a rental request for your property (Property ID: 5).','RENTAL_REQUEST',5,1,'2026-12-20 13:11:28'),(9,6,'Rental Request Accepted','Congratulations! Your rental request for modern house in diredawa has been accepted by the owner.','RENTAL_STATUS',5,0,'2026-12-22 11:01:39');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `properties`
--

DROP TABLE IF EXISTS `properties`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `properties` (
  `property_id` int NOT NULL AUTO_INCREMENT,
  `owner_id` int NOT NULL,
  `title` varchar(150) NOT NULL,
  `description` text,
  `property_type` enum('HOUSE','APARTMENT','ROOM','VILLA') NOT NULL,
  `location` varchar(150) NOT NULL,
  `city` varchar(100) NOT NULL,
  `monthly_price` decimal(12,2) NOT NULL,
  `bedrooms` int DEFAULT '0',
  `bathrooms` int DEFAULT '0',
  `status` enum('AVAILABLE','RENTED','INACTIVE') DEFAULT 'AVAILABLE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `image_path` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`property_id`),
  KEY `owner_id` (`owner_id`),
  CONSTRAINT `properties_ibfk_1` FOREIGN KEY (`owner_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `properties`
--

LOCK TABLES `properties` WRITE;
/*!40000 ALTER TABLE `properties` DISABLE KEYS */;
INSERT INTO `properties` VALUES (2,1,'MODERN HOUSE NEAR ADAMA POST OFFICE','Beautiful house at the center of the city','HOUSE','post office','Adama',21000.00,3,1,'INACTIVE','2026-12-18 10:30:22','1fdbadd7-2ee4-40d2-9f04-15f4b12efe7b.jpg'),(3,1,'Luxury Apartment','A beautiful apartment for  rental','APARTMENT','circle','bishoftu',7000.00,1,1,'INACTIVE','2026-12-18 12:09:23','70da48ae-9c47-454a-81a7-d33e90364d4d.jpg'),(4,1,'Modern Apartment in Bole','','APARTMENT','Bole,near Edna Mall','Addis Abeba',15000.00,2,1,'RENTED','2026-12-19 20:19:17','340b1015-3e20-43f4-92a5-0774d9a9bb09.jpg'),(5,1,'modern house in diredawa','beautiful house to live in in center of love city','HOUSE','kezira distinct','Dire Dawa',9000.00,3,2,'RENTED','2026-12-20 13:08:46','3ce227a4-a2a4-4065-9c9e-4013c8957f41.jpg'),(6,1,'modern house in nekemte','beautiful house near the wollega univversity','HOUSE','campus area','nekemte',6000.00,3,2,'AVAILABLE','2026-12-22 11:07:10','c88584ed-e521-4cf6-bacf-37c1e5e6db14.jpg');
/*!40000 ALTER TABLE `properties` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_images`
--

DROP TABLE IF EXISTS `property_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `property_images` (
  `image_id` int NOT NULL AUTO_INCREMENT,
  `property_id` int NOT NULL,
  `image_path` varchar(255) NOT NULL,
  PRIMARY KEY (`image_id`),
  KEY `property_id` (`property_id`),
  CONSTRAINT `property_images_ibfk_1` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_images`
--

LOCK TABLES `property_images` WRITE;
/*!40000 ALTER TABLE `property_images` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_reviews`
--

DROP TABLE IF EXISTS `property_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `property_reviews` (
  `review_id` int NOT NULL AUTO_INCREMENT,
  `property_id` int NOT NULL,
  `user_id` int NOT NULL,
  `rating` tinyint NOT NULL,
  `review_text` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_id`),
  UNIQUE KEY `unique_user_property` (`user_id`,`property_id`),
  KEY `fk_review_property` (`property_id`),
  CONSTRAINT `fk_review_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_review_rating` CHECK ((`rating` between 1 and 5))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_reviews`
--

LOCK TABLES `property_reviews` WRITE;
/*!40000 ALTER TABLE `property_reviews` DISABLE KEYS */;
INSERT INTO `property_reviews` VALUES (1,2,2,5,'it cost is amazing','2026-12-19 19:02:29'),(2,5,6,3,'wow its cool','2026-12-20 13:10:46'),(3,6,7,2,'its good but the rooms are too small ....','2026-12-22 11:11:36');
/*!40000 ALTER TABLE `property_reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rental_requests`
--

DROP TABLE IF EXISTS `rental_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rental_requests` (
  `request_id` int NOT NULL AUTO_INCREMENT,
  `property_id` int NOT NULL,
  `seeker_id` int NOT NULL,
  `owner_id` int NOT NULL,
  `message` text,
  `status` enum('PENDING','ACCEPTED','REJECTED') DEFAULT 'PENDING',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`request_id`),
  KEY `property_id` (`property_id`),
  KEY `seeker_id` (`seeker_id`),
  KEY `owner_id` (`owner_id`),
  CONSTRAINT `rental_requests_ibfk_1` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`),
  CONSTRAINT `rental_requests_ibfk_2` FOREIGN KEY (`seeker_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `rental_requests_ibfk_3` FOREIGN KEY (`owner_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rental_requests`
--

LOCK TABLES `rental_requests` WRITE;
/*!40000 ALTER TABLE `rental_requests` DISABLE KEYS */;
INSERT INTO `rental_requests` VALUES (1,2,2,1,'','REJECTED','2026-12-18 11:22:08'),(2,2,2,1,'','REJECTED','2026-12-18 11:22:57'),(3,2,2,1,'Hello, I am interested in renting this property.\r\nPlease let me know if it is still available.\r\nThank you.','ACCEPTED','2026-12-18 11:26:58'),(4,3,2,1,'Hello, I am interested in renting this apartment.\r\nPlease let me know if it is available.\r\nThank you.','ACCEPTED','2026-12-18 12:11:56'),(5,3,3,1,'Hello, I am also interested in renting this apartment.\r\nPlease contact me with more information.\r\nThank you.','REJECTED','2026-12-18 12:15:03'),(6,4,2,1,'hello am interested in this property','REJECTED','2026-12-20 10:45:51'),(7,4,2,1,'hello i am interested in this property','REJECTED','2026-12-20 10:48:49'),(8,4,7,1,'hello i request...','ACCEPTED','2026-12-20 11:01:47'),(9,4,7,1,'hello i request also...','REJECTED','2026-12-20 11:02:49'),(10,5,6,1,'hello i am interested in this house','ACCEPTED','2026-12-20 13:11:28');
/*!40000 ALTER TABLE `rental_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reports`
--

DROP TABLE IF EXISTS `reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reports` (
  `report_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `property_id` int NOT NULL,
  `reason` text NOT NULL,
  `status` enum('PENDING','REVIEWED','RESOLVED') DEFAULT 'PENDING',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`report_id`),
  KEY `user_id` (`user_id`),
  KEY `property_id` (`property_id`),
  CONSTRAINT `reports_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `reports_ibfk_2` FOREIGN KEY (`property_id`) REFERENCES `properties` (`property_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reports`
--

LOCK TABLES `reports` WRITE;
/*!40000 ALTER TABLE `reports` DISABLE KEYS */;
INSERT INTO `reports` VALUES (1,2,4,'i gonna explain why i report this property.....','REVIEWED','2026-12-20 06:47:34'),(2,7,6,'i report this property because it have sold first and the owner is ........','REVIEWED','2026-12-22 11:14:56');
/*!40000 ALTER TABLE `reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `role` enum('SEEKER','OWNER','AGENT','ADMIN') NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `account_status` enum('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Test User','testuser@gmail.com','$2a$12$hRdsiAgvGL71ib86QE4Ae.pM/SG0dVA7zPM2o.CUkjb2Q/U5nI4pa','0912345678','OWNER','2026-12-17 20:42:36','ACTIVE'),(2,'Gemechis Tesfaye','gemechistesfaye023@gmail.com','$2a$12$CcKh3DZNmNxgPA/pk8tImeGhNFVul3J/puQggIpFwnpAEuTl/d416','0917172434','SEEKER','2026-12-18 10:31:36','ACTIVE'),(3,'Second Test Seeker','secondseeker@gmail.com','$2a$12$/zjbJNeNsfBQkbVP8nciYOI3y7A.fQrwmP5WTwbyIGwvis2/tRwhu','0917172434','SEEKER','2026-12-18 12:14:23','ACTIVE'),(4,'admin','admin@gmail.com','$2a$12$WFCfFOd6sS2SDApya0jqRONJq3kQ/EDCd0WUhuia6udiMCyu/SwZm','0909090909','ADMIN','2026-12-20 06:54:42','ACTIVE'),(5,'agent','agent@gmail.com','$2a$12$SYT0SEUQt17dQTXU6TbH4.fMElS8fXGAd7vPWlnXTRtHRQg8ljX5O','0912131415','AGENT','2026-12-20 10:13:44','ACTIVE'),(6,'seeker 1','seeker1@gmail.com','$2a$12$B7yFSFq7YIL0Ev5ztXtrze3Ofg9x5eAGbJ6qeP49o2im3vomadK4W','0911111111','SEEKER','2026-12-20 11:00:16','ACTIVE'),(7,'seeker2','seeker2@gmail.com','$2a$12$jyBXVUwUQL9PTUaknEVnHuq3FivKmAW3JIcaR7NR2uxsslWr82zoO','0922222222','SEEKER','2026-12-20 11:01:06','ACTIVE');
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

-- Dump completed on 2026-12-25  0:37:25
