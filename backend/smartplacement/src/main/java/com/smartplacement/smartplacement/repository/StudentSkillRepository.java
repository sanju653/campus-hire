package com.smartplacement.smartplacement.repository;




import com.smartplacement.smartplacement.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {
    List<StudentSkill> findByStudentId(Long studentId);
    boolean existsByStudentIdAndSkillNameIgnoreCase(Long studentId, String skillName);
}
