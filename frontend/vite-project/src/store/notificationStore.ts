import { create } from "zustand";
import {
  getMyNotifications,
  markAllNotificationsAsRead,
  markNotificationAsRead,
  type NotificationItem,
} from "../services/notificationService";

interface NotificationState {
  notifications: NotificationItem[];
  unreadCount: number;
  loading: boolean;
  fetchNotifications: () => Promise<void>;
  markAsRead: (id: number) => Promise<void>;
  markAllAsRead: () => Promise<void>;
}

const useNotificationStore = create<NotificationState>((set, get) => ({
  notifications: [],
  unreadCount: 0,
  loading: false,

  fetchNotifications: async () => {
    set({ loading: true });
    try {
      const list = await getMyNotifications();
      const unreadCount = list.filter((n) => !n.read).length;
      set({ notifications: list, unreadCount });
    } catch {
      // Ignore silent polling errors
    } finally {
      set({ loading: false });
    }
  },

  markAsRead: async (id: number) => {
    try {
      await markNotificationAsRead(id);
      const updated = get().notifications.map((n) =>
        n.id === id ? { ...n, read: true } : n
      );
      set({
        notifications: updated,
        unreadCount: updated.filter((n) => !n.read).length,
      });
    } catch {
      // Ignore
    }
  },

  markAllAsRead: async () => {
    try {
      await markAllNotificationsAsRead();
      const updated = get().notifications.map((n) => ({ ...n, read: true }));
      set({ notifications: updated, unreadCount: 0 });
    } catch {
      // Ignore
    }
  },
}));

export default useNotificationStore;
