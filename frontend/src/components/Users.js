import React, { useState, useEffect } from 'react';
import { usersAPI } from '../services/api';
import { trace } from '@opentelemetry/api';

function Users() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    id: '',
    name: '',
    age: '',
    email: '',
    password: '',
  });

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    try {
      setLoading(true);
      const response = await usersAPI.getAll();
      setUsers(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to load users: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('createUser', {
      attributes: {
        'component': 'Users',
        'action': 'create_user',
        'user.interaction': 'form_submit',
        'user.id': parseInt(formData.id),
        'user.name': formData.name,
        'user.email': formData.email,
        'user.age': parseInt(formData.age),
      },
    });

    try {
      setError(null);
      setSuccess(null);
      const userData = {
        id: parseInt(formData.id),
        name: formData.name,
        age: parseInt(formData.age),
        email: formData.email,
        password: formData.password,
      };
      await usersAPI.create(userData);
      setSuccess('User created successfully!');
      span.setStatus({ code: 1 }); // OK
      setFormData({ id: '', name: '', age: '', email: '', password: '' });
      setShowForm(false);
      loadUsers(); // Reload users list
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to create user: ' + (err.response?.data?.message || err.message));
    } finally {
      span.end();
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h2>Users</h2>
        <button className="button" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : 'Create User'}
        </button>
      </div>

      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      {showForm && (
        <form className="form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>User ID</label>
            <input
              type="number"
              name="id"
              value={formData.id}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Name</label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Age</label>
            <input
              type="number"
              name="age"
              value={formData.age}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Password</label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleInputChange}
              required
            />
          </div>
          <button type="submit" className="button">
            Create User
          </button>
        </form>
      )}

      {loading && <div>Loading users...</div>}
      
      {!loading && users.length === 0 && (
        <div style={{ marginTop: '20px', color: '#666' }}>
          No users found. Create a new user using the form above.
        </div>
      )}
      
      {!loading && users.length > 0 && (
        <div style={{ marginTop: '20px' }}>
          <h3>Existing Users ({users.length})</h3>
          <table className="table" style={{ width: '100%', marginTop: '10px' }}>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Age</th>
                <th>Email</th>
              </tr>
            </thead>
            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td>{user.id}</td>
                  <td>{user.name}</td>
                  <td>{user.age}</td>
                  <td>{user.email}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default Users;

