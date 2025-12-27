/*
 Navicat Premium Data Transfer

 Source Server         : mysql
 Source Server Type    : MySQL
 Source Server Version : 80407
 Source Host           : localhost:3306
 Source Schema         : airticket_db

 Target Server Type    : MySQL
 Target Server Version : 80407
 File Encoding         : 65001

 Date: 27/12/2025 22:02:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for flights
-- ----------------------------
DROP TABLE IF EXISTS `flights`;
CREATE TABLE `flights`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flight_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `airline` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `departure_city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `arrival_city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `departure_time` datetime NULL DEFAULT NULL,
  `arrival_time` datetime NULL DEFAULT NULL,
  `price` decimal(38, 2) NULL DEFAULT NULL,
  `seats_available` int NULL DEFAULT 0,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `flight_number`(`flight_number` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of flights
-- ----------------------------
INSERT INTO `flights` VALUES (6, 'CA1234', 'Air China', 'Beijing', 'Shanghai', '2025-04-10 08:00:00', '2025-04-10 10:30:00', 899.00, 99, '2025-12-27 21:45:50');
INSERT INTO `flights` VALUES (7, 'MU5678', 'China Eastern', 'Shanghai', 'Guangzhou', '2025-04-11 12:00:00', '2025-04-11 14:30:00', 750.00, 90, '2025-12-27 21:45:50');
INSERT INTO `flights` VALUES (8, 'CZ3456', 'China Southern', 'Guangzhou', 'Shenzhen', '2025-04-12 09:00:00', '2025-04-12 10:15:00', 450.00, 85, '2025-12-27 21:45:50');
INSERT INTO `flights` VALUES (9, 'HU7890', 'Hainan Airlines', 'Beijing', 'Chengdu', '2025-04-13 14:00:00', '2025-04-13 17:20:00', 1200.00, 75, '2025-12-27 21:45:50');
INSERT INTO `flights` VALUES (10, 'FM1012', 'Shanghai Airlines', 'Shanghai', 'Beijing', '2025-04-14 16:30:00', '2025-04-14 19:00:00', 950.00, 95, '2025-12-27 21:45:50');

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `flight_id` bigint NOT NULL,
  `seat_number` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `order_status` enum('PENDING','CONFIRMED','CANCELLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PENDING',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `flight_id`(`flight_id` ASC) USING BTREE,
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`flight_id`) REFERENCES `flights` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (1, 2, 6, '14a', 'PENDING', '2025-12-27 13:59:21');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `full_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` enum('USER','ADMIN') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'USER',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', '$2a$10$OmNacFZ6Hv0G/MmlaaE2auL/FXC8YZPonNHM9inZT31OZaPU3.B3G', 'Admin User', NULL, NULL, 'ADMIN', '2025-12-27 21:27:15');
INSERT INTO `users` VALUES (2, 'user', '$2a$10$q7xdow9Po7uIPWEGd/SZIuct02qH4R06D7Zs9Sj.sjbj6ePE1KulG', 'Regular User', NULL, NULL, 'USER', '2025-12-27 21:27:15');

SET FOREIGN_KEY_CHECKS = 1;
