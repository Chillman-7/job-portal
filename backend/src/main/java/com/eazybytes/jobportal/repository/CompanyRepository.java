package com.eazybytes.jobportal.repository;

import com.eazybytes.jobportal.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ListCrudRepository<T, ID> extends CrudRepository<T, ID>
// T = entity type (Company), ID = primary key type (Long)
// findAll(), findAllById(...), and saveAll(...) return List instead of Iterable
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

}
