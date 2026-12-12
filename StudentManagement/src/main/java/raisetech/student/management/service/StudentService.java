package raisetech.student.management.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.CourseStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.domain.StudentSearchCriteria;
import raisetech.student.management.repository.StudentRepository;

/**
 * 受講生情報を取り扱うサービスです。 受講生の検索や登録・更新処理を行います。
 */
@Service
public class StudentService {

  private StudentRepository repository;
  private StudentConverter converter;

  @Autowired
  public StudentService(StudentRepository repository, StudentConverter converter) {
    this.repository = repository;
    this.converter = converter;
  }

  /**
   * 受講生詳細の一覧検索です。 全件選択を行うので、条件指定は行いません。
   *
   * @return　受講生詳細一覧（全件）
   */
  public List<StudentDetail> searchStudentList() {
    List<Student> studentList = repository.search();
    List<StudentCourse> studentCourseList = repository.searchStudentsCoursesList();
    List<CourseStatus> courseStatusList = repository.searchCourseStatusList();
    return converter.convertStudentDetails(studentList, studentCourseList, courseStatusList);
  }

  /**
   * 受講生詳細検索です。 IDに紐づく任意の受講生の情報を取得したあと、その受講生に紐づく受講生コース情報,コース申し込み状況を取得して設定します。
   *
   * @param studentId 受講生ID
   * @return　受講生詳細
   */
  public StudentDetail searchStudent(String studentId) {
    Student student = repository.searchStudent(studentId);
    List<StudentCourse> studentCourseList = repository.searchStudentCourseList(studentId);
    studentCourseList.forEach(studentCourse -> {
      CourseStatus courseStatus = repository.searchCourseStatus(studentCourse.getCourseId());
      studentCourse.setCourseStatus(courseStatus);
    });
    return new StudentDetail(student, studentCourseList);
  }

  /**
   * 受講生詳細の登録を行います。 受講生と受講生コース情報、コース申し込み状況を個別に登録します。 受講生コース情報には受講生情報を紐づける値とコース開始日、コース終了日を設定します。
   *
   * @param studentDetail 受講生詳細
   * @return　登録情報を付与した受講生詳細
   */
  @Transactional
  public StudentDetail registerStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();

    repository.registerStudent(student);
    studentDetail.getStudentCourseList().forEach(studentCourse -> {
      initStudentsCourse(studentCourse, student);
      repository.registerStudentCourse(studentCourse);

      CourseStatus courseStatus = initCourseStatus(studentCourse);
      repository.registerCourseStatus(courseStatus);
      studentCourse.setCourseStatus(courseStatus);
    });
    return studentDetail;
  }

  /**
   * 受講生コース情報を登録する際の初期情報を設定します。
   *
   * @param studentCourse 受講生コース情報
   * @param student       受講生
   */
  void initStudentsCourse(StudentCourse studentCourse, Student student) {
    LocalDate now = LocalDate.now();

    studentCourse.setStudentId(student.getStudentId());
    studentCourse.setStartDate(now);
    studentCourse.setCompletionDate(now.plusYears(1));
  }

  CourseStatus initCourseStatus(StudentCourse studentCourse) {
    CourseStatus courseStatus = new CourseStatus();
    courseStatus.setCourseId(studentCourse.getCourseId());

    String status;
    if (studentCourse.getCourseStatus() != null
        && studentCourse.getCourseStatus().getStatus() != null) {
      status = studentCourse.getCourseStatus().getStatus();
    } else {
      status = "PROVISIONAL";
    }
    courseStatus.setStatus(status);
    return courseStatus;
  }

  /**
   * 受講生詳細の更新を行います。 受講生と受講生コース情報、コース申し込み状況をそれぞれ更新します。
   *
   * @param studentDetail 受講生詳細
   */
  @Transactional
  public void updateStudent(StudentDetail studentDetail) {
    repository.updateStudent(studentDetail.getStudent());
    studentDetail.getStudentCourseList().forEach(studentCourse -> {
      repository.updateStudentCourse(studentCourse);

      if (studentCourse.getCourseStatus() != null) {
        CourseStatus courseStatus = studentCourse.getCourseStatus();
        courseStatus.setCourseId(studentCourse.getCourseId());
        repository.updateCourseStatus(courseStatus);
      }
    });
  }

  public List<StudentDetail> searchStudentByCriteria(StudentSearchCriteria criteria) {
    List<Student> studentList = repository.searchStudentByCriteria(criteria);
    List<StudentCourse> studentCourseList = repository.searchStudentsCoursesList();
    List<CourseStatus> courseStatusList = repository.searchCourseStatusList();

    return converter.convertStudentDetails(studentList, studentCourseList, courseStatusList);
  }
}