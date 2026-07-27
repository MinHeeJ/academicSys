import { useParams } from "react-router-dom";
import { AdminScreen } from "../components/AdminScreen";
import { getScreen } from "../catalog";

interface PageProps {
  allowed: boolean;
}

export function CodeDetailsPage({ allowed }: PageProps) {
  const { groupId = "STATUS" } = useParams();
  const screen = {
    ...getScreen("/admin/code-groups/:groupId/codes"),
    listPath: `/api/admin/code-groups/${encodeURIComponent(groupId)}/codes`,
  };
  return <AdminScreen screen={screen} allowed={allowed} />;
}
