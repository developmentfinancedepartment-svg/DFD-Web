<template>
  <div class="min-h-screen flex items-center justify-center p-4 sm:p-6 relative bg-[linear-gradient(145deg,#002025,#003d47,#006f7a)] font-sans overflow-hidden">
    <!-- Subtle ambient glows -->
    <div class="pointer-events-none absolute -top-24 -left-24 w-96 h-96 rounded-full bg-cyan-400/15 blur-3xl"></div>
    <div class="pointer-events-none absolute -bottom-24 -right-24 w-96 h-96 rounded-full bg-teal-300/10 blur-3xl"></div>

    <div class="relative z-10 w-full max-w-lg bg-white rounded-[2rem] shadow-2xl border border-slate-100 overflow-hidden">
      <!-- Top Security Accent Bar -->
      <div class="h-1.5 w-full bg-gradient-to-r from-[#008795] via-cyan-500 to-amber-500"></div>

      <div class="p-7 sm:p-9 space-y-6">
        <!-- Header -->
        <div class="text-center space-y-2">
          <div class="w-14 h-14 mx-auto rounded-2xl bg-amber-50 border border-amber-200 flex items-center justify-center text-amber-600 shadow-sm">
            <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
            </svg>
          </div>
          <h1 class="text-2xl font-extrabold text-slate-900 tracking-tight">
            Change Temporary Password
          </h1>
          <p class="text-xs font-semibold text-slate-500">
            Signed in as <span class="text-slate-800 font-bold">{{ authStore.fullName || authStore.username }}</span>
            <span class="mx-1.5 text-slate-300">•</span>
            <span class="px-2 py-0.5 rounded-full bg-cyan-50 text-cyan-800 border border-cyan-200 text-[10px] font-extrabold uppercase tracking-wider">
              {{ authStore.roleDisplayName }}
            </span>
          </p>
        </div>

        <!-- Mandatory Security Notice -->
        <div class="p-4 rounded-2xl bg-amber-50 border border-amber-200/90 flex items-start gap-3">
          <div class="w-8 h-8 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center shrink-0 mt-0.5">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
          <p class="text-xs font-semibold text-amber-900 leading-relaxed">
            For your security, you must replace your temporary password before accessing the DFD CMS Portal.
          </p>
        </div>

        <!-- Error Message -->
        <div
          v-if="errorMessage"
          class="p-3.5 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs font-semibold flex items-center gap-2.5"
        >
          <svg class="w-4 h-4 text-rose-600 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          <span>{{ errorMessage }}</span>
        </div>

        <!-- Form -->
        <form @submit.prevent="handleSubmit" class="space-y-4">
          <!-- Current Temporary Password -->
          <div>
            <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
              Current Temporary Password <span class="text-rose-500">*</span>
            </label>
            <div class="relative">
              <input
                v-model="form.currentPassword"
                :type="showCurrent ? 'text' : 'password'"
                required
                autocomplete="current-password"
                placeholder="Enter your temporary password"
                class="w-full pl-4 pr-11 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
              />
              <button
                type="button"
                @click="showCurrent = !showCurrent"
                class="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-slate-400 hover:text-[#008795] rounded-lg transition cursor-pointer"
                :title="showCurrent ? 'Hide password' : 'Show password'"
              >
                <i :class="showCurrent ? 'fas fa-eye-slash text-sm' : 'fas fa-eye text-sm'"></i>
              </button>
            </div>
          </div>

          <!-- New Password -->
          <div>
            <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
              New Password <span class="text-rose-500">*</span>
            </label>
            <div class="relative">
              <input
                v-model="form.newPassword"
                :type="showNew ? 'text' : 'password'"
                required
                autocomplete="new-password"
                placeholder="Create a strong personal password"
                class="w-full pl-4 pr-11 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
              />
              <button
                type="button"
                @click="showNew = !showNew"
                class="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-slate-400 hover:text-[#008795] rounded-lg transition cursor-pointer"
                :title="showNew ? 'Hide password' : 'Show password'"
              >
                <i :class="showNew ? 'fas fa-eye-slash text-sm' : 'fas fa-eye text-sm'"></i>
              </button>
            </div>

            <!-- Live Password Strength Checklist -->
            <div class="mt-2.5 p-3 rounded-xl bg-slate-50 border border-slate-200/80 grid grid-cols-2 gap-x-3 gap-y-1.5 text-[11px] font-semibold">
              <div :class="checks.length ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.length ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>At least 8 characters</span>
              </div>
              <div :class="checks.uppercase ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.uppercase ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>One uppercase letter</span>
              </div>
              <div :class="checks.lowercase ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.lowercase ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>One lowercase letter</span>
              </div>
              <div :class="checks.number ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.number ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>One number (0–9)</span>
              </div>
              <div :class="checks.special ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.special ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>One special character</span>
              </div>
              <div :class="checks.different ? 'text-emerald-700' : 'text-slate-400'" class="flex items-center gap-1.5">
                <i :class="checks.different ? 'fas fa-check-circle text-emerald-500' : 'far fa-circle text-slate-300'"></i>
                <span>Different from temp</span>
              </div>
            </div>
          </div>

          <!-- Confirm New Password -->
          <div>
            <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
              Confirm New Password <span class="text-rose-500">*</span>
            </label>
            <div class="relative">
              <input
                v-model="form.confirmPassword"
                :type="showConfirm ? 'text' : 'password'"
                required
                autocomplete="new-password"
                placeholder="Re-enter your new password"
                class="w-full pl-4 pr-11 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
              />
              <button
                type="button"
                @click="showConfirm = !showConfirm"
                class="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-slate-400 hover:text-[#008795] rounded-lg transition cursor-pointer"
                :title="showConfirm ? 'Hide password' : 'Show password'"
              >
                <i :class="showConfirm ? 'fas fa-eye-slash text-sm' : 'fas fa-eye text-sm'"></i>
              </button>
            </div>
            <p v-if="form.confirmPassword && !passwordsMatch" class="text-[11px] font-bold text-rose-600 mt-1">
              Passwords do not match.
            </p>
          </div>

          <!-- Actions -->
          <div class="pt-3 flex flex-col sm:flex-row items-center gap-3">
            <button
              type="button"
              :disabled="submitting"
              @click="handleLogout"
              class="w-full sm:w-auto px-5 py-3 rounded-2xl border border-slate-200 text-slate-600 hover:bg-slate-100 text-xs font-bold transition disabled:opacity-50 cursor-pointer"
            >
              Sign Out
            </button>
            <button
              type="submit"
              :disabled="submitting || !canSubmit"
              class="w-full sm:flex-1 py-3 px-6 rounded-2xl bg-gradient-to-r from-[#008795] to-[#005f6b] hover:from-[#009fb0] hover:to-[#007483] text-white text-sm font-bold shadow-lg shadow-cyan-900/20 transition flex items-center justify-center gap-2 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
            >
              <svg v-if="submitting" class="animate-spin h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
              </svg>
              <span>{{ submitting ? "Updating Password..." : "Update Password & Continue" }}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../Stores/authStore";
import { useToastStore } from "../Stores/toastStore";

const router = useRouter();
const authStore = useAuthStore();
const toast = useToastStore();

const form = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: "",
});

const showCurrent = ref(false);
const showNew = ref(false);
const showConfirm = ref(false);
const submitting = ref(false);
const errorMessage = ref("");

const checks = computed(() => {
  const p = form.newPassword || "";
  return {
    length: p.length >= 8,
    uppercase: /[A-Z]/.test(p),
    lowercase: /[a-z]/.test(p),
    number: /[0-9]/.test(p),
    special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(p),
    different: p.length > 0 && p !== form.currentPassword,
  };
});

const isPasswordStrong = computed(() => {
  const c = checks.value;
  return c.length && c.uppercase && c.lowercase && c.number && c.special && c.different;
});

const passwordsMatch = computed(() => {
  return Boolean(form.newPassword) && form.newPassword === form.confirmPassword;
});

const canSubmit = computed(() => {
  return Boolean(form.currentPassword) && isPasswordStrong.value && passwordsMatch.value;
});

const handleSubmit = async () => {
  errorMessage.value = "";
  if (!canSubmit.value) {
    errorMessage.value = "Please satisfy all password requirements before continuing.";
    return;
  }

  submitting.value = true;
  try {
    await authStore.changeInitialPassword({
      currentPassword: form.currentPassword,
      newPassword: form.newPassword,
    });
    toast.success("Password updated successfully! Welcome to the DFD CMS Portal.");
    router.replace("/home/view");
  } catch (err) {
    errorMessage.value =
      err.response?.data?.message ||
      (typeof err.response?.data === "string" ? err.response.data : null) ||
      "Failed to update password. Please verify your temporary password.";
    toast.error(errorMessage.value);
  } finally {
    submitting.value = false;
  }
};

const handleLogout = async () => {
  await authStore.logout();
  router.replace("/login");
};
</script>
