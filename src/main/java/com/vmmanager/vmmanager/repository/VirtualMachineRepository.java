package com.vmmanager.vmmanager.repository;

import com.vmmanager.vmmanager.entity.VirtualMachine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VirtualMachineRepository extends JpaRepository<VirtualMachine, Long> {
    boolean existsByName(String name);
}
