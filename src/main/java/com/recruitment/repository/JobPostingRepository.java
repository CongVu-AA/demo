package com.recruitment.repository;

import com.recruitment.entity.JobPosting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {


    List<JobPosting> findByEmployerId(Long employerId);

    List<JobPosting> findByStatusAndCreatedAtBetween(
        JobPosting.Status status,
        LocalDateTime from,
        LocalDateTime to
       );

    List<JobPosting> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    List<JobPosting> findByClosedAtBetween(LocalDateTime from, LocalDateTime to);

    Page<JobPosting> findByStatus(JobPosting.Status status, Pageable pageable);

    long countByStatus(JobPosting.Status status);

    @Query("SELECT j FROM JobPosting j WHERE j.status = 'ACTIVE' AND " +
       "(:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
       "OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
       "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
       "AND (:category IS NULL OR j.category = :category) " +
       "AND (:jobType IS NULL OR j.jobType = :jobType)")
    Page<JobPosting> searchJobs(@Param("keyword") String keyword,
                            @Param("location") String location,
                            @Param("category") String category,
                            @Param("jobType") String jobType,
                            Pageable pageable);
}