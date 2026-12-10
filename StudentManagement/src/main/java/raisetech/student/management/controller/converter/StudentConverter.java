package raisetech.student.management.controller.converter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import raisetech.student.management.data.CourseStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;

/**
 * 受講生詳細を受講生や受講生コース情報、もしくはその逆の変換を行うコンバーターです。
 */
@Component
public class StudentConverter {

  /**
   * 受講生に紐づく受講生コース情報をマッピングする。
   * 受講生コース情報は受講生に対して複数存在するので、ループをまわして受講生詳細情報を組み立てる。
   * @param studentlist       受講生一覧
   * @param studentCourseList 受講生コース情報のリスト
   * @param courseStatusList コースの申し込み状況のリスト
   * @return　受講生詳細情報のリスト
   */

  public List<StudentDetail> convertStudentDetails(List<Student> studentlist,
      List<StudentCourse> studentCourseList, List<CourseStatus> courseStatusList) {
    List<StudentDetail> studentDetails = new ArrayList<>();
    studentlist.forEach(student -> {
      StudentDetail studentDetail = new StudentDetail();
      studentDetail.setStudent(student);

      List<StudentCourse> convertStudentCourseList = studentCourseList.stream()
          .filter(studentCourse -> student.getStudentId().equals(studentCourse.getStudentId()))
          .peek(studentCourse -> {
            CourseStatus matchedStatus = courseStatusList.stream()
                .filter(status -> studentCourse.getCourseId().equals(status.getCourseId()))
                .findFirst()
                .orElse(null);
            studentCourse.setCourseStatus(matchedStatus);
          })
              .collect(Collectors.toList());
      studentDetail.setStudentCourseList(convertStudentCourseList);
      studentDetails.add(studentDetail);
    });

    return studentDetails;
  }
}
