import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import Tenants from './pages/Tenants';
import Addresses from './pages/Addresses';
import Login from './pages/Login';
import Layout from './components/Layout';
import { AuthProvider, useAuth } from './hooks/useAuth';

function PrivateRoute({ children }) {
  const { token } = useAuth();
  return token ? children : <Navigate to="/login" replace />;
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={
            <PrivateRoute>
              <Layout />
            </PrivateRoute>
          }>
            <Route index element={<Dashboard />} />
            <Route path="tenants" element={<Tenants />} />
            <Route path="addresses" element={<Addresses />} />
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
