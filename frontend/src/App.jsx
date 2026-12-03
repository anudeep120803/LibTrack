import {
  Routes,
  Route,
  Navigate,
} from 'react-router-dom'

import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import BooksPage from './pages/BooksPage'
import AuthorsPage from './pages/AuthorsPage'
import CategoriesPage from './pages/CategoriesPage'
import BookRelationshipsPage from './pages/BookRelationshipsPage'
import InventoryPage from './pages/InventoryPage'
import LoansPage from './pages/LoansPage'
import MyLoansPage from './pages/MyLoansPage'
import UsersPage from './pages/UsersPage'

import AppLayout from './layouts/AppLayout'
import ProtectedRoute from './routes/ProtectedRoute'

function App() {
  return (
    <Routes>

      <Route
        path="/"
        element={<Navigate to="/login" replace />}
      />

      <Route
        path="/login"
        element={<LoginPage />}
      />

      <Route
        path="/register"
        element={<RegisterPage />}
      />

      <Route element={<ProtectedRoute />}>

        <Route element={<AppLayout />}>

          <Route
            path="/dashboard"
            element={<DashboardPage />}
          />

          <Route
            path="/books"
            element={<BooksPage />}
          />

          <Route
            path="/authors"
            element={<AuthorsPage />}
          />

          <Route
            path="/categories"
            element={<CategoriesPage />}
          />

          {/* Staff-only pages */}

          <Route
            element={
              <ProtectedRoute
                allowedRoles={['ADMIN', 'LIBRARIAN']}
              />
            }
          >

            <Route
              path="/book-relationships"
              element={<BookRelationshipsPage />}
            />

            <Route
              path="/inventory"
              element={<InventoryPage />}
            />

            <Route
              path="/loans"
              element={<LoansPage />}
            />

          </Route>

          {/* Member-only pages */}

          <Route
            element={
              <ProtectedRoute
                allowedRoles={['MEMBER']}
              />
            }
          >

            <Route
              path="/my-loans"
              element={<MyLoansPage />}
            />

          </Route>

          {/* Administrator-only pages */}

          <Route
            element={
              <ProtectedRoute
                allowedRoles={['ADMIN']}
              />
            }
          >

            <Route
              path="/users"
              element={<UsersPage />}
            />

          </Route>

        </Route>

      </Route>

      <Route
        path="*"
        element={<Navigate to="/" replace />}
      />

    </Routes>
  )
}

export default App