import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function MenusPage({ allowed }: PageProps) {
  return <AdminScreen screen={getScreen("/admin/menus")} allowed={allowed} />;
}
