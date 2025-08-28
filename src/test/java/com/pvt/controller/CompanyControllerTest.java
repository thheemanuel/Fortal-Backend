package com.pvt.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.pvt.entity.Company;
import com.pvt.repository.CompanyRepository;

@WebMvcTest(CompanyController.class)
public class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyRepository companyRepository;

    private Company company;
    private String companyName;
    private String voucherCode;

    @BeforeEach
    public void setup() {
        companyName = "Techy";
        voucherCode = "12345";

        company = new Company();
        company.setName(companyName);
        company.setVoucherCode(voucherCode);

        Mockito.when(companyRepository.findAll()).thenReturn(Arrays.asList(company));
        Mockito.when(companyRepository.existsByVoucherCode(voucherCode)).thenReturn(true);
        Mockito.when(companyRepository.findByVoucherCode(voucherCode)).thenReturn(company);
    }

    @Test
    public void testGetCompanyNames() throws Exception {
        mockMvc.perform(get("/app/all/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(companyName));
    }

    @Test
    public void testGetCompanyNameByVoucherCode() throws Exception {
        mockMvc.perform(get(String.format("/app/company/%s", voucherCode)))
                .andExpect(status().isOk())
                .andExpect(content().string(companyName));
    }

    @Test
    public void testGetCompanyNameByInvalidVoucherCode() throws Exception {
        String invalidVoucherCode = "54321";
        Mockito.when(companyRepository.existsByVoucherCode(invalidVoucherCode)).thenReturn(false);

        mockMvc.perform(get(String.format("/app/company/%s", invalidVoucherCode)))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
}
