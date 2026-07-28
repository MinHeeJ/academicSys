import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function RolesPage({ allowed }: PageProps) {
  return <AdminScreen screen={getScreen("/admin/roles")} allowed={allowed} />;
}
