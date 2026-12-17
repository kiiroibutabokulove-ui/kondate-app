import { Navigate, Route, Routes } from 'react-router'
import RequireLogin from './components/RequireLogin'
import ChooseDishPage from './pages/ChooseDishPage'
import DishEditPage from './pages/DishEditPage'
import DishPage from './pages/DishPage'
import DishesPage from './pages/DishesPage'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import SettingsPage from './pages/SettingsPage'
import ShoppingPage from './pages/ShoppingPage'
import SignupPage from './pages/SignupPage'

/** どのURLで、どの画面を出すか */
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/signup" element={<SignupPage />} />
      <Route element={<RequireLogin />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/plan-items/:itemId" element={<ChooseDishPage />} />
        <Route path="/shopping" element={<ShoppingPage />} />
        <Route path="/settings" element={<SettingsPage />} />
        <Route path="/dishes" element={<DishesPage />} />
        <Route path="/dishes/new" element={<DishEditPage key="new" />} />
        <Route path="/dishes/:id" element={<DishPage />} />
        <Route path="/dishes/:id/edit" element={<DishEditPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
