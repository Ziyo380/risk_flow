package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report,Long> {
    List<Report> findAllByUserOrderByCreatedAtDesc(User user);

}
