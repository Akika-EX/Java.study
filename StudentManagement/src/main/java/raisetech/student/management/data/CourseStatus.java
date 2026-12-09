package raisetech.student.management.data;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "Course status")
@Getter
@Setter

public class CourseStatus {

    private String statusId;
    private String courseId;

    @Pattern(
        regexp = "^(PROVISIONAL|CONFIRMED|IN_PROGRESS|COMPLETED)$",
        message = "Status must be PROVISIONAL, CONFIRMED, IN_PROGRESS, or COMPLETED."
    )

    private String status;
  }
