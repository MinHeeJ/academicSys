import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowRight, ShieldCheck } from "lucide-react";
import type { ApiResponse } from "../routes";

type Props = { role: string; setRole: (role: string) => void };

export function LoginPage({ role, setRole }: Props) {
  const navigate = useNavigate();
  const [loginId, setLoginId] = useState("admin");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setMessage("");
    try {
      const response = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ loginId, role }),
      });
      const json = (await response.json()) as ApiResponse<{
        landingPath: string;
      }>;
      if (json.success) {
        setRole(role);
        navigate(json.data.landingPath);
      } else {
        setMessage(json.error?.message ?? "로그인 오류");
      }
    } catch {
      setMessage("API 연결을 확인하세요.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-[#f8f7fc] text-[#333638] antialiased">
      <div className="fixed inset-0 -z-20 bg-[#f8f7fc]" />
      <div className="fixed inset-x-0 top-0 -z-20 h-[640px] bg-gradient-to-b from-[#e1d5ff] to-[#f8f7fc]" />
      <main className="mx-auto grid min-h-screen w-full max-w-[1110px] items-center gap-6 px-4 py-10 md:grid-cols-[minmax(0,1fr)_420px] md:px-6">
        <section className="hidden rounded-2xl bg-white/70 p-6 shadow-card backdrop-blur md:block">
          <div className="inline-flex items-center gap-2 rounded-full bg-[#f0edfc] px-3 py-1 text-xs font-bold text-[#7b5fe2]">
            <ShieldCheck size={14} /> 공통기능 1차
          </div>
          <h1 className="mt-5 max-w-xl text-4xl font-normal leading-tight text-[#333638]">
            교수업적평가 기준정보를 한 곳에서 검증하고 관리합니다.
          </h1>
          <p className="mt-4 max-w-lg text-sm leading-6 text-[#6c7377]">
            Meta Discourse의 밝은 라벤더 배경, 중앙 콘텐츠 카드, 명확한 CTA
            리듬을 공통관리 업무 화면에 맞춰 적용했습니다.
          </p>
          <div className="mt-8 grid gap-3 sm:grid-cols-3">
            {["권한", "코드", "기간"].map((label) => (
              <div
                key={label}
                className="rounded-2xl border border-[#e9ebec] bg-white p-4"
              >
                <div className="h-2.5 w-2.5 rounded-sm bg-[#7b5fe2]" />
                <div className="mt-3 text-lg font-bold">{label}</div>
                <div className="mt-1 text-xs text-[#6c7377]">
                  loading / empty / error 상태 지원
                </div>
              </div>
            ))}
          </div>
        </section>
        <form
          onSubmit={submit}
          className="w-full rounded-2xl bg-white p-6 shadow-card transition-shadow duration-300 ease-in-out hover:shadow-card-hover"
        >
          <p className="text-sm font-bold text-[#7b5fe2]">로컬 계정 로그인</p>
          <h2 className="mt-2 text-3xl font-normal">공통관리 기준정보 콘솔</h2>
          <p className="mt-2 text-sm leading-6 text-[#6c7377]">
            역할을 선택해 메뉴 권한과 화면 상태를 확인합니다.
          </p>
          <label className="mt-6 block text-sm font-bold">
            로그인 ID
            <input
              value={loginId}
              onChange={(event) => setLoginId(event.target.value)}
              className="mt-2 h-10 w-full rounded-lg border border-[#bfc3c5] bg-white px-3 text-sm transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
              required
            />
          </label>
          <label className="mt-4 block text-sm font-bold">
            역할
            <select
              value={role}
              onChange={(event) => setRole(event.target.value)}
              className="mt-2 h-10 w-full rounded-lg border border-[#bfc3c5] bg-white px-3 text-sm transition-colors duration-150 focus:border-[#7b5fe2] focus:outline-none focus:ring-2 focus:ring-[#7b5fe2]/25"
            >
              <option>R09</option>
              <option>R04</option>
              <option>R03</option>
              <option>R01</option>
            </select>
          </label>
          {message && (
            <p className="mt-3 rounded-lg bg-[#fff1f1] p-3 text-sm text-[#c80001]">
              {message}
            </p>
          )}
          <button
            disabled={loading}
            className="mt-6 inline-flex h-10 items-center gap-2 rounded-full bg-[#7b5fe2] px-4 text-sm font-semibold text-white transition-colors duration-150 hover:bg-[#5739c5] disabled:bg-[#bfc3c5]"
          >
            {loading ? "로그인 확인 중" : "Dashboard 이동"}
            <ArrowRight size={16} />
          </button>
        </form>
      </main>
    </div>
  );
}
