package raisetech.student.management.domain;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Search criteria for students")
@Getter
@Setter

public class StudentSearchCriteria {

  private String fullName;
  private String furigana;
  private String nickname;
  private String cityAddress;
  private Integer minAge;
  private Integer maxAge;
  private String gender;
  private String courseName;
  private String status;
}
