import {
  Bell,
  ChevronRight,
  Menu,
  Search,
  ShieldCheck,
  Sparkles,
  X,
} from "lucide-react";
import { useMemo, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { resolveNavPath, routeConfigs } from "../../routes";

type Props = { role: string; setRole: (role: string) => void };

export function AppShell({ role, setRole }: Props) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  const visibleRoutes = routeConfigs.filter((route) =>
    route.roles.includes(role),
  );
  const groups = useMemo(
    () => Array.from(new Set(visibleRoutes.map((route) => route.group))),
    [visibleRoutes],
  );

  const navigation = (
    <SidebarNavigation
      groups={groups}
      routes={visibleRoutes}
      onNavigate={() => setDrawerOpen(false)}
    />
  );

  return (
    <div className="min-h-screen bg-[#f8f7fc] text-[#333638] antialiased [text-rendering:optimizeLegibility]">
      <div className="fixed inset-0 -z-20 bg-[#f8f7fc]" />
      <div className="fixed inset-x-0 top-0 -z-20 h-[640px] bg-gradient-to-b from-[#e1d5ff] to-[#f8f7fc]" />
      <div className="pointer-events-none fixed right-[8%] top-28 -z-10 hidden rotate-12 text-[#a99af0]/30 blur-[1px] lg:block">
        <Sparkles size={86} />
      </div>
      <header className="sticky top-0 z-50 h-[3.66em] bg-white shadow-[0_2px_6px_0_rgba(123,95,226,0.05)] md:h-16">
        <div className="mx-auto flex h-full max-w-[1110px] items-center justify-between px-4 md:px-6">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setDrawerOpen(true)}
              className="inline-flex h-10 w-10 items-center justify-center rounded-full text-[#333638] transition-colors duration-150 ease-in-out hover:text-[#7b5fe2] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 md:hidden"
              aria-label="메뉴 열기"
            >
              <Menu size={22} />
            </button>
            <button
              type="button"
              onClick={() => navigate("/admin/dashboard")}
              className="flex items-center gap-3 rounded-full pr-2 text-left transition-colors duration-150 hover:text-[#7b5fe2] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2"
            >
              <span className="flex h-10 w-10 items-center justify-center rounded-full bg-[#f0edfc] text-[#7b5fe2]">
                <ShieldCheck size={21} />
              </span>
              <span>
                <span className="block text-sm font-black leading-4 md:text-base">
                  KNUE 공통관리
                </span>
                <span className="hidden text-xs text-[#6c7377] sm:block">
                  교수업적평가 기준정보 콘솔
                </span>
              </span>
            </button>
          </div>
          <div className="flex items-center gap-1 text-sm">
            <button
              className="inline-flex h-10 w-10 items-center justify-center rounded-full text-[#333638] transition-colors duration-150 hover:text-[#7b5fe2]"
              aria-label="검색"
            >
              <Search size={18} />
            </button>
            <button
              className="relative inline-flex h-10 w-10 items-center justify-center rounded-full text-[#333638] transition-colors duration-150 hover:text-[#7b5fe2]"
              aria-label="알림"
            >
              <Bell size={18} />
              <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-[#a99af0]" />
            </button>
            <select
              value={role}
              onChange={(event) => setRole(event.target.value)}
              className="h-10 rounded-lg border border-[#bfc3c5] bg-white px-3 text-sm text-[#333638] transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
              aria-label="현재 역할"
            >
              <option>R09</option>
              <option>R04</option>
              <option>R03</option>
              <option>R01</option>
            </select>
            <button
              type="button"
              onClick={() => navigate("/login")}
              className="hidden h-10 items-center rounded-full bg-[#f2f3f3] px-4 text-sm font-semibold text-[#333638] transition-colors duration-150 hover:bg-[#f1ecff] hover:text-[#7b5fe2] sm:inline-flex"
            >
              로그아웃
            </button>
          </div>
        </div>
      </header>
      <div
        className={`fixed inset-0 z-50 bg-[#333638]/20 transition-opacity duration-200 md:hidden ${drawerOpen ? "opacity-100" : "pointer-events-none opacity-0"}`}
        onClick={() => setDrawerOpen(false)}
      />
      <aside
        data-open={drawerOpen}
        className="fixed bottom-0 left-0 top-0 z-[60] w-[17rem] -translate-x-full bg-white p-3 shadow-xl transition-transform duration-200 ease-out data-[open=true]:translate-x-0 md:hidden"
      >
        <div className="mb-3 flex items-center justify-between px-2 py-1">
          <strong className="text-sm">메뉴</strong>
          <button
            className="inline-flex h-9 w-9 items-center justify-center rounded-full hover:bg-[#f1ecff]"
            onClick={() => setDrawerOpen(false)}
            aria-label="메뉴 닫기"
          >
            <X size={18} />
          </button>
        </div>
        {navigation}
      </aside>
      <main className="mx-auto grid w-full max-w-[1110px] gap-4 px-4 pb-16 pt-6 md:grid-cols-[244px_minmax(0,1fr)] md:px-6">
        <aside className="hidden self-start rounded-2xl bg-white p-3 shadow-card md:block">
          <div className="mb-3 rounded-2xl bg-[#f0edfc] p-3 text-xs text-[#6c7377]">
            <div className="font-bold text-[#7b5fe2]">현재 경로</div>
            <div className="mt-1 flex items-center gap-1 break-all">
              <ChevronRight size={13} />
              {location.pathname}
            </div>
          </div>
          {navigation}
        </aside>
        <section className="min-w-0">
          <Outlet />
        </section>
      </main>
    </div>
  );
}

function SidebarNavigation({
  groups,
  routes,
  onNavigate,
}: {
  groups: string[];
  routes: typeof routeConfigs;
  onNavigate: () => void;
}) {
  return (
    <nav className="space-y-4" aria-label="관리 메뉴">
      {groups.map((group) => (
        <div key={group}>
          <div className="px-3 pb-2 text-xs font-bold uppercase tracking-normal text-[#6c7377]">
            {group}
          </div>
          <div className="space-y-1">
            {routes
              .filter((route) => route.group === group)
              .map((route) => (
                <NavLink
                  key={route.path}
                  to={resolveNavPath(route)}
                  onClick={onNavigate}
                  className={({ isActive }) =>
                    `group flex w-full items-center gap-2 rounded-full px-3 py-2 text-left text-sm transition-colors duration-150 ease-in-out focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#7b5fe2] focus-visible:ring-offset-2 ${isActive ? "bg-[#f1ecff] font-bold text-[#7b5fe2]" : "text-[#333638] hover:bg-[#f1ecff] hover:text-[#7b5fe2]"}`
                  }
                >
                  <span
                    className="h-2.5 w-2.5 shrink-0 rounded-sm"
                    style={{ backgroundColor: route.categoryColor }}
                  />
                  <span className="truncate">{route.title} 메뉴</span>
                </NavLink>
              ))}
          </div>
        </div>
      ))}
    </nav>
  );
}
