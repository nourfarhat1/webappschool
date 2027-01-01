package tn.esprit.school;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {

    boolean existsBySchoolNameIgnoreCaseAndGovernorateIgnoreCaseAndClassNameIgnoreCase(
            String schoolName, String governorate, String className);

    boolean existsBySchoolNameIgnoreCaseAndGovernorateIgnoreCaseAndClassNameIgnoreCaseAndIdNot(
            String schoolName, String governorate, String className, Long id);
}