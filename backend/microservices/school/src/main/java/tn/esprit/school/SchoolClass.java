package tn.esprit.school;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class SchoolClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank private String schoolName;
    @NotBlank private String governorate;
    @NotBlank private String className;
    @Min(1) private int studentCount;

    public Long getId() { return id; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String v) { schoolName = v; }
    public String getGovernorate() { return governorate; }
    public void setGovernorate(String v) { governorate = v; }
    public String getClassName() { return className; }
    public void setClassName(String v) { className = v; }
    public int getStudentCount() { return studentCount; }
    public void setStudentCount(int v) { studentCount = v; }
}
