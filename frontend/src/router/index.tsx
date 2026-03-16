import { createBrowserRouter, Navigate } from 'react-router-dom'
import Login from '@/pages/auth/Login'
import Register from '@/pages/auth/Register'
import MainLayout from '@/layouts/MainLayout'
import AuthGuard from '@/router/AuthGuard'
import AccountList from '@/pages/account/AccountList'
import AccountDetail from '@/pages/account/AccountDetail'
import Transfer from '@/pages/transfer/Transfer'
import PayeeList from '@/pages/transfer/PayeeList'
import DepositList from '@/pages/deposit/DepositList'
import DepositNew from '@/pages/deposit/DepositNew'
import LoanList from '@/pages/loan/LoanList'
import LoanApply from '@/pages/loan/LoanApply'
import LoanRepay from '@/pages/loan/LoanRepay'
import ProductList from '@/pages/finance/ProductList'
import FinanceBuy from '@/pages/finance/FinanceBuy'
import HoldingList from '@/pages/finance/HoldingList'
import CardList from '@/pages/creditCard/CardList'
import CardApply from '@/pages/creditCard/CardApply'
import BillList from '@/pages/creditCard/BillList'
import NotificationList from '@/pages/notification/NotificationList'
import AdminLogin from '@/pages/admin/AdminLogin'
import AdminLayout from '@/layouts/AdminLayout'
import AdminGuard from '@/router/AdminGuard'
import AdminDashboard from '@/pages/admin/AdminDashboard'
import PendingList from '@/pages/admin/workflow/PendingList'
import ApprovalDetail from '@/pages/admin/workflow/ApprovalDetail'
import WorkflowHistory from '@/pages/admin/workflow/WorkflowHistory'
import AuditLogList from '@/pages/admin/audit/AuditLogList'
import TransactionReport from '@/pages/admin/report/TransactionReport'
import OverdueReport from '@/pages/admin/report/OverdueReport'
import ProductRanking from '@/pages/admin/report/ProductRanking'

export const router = createBrowserRouter([
  { path: '/', element: <Navigate to="/login" replace /> },
  { path: '/login', element: <Login /> },
  { path: '/register', element: <Register /> },
  {
    element: <AuthGuard><MainLayout /></AuthGuard>,
    children: [
      { path: '/account', element: <AccountList /> },
      { path: '/account/:id', element: <AccountDetail /> },
      { path: '/transfer', element: <Transfer /> },
      { path: '/payees', element: <PayeeList /> },
      { path: '/deposit', element: <DepositList /> },
      { path: '/deposit/new', element: <DepositNew /> },
      { path: '/loan', element: <LoanList /> },
      { path: '/loan/apply', element: <LoanApply /> },
      { path: '/loan/:id/repay', element: <LoanRepay /> },
      { path: '/finance', element: <ProductList /> },
      { path: '/finance/buy/:id', element: <FinanceBuy /> },
      { path: '/finance/holdings', element: <HoldingList /> },
      { path: '/credit-card', element: <CardList /> },
      { path: '/credit-card/apply', element: <CardApply /> },
      { path: '/credit-card/:id/bills', element: <BillList /> },
      { path: '/notifications', element: <NotificationList /> },
    ],
  },
  { path: '/admin/login', element: <AdminLogin /> },
  {
    element: <AdminGuard><AdminLayout /></AdminGuard>,
    children: [
      { path: '/admin/dashboard', element: <AdminDashboard /> },
      { path: '/admin/workflow/pending', element: <PendingList /> },
      { path: '/admin/workflow/:id', element: <ApprovalDetail /> },
      { path: '/admin/workflow/history', element: <WorkflowHistory /> },
      { path: '/admin/audit', element: <AuditLogList /> },
      { path: '/admin/reports/transaction', element: <TransactionReport /> },
      { path: '/admin/reports/overdue', element: <OverdueReport /> },
      { path: '/admin/reports/products', element: <ProductRanking /> },
    ],
  },
  { path: '*', element: <Navigate to="/account" replace /> },
])
