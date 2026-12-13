-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: tspproyecto
-- ------------------------------------------------------
-- Server version	8.4.13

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
-- Current Database: `tspproyecto`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tspproyecto` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tspproyecto`;

--
-- Table structure for table `agenda`
--

DROP TABLE IF EXISTS `agenda`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agenda` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado_disponibilidad` varchar(20) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `hora_fin` time DEFAULT NULL,
  `hora_inicio` time DEFAULT NULL,
  `espacio_id` int NOT NULL,
  `evento_id` int NOT NULL,
  `fecha_fin` date DEFAULT NULL,
  `fecha_inicio` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKnsxw59lcbgrurpgtqeyth3q9b` (`espacio_id`),
  KEY `FKt324alod5spg90o0hbxrpm173` (`evento_id`),
  CONSTRAINT `FKnsxw59lcbgrurpgtqeyth3q9b` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`),
  CONSTRAINT `FKt324alod5spg90o0hbxrpm173` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `asistencias`
--

DROP TABLE IF EXISTS `asistencias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `asistencias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `asistio` bit(1) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `fecha_hora_entrada` datetime(6) DEFAULT NULL,
  `metodo_validacion` varchar(10) DEFAULT NULL,
  `estudiante_id` int NOT NULL,
  `evento_id` int NOT NULL,
  `inscripcion_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKbhswldpha0pc180hbymt23ue8` (`inscripcion_id`,`fecha`),
  KEY `FKcd52mdjhr9x91xnlc4j9us30a` (`estudiante_id`),
  KEY `FK64maoo6si4xo4e62j73qqgr5u` (`evento_id`),
  CONSTRAINT `FK64maoo6si4xo4e62j73qqgr5u` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKcd52mdjhr9x91xnlc4j9us30a` FOREIGN KEY (`estudiante_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKqo2amobg079bmu7405c18dx6u` FOREIGN KEY (`inscripcion_id`) REFERENCES `inscripciones` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `autenticaciones`
--

DROP TABLE IF EXISTS `autenticaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `autenticaciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `password_hash` varchar(100) NOT NULL,
  `ultimo_acceso` datetime(6) DEFAULT NULL,
  `username` varchar(40) NOT NULL,
  `rol_id` int NOT NULL,
  `usuario_id` int NOT NULL,
  `estado_solicitud` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKgyhgn6v8mlmx38m39yef2h1gc` (`usuario_id`),
  UNIQUE KEY `UKp6q65wjjtu149pdnnc2mvdphl` (`username`),
  KEY `FKoqutwuyfei2clg3ibtgx6oiuo` (`rol_id`),
  CONSTRAINT `FK8cki47fnjukstwmapxo7wy52u` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKoqutwuyfei2clg3ibtgx6oiuo` FOREIGN KEY (`rol_id`) REFERENCES `tipos_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `color_identificador` varchar(20) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `nombre` varchar(80) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `clima`
--

DROP TABLE IF EXISTS `clima`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clima` (
  `id` int NOT NULL AUTO_INCREMENT,
  `alerta_riesgo` bit(1) DEFAULT NULL,
  `ciudad` varchar(80) DEFAULT NULL,
  `condicion_climatica` varchar(60) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_consulta` datetime(6) DEFAULT NULL,
  `latitud` double DEFAULT NULL,
  `longitud` double DEFAULT NULL,
  `probabilidad_lluvia` int DEFAULT NULL,
  `temperatura` double DEFAULT NULL,
  `velocidad_viento` double DEFAULT NULL,
  `evento_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKcgumxferpo8hd6b77ryfqdt6n` (`evento_id`),
  CONSTRAINT `FKcgumxferpo8hd6b77ryfqdt6n` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `codigos_qr`
--

DROP TABLE IF EXISTS `codigos_qr`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `codigos_qr` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigo_hash` varchar(64) NOT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_expiracion` datetime(6) DEFAULT NULL,
  `fecha_generacion` datetime(6) DEFAULT NULL,
  `fue_usado` bit(1) DEFAULT NULL,
  `qr_imagen_base64_url` longtext,
  `inscripcion_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK4i70n96cih4q1sfo86tujc4ny` (`inscripcion_id`),
  UNIQUE KEY `UK9haqv3om9vbwnfq1vdb0an8bu` (`codigo_hash`),
  CONSTRAINT `FK2ul1wn2umt863tywly8y7jahh` FOREIGN KEY (`inscripcion_id`) REFERENCES `inscripciones` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `constancias`
--

DROP TABLE IF EXISTS `constancias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `constancias` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha_emision` datetime(6) DEFAULT NULL,
  `folio_unico` varchar(20) NOT NULL,
  `plantilla_usada` varchar(30) DEFAULT NULL,
  `url_documentopdf` varchar(200) DEFAULT NULL,
  `estudiante_id` int NOT NULL,
  `evento_id` int NOT NULL,
  `inscripcion_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKg03fw8970jeqcjk4kt0eicvtc` (`inscripcion_id`),
  UNIQUE KEY `UKfvcl30h29y4ko4d7ajyp9892i` (`folio_unico`),
  KEY `FK978sb7rlg21x650k0w3a9hbuc` (`estudiante_id`),
  KEY `FKe2w02wxsi0wud9kcrsfkp1bxc` (`evento_id`),
  CONSTRAINT `FK978sb7rlg21x650k0w3a9hbuc` FOREIGN KEY (`estudiante_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKe2w02wxsi0wud9kcrsfkp1bxc` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKpftrw55e31sumsfiaog2fig5u` FOREIGN KEY (`inscripcion_id`) REFERENCES `inscripciones` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `dias_excepcionales`
--

DROP TABLE IF EXISTS `dias_excepcionales`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dias_excepcionales` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `motivo` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKesj20ae2bbqhp9uclpqtowti3` (`fecha`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `espacios`
--

DROP TABLE IF EXISTS `espacios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `espacios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `capacidad` int DEFAULT NULL,
  `es_al_aire_libre` bit(1) DEFAULT NULL,
  `estado` varchar(30) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `foto_lugar` varchar(255) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  `tipo` varchar(30) DEFAULT NULL,
  `ubicacion_fisica` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `eventos`
--

DROP TABLE IF EXISTS `eventos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `eventos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cupo_maximo` int DEFAULT NULL,
  `descripcion` varchar(500) DEFAULT NULL,
  `es_al_aire_libre` bit(1) DEFAULT NULL,
  `estado` varchar(30) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `organizador` varchar(100) DEFAULT NULL,
  `titulo` varchar(150) NOT NULL,
  `categoria_id` int NOT NULL,
  `espacio_id` int NOT NULL,
  `porcentaje_asistencia_requerido` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKqi3b3v5fljg5p9layc2qpk98p` (`categoria_id`),
  KEY `FKsn47m9j5621v5li1gssujbbvv` (`espacio_id`),
  CONSTRAINT `FKqi3b3v5fljg5p9layc2qpk98p` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`),
  CONSTRAINT `FKsn47m9j5621v5li1gssujbbvv` FOREIGN KEY (`espacio_id`) REFERENCES `espacios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inscripciones`
--

DROP TABLE IF EXISTS `inscripciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado` varchar(20) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_inscripcion` datetime(6) DEFAULT NULL,
  `estudiante_id` int NOT NULL,
  `evento_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK4kcsum2c8ernje6pmjdv8p9ah` (`evento_id`,`estudiante_id`),
  KEY `FKlld77p43m9wiv08swbswxpqce` (`estudiante_id`),
  CONSTRAINT `FKjyiki674rogcdbpj2cq7e92mi` FOREIGN KEY (`evento_id`) REFERENCES `eventos` (`id`),
  CONSTRAINT `FKlld77p43m9wiv08swbswxpqce` FOREIGN KEY (`estudiante_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notificaciones`
--

DROP TABLE IF EXISTS `notificaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificaciones` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha_envio` datetime(6) DEFAULT NULL,
  `leido` bit(1) DEFAULT NULL,
  `mensaje` varchar(500) DEFAULT NULL,
  `tipo` varchar(10) DEFAULT NULL,
  `titulo` varchar(120) NOT NULL,
  `usuario_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK1mxbjb81ft61gwlh0kabubndc` (`usuario_id`),
  CONSTRAINT `FK1mxbjb81ft61gwlh0kabubndc` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tipos_usuario`
--

DROP TABLE IF EXISTS `tipos_usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipos_usuario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(120) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `nombre` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfwqke2mas5r7letr6r7rwt3ad` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `nombre` varchar(80) NOT NULL,
  `numero_control` varchar(20) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `tipo_usuario_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK7atxvfsqitddvx062injf1kij` (`numero_control`),
  KEY `FKqfndx7cpl33wphchapba5mo6m` (`tipo_usuario_id`),
  CONSTRAINT `FKqfndx7cpl33wphchapba5mo6m` FOREIGN KEY (`tipo_usuario_id`) REFERENCES `tipos_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13  4:44:52
