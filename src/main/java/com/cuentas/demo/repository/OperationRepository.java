package com.cuentas.demo.repository;

import com.cuentas.demo.entity.Operation;
import com.cuentas.demo.entity.enums.OperationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationRepository extends JpaRepository<Operation, String> {

    List<Operation> findByFromAccountId(String fromAccountId);

    List<Operation> findByToAccountId(String toAccountId);

    List<Operation> findByType(OperationType type);

    List<Operation> findByFromAccountIdOrToAccountId(String fromAccountId, String toAccountId);
}
