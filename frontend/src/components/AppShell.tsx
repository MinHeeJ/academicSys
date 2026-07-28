import type React from "react";
import { Link } from "react-router-dom";
import {
  Building2,
  ChevronRight,
  GitBranch,
  KeyRound,
  LayoutDashboard,
  LogOut,
  MenuSquare,
  Search,
  ShieldCheck,
  Tags,
  UserCog,
  Users,
} from "lucide-react";
import type { CurrentUser, NavigationItem } from "../types";
import { findScreen, screens } from "../catalog";

interface Props {
  user: CurrentUser | null;
  navigation: NavigationItem[];
  activePath: string;
  onLogout: () => void;
  children: React.ReactNode;
}

const icons = [
  Users,
  Building2,
  ShieldCheck,
  UserCog,
  KeyRound,
  GitBranch,
  MenuSquare,
  Tags,
  LayoutDashboard,
];

function displayRoute(route: string) {
  return route === "/admin/code-groups/:groupId/codes"
    ? "/admin/code-groups/STATUS/codes"
    : route;
}

function isActive(route: string, activePath: string) {
  if (route === activePath) return true;
  if (route === "/admin/code-groups/:groupId/codes") {
    return /^\/admin\/code-groups\/[^/]+\/codes$/.test(activePath);
  }
  return false;
}

export function AppShell({
  user,
  navigation,
  activePath,
  onLogout,
  children,
}: Props) {
  const allowed = new Set(navigation.map((item) => item.url).filter(Boolean));
  const grouped = screens.reduce<Record<string, typeof screens>>(
    (acc, screen) => {
      const route = displayRoute(screen.route);
      if (!allowed.has(route) && !allowed.has(screen.route)) return acc;
      acc[screen.group] = [...(acc[screen.group] ?? []), screen];
      return acc;
    },
    {},
  );
  const currentScreen = findScreen(activePath);

  return (
    <div className="min-h-svh bg-sidebar text-foreground">
      <div className="lg:flex">
        <aside className="sticky top-0 z-30 hidden h-svh w-72 shrink-0 border-r border-sidebar-border bg-sidebar text-sidebar-foreground lg:flex lg:flex-col">
          <div className="border-b border-sidebar-border p-4">
            <div className="flex items-center gap-3 rounded-xl bg-sidebar-accent px-3 py-3 shadow-sm">
              <div className="flex size-9 items-center justify-center rounded-lg bg-sidebar-primary text-sidebar-primary-foreground">
                <LayoutDashboard className="size-5" aria-hidden="true" />
              </div>
              <div className="min-w-0">
                <p className="truncate text-sm font-semibold">KNUE Admin</p>
                <p className="truncate text-xs text-muted-foreground">
                  교수업적평가 시스템
                </p>
              </div>
            </div>
          </div>
          <nav className="flex-1 space-y-5 overflow-y-auto px-3 py-4">
            {Object.entries(grouped).map(([group, groupScreens]) => (
              <section key={group} className="space-y-1">
                <p className="px-3 py-2 text-xs font-medium uppercase tracking-wide text-muted-foreground">
                  {group}
                </p>
                {groupScreens.map((screen, index) => {
                  const Icon = icons[index % icons.length];
                  const active = isActive(screen.route, activePath);
                  return (
                    <Link
                      key={screen.route}
                      to={displayRoute(screen.route)}
                      className={`group flex items-center gap-3 rounded-md px-3 py-2.5 text-sm font-medium transition-all duration-200 ${active ? "bg-sidebar-primary text-sidebar-primary-foreground shadow-sm" : "text-sidebar-foreground hover:bg-sidebar-accent hover:text-sidebar-accent-foreground"}`}
                      aria-current={active ? "page" : undefined}
                    >
                      <Icon
                        className={`size-4 shrink-0 transition-colors ${active ? "text-sidebar-primary-foreground" : "text-muted-foreground group-hover:text-sidebar-accent-foreground"}`}
                        aria-hidden="true"
                      />
                      <span className="min-w-0 flex-1 truncate">
                        {screen.title}
                      </span>
                      {active ? (
                        <ChevronRight className="size-4" aria-hidden="true" />
                      ) : null}
                    </Link>
                  );
                })}
              </section>
            ))}
          </nav>
          <div className="border-t border-sidebar-border p-3">
            <div className="rounded-lg px-3 py-2 text-sm">
              <p className="truncate font-medium">
                {user?.name ?? user?.loginId ?? "anonymous"}
              </p>
              <p className="truncate text-xs text-muted-foreground">
                {user?.roles?.map((role) => role.roleCode).join(", ") ||
                  "권한 없음"}
              </p>
            </div>
          </div>
        </aside>

        <div className="min-w-0 flex-1 bg-background lg:m-2 lg:ms-0 lg:min-h-[calc(100svh-1rem)] lg:rounded-xl lg:shadow-sm">
          <header className="sticky top-0 z-20 h-16 border-b bg-background/95 backdrop-blur-sm">
            <div className="flex h-full items-center gap-3 px-4 sm:gap-4 lg:px-6">
              <div className="lg:hidden">
                <p className="text-sm font-semibold text-primary">KNUE Admin</p>
              </div>
              <div className="hidden min-w-0 flex-col md:flex">
                <div className="flex items-center gap-2 text-xs text-muted-foreground">
                  <span>홈</span>
                  <ChevronRight className="size-3" aria-hidden="true" />
                  <span>{currentScreen.group}</span>
                </div>
                <p className="truncate text-sm font-semibold text-foreground">
                  {currentScreen.title}
                </p>
              </div>
              <div className="hidden items-center gap-2 rounded-md border bg-card px-3 py-2 text-sm text-muted-foreground shadow-xs xl:flex xl:w-72">
                <Search className="size-4" aria-hidden="true" />
                <span>메뉴, 사용자, 코드 검색</span>
              </div>
              <div className="ms-auto flex items-center gap-3 text-sm">
                <div className="hidden text-right sm:block">
                  <p className="font-medium">{user?.loginId ?? "anonymous"}</p>
                  <p className="text-xs text-muted-foreground">시스템 관리</p>
                </div>
                <button
                  onClick={onLogout}
                  className="inline-flex h-9 items-center justify-center gap-2 rounded-md border bg-background px-3 text-sm font-medium shadow-xs transition-all duration-200 hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring disabled:pointer-events-none disabled:opacity-50"
                >
                  <LogOut className="size-4" aria-hidden="true" />
                  로그아웃
                </button>
              </div>
            </div>
          </header>
          <main className="px-4 py-6 lg:px-6">{children}</main>
        </div>
      </div>
    </div>
  );
}
