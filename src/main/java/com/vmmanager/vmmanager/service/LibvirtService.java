package com.vmmanager.vmmanager.service;

import org.libvirt.*;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class LibvirtService {

    private static final String LIBVIRT_URI = "qemu:///system";

    public String createVm(String name, int cpu, int memory, int disk, String isoPath) throws InterruptedException, IOException {
        Connect connect = null;
        try {
            String imagePath = "/var/lib/libvirt/images/" + name + ".qcow2";
            ProcessBuilder pb = new ProcessBuilder(
                    "qemu-img", "create", "-f", "qcow2", imagePath, disk + "G"
            );
            pb.inheritIO();
            Process process = pb.start();
            process.waitFor();

            connect = new Connect(LIBVIRT_URI);
            String xml = generateXml(name, cpu, memory, disk, isoPath);
            Domain domain = connect.domainDefineXML(xml);
            return "VM 생성 성공: " + name;
        } catch (LibvirtException e) {
            e.printStackTrace();
            return "VM 생성 실패: " + e.getMessage();
        } finally {
            if (connect != null) {
                try { connect.close(); } catch (LibvirtException e) { e.printStackTrace(); }
            }
        }
    }

    public String deleteVm(String name) {
        Connect connect = null;
        try {
            connect = new Connect(LIBVIRT_URI);
            Domain domain = connect.domainLookupByName(name);
            if (domain.isActive() == 1) {
                domain.destroy();
            }
            domain.undefine();
            return "VM 삭제 성공: " + name;
        } catch (LibvirtException e) {
            e.printStackTrace();
            return "VM 삭제 실패: " + e.getMessage();
        } finally {
            if (connect != null) {
                try { connect.close(); } catch (LibvirtException e) { e.printStackTrace(); }
            }
        }
    }

    public String startVm(String name) {
        Connect connect = null;
        try {
            connect = new Connect(LIBVIRT_URI);
            Domain domain = connect.domainLookupByName(name);
            domain.create();
            return "VM 시작 성공: " + name;
        } catch (LibvirtException e) {
            e.printStackTrace();
            return "VM 시작 실패: " + e.getMessage();
        } finally {
            if (connect != null) {
                try { connect.close(); } catch (LibvirtException e) { e.printStackTrace(); }
            }
        }
    }

    public String stopVm(String name) {
        Connect connect = null;
        try {
            connect = new Connect(LIBVIRT_URI);
            Domain domain = connect.domainLookupByName(name);
            domain.shutdown();
            return "VM 중지 성공: " + name;
        } catch (LibvirtException e) {
            e.printStackTrace();
            return "VM 중지 실패: " + e.getMessage();
        } finally {
            if (connect != null) {
                try { connect.close(); } catch (LibvirtException e) { e.printStackTrace(); }
            }
        }
    }

    private String generateXml(String name, int cpu, int memory, int diskGb, String isoPath) {
        int memoryKb = memory * 1024;
        String cdromXml = (isoPath != null && !isoPath.isEmpty()) ? String.format("""
              <disk type='file' device='cdrom'>
                <driver name='qemu' type='raw'/>
                <source file='%s'/>
                <target dev='hdc' bus='ide'/>
                <readonly/>
              </disk>
        """, isoPath) : "";

        return String.format("""
        <domain type='kvm'>
          <name>%s</name>
          <memory unit='KiB'>%d</memory>
          <currentMemory unit='KiB'>%d</currentMemory>
          <vcpu placement='static'>%d</vcpu>
          <os>
            <type arch='x86_64' machine='pc-i440fx-resolute'>hvm</type>
            <boot dev='cdrom'/>
            <boot dev='hd'/>
          </os>
          <devices>
            <disk type='file' device='disk'>
              <driver name='qemu' type='qcow2'/>
              <source file='/var/lib/libvirt/images/%s.qcow2'/>
              <target dev='vda' bus='virtio'/>
            </disk>
            %s
            <interface type='network'>
              <source network='default'/>
              <model type='virtio'/>
            </interface>
            <graphics type='vnc' port='1' autoport='yes' listen='127.0.0.1'>
                <listen type='address' address='127.0.0.1'/>
            </graphics>
            <video>
                <model type='vga' vram='16384' heads='1'/>
            </video>
          </devices>
        </domain>
        """, name, memoryKb, memoryKb, cpu, name, cdromXml);
    }
}