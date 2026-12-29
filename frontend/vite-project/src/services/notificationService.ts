import api from "./api";

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  type: string;
  read: boolean;
  createdAt: string;
}

export const getMyNotifications = async (): Promise<NotificationItem[]> => {
  const res = await api.get("/notifications/my");
  return res.data.data;
};

export const markNotificationAsRead = async (
  id: number
): Promise<NotificationItem> => {
  const res = await api.patch(`/notifications/${id}/read`);
  return res.data.data;
};

export const markAllNotificationsAsRead = async (): Promise<void> => {
  await api.patch("/notifications/read-all");
};
