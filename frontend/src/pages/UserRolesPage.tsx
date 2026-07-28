import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function UserRolesPage({ allowed }: PageProps) {
  return (
    <AdminScreen screen={getScreen("/admin/user-roles")} allowed={allowed} />
  );
}
