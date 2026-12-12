package raisetech.student.management.controller;

import exception.TestException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.domain.StudentSearchCriteria;
import raisetech.student.management.service.StudentService;

/**
 * 受講生の検索や登録、更新などを行うREST APIとして受け付けるControllerです
 */
@Validated
@RestController
public class StudentController {

  private StudentService service;

  @Autowired
  public StudentController(StudentService service) {
    this.service = service;
  }

  /**
   * 受講生詳細の一覧検索です。 全件検索を行うので、条件指定は行いません。
   *
   * @return　受講生一覧（全件）
   */
  @Operation(summary = "Search all students", description = "Search the list of students.")
  @GetMapping("/studentList")
  public List<StudentDetail> getStudentList() {
    return service.searchStudentList();
  }

  /**
   * 受講生詳細検索です。 IDに紐づく任意の受講生の情報を取得します。
   *
   * @param studentId 受講生ID
   * @return 受講生詳細の一覧
   */
  @Operation(summary = "Search for Students by ID", description = "Search for students with the specified ID")
  @GetMapping("/student/{studentId}")
  public StudentDetail getStudent(@PathVariable @Size(min = 1, max = 3) String studentId) {
    return service.searchStudent(studentId);
  }

  /**
   * 受講生詳細の登録を行います。
   * <p>
   * ＠param studentDetail 受講生詳細
   *
   * @return 実行結果
   */
  @Operation(summary = "Register student", description = "Register a student.")
  @PostMapping("/registerStudent")
  public ResponseEntity<StudentDetail> registerStudent(
      @RequestBody @Valid StudentDetail studentDetail) {
    StudentDetail responseStudentDetail = service.registerStudent(studentDetail);
    return ResponseEntity.ok(responseStudentDetail);
  }

  /**
   * 受講生詳細の更新を行います。 キャンセルフラグの更新もここで行います（論理削除）。
   *
   * @param studentDetail 受講生詳細
   * @return　実行結果
   */
  @Operation(summary = "Update student", description = "Update the student information.")
  @PutMapping("/updateStudent")
  public ResponseEntity<String> updateStudent(@RequestBody @Valid StudentDetail studentDetail) {
    service.updateStudent(studentDetail);
    return ResponseEntity.ok("Update was successful.");
  }
 @Operation(summary = "Exception Handling Test", description = "Perform exception handling tests.")
  @GetMapping("/testException")
  public void testException() throws TestException {
    throw new TestException("This is test exception.");
  }

  /**
   * 各種条件に合った受講生詳細情報、コース情報、申し込み状況を検索します。
   * @param criteria
   * @return　実行結果
   */
  @Operation(
      summary = "Search students by criteria",
      description = "Searches for students matching the specified search criteria."
  )

  @GetMapping("/students/search")
  public List<StudentDetail> searchStudentByCriteria(
      @ModelAttribute StudentSearchCriteria criteria) {
    return service.searchStudentByCriteria(criteria);
  }
}
