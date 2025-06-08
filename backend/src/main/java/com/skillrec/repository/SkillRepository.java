package com.skillrec.repository;

import com.skillrec.entity.Skill;
import com.skillrec.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByStudent(Student student);
    boolean existsByStudentAndSkillNameIgnoreCase(Student student, String skillName);
}
