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
    ],
  },
  { path: '*', element: <Navigate to="/account" replace /> },
])
