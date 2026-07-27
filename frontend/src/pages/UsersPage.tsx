import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function UsersPage({ allowed }: PageProps) {
  return <AdminScreen screen={getScreen("/admin/users")} allowed={allowed} />;
}
