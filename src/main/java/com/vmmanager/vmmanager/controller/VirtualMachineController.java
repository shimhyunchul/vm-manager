package com.vmmanager.vmmanager.controller;

import com.vmmanager.vmmanager.entity.VirtualMachine;
import com.vmmanager.vmmanager.service.VirtualMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VirtualMachineController {

    private final VirtualMachineService vmService;

    @GetMapping
    public ResponseEntity<List<VirtualMachine>> getAllVms() {
        return ResponseEntity.ok(vmService.getAllVms());
    }

    @PostMapping
    public ResponseEntity<?> createVm(@RequestBody VirtualMachine vm) {
        try {
            return ResponseEntity.ok(vmService.createVm(vm));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVm(@PathVariable Long id) {
        vmService.deleteVm(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VirtualMachine> getVm(@PathVariable Long id) {
        return ResponseEntity.ok(vmService.getVm(id));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<VirtualMachine> startVm(@PathVariable Long id) {
        return ResponseEntity.ok(vmService.startVm(id));
    }

    @PostMapping("/{id}/stop")
    public ResponseEntity<VirtualMachine> stopVm(@PathVariable Long id) {
        return ResponseEntity.ok(vmService.stopVm(id));
    }
}