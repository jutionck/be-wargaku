package com.github.jutionck.wargaku.repository;

import com.github.jutionck.wargaku.entity.Emergency;
import com.github.jutionck.wargaku.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmergencyRepository extends JpaRepository<Emergency, Long> {
    Page<Emergency> findByUser(User user, Pageable pageable);
    Page<Emergency> findByResolvedFalse(Pageable pageable);
}
