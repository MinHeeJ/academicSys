import { useState } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AppShell } from "./components/layout/AppShell";
import { LoginPage } from "./pages/LoginPage";
import { ManagementPage } from "./pages/ManagementPage";
import { routeConfigs } from "./routes";

export function AppRouter() {
  const [role, setRoleState] = useState(localStorage.getItem("role") ?? "R09");
  const setRole = (nextRole: string) => {
    localStorage.setItem("role", nextRole);
    setRoleState(nextRole);
  };

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route
          path="/login"
          element={<LoginPage role={role} setRole={setRole} />}
        />
        <Route element={<AppShell role={role} setRole={setRole} />}>
          {routeConfigs.map((route) => (
            <Route
              key={route.path}
              path={route.path}
              element={<ManagementPage route={route} role={role} />}
            />
          ))}
        </Route>
        <Route path="*" element={<Navigate to="/admin/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
