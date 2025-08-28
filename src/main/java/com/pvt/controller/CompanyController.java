package com.pvt.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.pvt.entity.Company;
import com.pvt.repository.CompanyRepository;

@RestController
@RequestMapping(path = "/app/")
@CrossOrigin
@ResponseBody
public class CompanyController {

    @Autowired
    private CompanyRepository companyRepository;

    @GetMapping("/all/companies")
    public @ResponseBody List<String> getCompanyNames() {
        Iterable<Company> companies = companyRepository.findAll();
        List<String> companyNames = new ArrayList<>();

        for (Company company : companies) {
            companyNames.add(company.getName());
        }

        return companyNames;
    }

    @GetMapping("/company/{voucherCode}")
    public @ResponseBody String getCompanyNameByVoucherCode(@PathVariable String voucherCode) {
        if (companyRepository.existsByVoucherCode(voucherCode)) {
            return companyRepository.findByVoucherCode(voucherCode).getName();
        }

        return null;

    }

    // Method for hardcoding companies to DB
    @PostMapping("/registerCompany")
    public ResponseEntity<String> registerCompany(@RequestBody Company companyDTO) {
        Company company = new Company();
        company.setName(companyDTO.getName());
        company.setVoucherCode(companyDTO.getVoucherCode());
        companyRepository.save(company);

        return ResponseEntity.ok("Company registered successfully");
    }

}
