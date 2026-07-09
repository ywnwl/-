package com.hospital.hospitalmanagement.news;

import com.hospital.hospitalmanagement.common.CommonStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {
    List<News> findByType(NewsType type);
    List<News> findByTypeAndStatusOrderByPublishedAtDesc(NewsType type, CommonStatus status);
    Optional<News> findByTitle(String title);
}
