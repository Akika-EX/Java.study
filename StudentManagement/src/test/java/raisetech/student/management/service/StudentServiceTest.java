package raisetech.student.management.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.CourseStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.domain.StudentSearchCriteria;
import raisetech.student.management.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentConverter converter;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(repository, converter);
  }

  //テストコードは 準備（Arrange）→ 実行（Act）→ 検証（Assert/Verify） の3段階で進む。

  /**
   * 受講生詳細の一覧検索のテストです。
   */
  @Test
  void 受講生詳細一覧検索で受講生詳細情報の一覧が取得できること() {
    //Arrange
    List<Student> studentList = new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    List<CourseStatus> courseStatusList = new ArrayList<>();

    when(repository.search()).thenReturn(studentList);
    when(repository.searchStudentsCoursesList()).thenReturn(studentCourseList);

    //Act
    sut.searchStudentList();

    //Assert/Verify
    verify(repository, times(1)).search();
    verify(repository, times(1)).searchStudentsCoursesList();
    verify(repository, times(1)).searchCourseStatusList();
    verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList,
        courseStatusList);
  }

  /**
   * 受講生詳細検索のテストです。
   */
  @Test
  void 受講生詳細検索_studentIdに紐づいた受講生詳細情報が取得できること() {
    //Arrange
    String studentId = "1";
    Student student = new Student();
    student.setStudentId(studentId);
    List<StudentCourse> studentCourseList = new ArrayList<>();

    when(repository.searchStudent(studentId)).thenReturn(student);
    when(repository.searchStudentCourseList(studentId)).thenReturn(studentCourseList);

    //Act
    StudentDetail actual = sut.searchStudent(studentId);

    //Assert/Verify
    verify(repository, times(1)).searchStudent(studentId);
    verify(repository, times(1)).searchStudentCourseList(studentId);
    assertEquals(student, actual.getStudent());
    assertEquals(studentCourseList, actual.getStudentCourseList());
  }

  /**
   * 存在しない受講生を検索したときのテストです。
   */
  @Test
  void 受講生詳細検索_受講生が存在しないときに空の受講生詳細が返ってくること() {
    //Arrange
    String studentId = "1000000";
    when(repository.searchStudent(studentId)).thenReturn(null);

    //Act
    StudentDetail actual = sut.searchStudent(studentId);

    //Assert/Verify
    assertNull(actual.getStudent());
    assertEquals(0, actual.getStudentCourseList().size());
  }

  /**
   * 受講生詳細の登録のテストです。
   */
  @Test
  void 受講生詳細登録_受講生詳細情報と受講生コース情報が登録処理されること() {
    //Arrange
    Student student = new Student();
    student.setStudentId("1");

    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    //Act
    StudentDetail actual = sut.registerStudent(studentDetail);

    //Assert/Verify
    verify(repository, times(1)).registerStudent(student);
    verify(repository, times(1)).registerStudentCourse(studentCourse);
  }

  @Test
  void 受講生詳細の登録_初期化処理が行われること() {
    String id = "10000";
    Student student = new Student();
    student.setStudentId(id);
    StudentCourse studentCourse = new StudentCourse();

    sut.initStudentsCourse(studentCourse, student);

    assertEquals("10000", studentCourse.getStudentId());
    assertEquals(LocalDate.now().getDayOfMonth(),
        studentCourse.getStartDate().getDayOfMonth());
    assertEquals(LocalDate.now().plusYears(1).getYear(),
        studentCourse.getCompletionDate().getYear());
  }

  /**
   * 受講生詳細の登録に失敗したとき、コース情報の登録が行われないことのテストです。
   */
  @Test
  void 受講生詳細の登録_登録に失敗したときコース情報の登録が行われないことのテスト() {
    //Arrange
    Student student = new Student();
    student.setStudentId("1");
    StudentCourse studentCourse = new StudentCourse();
    StudentDetail studentDetail = new StudentDetail(student, List.of(studentCourse));
    doThrow(new RuntimeException("Error")).when(repository).registerStudent(student);

    //Act
    assertThrows(RuntimeException.class, () -> {
      sut.registerStudent(studentDetail);
    });

    //Verify
    verify(repository, times(1)).registerStudent(student);
    verify(repository, never()).registerStudentCourse(studentCourse);
  }

  /**
   * 受講生詳細の登録時、コース情報が空欄のときにはコース登録が行われないことのテストです。
   */
  @Test
  void 受講生詳細の登録_コース情報が空欄だったときコース登録が行われないこと() {
    //Arrange
    Student student = new Student();
    student.setStudentId("1");
    StudentDetail studentDetail = new StudentDetail(student, new ArrayList<>());

    //Act
    sut.registerStudent(studentDetail);

    //Assert/Verify
    verify(repository, times(1)).registerStudent(student);
    verify(repository, never()).registerStudentCourse(any());
  }

  /**
   * 受講生詳細の更新のテストです。
   */
  @Test
  void 受講生詳細の更新_受講生詳細情報と受講生コース情報の更新処理が行われること() {
    //Arrange
    Student student = new Student();
    student.setStudentId("1");

    StudentCourse studentCourse1 = new StudentCourse();
    StudentCourse studentCourse2 = new StudentCourse();
    List<StudentCourse> studentCourseList = List.of(studentCourse1, studentCourse2);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    //Act
    sut.updateStudent(studentDetail);

    //Assert/Verify
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(1)).updateStudentCourse(studentCourse1);
    verify(repository, times(1)).updateStudentCourse(studentCourse2);
  }

  @Test
  void 受講生詳細の検索_受講生情報_受講生コース情報_申し込み状況が取得できること() {
    //Arrange
    String studentId = "999";
    Student student = new Student();
    student.setStudentId(studentId);

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("1");
    studentCourse.setStudentId(studentId);
    List<StudentCourse> studentCourseList = List.of(studentCourse);

    CourseStatus courseStatus = new CourseStatus();
    courseStatus.setStatusId("1");
    courseStatus.setCourseId("1");
    courseStatus.setStatus("IN_PROGRESS");

    when(repository.searchStudent(studentId)).thenReturn(student);
    when(repository.searchStudentCourseList(studentId)).thenReturn(studentCourseList);
    when(repository.searchCourseStatus("1")).thenReturn(courseStatus);

    //Act
    StudentDetail actual = sut.searchStudent(studentId);

    //Assert/Verify
    verify(repository, times(1)).searchStudent(studentId);
    verify(repository, times(1)).searchStudentCourseList(studentId);
    verify(repository, times(1)).searchCourseStatus("1");
    assertEquals(student, actual.getStudent());
    assertEquals(courseStatus, actual.getStudentCourseList().get(0).getCourseStatus());
  }

  @Test
  void 受講生詳細の登録_受講生_コース情報_申し込み状況の登録が行えること() {
    //Arrange
    Student student = new Student();
    student.setStudentId("1");

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("10");

    StudentDetail studentDetail = new StudentDetail(student, List.of(studentCourse));

    //Act
    StudentDetail actual = sut.registerStudent(studentDetail);

    //Assert/Verify
    verify(repository, times(1)).registerStudent(student);
    verify(repository, times(1)).registerStudentCourse(studentCourse);
    verify(repository, times(1)).registerCourseStatus(any(CourseStatus.class));

    assertNotNull(actual.getStudentCourseList().get(0).getCourseStatus());
    assertEquals("PROVISIONAL", actual.getStudentCourseList().get(0).getCourseStatus().getStatus());
  }

  @Test
  void コース申し込み状況の初期設定_申し込み状況が指定されている場合には指定された値が設定されること() {
    //Arrange
    CourseStatus selectedStatus = new CourseStatus();
    selectedStatus.setStatus("CONFIRMED");

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("10");
    studentCourse.setCourseStatus(selectedStatus);

    //Act
    CourseStatus actual = sut.initCourseStatus(studentCourse);

    //Assert/Verify
    assertEquals("10", actual.getCourseId());
    assertEquals("CONFIRMED", actual.getStatus());
  }

  @Test
  void コース申し込み状況の初期設定_申し込み状況が未指定の場合は仮申し込みが設定されること() {
    //Arrange
    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("10");

    //Act
    CourseStatus actual = sut.initCourseStatus(studentCourse);

    //Assert/Verify
    assertEquals("10", actual.getCourseId());
    assertEquals("PROVISIONAL", actual.getStatus());
  }

  @Test
  void 受講生詳細の更新_受講生情報_コース情報_申し込み状況の更新が行えること() {
    //Arrange
    Student student = new Student();
    CourseStatus courseStatus = new CourseStatus();
    courseStatus.setStatus("COMPLETED");

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("10");
    studentCourse.setCourseStatus(courseStatus);

    StudentDetail studentDetail = new StudentDetail(student, List.of(studentCourse));

    //Act
    sut.updateStudent(studentDetail);

    //Assert/Verify
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(1)).updateStudentCourse(studentCourse);
    verify(repository, times(1)).updateCourseStatus(courseStatus);
    assertEquals("10", courseStatus.getCourseId());
  }

  @Test
  void 複数条件検索が実行できて条件に一致する受講生詳細リスト_コース情報_申し込み状況が返ってくること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setFullName("Tesuto");
    criteria.setStatus("IN_PROGRESS");

    List<Student> studentList = List.of();
    List<StudentCourse> studentCourseList = List.of();
    List<CourseStatus> courseStatusList = List.of();
    List<StudentDetail> expected = List.of();

    when(repository.searchStudentByCriteria(criteria)).thenReturn(studentList);
    when(repository.searchStudentsCoursesList()).thenReturn(studentCourseList);
    when(repository.searchCourseStatusList()).thenReturn(courseStatusList);
    when(converter.convertStudentDetails(studentList, studentCourseList, courseStatusList)).thenReturn(expected);

    List<StudentDetail> actual = sut.searchStudentByCriteria(criteria);

    assertThat(actual).isEqualTo(expected);
    verify(repository, times(1)).searchStudentByCriteria(criteria);
    verify(repository, times(1)).searchStudentsCoursesList();
    verify(repository, times(1)).searchCourseStatusList();
    verify(converter, times(1)).convertStudentDetails(
        studentList, studentCourseList, courseStatusList);
  }

}

