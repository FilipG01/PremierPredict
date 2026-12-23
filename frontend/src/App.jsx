import { Routes, Route, Navigate } from 'react-router-dom'

import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'

import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import Fixtures from './pages/Fixtures'
import Standings from './pages/Standings'
import GameweekResults from './pages/GameweekResults'
import Admin from './pages/Admin'
import AdminRoute from './components/AdminRoute'

import './App.css'

export default function App() {
    return (
        <>
            <Navbar />

            <main>
                <Routes>

                    <Route path="/login" element={<Login />} />

                    <Route path="/register" element={<Register />} />

                    <Route
                        path="/"
                        element={
                            <ProtectedRoute>
                                <Dashboard />
                            </ProtectedRoute>
                        }
                    />

                    <Route
                        path="/fixtures"
                        element={
                            <ProtectedRoute>
                                <Fixtures />
                            </ProtectedRoute>
                        }
                    />

                    <Route
                        path="/standings"
                        element={
                            <ProtectedRoute>
                                <Standings />
                            </ProtectedRoute>
                        }
                    />

                    <Route
                        path="/results"
                        element={
                            <ProtectedRoute>
                                <GameweekResults />
                            </ProtectedRoute>
                        }
                    />

                    <Route
                        path="/admin"
                        element={
                            <AdminRoute>
                                <Admin />
                            </AdminRoute>
                        }
                    />

                    <Route
                        path="*"
                        element={<Navigate to="/" replace />}
                    />

                </Routes>
            </main>
        </>
    )
}