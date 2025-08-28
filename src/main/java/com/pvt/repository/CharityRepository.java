package com.pvt.repository;

import org.springframework.data.repository.CrudRepository;

import com.pvt.entity.CharityOrganization;

public interface CharityRepository extends CrudRepository<CharityOrganization, Integer> {
    boolean existsByCharityName(String charityName);
    CharityOrganization findByCharityName(String charityName);
}