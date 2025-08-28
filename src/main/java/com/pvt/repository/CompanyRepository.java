package com.pvt.repository;

import org.springframework.data.repository.CrudRepository;

import com.pvt.entity.Company;

public interface CompanyRepository extends CrudRepository<Company, Integer> {
    Company findByVoucherCode(String voucherCode);
    boolean existsByVoucherCode(String voucherCode);
    Company findByName(String name);
}