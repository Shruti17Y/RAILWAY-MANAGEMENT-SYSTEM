-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Sep 24, 2024 at 08:41 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `way`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `GetTransactionsByTimeStamp` (IN `Timestamp` TIMESTAMP)   BEGIN SELECT * FROM Transaction WHERE timestamp = Timestamp; END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `confirm_pass`
--

CREATE TABLE `confirm_pass` (
  `PID` int(11) NOT NULL,
  `Name` varchar(100) DEFAULT NULL,
  `Train_No` int(11) DEFAULT NULL,
  `SeatNumber` int(11) DEFAULT NULL,
  `PaymentMethod` varchar(50) DEFAULT NULL,
  `PhoneNumber` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `confirm_pass`
--

INSERT INTO `confirm_pass` (`PID`, `Name`, `Train_No`, `SeatNumber`, `PaymentMethod`, `PhoneNumber`) VALUES
(1, 'shruti', 12345, 114, 'Credit Card', '7410258963'),
(2, 'q', 12345, 115, 'Credit Card', '7410258963'),
(3, 'sd', 12345, 112, 'UPI', '14'),
(4, 'a', 12345, 12, 'credit card', '7410258963');

-- --------------------------------------------------------

--
-- Table structure for table `train`
--

CREATE TABLE `train` (
  `Train_No` int(11) NOT NULL,
  `name` varchar(100) DEFAULT NULL,
  `date` date DEFAULT NULL,
  `FromStation` varchar(50) DEFAULT NULL,
  `ToStation` varchar(50) DEFAULT NULL,
  `DepartureTime` time DEFAULT NULL,
  `ArrivalTime` time DEFAULT NULL,
  `available_seat` int(11) DEFAULT NULL,
  `Price` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `train`
--

INSERT INTO `train` (`Train_No`, `name`, `date`, `FromStation`, `ToStation`, `DepartureTime`, `ArrivalTime`, `available_seat`, `Price`) VALUES
(12345, 'ex', '2024-08-18', 'surat', 'ahme', '12:12:10', '14:10:12', 122, 111),
(12398, 'vande', '2024-09-01', 'surat', 'ahme', '12:08:13', '17:08:23', 200, 300);

-- --------------------------------------------------------

--
-- Table structure for table `transaction`
--

CREATE TABLE `transaction` (
  `Transaction_ID` int(11) NOT NULL,
  `Train_No` int(11) DEFAULT NULL,
  `Amount` double DEFAULT NULL,
  `Payment_Method` varchar(50) DEFAULT NULL,
  `Timestamp` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaction`
--

INSERT INTO `transaction` (`Transaction_ID`, `Train_No`, `Amount`, `Payment_Method`, `Timestamp`) VALUES
(1, 12345, 100, 'Credit Card', '2024-08-30 16:25:13'),
(2, 12345, 100, 'Credit Card', '2024-08-30 16:41:59'),
(3, 12345, 111, 'UPI', '2024-08-30 17:59:26'),
(4, 12345, 111, 'credit card', '2024-08-30 20:16:26');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `username` varchar(50) NOT NULL,
  `password` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`username`, `password`) VALUES
('ayush@123', '123'),
('hardi', '3'),
('hiren', '1'),
('khushi', '1'),
('niyati', '123'),
('rudra', '12'),
('s', '1'),
('SE', '12'),
('sh', '1'),
('shr', '12'),
('shrut', '12'),
('shruti', '123'),
('shur', '1'),
('sw', '1');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `confirm_pass`
--
ALTER TABLE `confirm_pass`
  ADD PRIMARY KEY (`PID`),
  ADD KEY `Train_No` (`Train_No`);

--
-- Indexes for table `train`
--
ALTER TABLE `train`
  ADD PRIMARY KEY (`Train_No`);

--
-- Indexes for table `transaction`
--
ALTER TABLE `transaction`
  ADD PRIMARY KEY (`Transaction_ID`),
  ADD KEY `Train_No` (`Train_No`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `confirm_pass`
--
ALTER TABLE `confirm_pass`
  MODIFY `PID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `transaction`
--
ALTER TABLE `transaction`
  MODIFY `Transaction_ID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `confirm_pass`
--
ALTER TABLE `confirm_pass`
  ADD CONSTRAINT `confirm_pass_ibfk_1` FOREIGN KEY (`Train_No`) REFERENCES `train` (`Train_No`);

--
-- Constraints for table `transaction`
--
ALTER TABLE `transaction`
  ADD CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`Train_No`) REFERENCES `train` (`Train_No`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
