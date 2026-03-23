package com.cuentas.demo.repository;

import com.cuentas.demo.entity.Registry;
import com.cuentas.demo.entity.enums.DirectionCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistryRepository extends JpaRepository<Registry, String> {

    List<Registry> findByAccountId(String accountId);

    List<Registry> findByOperationId(String operationId);

    List<Registry> findByAccountIdAndDirection(String accountId, DirectionCode direction);
}
