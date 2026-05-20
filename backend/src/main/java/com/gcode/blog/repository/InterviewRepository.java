package com.gcode.blog.repository;

import com.gcode.blog.entity.Interview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    /**
     * 当前用户的私密 + 公开面试记录（个人 timeline）
     * 安全说明：userId 通过 @Param 绑定参数，避免 SQL 注入
     */
    @Query("SELECT i FROM Interview i WHERE i.user.id = :userId " +
            "AND (:keyword IS NULL OR LOWER(i.company) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "  OR LOWER(i.position) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:result IS NULL OR i.result = :result)")
    Page<Interview> findMine(@Param("userId") Long userId,
                             @Param("keyword") String keyword,
                             @Param("result") String result,
                             Pageable pageable);

    /**
     * 公开面经聚合（按公司可选筛选）
     */
    @Query("SELECT i FROM Interview i WHERE i.isPublic = true " +
            "AND (:company IS NULL OR LOWER(i.company) LIKE LOWER(CONCAT('%', :company, '%')))")
    Page<Interview> findPublic(@Param("company") String company, Pageable pageable);

    /** 当前用户的所有记录（统计用） */
    List<Interview> findByUserId(Long userId);

    /** 某公司公开面经数量 */
    long countByCompanyAndIsPublicTrue(String company);
}
