CREATE TABLE IF NOT EXISTS students (
    studentId INT PRIMARY KEY AUTO_INCREMENT,
    fullName VARCHAR(50) NOT NULL,
    furigana VARCHAR(50) NOT NULL,
    nickname VARCHAR(50),
    emailAddress VARCHAR(100) NOT NULL,
    cityAddress VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(10) NOT NULL,
    remark VARCHAR(255),
    isDeleted BOOLEAN DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS students_courses (
    courseId INT PRIMARY KEY AUTO_INCREMENT,
    studentId INT NOT NULL,
    startDate DATE,
    completionDate DATE,
    courseName VARCHAR(100) NOT NULL
    );

CREATE TABLE IF NOT EXISTS course_application_statuses (
    statusId INT AUTO_INCREMENT PRIMARY KEY,
    courseId INT NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL
    );