package com.officesupply.repository;

import com.officesupply.model.RequestStatus;
import com.officesupply.model.SupplyRequest;
import com.officesupply.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SupplyRequestRepository extends JpaRepository<SupplyRequest, Long> {
    List<SupplyRequest> findByEmployeeOrderByCreatedAtDesc(User employee);
    List<SupplyRequest> findByEmployeeAndStatusOrderByCreatedAtDesc(User employee, RequestStatus status);
    List<SupplyRequest> findAllByOrderByCreatedAtDesc();
    List<SupplyRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    long countByStatus(RequestStatus status);
    long countByEmployee(User employee);
    long countByEmployeeAndStatus(User employee, RequestStatus status);
}
