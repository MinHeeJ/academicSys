import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function CodeGroupsPage({ allowed }: PageProps) {
  return (
    <AdminScreen screen={getScreen("/admin/code-groups")} allowed={allowed} />
  );
}
