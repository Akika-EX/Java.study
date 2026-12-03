package raisetech.student.management.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;

@MybatisTest
class StudentRepositoryTest {

  @Autowired
  private StudentRepository sut;

  @Test
  void 受講生の全件検索が行えること() {
    List<Student> actual = sut.search();
    assertThat(actual.size()).isEqualTo(3);
  }

  @Test
  void 受講生IDに紐づく受講生情報の検索が行えること() {
    Student actual = sut.searchStudent("1");
    assertThat(actual).isNotNull();
    assertThat(actual.getStudentId()).isEqualTo("1");
  }

  @Test
  void 受講生コース情報の全件検索が行えること() {
    List<StudentCourse> actual = sut.searchStudentsCoursesList();
    assertThat(actual).isNotEmpty();
  }

  @Test
  void 受講生IDに紐づく受講生コース情報の検索が行えること() {
    List<StudentCourse> actual = sut.searchStudentCourseList("1");
    assertThat(actual).isNotEmpty();
    assertThat(actual).allSatisfy(studentCourse ->
        assertThat(studentCourse.getStudentId()).isEqualTo("1"));
  }

  @Test
  void 受講生の登録が行えること() {
    Student student = new Student();
    student.setFullName("Tesuto Taro");
    student.setFurigana("Tesuto Taro");
    student.setNickname("Testuto");
    student.setEmailAddress("test@example.com");
    student.setCityAddress("Tokyo");
    student.setGender("male");
    student.setDeleted(false);

    sut.registerStudent(student);

    List<Student> actual = sut.search();

    assertThat(actual.size()).isEqualTo(4);
  }

  @Test
  void 受講生コース情報の登録が行えること() {
    int beforeSize = sut.searchStudentsCoursesList().size();

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setStudentId("1");
    studentCourse.setCourseName("Javaコース");
    studentCourse.setStartDate(LocalDate.of(2026, 4, 1));
    studentCourse.setCompletionDate(LocalDate.of(2026, 4, 2));

    sut.registerStudentCourse(studentCourse);

    List<StudentCourse> actual = sut.searchStudentsCoursesList();
    assertThat(actual).hasSize(beforeSize + 1);
    assertThat(studentCourse.getCourseId()).isNotNull();
  }

  @Test
  void 受講生情報の更新が行えること() {
    Student student = sut.searchStudent("1");
    student.setFullName("Update Taro");

    sut.updateStudent(student);

    Student actual = sut.searchStudent("1");
    assertThat(actual.getFullName()).isEqualTo("Update Taro");
  }

  @Test
  void 受講生コース名の更新が行えること() {
    List<StudentCourse> course = sut.searchStudentCourseList("1");
    StudentCourse testCourseName = course.get(0);

    testCourseName.setCourseName("Update Course");

    sut.updateStudentCourse(testCourseName);

    List<StudentCourse> actual = sut.searchStudentCourseList("1");
    assertThat(actual.get(0).getCourseName()).isEqualTo("Update Course");
   }
}