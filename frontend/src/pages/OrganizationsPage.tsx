import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function OrganizationsPage({ allowed }: PageProps) {
  return (
    <AdminScreen screen={getScreen("/admin/organizations")} allowed={allowed} />
  );
}
