package raisetech.student.management.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import raisetech.student.management.data.CourseStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentSearchCriteria;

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

   @Test
  void コース申し込み状況の全件検索が行えること() {
    List<CourseStatus> actual = sut.searchCourseStatusList();
    assertEquals(4, actual.size());
   }

  @Test
  void コースIDに紐づくコース申し込み状況の検索が行えること() {
    CourseStatus actual = sut.searchCourseStatus("1");
    assertNotNull(actual);
    assertEquals("1", actual.getCourseId());
    assertEquals("COMPLETED", actual.getStatus());
  }

  @Test
  void コース申し込み状況の登録が行えること() {
    CourseStatus courseStatus = new CourseStatus();
    courseStatus.setCourseId("5");
    courseStatus.setStatus("PROVISIONAL");

    sut.registerCourseStatus(courseStatus);

    List<CourseStatus> actualList = sut.searchCourseStatusList();
    assertEquals(5, actualList.size());
  }

  @Test
  void コース申し込み状況の更新が行えること() {
    CourseStatus updateStatus = new CourseStatus();
    updateStatus.setCourseId("1");
    updateStatus.setStatus("IN_PROGRESS");

    sut.updateCourseStatus(updateStatus);

    CourseStatus actual = sut.searchCourseStatus("1");
    assertEquals("IN_PROGRESS", actual.getStatus());
  }

  @Test
  void 複数条件検索で条件が未指定のとき論理削除されていない全受講生詳細が重複なく取得できること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();

    List<Student> actual = sut.searchStudentByCriteria(criteria);

    //論理削除済（isDeleted = true）がふくまれていないこと
    assertThat(actual).noneMatch(Student::isDeleted);
    //studentIdに重複がないこと
    assertThat(actual).extracting(Student::getStudentId).doesNotHaveDuplicates();
  }

  @Test
  void 複数条件検索で氏名_ニックネーム_年齢範囲を指定して絞り込めること() {
    //テスト用データ
    Student target = new Student();
    target.setFullName("Unique Taro");
    target.setFurigana("Unique Taro");
    target.setNickname("Unitaro");
    target.setEmailAddress("yamada@example.com");
    target.setCityAddress("Kawasaki, Kanagawa");
    target.setAge(28);
    target.setGender("male");
    sut.registerStudent(target);

    Student outOfAge = new Student();
    outOfAge.setFullName("Yamada Jiro");
    outOfAge.setFurigana("Yamada Jiro");
    outOfAge.setNickname("Yamajiro");
    outOfAge.setEmailAddress("jiro@example.com");
    outOfAge.setCityAddress("Kawasaki, Kanagawa");
    outOfAge.setAge(45);
    outOfAge.setGender("male");
    sut.registerStudent(outOfAge);

    //検索条件　Yamada かつ　20～30歳
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setFullName("Unique Taro");
    criteria.setMinAge(20);
    criteria.setMaxAge(30);

    List<Student> actual = sut.searchStudentByCriteria(criteria);

    assertThat(actual).hasSize(1);
    assertThat(actual.get(0).getFullName()).isEqualTo("Unique Taro");
    assertThat(actual.get(0).getNickname()).isEqualTo("Unitaro");
  }

  @Test
  void 複数条件検索でコース名と申し込み状況を指定して該当する受講生詳細のみを取得できること() {
    //受講生登録
    Student student = new Student();
    student.setFullName("Sato Hanako");
    student.setFurigana("Sato Hanako");
    student.setNickname("Hana");
    student.setEmailAddress("hanako@example.com");
    student.setCityAddress("Shibuya, Tokyo");
    student.setAge(24);
    student.setGender("female");
    sut.registerStudent(student);

    //コース登録（2コース用意）
    StudentCourse course1 = new StudentCourse();
    course1.setStudentId(student.getStudentId());
    course1.setCourseName("Java Basic Course");
    sut.registerStudentCourse(course1);

    StudentCourse course2 = new StudentCourse();
    course2.setStudentId(student.getStudentId());
    course2.setCourseName("AWS Course");
    sut.registerStudentCourse(course2);

    //申し込み状況（2つともIN_PROGRESS）
    CourseStatus status1 = new CourseStatus();
    status1.setCourseId(course1.getCourseId());
    status1.setStatus("IN_PROGRESS");
    sut.registerCourseStatus(status1);

    CourseStatus status2 = new CourseStatus();
    status2.setCourseId(course2.getCourseId());
    status2.setStatus("IN_PROGRESS");
    sut.registerCourseStatus(status2);

    //検索条件　コース名[Java]部分一致　かつ　申し込み状況[IN_PROGRESS]
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setCourseName("Java");
    criteria.setStatus("IN_PROGRESS");

    List<Student> actual = sut.searchStudentByCriteria(criteria);

    //2コースとも条件に一致するが受講生は重複せず1件で返ること
    assertThat(actual)
        .filteredOn(s -> s.getStudentId().equals(student.getStudentId()))
        .hasSize(1);
  }
}