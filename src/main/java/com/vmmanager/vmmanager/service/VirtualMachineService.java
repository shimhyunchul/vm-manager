package com.vmmanager.vmmanager.service;

import com.vmmanager.vmmanager.entity.VirtualMachine;
import com.vmmanager.vmmanager.repository.VirtualMachineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VirtualMachineService {

    private final VirtualMachineRepository vmRepository;
    private final LibvirtService libvirtService;

    public List<VirtualMachine> getAllVms() {
        return vmRepository.findAll();
    }

    public VirtualMachine createVm(VirtualMachine vm) {
        if (vmRepository.existsByName(vm.getName())) {
            throw new RuntimeException("already exist name" + vm.getName());
        }
        try {
            libvirtService.createVm(vm.getName(), vm.getCpu(), vm.getMemory(), vm.getDisk(), vm.getIsoPath());
        } catch (Exception e) {
            System.out.println("error" + e.getMessage());
            e.printStackTrace();
        }
        return vmRepository.save(vm);
    }

    public void deleteVm(Long id) {
        VirtualMachine vm = getVm(id);
        libvirtService.deleteVm(vm.getName());
        vmRepository.deleteById(id);
    }

    public VirtualMachine startVm(Long id) {
        VirtualMachine vm = getVm(id);
        libvirtService.startVm(vm.getName());
        vm.setStatus("RUNNING");
        return vmRepository.save(vm);
    }

    public VirtualMachine stopVm(Long id) {
        VirtualMachine vm = getVm(id);
        libvirtService.stopVm(vm.getName());
        vm.setStatus("STOPPED");
        return vmRepository.save(vm);
    }

    public VirtualMachine getVm(Long id) {
        return vmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("VM을 찾을 수 없습니다."));
    }
}