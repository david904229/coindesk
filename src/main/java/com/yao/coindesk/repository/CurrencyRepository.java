package com.yao.coindesk.repository;

import com.yao.coindesk.entity.CurrencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurrencyRepository extends JpaRepository<CurrencyEntity, String> {
    List<CurrencyEntity> findAll();

    CurrencyEntity findByCode(String code);
}
