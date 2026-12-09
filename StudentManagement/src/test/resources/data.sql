INSERT INTO students (fullName, furigana, nickname, emailAddress, cityAddress, age, gender, remark, isDeleted)
VALUES
    ( 'Taro Yamada', 'Yamada Taro', 'Taro', 'taro.yamada@example.com', 'Shinjuku-ku, Tokyo', 20, 'Male', 'No remarks', 0),
    ( 'Hanako Sato', 'Sato Hanako', 'Hana', 'hanako.sato@example.com', 'Yokohama-shi, Kanagawa', 22, 'Female', 'Taking Java course', 0),
    ( 'Ichiro Suzuki', 'Suzuki Ichiro', NULL, 'ichiro.suzuki@example.com', 'Osaka-shi, Osaka', 25, 'Male', NULL, 1);

INSERT INTO students_courses (studentId, startDate, completionDate, courseName)
VALUES
    (1,'2026-04-01', '2026-09-30', 'Java Fullstack Course'),
    (2,'2026-10-01', NULL, 'AWS Cloud Practice Course'),
    (3,'2026-05-15', '2026-11-15', 'Frontend Development Course'),
    (4,'2026-01-10', '2026-06-30', 'Python Data Analysis Course');

INSERT INTO course_application_statuses (courseId, status)
VALUES
    (1, 'COMPLETED'),
    (2, 'IN_PROGRESS'),
    (3, 'CONFIRMED'),
    (4, 'PROVISIONAL');