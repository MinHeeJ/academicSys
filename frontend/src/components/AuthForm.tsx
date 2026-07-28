import { FormEvent, useState } from "react";
import { AlertCircle, Loader2, LogIn, ShieldCheck } from "lucide-react";
import { apiSend } from "../api";
import type { CurrentUser } from "../types";

interface Props {
  onLogin: (user: CurrentUser) => void;
}

export function AuthForm({ onLogin }: Props) {
  const [loginId, setLoginId] = useState("admin");
  const [password, setPassword] = useState("admin");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      const user = await apiSend<CurrentUser>("/api/auth/login", "POST", {
        loginId,
        password,
      });
      onLogin(user);
    } catch (err) {
      setError(err instanceof Error ? err.message : "인증 실패");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="relative grid min-h-svh flex-col items-center justify-center overflow-hidden bg-background lg:grid-cols-2">
      <section className="flex min-h-svh items-center justify-center px-6 py-8 lg:p-8">
        <form
          onSubmit={submit}
          className="mx-auto flex w-full max-w-sm flex-col justify-center space-y-6"
          aria-label="로그인 폼"
        >
          <div className="space-y-2 text-start">
            <div className="mb-5 flex items-center justify-center gap-2">
              <div className="flex size-9 items-center justify-center rounded-lg bg-primary text-primary-foreground shadow-sm">
                <ShieldCheck className="size-5" aria-hidden="true" />
              </div>
              <span className="text-xl font-medium">KNUE Admin</span>
            </div>
            <p className="text-sm font-medium text-primary">
              한국교원대학교 교수업적평가시스템
            </p>
            <h1 className="text-lg font-semibold tracking-tight">
              관리자 계정으로 로그인
            </h1>
            <p className="text-sm text-muted-foreground">
              시스템 관리 1차 목표 메뉴에 접근하려면 관리자 인증이 필요합니다.
            </p>
          </div>

          <div className="grid gap-3">
            <label className="grid gap-2 text-sm font-medium">
              login_id
              <input
                className="flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-base shadow-xs transition-colors placeholder:text-muted-foreground focus-visible:border-ring focus-visible:outline-none focus-visible:ring-[3px] focus-visible:ring-ring/50 disabled:cursor-not-allowed disabled:opacity-50 md:text-sm"
                value={loginId}
                onChange={(event) => setLoginId(event.target.value)}
                disabled={loading}
              />
            </label>
            <label className="grid gap-2 text-sm font-medium">
              password
              <input
                className="flex h-9 w-full rounded-md border border-input bg-transparent px-3 py-1 text-base shadow-xs transition-colors placeholder:text-muted-foreground focus-visible:border-ring focus-visible:outline-none focus-visible:ring-[3px] focus-visible:ring-ring/50 disabled:cursor-not-allowed disabled:opacity-50 md:text-sm"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                disabled={loading}
              />
            </label>
          </div>

          {error ? (
            <div
              className="flex items-start gap-3 rounded-md border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
              role="alert"
            >
              <AlertCircle
                className="mt-0.5 size-4 shrink-0"
                aria-hidden="true"
              />
              <span>error: {error}</span>
            </div>
          ) : null}
          {loading ? (
            <div className="flex items-center gap-2 rounded-md border border-blue-200 bg-blue-50 px-4 py-3 text-sm text-blue-700">
              <Loader2 className="size-4 animate-spin" aria-hidden="true" />
              loading: 처리 중
            </div>
          ) : null}

          <button
            disabled={loading}
            className="inline-flex h-10 w-full items-center justify-center gap-2 rounded-md bg-primary px-6 text-sm font-medium text-primary-foreground shadow-xs transition-all duration-200 hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-[3px] focus-visible:ring-ring/50 disabled:pointer-events-none disabled:opacity-50"
          >
            {loading ? (
              <Loader2 className="size-4 animate-spin" aria-hidden="true" />
            ) : (
              <LogIn className="size-4" aria-hidden="true" />
            )}
            로그인
          </button>
          <p className="px-8 text-center text-sm text-muted-foreground">
            권한이 없는 사용자는 로그인 성공 후에도 permission state가
            표시됩니다.
          </p>
        </form>
      </section>
      <section className="relative hidden h-full overflow-hidden bg-muted lg:block">
        <div className="absolute left-16 top-[14%] w-[920px] rounded-2xl border bg-card p-6 shadow-2xl">
          <div className="mb-5 flex items-center justify-between border-b pb-4">
            <div>
              <p className="text-sm font-medium text-primary">
                System Management
              </p>
              <h2 className="text-2xl font-bold tracking-tight">
                관리 대시보드
              </h2>
            </div>
            <span className="rounded-full border bg-emerald-50 px-3 py-1 text-xs font-medium text-emerald-700">
              success
            </span>
          </div>
          <div className="grid gap-4 md:grid-cols-3">
            {["사용자", "조직", "권한"].map((label) => (
              <div key={label} className="rounded-xl border bg-background p-4">
                <p className="text-sm text-muted-foreground">{label} 관리</p>
                <div className="mt-4 h-3 rounded bg-muted" />
                <div className="mt-2 h-3 w-2/3 rounded bg-muted" />
              </div>
            ))}
          </div>
          <div className="mt-4 rounded-xl border">
            {Array.from({ length: 6 }).map((_, index) => (
              <div
                key={index}
                className="grid grid-cols-4 gap-4 border-b p-3 last:border-b-0"
              >
                <div className="h-3 rounded bg-muted" />
                <div className="h-3 rounded bg-muted" />
                <div className="h-3 rounded bg-muted" />
                <div className="h-3 rounded bg-muted" />
              </div>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
