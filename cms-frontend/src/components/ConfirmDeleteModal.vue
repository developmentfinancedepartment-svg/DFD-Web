<template>
  <Teleport to="body">
    <Transition
      enter-active-class="transition duration-200 ease-out"
      enter-from-class="opacity-0"
      enter-to-class="opacity-100"
      leave-active-class="transition duration-150 ease-in"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div
        v-if="show"
        @click.self="handleCancel"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm"
      >
        <div
          class="relative w-full max-w-md rounded-3xl bg-white border border-slate-200/90 p-6 sm:p-7 shadow-2xl text-center transform transition-all"
        >
          <!-- Close Button -->
          <button
            type="button"
            :disabled="isDeleting"
            @click="handleCancel"
            class="absolute top-4 right-4 p-2 rounded-xl text-slate-400 hover:text-slate-600 hover:bg-slate-100 transition disabled:opacity-40 cursor-pointer"
            title="Cancel"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>

          <!-- Crimson Warning / Trash Icon Badge -->
          <div class="w-14 h-14 rounded-2xl bg-rose-50 border border-rose-200 flex items-center justify-center text-rose-600 mx-auto mb-4 shadow-sm">
            <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
              />
            </svg>
          </div>

          <!-- Heading -->
          <h3 class="text-lg font-extrabold text-slate-900 tracking-tight">
            {{ title }}
          </h3>

          <!-- Description -->
          <p class="text-xs sm:text-sm text-slate-500 mt-2 leading-relaxed">
            {{ message }}
          </p>

          <!-- Highlighted Target Item Card -->
          <div
            v-if="itemName"
            class="mt-4 px-4 py-3 rounded-2xl bg-slate-50 border border-slate-200/80 text-left"
          >
            <p class="text-xs sm:text-sm font-bold text-slate-800 break-words line-clamp-2">
              {{ itemName }}
            </p>
            <p v-if="itemMeta" class="text-[11px] text-slate-500 font-medium mt-0.5 truncate">
              {{ itemMeta }}
            </p>
          </div>

          <!-- Irreversible Warning Pill -->
          <div class="mt-4 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-rose-50 border border-rose-200/80 text-rose-700 text-[11px] font-bold">
            <svg class="w-3.5 h-3.5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
            <span>This action cannot be undone.</span>
          </div>

          <!-- Actions -->
          <div class="flex items-center gap-3 mt-6">
            <button
              type="button"
              :disabled="isDeleting"
              @click="handleCancel"
              class="flex-1 px-4 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-50 text-slate-700 font-bold text-sm transition disabled:opacity-50 cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="button"
              :disabled="isDeleting"
              @click="$emit('confirm')"
              class="flex-1 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-gradient-to-r from-rose-600 to-red-600 hover:from-rose-700 hover:to-red-700 text-white font-bold text-sm shadow-md shadow-rose-600/25 transition disabled:opacity-60 cursor-pointer"
            >
              <svg
                v-if="isDeleting"
                class="animate-spin h-4 w-4 text-white"
                fill="none"
                viewBox="0 0 24 24"
              >
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
              </svg>
              <span>{{ isDeleting ? "Deleting..." : confirmText }}</span>
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { watch, onUnmounted } from "vue";

const props = defineProps({
  show: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: "Delete Item?",
  },
  message: {
    type: String,
    default: "Are you sure you want to permanently delete this record?",
  },
  itemName: {
    type: String,
    default: "",
  },
  itemMeta: {
    type: String,
    default: "",
  },
  confirmText: {
    type: String,
    default: "Delete",
  },
  isDeleting: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["cancel", "confirm"]);

const handleCancel = () => {
  if (!props.isDeleting) {
    emit("cancel");
  }
};

const handleKeydown = (e) => {
  if (e.key === "Escape" && props.show && !props.isDeleting) {
    emit("cancel");
  }
};

watch(
  () => props.show,
  (isOpen) => {
    if (isOpen) {
      window.addEventListener("keydown", handleKeydown);
    } else {
      window.removeEventListener("keydown", handleKeydown);
    }
  }
);

onUnmounted(() => {
  window.removeEventListener("keydown", handleKeydown);
});
</script>
