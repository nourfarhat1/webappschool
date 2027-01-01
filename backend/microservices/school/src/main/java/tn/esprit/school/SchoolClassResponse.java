package tn.esprit.school;

public record SchoolClassResponse(Long id, String schoolName, String governorate,
                                  String className, int studentCount) {

    static SchoolClassResponse from(SchoolClass c) {
        return new SchoolClassResponse(c.getId(), c.getSchoolName(), c.getGovernorate(),
                c.getClassName(), c.getStudentCount());
    }
}