import React, { useState, useEffect } from 'react';
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/vms';

function VmManager() {
  const [vms, setVms] = useState([]);
  const [form, setForm] = useState({
    name: '',
    cpu: '',
    memory: '',
    disk: '',
    isoPath: ''
  });

  useEffect(() => {
    fetchVms();
  }, []);

  const fetchVms = async () => {
    const response = await axios.get(API_URL);
    setVms(response.data);
  };

  const createVm = async () => {
    if (!form.name || !form.cpu || !form.memory || !form.disk) {
      alert('모든 항목을 입력해주세요!');
      return;
    }
    try{
    await axios.post(API_URL, {
      name: form.name,
      cpu: parseInt(form.cpu),
      memory: parseInt(form.memory),
      disk: parseInt(form.disk),
      isoPath: form.isoPath
    });
    setForm({ name: '', cpu: '', memory: '', disk: '' });
    fetchVms();
  } catch (error) {
    alert(error.response?.data || 'faild vm create');
  }
};

  const deleteVm = async (id) => {
    await axios.delete(`${API_URL}/${id}`);
    fetchVms();
  };

  const startVm = async (id) => {
    await axios.post(`${API_URL}/${id}/start`);
    fetchVms();
  };

  const stopVm = async (id) => {
    await axios.post(`${API_URL}/${id}/stop`);
    fetchVms();
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'RUNNING': return '#4CAF50';
      case 'STOPPED': return '#f44336';
      default: return '#ff9800';
    }
  };

  return (
    <div style={{ padding: '30px', fontFamily: 'Arial' }}>
      <h1>VM 관리 시스템</h1>

      <div style={{ marginBottom: '30px', padding: '20px', border: '1px solid #ddd', borderRadius: '8px' }}>
        <h2>VM 생성</h2>
        <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
          <input
            placeholder="VM 이름"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ddd' }}
          />
          <input
            placeholder="CPU 수"
            type="number"
            value={form.cpu}
            onChange={(e) => setForm({ ...form, cpu: e.target.value })}
            style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ddd' }}
          />
          <input
            placeholder="메모리 (MB)"
            type="number"
            value={form.memory}
            onChange={(e) => setForm({ ...form, memory: e.target.value })}
            style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ddd' }}
          />
          <input
            placeholder="디스크 (GB)"
            type="number"
            value={form.disk}
            onChange={(e) => setForm({ ...form, disk: e.target.value })}
            style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ddd' }}
          />
          <input
            placeholder="ISO channel (ex: /var/lib/libvirt/images/ubuntu.iso)"
            value={form.isoPath}
            onChange={(e) => setForm({ ...form, isoPath: e.target.value })}
            style={{ padding: '8px', borderRadius: '4px', border: '1px solid #ddd', width: '350px' }}
          />
          <button
            onClick={createVm}
            style={{ padding: '8px 20px', background: '#4CAF50', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
          >
            VM 생성
          </button>
        </div>
      </div>

      <div>
        <h2>VM 목록</h2>
        {vms.length === 0 ? (
          <p>생성된 VM이 없습니다.</p>
        ) : (
          vms.map((vm) => (
            <div key={vm.id} style={{ padding: '15px', marginBottom: '10px', border: '1px solid #ddd', borderRadius: '8px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <strong>{vm.name}</strong>
                <span style={{ marginLeft: '15px', color: '#666' }}>CPU: {vm.cpu}코어</span>
                <span style={{ marginLeft: '15px', color: '#666' }}>메모리: {vm.memory}MB</span>
                <span style={{ marginLeft: '15px', color: '#666' }}>디스크: {vm.disk}GB</span>
                <span style={{ marginLeft: '15px', padding: '3px 8px', background: getStatusColor(vm.status), color: 'white', borderRadius: '4px', fontSize: '12px' }}>{vm.status}</span>
              </div>
              <div style={{ display: 'flex', gap: '8px' }}>
                {vm.status === 'STOPPED' ? (
                  <button
                    onClick={() => startVm(vm.id)}
                    style={{ padding: '6px 15px', background: '#4CAF50', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                  >
                    시작
                  </button>
                ) : (
                  <button
                    onClick={() => stopVm(vm.id)}
                    style={{ padding: '6px 15px', background: '#ff9800', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                  >
                    중지
                  </button>
                )}
                <button
                  onClick={() => deleteVm(vm.id)}
                  style={{ padding: '6px 15px', background: '#f44336', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                >
                  삭제
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

export default VmManager;