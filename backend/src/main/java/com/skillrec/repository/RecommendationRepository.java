package com.skillrec.repository;

import com.skillrec.entity.Recommendation;
import com.skillrec.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByStudent(Student student);
    List<Recommendation> findByStudentAndStatus(Student student, String status);
}
