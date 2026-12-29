package com.smartplacement.smartplacement.repository;


import com.smartplacement.smartplacement.entity.StudentSocialLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentSocialLinkRepository extends JpaRepository<StudentSocialLink, Long> {
    List<StudentSocialLink> findByStudentId(Long studentId);
}
