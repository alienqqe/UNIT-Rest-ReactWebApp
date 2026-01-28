package sk.upjs.ics.ui.assessments;

import java.util.List;

public interface AssessmentService {
    List<AssessmentItemData> listAssessmentItemDataForStudent(long studentId);
}
