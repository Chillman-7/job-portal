package com.eazybytes.jobportal.company.controller.service.impl;

import com.eazybytes.jobportal.entity.Company;
import com.eazybytes.jobportal.repository.CompanyRepository;
import com.eazybytes.jobportal.company.service.ICompanyService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CompanyServiceImpl implements ICompanyService {

    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository){
        this.companyRepository = companyRepository;
    }

    //ICompanyService is an interface which has few builtinMethods like findAll which are used for business logic,we use it and then another will just implement it.Like here
    @Override
    public List<Company> getAllCompanies(){
        return companyRepository.findAll();
    }
}
