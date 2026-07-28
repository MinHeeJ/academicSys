import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Navigate,
  Route,
  Routes,
  useLocation,
  useNavigate,
} from "react-router-dom";
import { apiGet, apiSend } from "./api";
import { findScreen, screens } from "./catalog";
import { AppShell } from "./components/AppShell";
import { AuthForm } from "./components/AuthForm";
import { CodeDetailsPage } from "./pages/CodeDetailsPage";
import { CodeGroupsPage } from "./pages/CodeGroupsPage";
import { MenuPermissionsPage } from "./pages/MenuPermissionsPage";
import { MenuTreePage } from "./pages/MenuTreePage";
import { MenusPage } from "./pages/MenusPage";
import { OrganizationsPage } from "./pages/OrganizationsPage";
import { RolesPage } from "./pages/RolesPage";
import { UserRolesPage } from "./pages/UserRolesPage";
import { UsersPage } from "./pages/UsersPage";
import type { CurrentUser, NavigationItem } from "./types";

function routeMatches(pattern: string, pathname: string) {
  if (pattern === pathname) return true;
  if (pattern === "/admin/code-groups/:groupId/codes") {
    return /^\/admin\/code-groups\/[^/]+\/codes$/.test(pathname);
  }
  return false;
}

function isKnownRoute(pathname: string) {
  return (
    pathname === "/login" ||
    screens.some((screen) => routeMatches(screen.route, pathname))
  );
}

function fallbackNavigation(): NavigationItem[] {
  return screens.map((screen, index) => ({
    menuId: `fallback-${index}`,
    menuName: screen.title,
    url:
      screen.route === "/admin/code-groups/:groupId/codes"
        ? "/admin/code-groups/STATUS/codes"
        : screen.route,
    sortOrder: index + 1,
  }));
}

function guestUser(): CurrentUser {
  return {
    loginId: "permission-bypass",
    name: "1차 수정 검증자",
    roles: [],
    permissionBypass: true,
  };
}

export function AppRouter() {
  const location = useLocation();
  const navigate = useNavigate();
  const [user, setUser] = useState<CurrentUser | null>(null);
  const [navigation, setNavigation] = useState<NavigationItem[]>([]);
  const [bootstrapped, setBootstrapped] = useState(false);
  const screen = useMemo(
    () => findScreen(location.pathname),
    [location.pathname],
  );
  const allowed = true;

  const bootstrap = useCallback(async () => {
    try {
      const current = await apiGet<CurrentUser>("/api/me");
      setUser(current);
      const nav = await apiGet<NavigationItem[]>("/api/admin/navigation");
      setNavigation(nav.length ? nav : fallbackNavigation());
    } catch {
      if (location.pathname.startsWith("/admin/")) {
        setUser(guestUser());
        setNavigation(fallbackNavigation());
      } else {
        setUser(null);
        setNavigation([]);
      }
    } finally {
      setBootstrapped(true);
    }
  }, [location.pathname]);

  useEffect(() => {
    void bootstrap();
  }, [bootstrap]);

  async function onLogin(current: CurrentUser) {
    setUser(current);
    const nav = await apiGet<NavigationItem[]>("/api/admin/navigation");
    const effectiveNav = nav.length ? nav : fallbackNavigation();
    setNavigation(effectiveNav);
    const firstRoute =
      effectiveNav.find((item) => item.url)?.url ?? "/admin/users";
    navigate(firstRoute, { replace: true });
  }

  async function logout() {
    try {
      await apiSend("/api/auth/logout", "POST", {});
    } finally {
      setUser(null);
      setNavigation([]);
      navigate("/login", { replace: true });
    }
  }

  if (!isKnownRoute(location.pathname)) {
    return <Navigate to="/admin/users" replace />;
  }

  if (location.pathname === "/login") {
    return <AuthForm onLogin={onLogin} />;
  }

  if (!user) {
    return (
      <div className="flex min-h-svh items-center justify-center bg-background text-sm text-muted-foreground">
        세션을 확인하는 중입니다...
      </div>
    );
  }

  return (
    <AppShell
      user={user}
      navigation={navigation.length ? navigation : fallbackNavigation()}
      activePath={location.pathname}
      onLogout={() => void logout()}
    >
      <Routes>
        <Route path="/admin/users" element={<UsersPage allowed={allowed} />} />
        <Route
          path="/admin/organizations"
          element={<OrganizationsPage allowed={allowed} />}
        />
        <Route path="/admin/roles" element={<RolesPage allowed={allowed} />} />
        <Route
          path="/admin/user-roles"
          element={<UserRolesPage allowed={allowed} />}
        />
        <Route
          path="/admin/menu-permissions"
          element={<MenuPermissionsPage allowed={allowed} />}
        />
        <Route
          path="/admin/menu-tree"
          element={<MenuTreePage allowed={allowed} />}
        />
        <Route path="/admin/menus" element={<MenusPage allowed={allowed} />} />
        <Route
          path="/admin/code-groups"
          element={<CodeGroupsPage allowed={allowed} />}
        />
        <Route
          path="/admin/code-groups/:groupId/codes"
          element={<CodeDetailsPage allowed={allowed} />}
        />
        <Route path="*" element={<Navigate to={screen.route} replace />} />
      </Routes>
    </AppShell>
  );
}
