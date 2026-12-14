<template>
  <div class="app-root relative">
    <router-view />

    <!-- Global Floating Auto-Dismissing Toast Notifications -->
    <GlobalToast />

    <!-- Idle Session Timeout Warning Modal (60-second warning banner) -->
    <Teleport to="body">
      <transition
        enter-active-class="transition duration-300 ease-out"
        enter-from-class="opacity-0 scale-95"
        enter-to-class="opacity-100 scale-100"
        leave-active-class="transition duration-200 ease-in"
        leave-from-class="opacity-100 scale-100"
        leave-to-class="opacity-0 scale-95"
      >
        <div
          v-if="showWarningModal"
          class="fixed inset-0 z-[1050] flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm"
        >
        <div class="bg-white rounded-3xl shadow-2xl border border-gray-100 max-w-md w-full p-6 sm:p-8 text-center animate-fade-in relative overflow-hidden">
          <!-- Top Accent Bar -->
          <div class="absolute top-0 inset-x-0 h-1.5 bg-gradient-to-r from-amber-400 via-orange-500 to-amber-500"></div>

          <!-- Pulsing Warning Icon -->
          <div class="w-16 h-16 rounded-full bg-amber-50 text-amber-600 border border-amber-200 flex items-center justify-center mx-auto mb-5 shadow-sm">
            <svg class="w-8 h-8 animate-pulse" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>

          <h3 class="text-xl font-extrabold text-gray-900 tracking-tight">{{ t('session.warningTitle') }}</h3>
          <p class="text-sm text-gray-600 mt-2 font-medium leading-relaxed">
            {{ t('session.warningText') }}
          </p>

          <!-- Countdown Badge -->
          <div class="my-5 py-3 px-6 rounded-2xl bg-amber-50 border border-amber-200 inline-flex items-center gap-3 shadow-inner">
            <span class="text-3xl font-black text-amber-700 tracking-tight font-mono">
              {{ remainingWarningSeconds }}s
            </span>
          </div>

          <!-- Progress Bar -->
          <div class="w-full bg-gray-100 rounded-full h-2 mb-6 overflow-hidden">
            <div
              class="bg-gradient-to-r from-amber-500 to-orange-500 h-2 rounded-full transition-all duration-1000 ease-linear"
              :style="{ width: (remainingWarningSeconds / 60) * 100 + '%' }"
            ></div>
          </div>

          <!-- Actions -->
          <div class="flex flex-col sm:flex-row items-center gap-3">
            <button
              @click="extendSession"
              type="button"
              class="w-full sm:flex-1 py-3 px-5 rounded-xl bg-[#008795] hover:bg-[#006f7a] text-white font-bold text-sm shadow-lg shadow-[#008795]/20 hover:shadow-xl transition-all duration-200"
            >
              {{ t('session.stayLoggedIn') }}
            </button>
            <button
              @click="handleLogoutNow"
              type="button"
              class="w-full sm:w-auto py-3 px-4 rounded-xl bg-gray-100 hover:bg-gray-200 text-gray-700 font-semibold text-sm transition-colors"
            >
              {{ t('session.logOutNow') }}
            </button>
          </div>
        </div>
        </div>
      </transition>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useI18n } from "vue-i18n";
import { useAuthStore } from "./Stores/authStore";
import GlobalToast from "./components/GlobalToast.vue";

const { t } = useI18n();
const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

// 15 minutes total inactivity = 900 seconds
const TOTAL_IDLE_TIMEOUT_SECONDS = 15 * 60;
// Warning starts 60 seconds before expiration = 840 seconds
const WARNING_TRIGGER_SECONDS = TOTAL_IDLE_TIMEOUT_SECONDS - 60;

const showWarningModal = ref(false);
const remainingWarningSeconds = ref(60);

let idleCheckInterval = null;
let countdownInterval = null;
let throttleTimer = null;

const onUserActivity = () => {
  // If warning modal is showing, do not reset passively via tiny mouse movements;
  // user must explicitly click "Stay Logged In" or interact meaningfully.
  if (showWarningModal.value) return;

  if (!throttleTimer && authStore.isAuthenticated) {
    authStore.touchActivity();
    throttleTimer = setTimeout(() => {
      throttleTimer = null;
    }, 1000); // Throttle activity resets to once per second
  }
};

const extendSession = async () => {
  showWarningModal.value = false;
  clearInterval(countdownInterval);
  countdownInterval = null;
  authStore.touchActivity();
  try {
    await authStore.refreshSession();
  } catch {
    await authStore.logout();
    router.push({ path: "/login", query: { reason: "expired" } });
  }
};

const handleLogoutNow = async () => {
  showWarningModal.value = false;
  clearInterval(countdownInterval);
  countdownInterval = null;
  await authStore.logout();
  router.push({ path: "/login" });
};

const triggerTimeout = async () => {
  showWarningModal.value = false;
  clearInterval(countdownInterval);
  countdownInterval = null;
  await authStore.logout();
  router.push({ path: "/login", query: { reason: "timeout" } });
};

const checkIdleState = () => {
  // Only monitor if authenticated and not on login page
  if (!authStore.isAuthenticated || route.path === "/login") {
    if (showWarningModal.value) {
      showWarningModal.value = false;
      clearInterval(countdownInterval);
      countdownInterval = null;
    }
    return;
  }

  // Wall-clock elapsed seconds (survives laptop sleep, background tabs, and reloads)
  const lastActivity = authStore.getLastActivity();
  const idleSeconds = Math.floor((Date.now() - lastActivity) / 1000);

  if (idleSeconds >= TOTAL_IDLE_TIMEOUT_SECONDS) {
    // Session reached 15 minutes of inactivity
    triggerTimeout();
  } else if (idleSeconds >= WARNING_TRIGGER_SECONDS) {
    // Session in 60-second warning zone
    remainingWarningSeconds.value = Math.max(1, TOTAL_IDLE_TIMEOUT_SECONDS - idleSeconds);
    if (!showWarningModal.value) {
      showWarningModal.value = true;

      if (!countdownInterval) {
        countdownInterval = setInterval(() => {
          const elapsed = Math.floor((Date.now() - authStore.getLastActivity()) / 1000);
          remainingWarningSeconds.value = Math.max(0, TOTAL_IDLE_TIMEOUT_SECONDS - elapsed);
          if (remainingWarningSeconds.value <= 0) {
            triggerTimeout();
          }
        }, 1000);
      }
    }
  } else {
    // Normal active state
    if (showWarningModal.value) {
      showWarningModal.value = false;
      clearInterval(countdownInterval);
      countdownInterval = null;
    }
  }
};

const handleVisibilityChange = () => {
  if (document.visibilityState === "visible") {
    checkIdleState();
  }
};

onMounted(() => {
  const events = ["mousemove", "mousedown", "keydown", "touchstart", "scroll", "click"];
  events.forEach((evt) => {
    window.addEventListener(evt, onUserActivity, { passive: true });
  });
  document.addEventListener("visibilitychange", handleVisibilityChange);

  // Check idle state every 2 seconds
  idleCheckInterval = setInterval(checkIdleState, 2000);
});

onUnmounted(() => {
  const events = ["mousemove", "mousedown", "keydown", "touchstart", "scroll", "click"];
  events.forEach((evt) => {
    window.removeEventListener(evt, onUserActivity);
  });
  document.removeEventListener("visibilitychange", handleVisibilityChange);
  if (idleCheckInterval) clearInterval(idleCheckInterval);
  if (countdownInterval) clearInterval(countdownInterval);
  if (throttleTimer) clearTimeout(throttleTimer);
});
</script>
