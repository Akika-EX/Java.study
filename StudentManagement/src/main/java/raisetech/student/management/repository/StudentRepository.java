package raisetech.student.management.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import raisetech.student.management.data.CourseStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentSearchCriteria;

/**
 * 受講生テーブルと受講生コース情報テーブルと紐づくRepositoryです。
 */

@Mapper
public interface StudentRepository {

  /**
   * 受講生の全件検索を行います。
   *
   * @return　受講生一覧（全件）
   */
  List<Student> search();

  /**
   * 受講生の検索を行います。
   *
   * @param studentId　受講生ID
   * @return　受講生
   */
  Student searchStudent(String studentId);

  /**
   * 受講生のコース情報の全件検索を行います。
   *
   * @return　受講生のコース情報（全件）
   */
  List<StudentCourse> searchStudentsCoursesList();

  /**
   * 受講生IDに紐づく受講生コース情報を検索します。
   * @param studentId　受講生ID
   * @return　受講生IDに紐づく受講生コース情報
   */
  List<StudentCourse> searchStudentCourseList(String studentId);

  /**
   * 受講生を新規登録します。IDに関しては自動採番を行います。
   *
   * @param student　受講生
   */
  void registerStudent(Student student);

  /**
   * 受講生コース情報を新規登録します。IDに関しては自動採番を行います。
   *
   * @param studentCourse　受講生コース情報
   */
  void registerStudentCourse(StudentCourse studentCourse);

  /**
   * 受講生を更新します。
   *
   * @param student　受講生
   */
  void updateStudent(Student student);

  /**
   * 受講生コース情報のコース名を更新します。
   * @param studentCourse　受講生コース情報
   */
  void updateStudentCourse(StudentCourse studentCourse);

  /**
   * コース申し込み状況の全件検索を行います。
   * @return コース申し込み状況一覧（全件）
   */
  List<CourseStatus> searchCourseStatusList();

  /**
   * コースIDに紐づくコース申し込み状況を検索します。
   * @param courseId　コースID
   * @return コース申し込み状況
   */
  CourseStatus searchCourseStatus(String courseId);

  /**
   * コース申し込み状況の登録を行います。IDは自動採番を行います。
   * @param courseStatus　コース申し込み状況
   */
  void registerCourseStatus(CourseStatus courseStatus);

  /**
   * コース申し込み状況のステータス更新を行います。
   * @param courseStatus　コース申し込み状況
   */
  void updateCourseStatus(CourseStatus courseStatus);

  /**
   * 受講生を、各条件を基に検索します。
   * @return 条件に合った受講生一覧
   */
  List<Student> searchStudentByCriteria(StudentSearchCriteria criteria);

}

