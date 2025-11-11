import React, { useState, useEffect } from 'react';
import axios from 'axios';

const API_BASE = '/api';

const nodeTypes = [
  { type: 'INPUT', label: 'Input Node', color: '#4caf50' },
  { type: 'STORE', label: 'Store Node', color: '#ff9800' },
  { type: 'RAG', label: 'RAG Node', color: '#9c27b0' },
  { type: 'MEMORY', label: 'Memory Node', color: '#f44336' },
  { type: 'OUTPUT', label: 'Output Node', color: '#2196f3' }
];

function App() {
  const [workflows, setWorkflows] = useState([]);
  const [selectedWorkflow, setSelectedWorkflow] = useState(null);
  const [currentNodes, setCurrentNodes] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [workflowName, setWorkflowName] = useState('');
  const [workflowDesc, setWorkflowDesc] = useState('');

  const [executionInput, setExecutionInput] = useState('');
  const [sessionId, setSessionId] = useState('session-' + Date.now());
  const [executing, setExecuting] = useState(false);
  const [logs, setLogs] = useState([]);
  const [output, setOutput] = useState('');

  useEffect(() => {
    loadWorkflows();
  }, []);

  const loadWorkflows = async () => {
    try {
      const res = await axios.get(`${API_BASE}/workflows`);
      setWorkflows(res.data);
    } catch (err) {
      console.error('Failed to load workflows', err);
    }
  };

  const createNewWorkflow = () => {
    setShowModal(true);
    setWorkflowName('');
    setWorkflowDesc('');
  };

  const saveNewWorkflow = async () => {
    try {
      const res = await axios.post(`${API_BASE}/workflows`, {
        name: workflowName,
        description: workflowDesc,
        nodes: []
      });
      setWorkflows([...workflows, res.data]);
      setShowModal(false);
    } catch (err) {
      console.error('Failed to create workflow', err);
    }
  };

  const selectWorkflow = async (id) => {
    try {
      const res = await axios.get(`${API_BASE}/workflows/${id}`);
      setSelectedWorkflow(res.data);
      setCurrentNodes(res.data.nodes || []);
    } catch (err) {
      console.error('Failed to load workflow', err);
    }
  };

  const addNode = (type) => {
    const newNode = {
      type: type,
      label: nodeTypes.find(n => n.type === type).label,
      position: currentNodes.length,
      config: ''
    };
    setCurrentNodes([...currentNodes, newNode]);
  };

  const removeNode = (index) => {
    setCurrentNodes(currentNodes.filter((_, i) => i !== index));
  };

  const saveWorkflow = async () => {
    if (!selectedWorkflow) return;

    try {
      const updated = {
        ...selectedWorkflow,
        nodes: currentNodes
      };
      await axios.put(`${API_BASE}/workflows/${selectedWorkflow.id}`, updated);
      alert('Workflow saved successfully!');
      loadWorkflows();
    } catch (err) {
      console.error('Failed to save workflow', err);
      alert('Failed to save workflow');
    }
  };

  const executeWorkflow = async () => {
    if (!selectedWorkflow || !executionInput) return;

    setExecuting(true);
    setLogs([]);
    setOutput('');

    try {
      const res = await axios.post(`${API_BASE}/execute`, {
        workflowId: selectedWorkflow.id,
        input: executionInput,
        sessionId: sessionId
      });

      setLogs(res.data.logs || []);
      setOutput(res.data.output || '');

      if (!res.data.success) {
        alert('Execution failed: ' + res.data.error);
      }
    } catch (err) {
      console.error('Execution error', err);
      alert('Execution failed');
    } finally {
      setExecuting(false);
    }
  };

  return (
    <div className="app">
      <div className="header">
        <h1>🔄 Mini Workflow Automation System</h1>
      </div>

      <div className="main-content">
        <div className="sidebar">
          <h3>Node Types</h3>
          {nodeTypes.map(node => (
            <div
              key={node.type}
              className="node-item"
              onClick={() => selectedWorkflow && addNode(node.type)}
              style={{ borderLeftColor: node.color, borderLeftWidth: '4px' }}
            >
              {node.label}
            </div>
          ))}
        </div>

        <div className="workflow-area">
          <div className="toolbar">
            <select
              value={selectedWorkflow?.id || ''}
              onChange={(e) => selectWorkflow(e.target.value)}
            >
              <option value="">Select Workflow</option>
              {workflows.map(w => (
                <option key={w.id} value={w.id}>{w.name}</option>
              ))}
            </select>

            <button onClick={createNewWorkflow}>New Workflow</button>
            <button onClick={saveWorkflow} disabled={!selectedWorkflow}>
              Save Workflow
            </button>
          </div>

          <div className="canvas">
            <div className="workflow-canvas">
              {selectedWorkflow ? (
                <>
                  <h2>{selectedWorkflow.name}</h2>
                  <p>{selectedWorkflow.description}</p>
                  <hr style={{ margin: '1rem 0' }} />

                  {currentNodes.length === 0 ? (
                    <p style={{ color: '#999', textAlign: 'center', marginTop: '2rem' }}>
                      Click on node types in the sidebar to add them to your workflow
                    </p>
                  ) : (
                    currentNodes.map((node, index) => (
                      <div key={index} className={`workflow-node ${node.type.toLowerCase()}`}>
                        <button className="remove-btn" onClick={() => removeNode(index)}>×</button>
                        <h4>{index + 1}. {node.label}</h4>
                        <small style={{ color: '#666' }}>Type: {node.type}</small>
                        {index < currentNodes.length - 1 && (
                          <div style={{ textAlign: 'center', margin: '0.5rem 0' }}>↓</div>
                        )}
                      </div>
                    ))
                  )}
                </>
              ) : (
                <div style={{ textAlign: 'center', marginTop: '3rem', color: '#999' }}>
                  <h2>Welcome to Workflow Builder</h2>
                  <p>Select a workflow or create a new one to get started</p>
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="execution-panel">
          <h3>Execute Workflow</h3>

          <label>Input Text:</label>
          <textarea
            value={executionInput}
            onChange={(e) => setExecutionInput(e.target.value)}
            placeholder="Enter text or question..."
          />

          <label>Session ID:</label>
          <input
            type="text"
            value={sessionId}
            onChange={(e) => setSessionId(e.target.value)}
          />

          <button
            onClick={executeWorkflow}
            disabled={!selectedWorkflow || !executionInput || executing}
          >
            {executing ? 'Executing...' : 'Run Workflow'}
          </button>

          {logs.length > 0 && (
            <>
              <h4>Execution Logs:</h4>
              <div className="logs">
                {logs.map((log, i) => (
                  <div key={i}>• {log}</div>
                ))}
              </div>
            </>
          )}

          {output && (
            <>
              <h4>Output:</h4>
              <div className="output">{output}</div>
            </>
          )}
        </div>
      </div>

      {showModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>Create New Workflow</h2>
            <input
              type="text"
              placeholder="Workflow Name"
              value={workflowName}
              onChange={(e) => setWorkflowName(e.target.value)}
            />
            <textarea
              placeholder="Description"
              value={workflowDesc}
              onChange={(e) => setWorkflowDesc(e.target.value)}
            />
            <div className="buttons">
              <button className="secondary" onClick={() => setShowModal(false)}>
                Cancel
              </button>
              <button className="primary" onClick={saveNewWorkflow}>
                Create
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
