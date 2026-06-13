CREATE DATABASE IF NOT EXISTS session2 DEFAULT CHARSET=utf8;

USE session2;

SET FOREIGN_KEY_CHECKS=0;

DROP TABLE IF EXISTS `grade`;
DROP TABLE IF EXISTS `course_selection`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `student`;
DROP TABLE IF EXISTS `class_info`;
DROP TABLE IF EXISTS `teacher`;

CREATE TABLE `teacher` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `TeacherNo` varchar(15) NOT NULL COMMENT '工号',
  `Name` varchar(50) NOT NULL COMMENT '姓名',
  `Gender` tinyint(1) NOT NULL COMMENT '性别 1-男 2-女',
  `Department` varchar(50) NOT NULL COMMENT '所属部门',
  `Phone` varchar(20) NOT NULL COMMENT '联系方式',
  `EntryDate` date NOT NULL COMMENT '入职日期',
  `Password` varchar(50) NOT NULL DEFAULT '123123' COMMENT '密码',
  PRIMARY KEY (`Id`),
  UNIQUE KEY `UNQ_TeacherNo` (`TeacherNo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `teacher` VALUES (1, 't2020010101', '王建国', 1, '计算机学院', '13900139001', '2020-09-01', '123123');
INSERT INTO `teacher` VALUES (2, 't2018010102', '李秀英', 2, '数学学院', '13900139002', '2018-03-15', '123123');
INSERT INTO `teacher` VALUES (3, 't2019010103', '张明远', 1, '计算机学院', '13900139003', '2019-09-01', '123123');
INSERT INTO `teacher` VALUES (4, 't2021010104', '陈晓红', 2, '外语学院', '13900139004', '2021-09-01', '123123');
INSERT INTO `teacher` VALUES (5, 't2017010105', '刘德伟', 1, '物理学院', '13900139005', '2017-03-01', '123123');

CREATE TABLE `class_info` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `ClassName` varchar(50) NOT NULL COMMENT '班级名称',
  `College` varchar(50) NOT NULL COMMENT '所属学院',
  `Department` varchar(50) NOT NULL COMMENT '所属系部',
  `StudentCount` int(11) NOT NULL COMMENT '班级人数',
  PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `class_info` VALUES (1, '软件工程1班', '计算机学院', '计算机系', 40);
INSERT INTO `class_info` VALUES (2, '计算机科学与技术2班', '信息工程学院', '计算机科学系', 38);
INSERT INTO `class_info` VALUES (3, '软件工程1班', '信息工程学院', '软件工程系', 42);
INSERT INTO `class_info` VALUES (4, '数学与应用数学1班', '理学院', '数学系', 35);
INSERT INTO `class_info` VALUES (5, '英语1班', '外国语学院', '英语系', 36);

CREATE TABLE `student` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `StudentNo` varchar(15) NOT NULL COMMENT '学号',
  `Name` varchar(50) NOT NULL COMMENT '姓名',
  `Gender` tinyint(1) NOT NULL COMMENT '性别 1-男 2-女',
  `BirthDate` date NOT NULL COMMENT '出生日期',
  `EnrollDate` date NOT NULL COMMENT '入学日期',
  `Phone` varchar(20) NOT NULL COMMENT '联系方式',
  `ClassId` int(11) NOT NULL COMMENT '所属班级',
  `Password` varchar(50) NOT NULL DEFAULT '123123' COMMENT '密码',
  PRIMARY KEY (`Id`),
  UNIQUE KEY `UNQ_StudentNo` (`StudentNo`),
  KEY `FK_Student_Class` (`ClassId`),
  CONSTRAINT `FK_Student_Class` FOREIGN KEY (`ClassId`) REFERENCES `class_info` (`Id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `student` VALUES (1, '2023080101', '王堉鑫', 1, '2003-05-12', '2022-09-01', '13800138001', 1, '123123');
INSERT INTO `student` VALUES (2, '2022010102', '钱雅婷', 2, '2003-08-23', '2022-09-01', '13800138002', 1, '123123');
INSERT INTO `student` VALUES (3, '2022010103', '孙浩然', 1, '2003-11-05', '2022-09-01', '13800138003', 2, '123123');
INSERT INTO `student` VALUES (4, '2022010104', '李思琪', 2, '2003-02-18', '2022-09-01', '13800138004', 2, '123123');
INSERT INTO `student` VALUES (5, '2022010105', '周子轩', 1, '2003-07-30', '2022-09-01', '13800138005', 3, '123123');
INSERT INTO `student` VALUES (6, '2022010106', '吴佳欣', 2, '2003-09-14', '2022-09-01', '13800138006', 3, '123123');
INSERT INTO `student` VALUES (7, '2022010107', '郑凯文', 1, '2003-04-22', '2022-09-01', '13800138007', 4, '123123');
INSERT INTO `student` VALUES (8, '2022010108', '王诗涵', 2, '2003-12-01', '2022-09-01', '13800138008', 5, '123123');
INSERT INTO `student` VALUES (9, '2023010101', '冯俊杰', 1, '2004-06-10', '2023-09-01', '13800138009', 1, '123123');
INSERT INTO `student` VALUES (10, '2023010102', '陈雨萱', 2, '2004-01-25', '2023-09-01', '13800138010', 3, '123123');

CREATE TABLE `course` (
  `CourseNo` varchar(5) NOT NULL COMMENT '课程编号',
  `CourseName` varchar(100) NOT NULL COMMENT '课程名称',
  `Credit` decimal(2,1) NOT NULL COMMENT '课程学分',
  `TeacherNo` varchar(15) NOT NULL COMMENT '授课老师工号',
  PRIMARY KEY (`CourseNo`),
  KEY `FK_Course_Teacher` (`TeacherNo`),
  CONSTRAINT `FK_Course_Teacher` FOREIGN KEY (`TeacherNo`) REFERENCES `teacher` (`TeacherNo`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `course` VALUES ('10001', '数据结构', 4.0, 't2020010101');
INSERT INTO `course` VALUES ('10002', '操作系统', 3.5, 't2020010101');
INSERT INTO `course` VALUES ('10003', '高等数学', 5.0, 't2018010102');
INSERT INTO `course` VALUES ('10004', '线性代数', 3.0, 't2018010102');
INSERT INTO `course` VALUES ('10005', '计算机网络', 3.5, 't2019010103');
INSERT INTO `course` VALUES ('10006', '大学英语', 2.0, 't2021010104');
INSERT INTO `course` VALUES ('10007', '大学物理', 4.0, 't2017010105');

CREATE TABLE `course_selection` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `StudentNo` varchar(15) NOT NULL COMMENT '学号',
  `CourseNo` varchar(5) NOT NULL COMMENT '课程编号',
  `SelectDate` date NOT NULL COMMENT '选课日期',
  `Status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '选课状态 1-已注册 0-未注册',
  PRIMARY KEY (`Id`),
  KEY `FK_Selection_Student` (`StudentNo`),
  KEY `FK_Selection_Course` (`CourseNo`),
  CONSTRAINT `FK_Selection_Student` FOREIGN KEY (`StudentNo`) REFERENCES `student` (`StudentNo`) ON UPDATE CASCADE,
  CONSTRAINT `FK_Selection_Course` FOREIGN KEY (`CourseNo`) REFERENCES `course` (`CourseNo`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `course_selection` VALUES (1, '2022010101', '10001', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (2, '2022010101', '10003', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (3, '2022010102', '10001', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (4, '2022010102', '10006', '2023-09-06', 1);
INSERT INTO `course_selection` VALUES (5, '2022010103', '10002', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (6, '2022010103', '10003', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (7, '2022010104', '10004', '2023-09-06', 1);
INSERT INTO `course_selection` VALUES (8, '2022010104', '10006', '2023-09-06', 1);
INSERT INTO `course_selection` VALUES (9, '2022010105', '10005', '2023-09-07', 1);
INSERT INTO `course_selection` VALUES (10, '2022010105', '10001', '2023-09-07', 1);
INSERT INTO `course_selection` VALUES (11, '2022010106', '10005', '2023-09-07', 1);
INSERT INTO `course_selection` VALUES (12, '2022010107', '10003', '2023-09-05', 1);
INSERT INTO `course_selection` VALUES (13, '2022010107', '10007', '2023-09-08', 1);
INSERT INTO `course_selection` VALUES (14, '2022010108', '10006', '2023-09-06', 0);
INSERT INTO `course_selection` VALUES (15, '2023010101', '10001', '2024-09-03', 1);
INSERT INTO `course_selection` VALUES (16, '2023010101', '10005', '2024-09-03', 1);
INSERT INTO `course_selection` VALUES (17, '2023010102', '10001', '2024-09-03', 1);
INSERT INTO `course_selection` VALUES (18, '2023010102', '10006', '2024-09-04', 0);

CREATE TABLE `grade` (
  `Id` int(11) NOT NULL AUTO_INCREMENT,
  `StudentNo` varchar(15) NOT NULL COMMENT '学号',
  `CourseNo` varchar(5) NOT NULL COMMENT '课程编号',
  `Score` decimal(5,1) DEFAULT NULL COMMENT '学生成绩',
  `ExamTime` datetime NOT NULL COMMENT '考试时间',
  `ExamPlace` varchar(50) NOT NULL COMMENT '考试地点',
  PRIMARY KEY (`Id`),
  KEY `FK_Grade_Student` (`StudentNo`),
  KEY `FK_Grade_Course` (`CourseNo`),
  CONSTRAINT `FK_Grade_Student` FOREIGN KEY (`StudentNo`) REFERENCES `student` (`StudentNo`) ON UPDATE CASCADE,
  CONSTRAINT `FK_Grade_Course` FOREIGN KEY (`CourseNo`) REFERENCES `course` (`CourseNo`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `grade` VALUES (1, '2022010101', '10001', 88.0, '2024-01-10 09:00:00', '教学楼A-301');
INSERT INTO `grade` VALUES (2, '2022010101', '10003', 92.5, '2024-01-12 14:00:00', '教学楼B-205');
INSERT INTO `grade` VALUES (3, '2022010102', '10001', 76.0, '2024-01-10 09:00:00', '教学楼A-301');
INSERT INTO `grade` VALUES (4, '2022010102', '10006', 85.0, '2024-01-15 09:00:00', '外语楼-102');
INSERT INTO `grade` VALUES (5, '2022010103', '10002', 81.0, '2024-01-11 09:00:00', '教学楼A-302');
INSERT INTO `grade` VALUES (6, '2022010103', '10003', 67.5, '2024-01-12 14:00:00', '教学楼B-205');
INSERT INTO `grade` VALUES (7, '2022010104', '10004', 90.0, '2024-01-13 09:00:00', '教学楼B-201');
INSERT INTO `grade` VALUES (8, '2022010104', '10006', 78.0, '2024-01-15 09:00:00', '外语楼-102');
INSERT INTO `grade` VALUES (9, '2022010105', '10005', 95.0, '2024-01-14 09:00:00', '教学楼A-401');
INSERT INTO `grade` VALUES (10, '2022010105', '10001', 72.0, '2024-01-10 09:00:00', '教学楼A-301');
INSERT INTO `grade` VALUES (11, '2022010106', '10005', 83.5, '2024-01-14 09:00:00', '教学楼A-401');
INSERT INTO `grade` VALUES (12, '2022010107', '10003', 91.0, '2024-01-12 14:00:00', '教学楼B-205');
INSERT INTO `grade` VALUES (13, '2022010107', '10007', 86.0, '2024-01-16 09:00:00', '物理楼-103');

SET FOREIGN_KEY_CHECKS=1;
