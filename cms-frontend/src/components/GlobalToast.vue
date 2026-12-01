<template>
  <Teleport to="body">
    <div
      class="fixed top-20 right-6 z-[1100] flex flex-col gap-3 w-full max-w-sm pointer-events-none px-4 sm:px-0"
      aria-live="polite"
      aria-atomic="true"
    >
      <TransitionGroup name="toast-slide">
        <div
          v-for="toast in toastStore.toasts"
          :key="toast.id"
          role="alert"
          :class="[
            'pointer-events-auto flex items-start gap-3 p-4 rounded-2xl border shadow-xl backdrop-blur-md transition-all',
            containerClass(toast.type)
          ]"
        >
          <!-- Icon Badge -->
          <div
            :class="[
              'w-8 h-8 rounded-xl flex items-center justify-center shrink-0 border',
              iconBadgeClass(toast.type)
            ]"
          >
            <!-- Success Icon -->
            <svg
              v-if="toast.type === 'success'"
              class="w-4 h-4"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
            </svg>
            <!-- Error Icon -->
            <svg
              v-else-if="toast.type === 'error'"
              class="w-4 h-4"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M6 18L18 6M6 6l12 12" />
            </svg>
            <!-- Warning Icon -->
            <svg
              v-else
              class="w-4 h-4"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>

          <!-- Content -->
          <div class="flex-1 min-w-0 pt-0.5">
            <p :class="['text-[11px] font-extrabold uppercase tracking-wider', titleClass(toast.type)]">
              {{ titleLabel(toast.type) }}
            </p>
            <p class="text-xs font-semibold text-slate-700 leading-snug mt-0.5 break-words">
              {{ toast.message }}
            </p>
          </div>

          <!-- Dismiss Button -->
          <button
            type="button"
            @click="toastStore.dismiss(toast.id)"
            class="p-1 rounded-lg text-slate-400 hover:text-slate-700 hover:bg-slate-100/80 transition shrink-0 cursor-pointer"
            title="Dismiss notification"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script setup>
import { useToastStore } from "../Stores/toastStore";

const toastStore = useToastStore();

const containerClass = (type) => {
  if (type === "error") {
    return "bg-white/95 border-rose-200 shadow-rose-900/10";
  }
  if (type === "warning") {
    return "bg-white/95 border-amber-200 shadow-amber-900/10";
  }
  return "bg-white/95 border-emerald-200 shadow-emerald-900/10";
};

const iconBadgeClass = (type) => {
  if (type === "error") {
    return "bg-rose-50 text-rose-600 border-rose-200";
  }
  if (type === "warning") {
    return "bg-amber-50 text-amber-600 border-amber-200";
  }
  return "bg-emerald-50 text-emerald-600 border-emerald-200";
};

const titleClass = (type) => {
  if (type === "error") return "text-rose-700";
  if (type === "warning") return "text-amber-700";
  return "text-emerald-700";
};

const titleLabel = (type) => {
  if (type === "error") return "Error";
  if (type === "warning") return "Warning";
  return "Success";
};
</script>

<style scoped>
.toast-slide-enter-active,
.toast-slide-leave-active {
  transition: all 0.28s cubic-bezier(0.16, 1, 0.3, 1);
}

.toast-slide-enter-from {
  opacity: 0;
  transform: translateX(24px) scale(0.96);
}

.toast-slide-leave-to {
  opacity: 0;
  transform: translateX(24px) scale(0.96);
}

.toast-slide-move {
  transition: transform 0.28s ease;
}
</style>
