import React, { Suspense, lazy } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import AppLayout from './components/layout/AppLayout';
import ProtectedRoute from './components/common/ProtectedRoute';
import './styles/global.css';

//lazy() allows us to load components only when they are needed
const LoginPage = lazy(() => import('./pages/auth/LoginPage'));
const RegisterPage = lazy(() => import('./pages/auth/RegisterPage'));
const DashboardPage = lazy(() => import('./pages/dashboard/DashboardPage'));
const MyCardsPage = lazy(() => import('./pages/cards/MyCardsPage'));
const CardRequestsPage = lazy(() => import('./pages/cards/CardRequestsPage'));
const TransactionsPage = lazy(() => import('./pages/cards/TransactionsPage'));
const ExpenseLinesPage = lazy(() => import('./pages/expenses/ExpenseLinesPage'));
const ExpenseReportsPage = lazy(() => import('./pages/expenses/ExpenseReportsPage'));
const ApprovalsPage = lazy(() => import('./pages/expenses/ApprovalsPage'));
const OrganizationsPage = lazy(() => import('./pages/compliance/OrganizationsPage'));
const ProgramsPage = lazy(() => import('./pages/compliance/ProgramsPage'));
const ControlsPage = lazy(() => import('./pages/compliance/ControlsPage'));
const StatementsPage = lazy(() => import('./pages/compliance/StatementsPage'));
const DisputesPage = lazy(() => import('./pages/compliance/DisputesPage'));
const ExportsPage = lazy(() => import('./pages/compliance/ExportsPage'));
const PolicyRulesPage = lazy(() => import('./pages/compliance/PolicyRulesPage'));
const BreachesPage = lazy(() => import('./pages/compliance/BreachesPage'));
const AnalyticsPage = lazy(() => import('./pages/analytics/AnalyticsPage'));
const NotificationsPage = lazy(() => import('./pages/notifications/NotificationsPage'));

const Spinner = () => (
  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh' }}>
    <div className="cc-spinner" style={{ width: 36, height: 36, borderWidth: 4 }} />
  </div>
);

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Suspense fallback={<Spinner />}>
          <Routes>
            {/* Public routes */}
            <Route path="/login" element={<LoginPage />} />

            {/* Protected app routes */}
            <Route path="/" element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
              <Route index element={<Navigate to="/dashboard" replace />} />
              <Route path="dashboard" element={<DashboardPage />} />
              <Route path="cards/my" element={<MyCardsPage />} />
              <Route path="cards/requests" element={<CardRequestsPage />} />
              <Route path="transactions" element={<TransactionsPage />} />
              <Route path="expenses/lines" element={<ExpenseLinesPage />} />
              <Route path="expenses/reports" element={<ExpenseReportsPage />} />
              <Route path="expenses/approvals" element={<ApprovalsPage />} />
              <Route path="organizations" element={<OrganizationsPage />} />
              <Route path="programs" element={<ProgramsPage />} />
              <Route path="controls" element={<ControlsPage />} />
              <Route path="statements" element={<StatementsPage />} />
              <Route path="disputes" element={<DisputesPage />} />
              <Route path="exports" element={<ExportsPage />} />
              <Route path="compliance/rules" element={<PolicyRulesPage />} />
              <Route path="compliance/breaches" element={<BreachesPage />} />
              <Route path="analytics" element={<AnalyticsPage />} />
              <Route path="notifications" element={<NotificationsPage />} />
              <Route path="users/create" element={<RegisterPage />} />
            </Route>

            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </Suspense>
      </BrowserRouter>
    </AuthProvider>
  );
}
