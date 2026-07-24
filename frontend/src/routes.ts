export type ApiError = { code: string; message: string; requestId: string };
export type ApiResponse<T> = {
  success: boolean;
  data: T;
  error: ApiError | null;
  requestId: string;
};
export type PageData = {
  content: Record<string, unknown>[];
  page: number;
  size: number;
  totalElements: number;
};
export type ViewState =
  | "loading"
  | "empty"
  | "error"
  | "permission"
  | "success";
export type RouteConfig = {
  path: string;
  navPath?: string;
  title: string;
  api: string;
  method: "GET" | "PUT" | "POST";
  roles: string[];
  group: string;
  description: string;
  categoryColor: string;
};

export const routeConfigs: RouteConfig[] = [
  {
    path: "/admin/dashboard",
    title: "관리 대시보드",
    api: "/api/health",
    method: "GET",
    roles: ["R09"],
    group: "Dashboard",
    description: "DB, Flyway, API 상태를 확인합니다.",
    categoryColor: "#00AEEF",
  },
  {
    path: "/admin/users",
    title: "사용자 관리",
    api: "/api/admin/users",
    method: "GET",
    roles: ["R09", "R04"],
    group: "사용자·조직",
    description: "교번·성명·소속·직급·재직상태·역할·사용여부를 검색합니다.",
    categoryColor: "#12A89D",
  },
  {
    path: "/admin/organizations",
    title: "조직 관리",
    api: "/api/admin/organizations",
    method: "GET",
    roles: ["R09"],
    group: "사용자·조직",
    description: "상하위 조직과 적용기간, 개편 이력을 관리합니다.",
    categoryColor: "#12A89D",
  },
  {
    path: "/admin/appointments",
    title: "보직 관리",
    api: "/api/admin/appointments",
    method: "GET",
    roles: ["R09"],
    group: "사용자·조직",
    description: "학과장 등 보직정보의 유효기간을 관리합니다.",
    categoryColor: "#12A89D",
  },
  {
    path: "/admin/roles",
    title: "역할 관리",
    api: "/api/admin/roles",
    method: "GET",
    roles: ["R09"],
    group: "역할·권한",
    description: "R01~R09 역할 목적과 기본 데이터 범위를 관리합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/user-roles",
    title: "사용자 역할 관리",
    api: "/api/admin/user-roles",
    method: "POST",
    roles: ["R09"],
    group: "역할·권한",
    description: "사용자별 역할 부여·회수와 승인자를 기록합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/menu-permissions",
    title: "메뉴 권한 관리",
    api: "/api/admin/menu-permissions",
    method: "PUT",
    roles: ["R09"],
    group: "역할·권한",
    description: "역할·조직·사용자 단위 메뉴 접근권한을 설정합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/function-permissions",
    title: "기능 권한 관리",
    api: "/api/admin/function-permissions",
    method: "PUT",
    roles: ["R09"],
    group: "역할·권한",
    description: "조회·등록·수정·삭제·출력·일괄처리 권한을 설정합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/data-scopes",
    title: "데이터 범위 권한",
    api: "/api/admin/data-scopes",
    method: "PUT",
    roles: ["R09"],
    group: "역할·권한",
    description: "본인, 학과, 단과대학, 담당업무, 전체 범위를 정의합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/period-permissions",
    title: "기간별 권한",
    api: "/api/admin/period-permissions",
    method: "PUT",
    roles: ["R09"],
    group: "역할·권한",
    description: "기간 조건과 기능 권한을 연결합니다.",
    categoryColor: "#ED207B",
  },
  {
    path: "/admin/menu-tree",
    title: "메뉴 구조 관리",
    api: "/api/admin/menu-tree",
    method: "PUT",
    roles: ["R09"],
    group: "메뉴/코드/환경",
    description: "대·중·소 메뉴의 부모-자식 관계와 순서를 관리합니다.",
    categoryColor: "#8080FF",
  },
  {
    path: "/admin/menus",
    title: "메뉴 정보 관리",
    api: "/api/admin/menus/default",
    method: "PUT",
    roles: ["R09"],
    group: "메뉴/코드/환경",
    description: "메뉴명, 화면ID, URL, 아이콘, 업무구분을 관리합니다.",
    categoryColor: "#8080FF",
  },
  {
    path: "/admin/code-groups",
    title: "코드그룹 관리",
    api: "/api/admin/code-groups",
    method: "GET",
    roles: ["R09"],
    group: "메뉴/코드/환경",
    description: "공통 코드 묶음과 관리부서를 관리합니다.",
    categoryColor: "#31ceb7",
  },
  {
    path: "/admin/code-groups/:groupId/codes",
    navPath: "/admin/code-groups/ACHIEVEMENT_STATUS/codes",
    title: "상세코드 관리",
    api: "/api/admin/code-groups/:groupId/codes",
    method: "GET",
    roles: ["R09"],
    group: "메뉴/코드/환경",
    description: "코드값, 코드명, 상위코드, 정렬순서를 관리합니다.",
    categoryColor: "#31ceb7",
  },
  {
    path: "/admin/settings",
    title: "공통 환경설정",
    api: "/api/admin/settings",
    method: "PUT",
    roles: ["R09"],
    group: "메뉴/코드/환경",
    description:
      "세션, 페이지 크기, 대량조회, 장시간작업 안내 기준을 설정합니다.",
    categoryColor: "#8c6220",
  },
  {
    path: "/admin/base-years",
    title: "기준연도 관리",
    api: "/api/admin/base-years",
    method: "PUT",
    roles: ["R09", "R04"],
    group: "메뉴/코드/환경",
    description: "현재 평가연도와 기본 조회연도를 관리합니다.",
    categoryColor: "#8c6220",
  },
  {
    path: "/standards/evaluation",
    title: "평가영역·항목·요소·관리항목",
    api: "/api/evaluation/areas",
    method: "PUT",
    roles: ["R09", "R04"],
    group: "평가기준",
    description: "교육·연구/창작·봉사 영역과 평가 항목 체계를 관리합니다.",
    categoryColor: "#0088CC",
  },
  {
    path: "/standards/scores",
    title: "평가점수·배분율·계산식",
    api: "/api/evaluation/scores",
    method: "PUT",
    roles: ["R09", "R04"],
    group: "평가기준",
    description: "배점, 참여구분별 배분율, 계산식 버전을 관리합니다.",
    categoryColor: "#0088CC",
  },
  {
    path: "/standards/periods",
    title: "평가일자·업무기간",
    api: "/api/evaluation/input-periods",
    method: "PUT",
    roles: ["R09", "R04", "R03"],
    group: "기간/상태",
    description: "입력·수정·이의·결과조회·학과장 확인 기간을 관리합니다.",
    categoryColor: "#25AAE2",
  },
  {
    path: "/workflow/status-transitions",
    title: "상태코드·상태전이",
    api: "/api/workflow/transitions",
    method: "PUT",
    roles: ["R09", "R04"],
    group: "기간/상태",
    description: "상태코드와 허용 전이를 역할·필수의견 조건과 함께 정의합니다.",
    categoryColor: "#292929",
  },
];

export function resolveNavPath(route: RouteConfig) {
  return route.navPath ?? route.path;
}
