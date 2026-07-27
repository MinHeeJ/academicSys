export interface ScreenConfig {
  title: string;
  route: string;
  group: string;
  canonicalId: string;
  listPath: string;
  primaryAction: string;
  fields: string[];
  savePath?: string;
  method?: "POST" | "PUT" | "PATCH";
}

export const screens: ScreenConfig[] = [
  {
    title: "사용자 관리",
    route: "/admin/users",
    group: "사용자·조직 관리",
    canonicalId: "REQ-001",
    listPath: "/api/admin/users",
    primaryAction: "사용여부 저장",
    fields: [
      "loginId",
      "name",
      "organizationName",
      "rankName",
      "employmentStatus",
      "roles",
      "status",
    ],
  },
  {
    title: "조직 관리",
    route: "/admin/organizations",
    group: "사용자·조직 관리",
    canonicalId: "REQ-002",
    listPath: "/api/admin/organizations",
    primaryAction: "조직관계 저장",
    fields: [
      "organizationCode",
      "organizationName",
      "organizationType",
      "parentOrganizationCode",
      "validFrom",
      "validTo",
      "status",
    ],
  },
  {
    title: "역할 관리",
    route: "/admin/roles",
    group: "역할·권한 관리",
    canonicalId: "REQ-003",
    listPath: "/api/admin/roles",
    primaryAction: "역할 저장",
    fields: [
      "roleCode",
      "roleName",
      "purpose",
      "assignmentBasis",
      "dataScopeDefault",
      "status",
    ],
  },
  {
    title: "사용자 역할 관리",
    route: "/admin/user-roles",
    group: "역할·권한 관리",
    canonicalId: "REQ-004",
    listPath: "/api/admin/user-roles",
    primaryAction: "역할 부여",
    fields: [
      "loginId",
      "name",
      "roleCode",
      "roleName",
      "assignmentType",
      "validFrom",
      "validTo",
      "status",
    ],
  },
  {
    title: "메뉴 권한 관리",
    route: "/admin/menu-permissions",
    group: "역할·권한 관리",
    canonicalId: "REQ-005",
    listPath: "/api/admin/menu-permissions",
    primaryAction: "권한 저장",
    fields: [
      "menuName",
      "url",
      "targetType",
      "targetId",
      "canAccess",
      "status",
    ],
  },
  {
    title: "메뉴 구조 관리",
    route: "/admin/menu-tree",
    group: "메뉴 관리",
    canonicalId: "REQ-006",
    listPath: "/api/admin/menu-tree",
    primaryAction: "순서 저장",
    fields: ["menuCode", "menuName", "parentMenuId", "sortOrder", "status"],
  },
  {
    title: "메뉴 정보 관리",
    route: "/admin/menus",
    group: "메뉴 관리",
    canonicalId: "REQ-007",
    listPath: "/api/admin/menus",
    primaryAction: "메뉴 저장",
    fields: [
      "menuCode",
      "menuName",
      "screenId",
      "url",
      "businessDomain",
      "description",
      "status",
    ],
  },
  {
    title: "코드그룹 관리",
    route: "/admin/code-groups",
    group: "공통코드 관리",
    canonicalId: "REQ-008",
    listPath: "/api/admin/code-groups",
    primaryAction: "코드그룹 저장",
    fields: [
      "groupId",
      "groupName",
      "description",
      "managingDepartment",
      "status",
    ],
  },
  {
    title: "상세코드 관리",
    route: "/admin/code-groups/:groupId/codes",
    group: "공통코드 관리",
    canonicalId: "REQ-009",
    listPath: "/api/admin/code-groups/STATUS/codes",
    primaryAction: "상세코드 저장",
    fields: [
      "groupId",
      "codeValue",
      "codeName",
      "parentCodeId",
      "sortOrder",
      "validFrom",
      "validTo",
      "status",
    ],
  },
];

function routeMatches(pattern: string, pathname: string) {
  if (pattern === pathname) return true;
  if (pattern === "/admin/code-groups/:groupId/codes") {
    return /^\/admin\/code-groups\/[^/]+\/codes$/.test(pathname);
  }
  return false;
}

export function findScreen(pathname: string): ScreenConfig {
  return (
    screens.find((screen) => routeMatches(screen.route, pathname)) ?? screens[0]
  );
}

export function getScreen(route: string): ScreenConfig {
  const screen = screens.find((item) => item.route === route);
  if (!screen) {
    throw new Error(`Unknown screen route: ${route}`);
  }
  return screen;
}
