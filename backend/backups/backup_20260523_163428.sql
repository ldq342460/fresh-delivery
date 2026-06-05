-- MySQL dump 10.13  Distrib 8.0.34, for Win64 (x86_64)
--
-- Host: localhost    Database: fresh_delivery
-- ------------------------------------------------------
-- Server version	8.0.34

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
-- Table structure for table `addresses`
--

DROP TABLE IF EXISTS `addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '收货人',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `province` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `city` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `district` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `detail` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `addresses`
--

LOCK TABLES `addresses` WRITE;
/*!40000 ALTER TABLE `addresses` DISABLE KEYS */;
INSERT INTO `addresses` VALUES (1,1,'张三','13800000001','河北省','保定市','莲池区','天鹅小区3号楼201室',1,'2026-02-25 22:35:14','2026-02-25 22:35:14',0,NULL,NULL),(2,1,'张三公司','13800000001','河北省','保定市','竞秀区','朝阳大街科技园B座508',0,'2026-02-25 22:35:14','2026-02-25 22:35:14',0,NULL,NULL),(3,2,'李四','13800000002','河北省','保定市','高新区','碧桂园花园小区8栋1单元302',1,'2026-02-25 22:35:14','2026-02-25 22:35:14',0,NULL,NULL),(4,3,'lzz','18307852530','广西壮族自治区','桂林市','灵川县','桂林电子科技大学花江校区',1,'2026-03-03 11:43:27','2026-03-05 15:38:41',0,NULL,NULL),(5,3,'bzz','18307852530','广西壮族自治区','桂林市','灵川县','桂林电子科技大学(花江校区)-图书馆',0,'2026-04-23 15:54:43','2026-04-23 15:54:43',0,25.313278,110.418404),(6,5,'ldq','18307852530','广西壮族自治区','桂林市','灵川县','桂林电子科技大学(花江校区)文科楼',0,'2026-04-24 15:19:52','2026-04-24 15:19:52',0,25.312628,110.416366),(7,3,'bzz','18477286068','广西壮族自治区','桂林市','七星区','广西师范大学(育才校区)',0,'2026-04-24 20:33:19','2026-04-24 20:33:19',0,25.26469230530079,110.32728012176513),(8,5,'luff','18477236068','广西壮族自治区','桂林市','灵川县','桂林电子科技大学商学院',1,'2026-05-22 22:37:04','2026-05-22 22:37:07',0,25.312917709350597,110.4165573120117);
/*!40000 ALTER TABLE `addresses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admins`
--

DROP TABLE IF EXISTS `admins`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admins` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'admin' COMMENT 'super_admin/admin',
  `status` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admins`
--

LOCK TABLES `admins` WRITE;
/*!40000 ALTER TABLE `admins` DISABLE KEYS */;
INSERT INTO `admins` VALUES (1,'admin','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','超级管理员','super_admin',1,'2026-02-25 22:35:14','2026-03-03 16:09:36',0);
/*!40000 ALTER TABLE `admins` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `banners`
--

DROP TABLE IF EXISTS `banners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banners` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `image` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `link` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banners`
--

LOCK TABLES `banners` WRITE;
/*!40000 ALTER TABLE `banners` DISABLE KEYS */;
INSERT INTO `banners` VALUES (1,'🥬 新鲜蔬菜直供，品质保证','/uploads/2026/03/27/5cb8e406d21f4050a9a1cbef5b37b5bc.jpg','',1,1,'2026-02-25 22:35:14',0),(2,'🍎 今日特价水果，限时抢购','/uploads/2026/03/27/ababf149370a44a498e059d099705022.jpg','',2,1,'2026-02-25 22:35:14',0),(3,'🥩 优质肉类精选，放心购买','/uploads/2026/03/27/0fc8c0f178464fb79a5e40c8a863ad4c.jpg','',3,1,'2026-02-25 22:35:14',0),(4,'线下门店','/uploads/2026/04/27/e7ddf40d4a03459597e2a1d65df4b277.jpg','',4,1,'2026-04-27 16:03:30',0);
/*!40000 ALTER TABLE `banners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  `selected` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` VALUES (30,4,6,3,1,'2026-04-21 20:08:13','2026-04-22 22:30:52'),(31,4,9,1,1,'2026-04-21 20:08:18','2026-04-21 20:08:18');
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `icon` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图标',
  `color` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '颜色',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'蔬菜','🥬','#4CAF50',1,1,'2026-02-25 22:35:14',0),(2,'水果','🍎','#FF5722',2,1,'2026-02-25 22:35:14',0),(3,'肉类','🥩','#F44336',3,1,'2026-02-25 22:35:14',0),(4,'海鲜','🦐','#2196F3',4,1,'2026-02-25 22:35:14',0),(5,'蛋品','🥚','#FFC107',5,1,'2026-02-25 22:35:14',0),(6,'豆制品','🫘','#9C27B0',6,1,'2026-02-25 22:35:14',0),(7,'粮油','🌾','#FF9800',7,1,'2026-02-25 22:35:14',0),(8,'乳品','🥛','#00BCD4',8,1,'2026-02-25 22:35:14',0);
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coupons`
--

DROP TABLE IF EXISTS `coupons`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` tinyint NOT NULL COMMENT '1满减 2折扣',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '满减金额',
  `discount` decimal(3,1) DEFAULT NULL COMMENT '折扣值',
  `min_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total` int NOT NULL DEFAULT '100',
  `remain` int NOT NULL DEFAULT '100',
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coupons`
--

LOCK TABLES `coupons` WRITE;
/*!40000 ALTER TABLE `coupons` DISABLE KEYS */;
INSERT INTO `coupons` VALUES (1,1,'新人专享满20减5',1,5.00,NULL,20.00,1000,990,'2026-02-25 22:35:14','2026-03-27 22:35:14',1,'2026-02-25 22:35:14',0),(2,1,'满50减10优惠券',1,10.00,NULL,50.00,500,485,'2026-02-25 22:35:14','2026-03-27 22:35:14',1,'2026-02-25 22:35:14',0),(3,1,'满100减20优惠券',1,20.00,NULL,100.00,200,196,'2026-02-25 22:35:14','2026-03-27 22:35:14',0,'2026-02-25 22:35:14',0),(4,1,'新人满减',1,10.00,NULL,20.00,100,98,'2026-04-21 11:20:28','2026-05-21 11:20:28',1,'2026-04-21 19:20:28',0),(5,3,'新人不才',1,15.00,NULL,20.00,10,8,'2026-04-21 11:30:43','2026-05-21 11:30:43',1,'2026-04-21 19:30:43',0),(6,1,'111',1,100.00,NULL,150.00,100,99,'2026-04-22 14:03:07','2026-04-24 23:59:59',0,'2026-04-22 22:03:08',0);
/*!40000 ALTER TABLE `coupons` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `deliveries`
--

DROP TABLE IF EXISTS `deliveries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `deliveries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `rider_id` bigint NOT NULL,
  `pickup_time` datetime DEFAULT NULL,
  `deliver_time` datetime DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待取货 1配送中 2已送达',
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '异常说明',
  `pickup_photo` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '取货凭证照片',
  `photo` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '送达照片',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`),
  KEY `idx_rider` (`rider_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='配送记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `deliveries`
--

LOCK TABLES `deliveries` WRITE;
/*!40000 ALTER TABLE `deliveries` DISABLE KEYS */;
INSERT INTO `deliveries` VALUES (1,1,1,'2026-02-20 22:35:14','2026-02-20 22:35:14',2,NULL,NULL,NULL,'2026-02-25 22:35:14','2026-02-25 22:35:14'),(2,2,2,'2026-02-22 22:35:14','2026-02-22 22:35:14',2,NULL,NULL,NULL,'2026-02-25 22:35:14','2026-02-25 22:35:14'),(3,3,1,'2026-02-24 22:35:14',NULL,1,NULL,NULL,NULL,'2026-02-25 22:35:14','2026-02-25 22:35:14'),(4,6,2,'2026-02-24 22:35:14','2026-02-24 22:35:14',2,NULL,NULL,NULL,'2026-02-25 22:35:14','2026-02-25 22:35:14'),(5,4,3,'2026-02-25 23:20:50','2026-02-25 23:20:59',2,NULL,NULL,NULL,'2026-02-25 23:20:26','2026-02-25 23:20:58'),(6,17,3,NULL,'2026-03-05 11:30:58',2,NULL,NULL,NULL,'2026-03-04 15:14:23','2026-03-05 11:30:58'),(7,16,3,'2026-03-05 14:54:36','2026-03-05 15:39:38',2,NULL,NULL,NULL,'2026-03-05 14:52:27','2026-03-05 15:39:37'),(8,18,3,NULL,'2026-03-08 16:02:15',2,NULL,NULL,NULL,'2026-03-05 15:39:18','2026-03-08 16:02:14'),(9,20,3,NULL,'2026-03-08 22:01:52',2,NULL,NULL,NULL,'2026-03-08 22:01:48','2026-03-08 22:01:52'),(10,5,3,NULL,'2026-03-27 11:01:49',2,NULL,NULL,NULL,'2026-03-09 11:45:15','2026-03-27 11:01:49'),(11,19,3,'2026-03-09 12:13:05','2026-03-24 15:38:08',2,NULL,'/uploads/2026/03/09/5716828cd47b4212b057f2390260fc84.jpg',NULL,'2026-03-09 12:09:32','2026-03-24 15:38:08'),(12,22,3,NULL,'2026-03-24 15:35:38',2,NULL,NULL,NULL,'2026-03-18 12:08:47','2026-03-24 15:35:38'),(13,21,3,'2026-03-24 15:38:47','2026-03-24 15:38:53',2,NULL,NULL,NULL,'2026-03-24 15:38:33','2026-03-24 15:38:53'),(14,25,3,NULL,'2026-03-27 11:01:45',2,NULL,NULL,NULL,'2026-03-24 19:10:31','2026-03-27 11:01:44'),(15,26,3,'2026-03-24 19:10:41','2026-03-24 19:10:51',2,NULL,NULL,NULL,'2026-03-24 19:10:32','2026-03-24 19:10:50'),(16,27,3,NULL,'2026-03-27 11:01:41',2,NULL,NULL,NULL,'2026-03-27 11:01:38','2026-03-27 11:01:41'),(17,28,3,'2026-03-27 21:13:48','2026-04-24 15:22:42',2,NULL,NULL,NULL,'2026-03-27 21:13:19','2026-04-24 15:22:41'),(18,29,3,'2026-03-28 21:50:29','2026-03-28 21:50:33',2,NULL,NULL,NULL,'2026-03-28 21:50:19','2026-03-28 21:50:33'),(19,32,3,'2026-04-23 14:35:07','2026-04-23 21:57:27',2,NULL,NULL,NULL,'2026-03-30 14:54:48','2026-04-23 21:57:27'),(20,23,3,NULL,'2026-04-24 15:22:47',2,NULL,NULL,NULL,'2026-04-23 22:17:29','2026-04-24 15:22:46'),(21,33,3,NULL,'2026-04-24 15:22:38',2,NULL,NULL,NULL,'2026-04-23 22:17:31','2026-04-24 15:22:38'),(22,34,3,'2026-04-24 15:22:30','2026-04-24 15:22:33',2,NULL,NULL,NULL,'2026-04-24 15:22:11','2026-04-24 15:22:33'),(23,50,3,'2026-05-08 11:47:23',NULL,1,NULL,NULL,NULL,'2026-04-24 20:35:08','2026-05-08 11:47:22'),(24,40,3,NULL,NULL,0,NULL,NULL,NULL,'2026-04-24 20:39:56','2026-04-24 20:39:56'),(25,41,3,NULL,NULL,0,NULL,NULL,NULL,'2026-04-24 20:40:00','2026-04-24 20:40:00'),(26,53,3,'2026-05-22 22:39:04','2026-05-22 22:39:13',2,NULL,'/uploads/2026/05/22/ab911d8aa1034d70a6a4fbbb10938a77.jpg',NULL,'2026-05-22 22:38:15','2026-05-22 22:39:13'),(27,52,3,'2026-05-22 22:50:09','2026-05-22 22:50:17',2,NULL,'/uploads/2026/05/22/872cffd41363428ab0526808063ab9e7.jpg','/uploads/2026/05/22/a698c073caa840b799776241ff19e82e.jpg','2026-05-22 22:49:58','2026-05-22 22:50:16');
/*!40000 ALTER TABLE `deliveries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorites`
--

DROP TABLE IF EXISTS `favorites`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorites` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorites`
--

LOCK TABLES `favorites` WRITE;
/*!40000 ALTER TABLE `favorites` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorites` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory_logs`
--

DROP TABLE IF EXISTS `inventory_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `change` int NOT NULL COMMENT '变动数量(正增负减)',
  `before_qty` int NOT NULL,
  `after_qty` int NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'order/cancel/adjust/check',
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `operator` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存变动记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory_logs`
--

LOCK TABLES `inventory_logs` WRITE;
/*!40000 ALTER TABLE `inventory_logs` DISABLE KEYS */;
INSERT INTO `inventory_logs` VALUES (1,1,-1,100,99,'order','订单号: 202603032204499263',NULL,'2026-03-03 22:04:49'),(2,4,-1,200,199,'order','订单号: 202603032209200906',NULL,'2026-03-03 22:09:20'),(3,6,-7,120,113,'order','订单号: 202603032209200906',NULL,'2026-03-03 22:09:20'),(4,4,-1,199,198,'order','订单号: 202603041449213551',NULL,'2026-03-04 14:49:21'),(5,6,-1,113,112,'order','订单号: 202603041449213551',NULL,'2026-03-04 14:49:21'),(6,6,-2,112,110,'order','订单号: 202603051538550471',NULL,'2026-03-05 15:38:55'),(7,6,-1,110,109,'order','订单号: 202603081602414850',NULL,'2026-03-08 16:02:41'),(8,21,-1,25,24,'order','订单号: 202603081602414850',NULL,'2026-03-08 16:02:41'),(9,6,-1,109,108,'order','订单号: 202603082159296638',NULL,'2026-03-08 21:59:29'),(10,6,-1,108,107,'order','订单号: 202603082203007548',NULL,'2026-03-08 22:03:00'),(11,6,-1,107,106,'order','订单号: 202603082220299435',NULL,'2026-03-08 22:20:29'),(12,6,-1,106,105,'order','订单号: 202603092131299672',NULL,'2026-03-09 21:31:29'),(13,6,-1,105,104,'order','订单号: 202603102122551733',NULL,'2026-03-10 21:22:55'),(14,14,-23,25,2,'adjust','库存盘点调整',NULL,'2026-03-20 20:43:49'),(15,6,-1,104,103,'order','订单号: 202603202047576317',NULL,'2026-03-20 20:47:57'),(16,6,-2,103,101,'order','订单号: 202603241909443684',NULL,'2026-03-24 19:09:44'),(17,14,-1,2,1,'order','订单号: 202603271100478419',NULL,'2026-03-27 11:00:47'),(18,14,1,1,2,'refund','退款回滚，订单号: 202603271100478419',NULL,'2026-03-27 11:13:25'),(19,14,18,2,20,'adjust','手动调整',NULL,'2026-03-27 20:08:01'),(20,23,-1,20,19,'order','订单号: 202603272112139395',NULL,'2026-03-27 21:12:13'),(21,6,-1,101,100,'order','订单号: 202603282149424793',NULL,'2026-03-28 21:49:42'),(22,23,-1,19,18,'order','订单号: 202603301337286987',NULL,'2026-03-30 13:37:28'),(23,6,-1,100,99,'order','订单号: 202603301338566837',NULL,'2026-03-30 13:38:56'),(24,6,-3,99,96,'order','订单号: 202603301454030193',NULL,'2026-03-30 14:54:03'),(25,4,-2,198,196,'order','订单号: 202603311939185207',NULL,'2026-03-31 19:39:18'),(26,5,-8,90,82,'order','订单号: 202603311939185207',NULL,'2026-03-31 19:39:18'),(27,1,-3,99,96,'order','订单号: 202604241520428669',NULL,'2026-04-24 15:20:42'),(28,23,-1,18,17,'order','订单号: 202604241530016274',NULL,'2026-04-24 15:30:01'),(29,23,-5,17,12,'order','订单号: 202604241532439200',NULL,'2026-04-24 15:32:43'),(30,23,-3,12,9,'order','订单号: 202604241547560653',NULL,'2026-04-24 15:47:56'),(31,10,-6,50,44,'order','订单号: 202604241613396261',NULL,'2026-04-24 16:13:39'),(32,23,-2,9,7,'order','订单号: 202604241819399694',NULL,'2026-04-24 18:19:39'),(33,1,-1,96,95,'order','订单号: 202604241900537026',NULL,'2026-04-24 19:00:53'),(34,23,-3,7,4,'order','订单号: 202604241900537026',NULL,'2026-04-24 19:00:54'),(35,1,-2,95,93,'order','订单号: 202604241902442019',NULL,'2026-04-24 19:02:44'),(36,2,-3,80,77,'order','订单号: 202604241908106280',NULL,'2026-04-24 19:08:10'),(37,4,-1,196,195,'order','订单号: 202604241909373187',NULL,'2026-04-24 19:09:37'),(38,3,-5,150,145,'order','订单号: 202604241914473737',NULL,'2026-04-24 19:14:47'),(39,14,-3,20,17,'order','订单号: 202604241926060746',NULL,'2026-04-24 19:26:06'),(40,1,-1,93,92,'order','订单号: 202604241926373326',NULL,'2026-04-24 19:26:37'),(41,1,-1,92,91,'order','订单号: 202604241928505689',NULL,'2026-04-24 19:28:50'),(42,23,-2,4,2,'order','订单号: 202604241929453046',NULL,'2026-04-24 19:29:45'),(43,6,-1,96,95,'order','订单号: 202604241931330159',NULL,'2026-04-24 19:31:33'),(44,23,12,2,14,'adjust','库存盘点调整',NULL,'2026-04-24 20:10:19'),(45,6,-2,95,93,'order','订单号: 202604242033453696',NULL,'2026-04-24 20:33:45'),(46,1,1,91,92,'cancel','超时未支付自动取消: 202603032204499263',NULL,'2026-04-24 20:57:20'),(47,6,1,93,94,'cancel','超时未支付自动取消: 202603102122551733',NULL,'2026-04-24 20:57:20'),(48,1,1,92,93,'cancel','超时未支付自动取消: 202604241926373326',NULL,'2026-04-24 20:57:20'),(49,1,1,93,94,'cancel','超时未支付自动取消: 202604241928505689',NULL,'2026-04-24 20:57:20'),(50,23,2,14,16,'cancel','超时未支付自动取消: 202604241929453046',NULL,'2026-04-24 20:57:20'),(51,6,1,94,95,'cancel','超时未支付自动取消: 202604241931330159',NULL,'2026-04-24 20:57:20'),(52,6,-5,95,90,'order','订单号: 202605041433315816',NULL,'2026-05-04 14:33:31'),(53,23,9,16,25,'adjust','库存盘点调整',NULL,'2026-05-19 16:03:37'),(54,23,-1,25,24,'order','订单号: 202605222234510650',NULL,'2026-05-22 22:34:51'),(55,23,-1,24,23,'order','订单号: 202605222237227688',NULL,'2026-05-22 22:37:22');
/*!40000 ALTER TABLE `inventory_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `merchants`
--

DROP TABLE IF EXISTS `merchants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchants` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '店铺名称',
  `logo` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Logo URL',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系电话',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺描述',
  `notice` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺公告',
  `shop_address` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '店铺地址',
  `is_open` tinyint NOT NULL DEFAULT '1' COMMENT '营业状态 0打烊 1营业',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '审核状态 0待审核 1通过 2拒绝',
  `reject_reason` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '审核拒绝原因',
  `total_sales` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '总销售额',
  `total_orders` int NOT NULL DEFAULT '0' COMMENT '总订单数',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  `openid` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'openid',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `merchants`
--

LOCK TABLES `merchants` WRITE;
/*!40000 ALTER TABLE `merchants` DISABLE KEYS */;
INSERT INTO `merchants` VALUES (1,'社区生鲜超市','/uploads/2026/03/28/6c7315ac63254cd8ab08a3fc2a01a376.jpg','13800138001','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','新鲜直达，品质保证','最近上新有优惠，8.88折','广西壮族自治区桂林市灵川县桂林电子科技大学金鸡岭校区',1,1,NULL,1862.50,6,'2026-02-25 22:35:14','2026-05-19 20:14:26',0,NULL),(2,'ldq','/uploads/2026/03/28/e45a1393c42849e7b26c3ce6c6baec26.jpg','19580782268','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','','','',0,1,NULL,0.00,0,'2026-02-25 22:44:19','2026-04-28 22:20:47',0,NULL),(3,'lz','/uploads/2026/03/28/7dd6147d43314553b7aeed13abd8cb40.jpg','18307852530','$2a$10$LUIvrkgnN0.COeCBaqKf6.kWMeW.kUU550Iapv0xuyBVERQBWgcT.','','','',1,1,NULL,0.00,0,'2026-03-04 15:44:03','2026-03-28 20:39:24',0,NULL),(4,'绿色有机农场',NULL,'13900139001','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna','纯天然有机蔬果，无农药',NULL,NULL,1,1,NULL,0.00,0,'2026-03-04 16:03:26','2026-03-04 16:03:26',0,NULL),(5,'海鲜水产批发',NULL,'13700137001','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna','每日新鲜到货，源头直供',NULL,NULL,1,1,NULL,0.00,0,'2026-03-04 16:03:26','2026-03-04 16:03:26',0,NULL),(6,'龙湖下',NULL,'17485296314','$2a$10$zYAmGLFzpd0p4Pwcrj2Lae9d8PqOrNDdMjG4Aq2AIS46LlCJ6FpoS',NULL,NULL,NULL,0,1,'不符合入驻要求',0.00,0,'2026-03-09 20:53:09','2026-05-03 13:38:16',0,NULL),(7,'lll',NULL,'13411642256','$2a$10$34POEwSX5qH7BgNTbJHsKO8bLQyyZqSs1uGd5SLii/81RM5TCSLXC',NULL,NULL,NULL,0,1,NULL,0.00,0,'2026-04-28 19:23:33','2026-05-03 13:38:18',0,NULL),(8,'生猛海鲜',NULL,'18307852520','$2a$10$WhZ2htyk2/mUKmqBdhC0EOJSaCTYurwYW9Mv5.MRoC9U3pf5QhY7S',NULL,NULL,NULL,0,1,NULL,0.00,0,'2026-04-28 22:22:58','2026-05-03 13:38:17',0,NULL),(9,'略略略',NULL,'13800138003','$2a$10$HzZYLtk742.yYmKR9nArKeFHySSG2dMXlOVDoCXteVIPWkIc2Xx4i',NULL,NULL,NULL,0,1,NULL,0.00,0,'2026-04-29 19:34:12','2026-05-03 13:38:17',0,NULL);
/*!40000 ALTER TABLE `merchants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `messages`
--

DROP TABLE IF EXISTS `messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `messages` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `sender_role` tinyint NOT NULL COMMENT '发送者角色 1=用户 2=商户 3=骑手',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `receiver_role` tinyint NOT NULL COMMENT '接收者角色 1=用户 2=商户 3=骑手',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单ID（可为空）',
  `content` text NOT NULL COMMENT '消息内容',
  `msg_type` tinyint DEFAULT '1' COMMENT '消息类型 1=文本 2=图片',
  `is_read` tinyint DEFAULT '0' COMMENT '是否已读 0=未读 1=已读',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_sender` (`sender_id`,`sender_role`),
  KEY `idx_receiver` (`receiver_id`,`receiver_role`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户-商户-骑手聊天消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `messages`
--

LOCK TABLES `messages` WRITE;
/*!40000 ALTER TABLE `messages` DISABLE KEYS */;
INSERT INTO `messages` VALUES (1,3,1,3,3,22,'1',1,1,'2026-03-20 23:13:23',0),(2,3,1,1,2,25,'1',1,1,'2026-03-21 11:11:27',0),(3,3,1,1,2,22,'2',1,1,'2026-03-21 11:18:58',0),(4,1,1,1,2,NULL,'1',1,1,'2026-03-21 11:19:57',0),(5,3,1,1,2,25,'3',1,1,'2026-03-21 11:30:42',0),(6,1,2,3,1,NULL,'3',1,1,'2026-03-21 11:31:11',0),(7,3,1,3,3,28,'送到那了',1,1,'2026-03-28 17:59:37',0),(8,3,3,3,1,NULL,'快到了',1,1,'2026-03-28 18:00:05',0),(9,3,3,3,1,NULL,'快到了',1,1,'2026-03-28 18:15:14',0),(10,1,2,3,1,NULL,'11',1,1,'2026-03-28 18:16:39',0),(11,3,1,3,3,32,'你好',1,1,'2026-04-23 21:57:43',0),(12,3,1,3,3,32,'你好',1,1,'2026-04-23 21:58:02',0),(13,3,3,3,1,NULL,'1',1,1,'2026-04-23 21:58:07',0),(14,3,3,3,1,NULL,'不发货',1,1,'2026-04-23 21:59:15',0),(15,3,1,3,3,32,'哦',1,1,'2026-04-23 21:59:25',0),(16,3,1,3,3,32,'qqq',1,1,'2026-04-23 21:59:41',0),(17,3,3,3,1,NULL,'钱钱钱',1,1,'2026-04-23 21:59:49',0),(18,3,3,3,1,NULL,'1',1,1,'2026-04-23 22:00:20',0),(19,3,3,3,1,NULL,'1',1,1,'2026-04-23 22:00:24',0),(20,3,3,3,1,NULL,'1',1,1,'2026-04-23 22:11:46',0),(21,1,2,3,1,NULL,'1111',1,1,'2026-04-23 22:31:33',0),(22,1,2,3,1,NULL,'1',1,1,'2026-04-23 22:31:36',0),(23,1,2,3,1,NULL,'1',1,1,'2026-04-23 22:31:39',0),(24,1,2,3,1,NULL,'1',1,1,'2026-04-23 22:31:41',0),(25,1,2,3,1,NULL,'1',1,1,'2026-04-23 22:31:43',0),(26,1,2,3,1,NULL,'1',1,1,'2026-04-23 22:31:47',0),(27,3,1,3,3,33,'好的',1,0,'2026-05-22 22:18:14',0);
/*!40000 ALTER TABLE `messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `operation_logs`
--

DROP TABLE IF EXISTS `operation_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operation_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `operator_role` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'admin/merchant/user',
  `operator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作人名称',
  `operator` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `module` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `action` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ip` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作描述',
  `result` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SUCCESS' COMMENT 'SUCCESS/FAIL',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `operation_logs`
--

LOCK TABLES `operation_logs` WRITE;
/*!40000 ALTER TABLE `operation_logs` DISABLE KEYS */;
INSERT INTO `operation_logs` VALUES (1,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-04-29 20:35:32','审核商户状态变更','SUCCESS'),(2,1,'admin','超级管理员','超级管理员','admin','骑手管理','UPDATE','0:0:0:0:0:0:0:1','2026-04-29 20:35:43','修改骑手状态','SUCCESS'),(3,1,'admin','超级管理员','超级管理员','admin','用户管理','UPDATE','0:0:0:0:0:0:0:1','2026-04-29 20:35:53','修改用户状态（禁用/启用）','SUCCESS'),(4,1,'admin','超级管理员','超级管理员','admin','订单管理','CANCEL',NULL,'2026-04-29 20:37:53','取消订单[30]','SUCCESS'),(5,1,'admin','超级管理员','超级管理员','admin','订单管理','CANCEL',NULL,'2026-04-29 20:39:51','取消订单[45]','SUCCESS'),(6,1,'admin','超级管理员','超级管理员','admin','数据库备份','BACKUP',NULL,'2026-04-29 21:53:40','创建备份文件：backup_20260429_215339.sql','SUCCESS'),(7,1,'admin','超级管理员','超级管理员','admin','数据库备份','BACKUP',NULL,'2026-04-29 21:53:50','创建备份文件：backup_20260429_215349.sql','SUCCESS'),(8,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-03 13:38:17','审核商户状态变更','SUCCESS'),(9,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-03 13:38:18','审核商户状态变更','SUCCESS'),(10,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-03 13:38:18','审核商户状态变更','SUCCESS'),(11,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-03 13:38:19','审核商户状态变更','SUCCESS'),(12,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-05 20:02:14','审核商户状态变更','SUCCESS'),(13,1,'admin','超级管理员','超级管理员','admin','商户管理','AUDIT','0:0:0:0:0:0:0:1','2026-05-05 20:02:15','审核商户状态变更','SUCCESS'),(14,1,'admin','超级管理员','超级管理员','admin','用户管理','UPDATE','0:0:0:0:0:0:0:1','2026-05-19 15:53:53','修改用户状态（禁用/启用）','SUCCESS'),(15,1,'admin','超级管理员','超级管理员','admin','用户管理','UPDATE','0:0:0:0:0:0:0:1','2026-05-19 15:53:54','修改用户状态（禁用/启用）','SUCCESS'),(16,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[contact_phone]值为400-000-0000','SUCCESS'),(17,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[site_logo]值为','SUCCESS'),(18,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[site_name]值为社区生鲜1','SUCCESS'),(19,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[about_us]值为专注社区生鲜配送，品质保证，30分钟送达。','SUCCESS'),(20,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[contact_qq]值为','SUCCESS'),(21,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[delivery_fee]值为3.00','SUCCESS'),(22,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[rider_unit_price]值为3.00','SUCCESS'),(23,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[free_delivery]值为30.00','SUCCESS'),(24,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[order_timeout]值为30','SUCCESS'),(25,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:20','修改配置项[low_stock_alert]值为10','SUCCESS'),(26,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[contact_phone]值为400-000-0000','SUCCESS'),(27,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[contact_qq]值为','SUCCESS'),(28,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[site_logo]值为','SUCCESS'),(29,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[delivery_fee]值为3.00','SUCCESS'),(30,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[about_us]值为专注社区生鲜配送，品质保证，30分钟送达。','SUCCESS'),(31,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[site_name]值为社区生鲜','SUCCESS'),(32,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[free_delivery]值为30.00','SUCCESS'),(33,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[rider_unit_price]值为3.00','SUCCESS'),(34,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[order_timeout]值为30','SUCCESS'),(35,1,'admin','超级管理员','超级管理员','admin','系统配置','UPDATE',NULL,'2026-05-23 16:32:28','修改配置项[low_stock_alert]值为10','SUCCESS');
/*!40000 ALTER TABLE `operation_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称快照',
  `product_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `spec` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单商品明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,1,'新鲜菠菜','🥬','500g/份',3.80,2,7.60),(2,1,6,'红富士苹果','🍎','1000g/份',12.80,1,12.80),(3,1,10,'猪里脊肉','🥩','500g/份',28.00,1,28.00),(4,2,11,'鸡胸肉','🍗','500g/份',18.50,1,18.50),(5,2,15,'土鸡蛋','🥚','30枚/盒',28.00,0,0.00),(6,3,8,'新鲜草莓','🍓','250g/盒',18.80,2,37.60),(7,3,16,'纯牛奶','🥛','250ml*12盒',32.00,1,32.00),(8,4,7,'进口香蕉','🍌','500g/份',6.50,2,13.00),(9,4,9,'橙子','🍊','1000g/份',9.90,1,9.90),(10,4,4,'胡萝卜','🥕','500g/份',3.20,2,6.40),(11,5,8,'新鲜草莓','🍓','250g/盒',18.80,1,18.80),(12,6,1,'新鲜菠菜','🥬','500g/份',3.80,2,7.60),(13,6,3,'本地白菜','🥬','1000g/份',4.50,1,4.50),(14,6,15,'土鸡蛋','🥚','30枚/盒',28.00,1,28.00),(23,15,1,'新鲜菠菜','🥬','500g/份',3.80,1,3.80),(24,16,4,'胡萝卜','🥕','500g/份',3.20,1,3.20),(25,16,6,'红富士苹果','🍎','1000g/份',12.80,7,89.60),(26,17,4,'胡萝卜','🥕','500g/份',3.20,1,3.20),(27,17,6,'红富士苹果','🍎','1000g/份',12.80,1,12.80),(28,18,6,'红富士苹果','🍎','1000g/份',12.80,2,25.60),(29,19,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(30,19,21,'基围虾','/uploads/2026/03/07/bc938a4c9d0a45ad832e4cabb1216450.jpg','500g/份',48.00,1,48.00),(31,20,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(32,21,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(33,22,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(34,23,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(35,24,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(36,25,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(37,26,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,2,25.60),(38,27,14,'鲜鱼',NULL,'1条/份',25.00,1,25.00),(39,28,23,'水果捞','/uploads/2026/03/27/a7e08de11d604f6386b8c964d382a8b9.jpg','500g/份',10.00,1,10.00),(40,29,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(41,30,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,1,10.00),(42,31,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(43,32,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,3,38.40),(44,33,4,'胡萝卜','/uploads/2026/03/27/5e1cda6e143f4d3bafd17b611d73a913.jpg','500g/份',3.20,2,6.40),(45,33,5,'新鲜黄瓜','/uploads/2026/03/27/3f1324f098e04627b598726e57bab358.jpg','500g/份',4.00,8,32.00),(46,34,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg','500g/份',3.80,3,11.40),(47,35,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,1,10.00),(48,36,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,5,50.00),(49,37,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,3,30.00),(50,38,10,'猪里脊肉','/uploads/2026/03/28/945c0b34a24b4b8f9617dc90ee7bdf93.jpg','500g/份',28.00,6,168.00),(51,39,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,2,20.00),(52,40,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg','500g/份',3.80,1,3.80),(53,40,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,3,30.00),(54,41,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg','500g/份',3.80,2,7.60),(55,42,2,'有机西兰花','/uploads/2026/03/27/8df0bf94ec2542a4857a0542f57c16c2.jpg','1个/份',8.90,3,26.70),(56,43,4,'胡萝卜','/uploads/2026/03/27/5e1cda6e143f4d3bafd17b611d73a913.jpg','500g/份',3.20,1,3.20),(57,44,3,'本地白菜','/uploads/2026/03/27/49063d4bc7ed4ee2ad1c10fc5052bf1b.jpg','1000g/份',4.50,5,22.50),(58,45,14,'鲜鱼','/uploads/2026/03/28/041fa5bf40694dd6b4c1005ed5ca201e.jpg','1条/份',25.00,3,75.00),(59,46,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg','500g/份',3.80,1,3.80),(60,47,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg','500g/份',3.80,1,3.80),(61,48,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,2,20.00),(62,49,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,1,12.80),(63,50,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,2,25.60),(64,51,6,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg','1000g/份',12.80,5,64.00),(65,52,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,1,10.00),(66,53,23,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg','500g/份',10.00,1,10.00);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `rider_id` bigint DEFAULT NULL,
  `address_id` bigint NOT NULL,
  `address_info` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '地址快照JSON',
  `total_amount` decimal(10,2) NOT NULL,
  `discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `delivery_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `pay_amount` decimal(10,2) NOT NULL,
  `coupon_id` bigint DEFAULT NULL,
  `pay_type` tinyint DEFAULT NULL COMMENT '1微信 2支付宝',
  `pay_time` datetime DEFAULT NULL,
  `delivery_time` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '期望配送时间',
  `remark` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待付款 1待接单 2已接单 3配送中 4已完成 5已取消',
  `cancel_reason` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `finish_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  `refund_status` tinyint DEFAULT NULL COMMENT '退款状态:1申请中2已通过3已拒绝',
  `refund_reason` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '退款原因',
  `rider_lat` double DEFAULT NULL COMMENT '骑手实时纬度',
  `rider_lng` double DEFAULT NULL COMMENT '骑手实时经度',
  `rider_eta_minutes` int DEFAULT NULL COMMENT '骑手预计剩余配送分钟数',
  `rider_eta_updated` datetime DEFAULT NULL COMMENT '骑手位置最后更新时间',
  `rider_income` decimal(10,2) DEFAULT NULL COMMENT '骑手本单收入(送达时按配置写入)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_rider` (`rider_id`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'2026022500001',1,1,1,1,'{\"name\":\"张三\",\"phone\":\"13800000001\",\"detail\":\"天鹅小区3号楼201室\"}',47.30,5.00,3.00,45.30,NULL,1,'2026-02-20 22:35:14',NULL,NULL,4,NULL,'2026-02-20 22:35:14','2026-02-20 22:35:14','2026-02-25 22:35:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(2,'2026022500002',1,1,2,1,'{\"name\":\"张三\",\"phone\":\"13800000001\",\"detail\":\"天鹅小区3号楼201室\"}',28.00,0.00,3.00,31.00,NULL,1,'2026-02-22 22:35:14',NULL,NULL,4,NULL,'2026-02-22 22:35:14','2026-02-22 22:35:14','2026-02-25 22:35:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(3,'2026022500003',1,1,1,1,'{\"name\":\"张三\",\"phone\":\"13800000001\",\"detail\":\"天鹅小区3号楼201室\"}',57.60,10.00,3.00,50.60,NULL,1,'2026-02-24 22:35:14',NULL,NULL,3,NULL,NULL,'2026-02-24 22:35:14','2026-02-25 22:35:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(4,'2026022500004',1,1,3,1,'{\"name\":\"张三\",\"phone\":\"13800000001\",\"detail\":\"天鹅小区3号楼201室\"}',38.00,0.00,3.00,41.00,NULL,1,'2026-02-25 20:35:14',NULL,NULL,4,NULL,'2026-02-25 23:20:59','2026-02-25 20:35:14','2026-02-25 23:20:58',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(5,'2026022500005',1,1,3,1,'{\"name\":\"张三\",\"phone\":\"13800000001\",\"detail\":\"天鹅小区3号楼201室\"}',18.80,0.00,3.00,21.80,NULL,1,'2026-02-25 22:05:14',NULL,NULL,4,NULL,'2026-03-27 11:01:49','2026-02-25 22:05:14','2026-03-27 11:01:49',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(6,'2026022500006',2,1,NULL,3,'{\"name\":\"李四\",\"phone\":\"13800000002\",\"detail\":\"碧桂园花园小区8栋1单元302\"}',32.30,0.00,3.00,35.30,NULL,1,'2026-02-24 22:35:14',NULL,NULL,4,NULL,'2026-02-24 22:35:14','2026-02-24 22:35:14','2026-02-25 22:35:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(15,'202603032204499263',1,1,NULL,1,'{\"id\":1,\"userId\":1,\"name\":\"张三\",\"phone\":\"13800000001\",\"province\":\"河北省\",\"city\":\"保定市\",\"district\":\"莲池区\",\"detail\":\"天鹅小区3号楼201室\",\"isDefault\":1,\"createdAt\":\"2026-02-25T22:35:14\",\"updatedAt\":\"2026-02-25T22:35:14\",\"deleted\":0}',3.80,0.00,3.00,6.80,NULL,NULL,NULL,'立即配送',NULL,5,'超时未支付，系统自动取消',NULL,'2026-03-03 22:04:49','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(16,'202603032209200906',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"北京市\",\"city\":\"北京市\",\"district\":\"东城区\",\"detail\":\"111\",\"isDefault\":1,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-03T11:43:27\",\"deleted\":0}',92.80,0.00,0.00,92.80,NULL,1,'2026-03-03 22:09:22','立即配送','',4,NULL,'2026-03-05 15:39:38','2026-03-03 22:09:20','2026-03-05 15:39:37',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(17,'202603041449213551',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"北京市\",\"city\":\"北京市\",\"district\":\"东城区\",\"detail\":\"111\",\"isDefault\":1,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-03T11:43:27\",\"deleted\":0}',16.00,0.00,3.00,19.00,NULL,2,'2026-03-04 14:49:23','立即配送','',4,NULL,'2026-03-05 11:30:58','2026-03-04 14:49:21','2026-03-05 11:30:58',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(18,'202603051538550471',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',25.60,0.00,3.00,28.60,NULL,1,'2026-03-05 15:38:56','立即配送','',4,NULL,'2026-03-08 16:02:15','2026-03-05 15:38:55','2026-03-08 16:02:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(19,'202603081602414850',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',60.80,0.00,0.00,60.80,NULL,1,'2026-03-08 16:02:43','立即配送','',4,NULL,'2026-03-24 15:38:08','2026-03-08 16:02:41','2026-03-24 15:38:08',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(20,'202603082159296638',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,2,'2026-03-08 21:59:31','立即配送','',4,NULL,'2026-03-08 22:01:52','2026-03-08 21:59:29','2026-03-20 22:36:47',0,1,'不想压迫',NULL,NULL,NULL,NULL,NULL),(21,'202603082203007548',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,1,'2026-03-08 22:03:02','立即配送','',4,NULL,'2026-03-24 15:38:53','2026-03-08 22:03:00','2026-03-24 15:38:53',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(22,'202603082220299435',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,1,'2026-03-08 22:20:30','立即配送','',4,NULL,'2026-03-24 15:35:38','2026-03-08 22:20:29','2026-03-24 15:35:38',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(23,'202603092131299672',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,1,'2026-03-09 21:31:35','立即配送','',4,NULL,'2026-04-24 15:22:47','2026-03-09 21:31:29','2026-04-24 15:22:46',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(24,'202603102122551733',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,NULL,NULL,'绔嬪嵆閰嶉€?','',5,'超时未支付，系统自动取消',NULL,'2026-03-10 21:22:55','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(25,'202603202047576317',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,1,'2026-03-20 20:48:03','立即配送','',4,NULL,'2026-03-27 11:01:45','2026-03-20 20:47:57','2026-03-27 11:01:44',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(26,'202603241909443684',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',25.60,0.00,3.00,28.60,NULL,2,'2026-03-24 19:09:51','立即配送','',4,NULL,'2026-03-24 19:10:51','2026-03-24 19:09:44','2026-03-27 10:58:40',0,1,'11',NULL,NULL,NULL,NULL,NULL),(27,'202603271100478419',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',25.00,0.00,3.00,28.00,NULL,1,'2026-03-27 11:00:52','立即配送','',4,NULL,'2026-03-27 11:01:41','2026-03-27 11:00:47','2026-03-27 11:13:25',0,2,'请填写退款原因',NULL,NULL,NULL,NULL,NULL),(28,'202603272112139395',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',10.00,0.00,3.00,13.00,NULL,1,'2026-03-27 21:12:18','立即配送','',4,NULL,'2026-04-24 15:22:42','2026-03-27 21:12:13','2026-04-24 15:22:41',0,NULL,NULL,25.25235,110.31771,30,'2026-04-24 15:22:41',NULL),(29,'202603282149424793',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,1,'2026-03-28 21:49:47','立即配送','',4,NULL,'2026-03-28 21:50:33','2026-03-28 21:49:42','2026-03-28 21:50:33',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(30,'202603301337286987',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',10.00,0.00,3.00,13.00,NULL,1,'2026-03-30 13:37:33','立即配送','',5,'1',NULL,'2026-03-30 13:37:28','2026-04-29 20:37:52',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(31,'202603301338566837',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,0.00,3.00,15.80,NULL,2,'2026-03-30 13:39:02','立即配送','',1,NULL,NULL,'2026-03-30 13:38:56','2026-03-30 13:39:02',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(32,'202603301454030193',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',38.40,0.00,0.00,38.40,NULL,1,'2026-03-30 14:54:09','立即配送','',4,NULL,'2026-04-23 21:57:27','2026-03-30 14:54:03','2026-04-23 22:14:32',0,NULL,NULL,25.25235,110.31771,30,'2026-04-23 22:14:33',NULL),(33,'202603311939185207',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',38.40,0.00,0.00,38.40,NULL,1,'2026-03-31 19:39:25','立即配送','',4,NULL,'2026-04-24 15:22:38','2026-03-31 19:39:18','2026-04-24 15:22:38',0,NULL,NULL,25.25235,110.31771,30,'2026-04-23 22:30:40',NULL),(34,'202604241520428669',5,1,3,6,'{\"id\":6,\"userId\":5,\"name\":\"ldq\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学(花江校区)文科楼\",\"isDefault\":0,\"latitude\":25.312628,\"longitude\":110.416366,\"createdAt\":\"2026-04-24T15:19:52\",\"updatedAt\":\"2026-04-24T15:19:52\",\"deleted\":0}',11.40,2.28,3.00,12.12,NULL,1,'2026-04-24 15:20:48','立即配送','',4,NULL,'2026-04-24 15:22:33','2026-04-24 15:20:42','2026-04-24 15:22:33',0,NULL,NULL,25.25235,110.31771,29,'2026-04-24 15:22:26',NULL),(35,'202604241530016274',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',10.00,2.00,3.00,11.00,NULL,1,'2026-04-24 15:30:08','立即配送','',1,NULL,NULL,'2026-04-24 15:30:01','2026-04-24 15:30:08',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(36,'202604241532439200',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',50.00,10.00,0.00,40.00,NULL,1,'2026-04-24 15:32:47','立即配送','',1,NULL,NULL,'2026-04-24 15:32:43','2026-04-24 15:32:47',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(37,'202604241547560653',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',30.00,10.00,0.00,20.00,1,1,'2026-04-24 15:48:00','立即配送','',1,NULL,NULL,'2026-04-24 15:47:56','2026-04-24 15:48:00',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(38,'202604241613396261',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',168.00,100.00,0.00,68.00,4,1,'2026-04-24 16:13:51','立即配送','',1,NULL,NULL,'2026-04-24 16:13:39','2026-04-24 16:13:50',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(39,'202604241819399694',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',20.00,4.00,3.00,19.00,NULL,1,'2026-04-24 18:19:43','立即配送','',1,NULL,NULL,'2026-04-24 18:19:39','2026-04-24 18:19:43',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(40,'202604241900537026',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',33.80,6.76,0.00,27.04,NULL,1,'2026-04-24 19:01:03','立即配送','',3,NULL,NULL,'2026-04-24 19:00:53','2026-04-24 20:39:56',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(41,'202604241902442019',3,1,3,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',7.60,1.52,3.00,9.08,NULL,1,'2026-04-24 19:02:49','立即配送','',3,NULL,NULL,'2026-04-24 19:02:44','2026-04-24 20:40:00',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(42,'202604241908106280',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',26.70,5.34,3.00,24.36,NULL,1,'2026-04-24 19:08:14','立即配送','',1,NULL,NULL,'2026-04-24 19:08:10','2026-04-24 19:08:14',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(43,'202604241909373187',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',3.20,0.64,3.00,5.56,NULL,1,'2026-04-24 19:09:42','立即配送','',1,NULL,NULL,'2026-04-24 19:09:37','2026-04-24 19:09:42',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(44,'202604241914473737',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',22.50,4.50,3.00,21.00,NULL,1,'2026-04-24 19:15:03','立即配送','',1,NULL,NULL,'2026-04-24 19:14:47','2026-04-24 19:15:02',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(45,'202604241926060746',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',75.00,15.00,0.00,60.00,NULL,2,'2026-04-24 19:26:11','立即配送','',5,'bxinxian',NULL,'2026-04-24 19:26:06','2026-04-29 20:39:51',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(46,'202604241926373326',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',3.80,0.76,3.00,6.04,NULL,NULL,NULL,'立即配送','',5,'超时未支付，系统自动取消',NULL,'2026-04-24 19:26:37','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(47,'202604241928505689',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',3.80,0.76,3.00,6.04,NULL,NULL,NULL,'立即配送','',5,'超时未支付，系统自动取消',NULL,'2026-04-24 19:28:50','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(48,'202604241929453046',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',20.00,4.00,3.00,19.00,NULL,NULL,NULL,'立即配送','',5,'超时未支付，系统自动取消',NULL,'2026-04-24 19:29:45','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(49,'202604241931330159',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',12.80,2.56,3.00,13.24,NULL,NULL,NULL,'立即配送','',5,'超时未支付，系统自动取消',NULL,'2026-04-24 19:31:33','2026-04-24 20:57:20',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(50,'202604242033453696',3,1,3,7,'{\"id\":7,\"userId\":3,\"name\":\"bzz\",\"phone\":\"18477286068\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"七星区\",\"detail\":\"广西师范大学(育才校区)\",\"isDefault\":0,\"latitude\":25.26469230530079,\"longitude\":110.32728012176513,\"createdAt\":\"2026-04-24T20:33:19\",\"updatedAt\":\"2026-04-24T20:33:19\",\"deleted\":0}',25.60,5.12,3.00,23.48,NULL,1,'2026-04-24 20:33:50','立即配送','',3,NULL,NULL,'2026-04-24 20:33:45','2026-05-22 22:14:28',0,NULL,NULL,25.313078070746528,110.41642116970486,26,'2026-05-22 22:14:28',NULL),(51,'202605041433315816',3,1,NULL,4,'{\"id\":4,\"userId\":3,\"name\":\"lzz\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学花江校区\",\"isDefault\":1,\"latitude\":null,\"longitude\":null,\"createdAt\":\"2026-03-03T11:43:27\",\"updatedAt\":\"2026-03-05T15:38:41\",\"deleted\":0}',64.00,12.80,0.00,51.20,NULL,1,'2026-05-04 14:33:37','立即配送','',1,NULL,NULL,'2026-05-04 14:33:31','2026-05-04 14:33:37',0,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(52,'202605222234510650',5,1,3,6,'{\"id\":6,\"userId\":5,\"name\":\"ldq\",\"phone\":\"18307852530\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学(花江校区)文科楼\",\"isDefault\":0,\"latitude\":25.312628,\"longitude\":110.416366,\"createdAt\":\"2026-04-24T15:19:52\",\"updatedAt\":\"2026-04-24T15:19:52\",\"deleted\":0}',10.00,2.00,3.00,11.00,NULL,1,'2026-05-22 22:35:07','立即配送','',4,NULL,'2026-05-22 22:50:17','2026-05-22 22:34:51','2026-05-22 22:50:16',0,NULL,NULL,25.313078070746528,110.41642116970486,1,'2026-05-22 22:50:17',3.00),(53,'202605222237227688',5,1,3,8,'{\"id\":8,\"userId\":5,\"name\":\"luff\",\"phone\":\"18477236068\",\"province\":\"广西壮族自治区\",\"city\":\"桂林市\",\"district\":\"灵川县\",\"detail\":\"桂林电子科技大学商学院\",\"isDefault\":1,\"latitude\":25.312917709350597,\"longitude\":110.4165573120117,\"createdAt\":\"2026-05-22T22:37:04\",\"updatedAt\":\"2026-05-22T22:37:07\",\"deleted\":0}',10.00,2.00,3.00,11.00,NULL,2,'2026-05-22 22:37:27','立即配送','',4,NULL,'2026-05-22 22:39:13','2026-05-22 22:37:22','2026-05-22 22:50:30',0,NULL,NULL,25.313078070746528,110.41642116970486,1,'2026-05-22 22:50:31',3.00);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `category_id` bigint NOT NULL,
  `name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称',
  `image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '主图',
  `images` text COLLATE utf8mb4_unicode_ci COMMENT '多图逗号分隔',
  `detail` text COLLATE utf8mb4_unicode_ci COMMENT '详情',
  `spec` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '规格',
  `price` decimal(10,2) NOT NULL,
  `original_price` decimal(10,2) DEFAULT NULL,
  `stock` int NOT NULL DEFAULT '0',
  `sales` int NOT NULL DEFAULT '0',
  `unit` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '份',
  `is_hot` tinyint NOT NULL DEFAULT '0',
  `is_new` tinyint NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0下架 1上架',
  `low_stock` int NOT NULL DEFAULT '10' COMMENT '低库存预警值',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,1,1,'新鲜菠菜','/uploads/2026/03/27/ec420bd61d16449cbed48b75032d1283.jpg',NULL,'','500g/份',3.80,5.00,94,295,'份',1,0,1,10,'2026-02-25 22:35:14','2026-04-28 19:26:07',0),(2,1,1,'有机西兰花','/uploads/2026/03/27/8df0bf94ec2542a4857a0542f57c16c2.jpg',NULL,'','1个/份',8.90,12.00,77,159,'个',1,0,1,10,'2026-02-25 22:35:14','2026-04-24 19:08:10',0),(3,1,1,'本地白菜','/uploads/2026/03/27/49063d4bc7ed4ee2ad1c10fc5052bf1b.jpg',NULL,'','1000g/份',4.50,6.00,145,317,'份',0,0,1,10,'2026-02-25 22:35:14','2026-04-24 19:14:47',0),(4,1,1,'胡萝卜','/uploads/2026/03/27/5e1cda6e143f4d3bafd17b611d73a913.jpg',NULL,'','500g/份',3.20,4.50,195,433,'份',1,0,1,10,'2026-02-25 22:35:14','2026-04-24 19:09:37',0),(5,1,1,'新鲜黄瓜','/uploads/2026/03/27/3f1324f098e04627b598726e57bab358.jpg',NULL,'','500g/份',4.00,5.50,82,206,'份',0,1,1,10,'2026-02-25 22:35:14','2026-03-31 19:39:18',0),(6,1,2,'红富士苹果','/uploads/2026/03/08/ebab3955477347a1b213b279bef30fc1.jpg',NULL,'','1000g/份',12.80,15.00,90,555,'份',1,0,1,10,'2026-02-25 22:35:14','2026-05-04 14:33:31',0),(7,1,2,'进口香蕉','/uploads/2026/03/27/828f55fd7fab4c7eb280c320ecbca08b.jpg',NULL,'','500g/份',6.50,8.00,100,287,'份',0,0,1,10,'2026-02-25 22:35:14','2026-03-27 19:42:55',0),(8,1,2,'新鲜草莓','/uploads/2026/03/27/8083a94eb0774f96bc26a768832cbcbb.jpg',NULL,'','250g/盒',18.80,22.00,60,356,'盒',1,1,1,10,'2026-02-25 22:35:14','2026-03-27 19:43:01',0),(9,1,2,'橙子','/uploads/2026/03/28/3ef8e7f98e7445a5b786a2ef50873b49.jpg',NULL,'','1000g/份',9.90,12.00,80,143,'份',0,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:33:57',0),(10,1,3,'猪里脊肉','/uploads/2026/03/28/945c0b34a24b4b8f9617dc90ee7bdf93.jpg',NULL,'','500g/份',28.00,32.00,44,130,'份',1,0,1,10,'2026-02-25 22:35:14','2026-04-24 16:13:39',0),(11,1,3,'鸡胸肉','/uploads/2026/03/28/af13339654804ca68d59889096cc3837.jpg',NULL,'','500g/份',18.50,22.00,80,267,'份',1,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:34:21',0),(12,1,3,'新鲜牛腩','/uploads/2026/03/28/b96ff14302f9446f82869331fef390b8.jpg',NULL,'','500g/份',45.00,52.00,40,89,'份',0,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:34:31',0),(13,1,4,'活虾','/uploads/2026/03/28/4f89d37cdc804cf88d3f46882dcd7743.jpg',NULL,'','500g/份',38.00,45.00,30,78,'份',1,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:34:39',0),(14,1,4,'鲜鱼','/uploads/2026/03/28/041fa5bf40694dd6b4c1005ed5ca201e.jpg',NULL,'','1条/份',25.00,30.00,17,59,'条',0,0,1,10,'2026-02-25 22:35:14','2026-04-24 19:26:06',0),(15,1,5,'土鸡蛋','/uploads/2026/03/28/2c5210b7066e4d1fb22e320877aa515c.jpg',NULL,'','30枚/盒',28.00,35.00,60,198,'盒',1,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:36:17',0),(16,1,8,'纯牛奶','/uploads/2026/03/28/8b50e1c3e12e4373ab4be1e6a40b0dac.jpg',NULL,'','250ml*12盒',32.00,38.00,100,423,'箱',1,0,1,10,'2026-02-25 22:35:14','2026-03-28 20:36:56',0),(17,2,1,'有机小白菜','/uploads/2026/03/28/42ac5fe1866c4c15b2cfee110025cb80.jpg',NULL,'','300g/份',6.80,8.00,80,120,'份',1,1,1,10,'2026-03-04 16:03:26','2026-03-28 20:38:39',0),(18,2,1,'有机番茄','/uploads/2026/03/28/2ad09b5c54a4438db543366a3223e465.jpg',NULL,'','500g/份',9.90,12.00,60,98,'份',1,0,1,10,'2026-03-04 16:03:26','2026-03-28 20:38:45',0),(19,2,2,'有机草莓','/uploads/2026/03/28/cc45c36fc8754986b2d103ead159c184.jpg',NULL,'','250g/盒',22.00,28.00,40,76,'盒',1,1,1,10,'2026-03-04 16:03:26','2026-03-28 20:38:50',0),(20,3,4,'野生黄花鱼','/uploads/2026/03/28/36aa240a347f4d1d99f9fa72ca6d9ecb.jpg',NULL,'','500g/条',35.00,42.00,30,88,'条',1,0,1,10,'2026-03-04 16:03:26','2026-03-28 20:38:08',0),(21,3,4,'基围虾','/uploads/2026/03/28/806f64d9e9f34d608e933e17e9c9c872.jpg',NULL,'','500g/份',48.00,58.00,24,66,'份',1,0,1,10,'2026-03-04 16:03:26','2026-03-28 20:38:15',0),(22,3,4,'梭子蟹','/uploads/2026/03/28/29b34f4e1da748ad99b462f10fd47e69.jpg',NULL,'','1只/份',38.00,46.00,15,37,'只',1,0,1,10,'2026-03-04 16:03:26','2026-03-28 20:37:30',0),(23,1,8,'水果捞','/uploads/2026/03/28/9418328842eb47ecb6fbb83d0c943b71.jpg',NULL,'桂林','500g/份',10.00,NULL,23,20,'份',0,0,1,10,'2026-03-27 11:42:00','2026-05-22 22:37:22',0);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promotions`
--

DROP TABLE IF EXISTS `promotions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promotions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `type` tinyint NOT NULL COMMENT '1-限时折扣 2-满减 3-满赠',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '活动名称',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `discount` decimal(4,2) DEFAULT NULL COMMENT '折扣率(如0.8=8折)',
  `min_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `reduce_amount` decimal(10,2) DEFAULT NULL,
  `gift_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0-关闭 1-进行中',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='促销活动表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promotions`
--

LOCK TABLES `promotions` WRITE;
/*!40000 ALTER TABLE `promotions` DISABLE KEYS */;
INSERT INTO `promotions` VALUES (1,1,1,'周末特惠8折','每周末生鲜全场8折优惠',0.80,0.00,NULL,NULL,'2026-01-01 00:00:00','2026-12-31 23:59:59',1,'2026-03-08 15:29:20','2026-04-22 20:50:21',0),(2,1,2,'满30减5','单笔订单满30元减5元',NULL,30.00,5.00,NULL,'2026-01-01 00:00:00','2026-12-31 23:59:59',1,'2026-03-08 15:29:20','2026-04-22 20:50:21',0),(3,1,3,'满50赠鸡蛋','满50元赠送鸡蛋一盒',NULL,50.00,NULL,'土鸡蛋6枚','2026-01-01 00:00:00','2026-06-30 23:59:59',1,'2026-03-08 15:29:20','2026-04-22 20:50:21',0),(4,1,1,'周末折扣','',0.88,0.00,NULL,NULL,'2026-04-21 00:00:00','2026-04-22 23:59:59',2,'2026-04-21 21:33:29','2026-04-23 11:02:51',0);
/*!40000 ALTER TABLE `promotions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reviews`
--

DROP TABLE IF EXISTS `reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reviews` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `order_item_id` bigint DEFAULT NULL COMMENT '订单明细ID（可为空）',
  `user_id` bigint NOT NULL,
  `product_id` bigint DEFAULT NULL COMMENT '商品ID（可为空）',
  `rating` tinyint NOT NULL COMMENT '评分1-5',
  `content` text COLLATE utf8mb4_unicode_ci,
  `images` text COLLATE utf8mb4_unicode_ci,
  `reply` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商家回复',
  `is_anonymous` tinyint NOT NULL DEFAULT '0',
  `append_content` text COLLATE utf8mb4_unicode_ci COMMENT '追评内容',
  `append_images` text COLLATE utf8mb4_unicode_ci COMMENT '追评图片',
  `append_at` datetime DEFAULT NULL COMMENT '追评时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  `quality_rating` tinyint DEFAULT '5' COMMENT '商品质量评分',
  `speed_rating` tinyint DEFAULT '5' COMMENT '配送速度评分',
  `service_rating` tinyint DEFAULT '5' COMMENT '服务态度评分',
  `tags` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '评价标签',
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reviews`
--

LOCK TABLES `reviews` WRITE;
/*!40000 ALTER TABLE `reviews` DISABLE KEYS */;
INSERT INTO `reviews` VALUES (1,1,1,1,1,5,'菠菜很新鲜，颜色翠绿，口感好，下次还会购买！',NULL,'感谢您的好评，我们会继续保持品质！',0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(2,1,2,1,6,5,'苹果又大又甜，很新鲜，物超所值。',NULL,'谢谢您的支持！',0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(3,1,3,1,10,4,'猪肉新鲜，但分量稍微少了点，总体还不错。',NULL,NULL,0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(4,2,4,1,11,5,'鸡胸肉质量很好，肉质紧实，非常满意！',NULL,'感谢您的认可！',0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(5,6,12,2,1,5,'菠菜很嫩，品质好，配送也很快。',NULL,NULL,0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(6,6,14,2,15,4,'鸡蛋很新鲜，土鸡蛋就是不一样。',NULL,'欢迎下次再来！',0,NULL,NULL,NULL,'2026-02-25 22:35:14',0,5,5,5,NULL),(7,20,NULL,3,6,2,'111','[]',NULL,0,'','[\"/uploads/2026/03/24/1c03c171b55244c0a94fd6aa9c4dd4b3.jpg\"]','2026-03-24 15:44:52','2026-03-21 18:41:19',0,5,5,5,NULL),(8,17,NULL,3,4,2,'222','[]','钱钱钱',0,NULL,NULL,NULL,'2026-03-21 19:32:17',0,2,2,2,'新鲜,品质好'),(9,18,NULL,3,6,2,'','[]','22222',0,NULL,NULL,NULL,'2026-03-24 15:17:05',0,2,1,2,'会回购'),(10,16,NULL,3,4,5,'','[]',NULL,0,NULL,NULL,NULL,'2026-03-24 15:18:29',0,5,5,5,'会回购,品质好'),(11,22,NULL,3,6,2,'不好','[]','11',0,'','[\"/uploads/2026/03/24/a9fba69868d4401ebc849c96ded5ff6b.jpg\"]','2026-03-24 15:37:36','2026-03-24 15:36:47',0,2,1,2,'包装好'),(12,21,NULL,3,6,2,'111','[]',NULL,0,'','[\"/uploads/2026/03/24/03984201f7784c29b66252d1cbabf27f.jpg\"]','2026-03-24 15:41:17','2026-03-24 15:40:30',0,1,2,2,'新鲜'),(13,19,NULL,3,6,4,'11','[\"/uploads/2026/03/24/27afcca6b7254d72b0c35b4c47010012.jpg\"]',NULL,0,'2222','[]','2026-03-24 15:43:53','2026-03-24 15:42:26',0,2,5,5,'包装好'),(14,26,NULL,3,6,2,'111','[\"/uploads/2026/03/24/21d1a2fd15aa430b899b264c513cb1d4.jpg\"]',NULL,0,'','[\"/uploads/2026/03/24/0d5edeb225ab43b1b10601aed500aa4f.jpg\"]','2026-03-24 19:12:01','2026-03-24 19:11:22',0,1,2,2,'新鲜'),(15,29,NULL,3,6,3,'111','[\"/uploads/2026/03/28/0710f12c2da748bc96a523fcb40c3e89.jpg\"]',NULL,0,'','[\"/uploads/2026/03/28/a55e5777d4724a2bb0dea36f76f6788c.jpg\"]','2026-03-28 22:08:28','2026-03-28 21:51:00',0,3,2,5,'包装好'),(16,25,NULL,3,6,5,'好吃','[\"/uploads/2026/03/28/1c531d7aebd440f18574ee0313e1aad4.jpg\"]',NULL,0,NULL,NULL,NULL,'2026-03-28 22:09:23',0,5,5,5,'');
/*!40000 ALTER TABLE `reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `riders`
--

DROP TABLE IF EXISTS `riders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `riders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `avatar` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `is_online` tinyint NOT NULL DEFAULT '0' COMMENT '在线状态 0离线 1在线',
  `total_delivery` int NOT NULL DEFAULT '0' COMMENT '总配送单数',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  `openid` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'openid',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='骑手表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `riders`
--

LOCK TABLES `riders` WRITE;
/*!40000 ALTER TABLE `riders` DISABLE KEYS */;
INSERT INTO `riders` VALUES (1,'张小明','13800138002','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S',NULL,1,1,12,'2026-02-25 22:35:14','2026-03-03 16:09:36',0,NULL),(2,'李小红','13800138003','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S',NULL,1,0,8,'2026-02-25 22:35:14','2026-04-28 19:50:01',0,NULL),(3,'落地签','18307852530','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','/uploads/2026/03/28/df569cb86ae74ea39ccf917d03847823.jpg',1,1,20,'2026-02-25 23:19:28','2026-05-22 22:50:16',0,NULL),(4,'你这种','13411642256','$2a$10$ui5csMD4Z6tlS.ESRGjZRuzpfd1uMRLaHcQ8IRHHBChkC611btjNG',NULL,1,0,0,'2026-04-28 19:59:22','2026-04-29 20:35:42',0,NULL);
/*!40000 ALTER TABLE `riders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_configs`
--

DROP TABLE IF EXISTS `system_configs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_configs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `config_value` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `config_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `config_group` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'basic',
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_configs`
--

LOCK TABLES `system_configs` WRITE;
/*!40000 ALTER TABLE `system_configs` DISABLE KEYS */;
INSERT INTO `system_configs` VALUES (1,'site_name','社区生鲜','平台名称','basic','小程序显示的平台名称','2026-03-08 15:29:20','2026-05-23 16:32:27'),(2,'site_logo','','平台Logo','basic','Logo图片URL','2026-03-08 15:29:20','2026-03-08 15:29:20'),(3,'delivery_fee','3.00','默认运费','order','低于免运费门槛时收取的运费','2026-03-08 15:29:20','2026-03-08 15:29:20'),(4,'free_delivery','30.00','免运费门槛','order','订单金额达到此值免运费','2026-03-08 15:29:20','2026-03-08 15:29:20'),(5,'order_timeout','30','订单超时(分钟)','order','未付款订单自动取消时间','2026-03-08 15:29:20','2026-03-08 15:29:20'),(6,'low_stock_alert','10','低库存预警值','stock','商品库存低于此值时预警','2026-03-08 15:29:20','2026-03-08 15:29:20'),(7,'contact_phone','400-000-0000','客服电话','contact','用户端显示的客服电话','2026-03-08 15:29:20','2026-03-08 15:29:20'),(8,'contact_qq','','客服QQ','contact','','2026-03-08 15:29:20','2026-03-08 15:29:20'),(9,'about_us','专注社区生鲜配送，品质保证，30分钟送达。','关于我们','about','','2026-03-08 15:29:20','2026-03-08 15:29:20'),(10,'rider_unit_price','3.00','骑手每单收入(元)','order','每完成一单配送记入该金额；与用户侧免运费无关，统计收入以此为准','2026-04-24 20:55:48','2026-04-24 20:55:48');
/*!40000 ALTER TABLE `system_configs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_coupons`
--

DROP TABLE IF EXISTS `user_coupons`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_coupons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `coupon_id` bigint NOT NULL,
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0未使用 1已使用 2已过期',
  `used_at` datetime DEFAULT NULL,
  `order_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_coupons`
--

LOCK TABLES `user_coupons` WRITE;
/*!40000 ALTER TABLE `user_coupons` DISABLE KEYS */;
INSERT INTO `user_coupons` VALUES (1,3,4,1,'2026-04-24 15:47:57',37,'2026-04-21 19:20:45'),(2,3,5,0,NULL,NULL,'2026-04-21 19:30:58'),(3,5,4,0,NULL,NULL,'2026-04-24 15:20:09'),(4,3,6,1,'2026-04-24 16:13:39',38,'2026-04-24 16:12:13'),(5,5,5,0,NULL,NULL,'2026-04-25 22:06:48');
/*!40000 ALTER TABLE `user_coupons` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码(加密)',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '昵称',
  `avatar` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '性别 0未知 1男 2女',
  `openid` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '微信openid',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'13800000001','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','张三',NULL,1,NULL,1,'2026-02-25 22:35:14','2026-05-19 15:53:53',0),(2,'13800000002','$2a$10$GnzILIr9U87ITadTVTXt4OSq46qx5R08.jXsGf53JetUzYlyC/N6S','李四',NULL,1,NULL,1,'2026-02-25 22:35:14','2026-03-03 16:09:36',0),(3,'18307852530','$2a$10$gT2ZGGuMUGB1w2rFkvzbeemcddYE3hiae5EKwWn3.E9OZ01wbcHVG','lzz','/uploads/2026/03/27/767e950eefc04d369b612658cf4bbf24.jpg',0,NULL,1,'2026-02-25 23:21:44','2026-02-25 23:21:44',0),(4,'18477236068','$2a$10$gCDkavA.r4Dzs6MF4LWVY.UmtAhB7BkOD25mmdVchbZ.o94MldnAm','闭老大',NULL,0,NULL,0,'2026-04-21 20:07:48','2026-04-29 20:35:52',0),(5,'wx_otZSC140',NULL,'luff的🐷','wxfile://tmp_0dfe004534a641082af681b8287f5f32.jpg',0,'otZSC1404LoBxA8h8hGrKTRhSjmY',1,'2026-04-23 22:47:00','2026-04-23 22:47:00',0);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'fresh_delivery'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-23 16:34:28
