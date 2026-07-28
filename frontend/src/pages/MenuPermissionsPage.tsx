import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function MenuPermissionsPage({ allowed }: PageProps) {
  return (
    <AdminScreen
      screen={getScreen("/admin/menu-permissions")}
      allowed={allowed}
    />
  );
}
