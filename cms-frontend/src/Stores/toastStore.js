import { defineStore } from "pinia";

let nextToastId = 1;
const toastTimers = new Map();

export const useToastStore = defineStore("toast", {
  state: () => ({
    toasts: [],
  }),

  actions: {
    show(message, type = "success", duration = 4000) {
      if (!message) return null;
      const id = nextToastId++;
      const normalizedType = ["success", "error", "warning"].includes(type)
        ? type
        : "success";

      this.toasts.push({
        id,
        message: String(message),
        type: normalizedType,
      });

      if (duration > 0) {
        const timer = setTimeout(() => {
          this.dismiss(id);
        }, duration);
        toastTimers.set(id, timer);
      }

      return id;
    },

    success(message, duration = 4000) {
      return this.show(message, "success", duration);
    },

    error(message, duration = 4000) {
      return this.show(message, "error", duration);
    },

    warning(message, duration = 4000) {
      return this.show(message, "warning", duration);
    },

    dismiss(id) {
      const timer = toastTimers.get(id);
      if (timer) {
        clearTimeout(timer);
        toastTimers.delete(id);
      }
      this.toasts = this.toasts.filter((t) => t.id !== id);
    },

    clearAll() {
      toastTimers.forEach((timer) => clearTimeout(timer));
      toastTimers.clear();
      this.toasts = [];
    },
  },
});
