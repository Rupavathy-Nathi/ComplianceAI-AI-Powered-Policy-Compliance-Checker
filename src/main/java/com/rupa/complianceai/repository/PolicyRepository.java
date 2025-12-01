package com.rupa.complianceai.repository;

import com.rupa.complianceai.model.PolicyDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PolicyRepository extends JpaRepository<PolicyDocument, Long> {

}
