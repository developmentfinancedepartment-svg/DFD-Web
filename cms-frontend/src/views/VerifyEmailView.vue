<template>
  <div class="min-h-screen flex items-center justify-center relative bg-[linear-gradient(145deg,#002e35,#004d5a,#008795)] font-sans p-4 sm:p-8 overflow-x-hidden">
    <!-- Background ambient accents -->
    <div class="pointer-events-none absolute top-1/4 left-1/4 w-96 h-96 bg-cyan-400/15 rounded-full blur-3xl"></div>
    <div class="pointer-events-none absolute bottom-1/4 right-1/4 w-96 h-96 bg-teal-300/10 rounded-full blur-3xl"></div>

    <div class="w-full max-w-lg relative z-10">
      <div class="bg-white rounded-[2rem] shadow-2xl shadow-black/30 border border-slate-100 overflow-hidden">
        <!-- Brand Header -->
        <div class="bg-gradient-to-r from-[#002e35] to-[#005a66] px-8 py-6 text-white flex items-center gap-4 border-b border-cyan-500/20">
          <div class="w-12 h-12 rounded-2xl bg-white/10 border border-white/20 flex items-center justify-center shrink-0">
            <img src="/emblem.svg" alt="Sri Lanka National Emblem" class="w-7 h-7 object-contain brightness-110" />
          </div>
          <div>
            <div class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-cyan-400/15 border border-cyan-300/25 text-cyan-200 text-[10px] font-extrabold uppercase tracking-wider mb-1">
              <i class="fas fa-shield-alt text-[9px]"></i>
              <span>Official Account Activation</span>
            </div>
            <h1 class="text-lg font-extrabold tracking-tight leading-snug">DFD CMS Admin Portal</h1>
          </div>
        </div>

        <!-- Body -->
        <div class="p-8 text-center">
          <!-- STATE 1: VERIFYING -->
          <div v-if="status === 'verifying'" class="py-6 space-y-4">
            <div class="w-16 h-16 rounded-2xl bg-cyan-50 border border-cyan-200 text-[#008795] flex items-center justify-center mx-auto">
              <i class="fas fa-circle-notch fa-spin text-2xl"></i>
            </div>
            <div>
              <h2 class="text-xl font-extrabold text-slate-900">Verifying Your Official Email...</h2>
              <p class="text-sm text-slate-500 mt-1.5">
                Please wait while we validate your activation link and activate your CMS account.
              </p>
            </div>
          </div>

          <!-- STATE 2: VERIFIED SUCCESS -->
          <div v-else-if="status === 'success'" class="py-2 space-y-5">
            <div class="w-16 h-16 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-600 flex items-center justify-center mx-auto shadow-sm">
              <i class="fas fa-check-circle text-3xl"></i>
            </div>

            <div class="space-y-1.5">
              <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-emerald-50 border border-emerald-200 text-emerald-700 text-[11px] font-extrabold uppercase tracking-wider">
                <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                Account Activated
              </span>
              <h2 class="text-2xl font-extrabold text-slate-900 tracking-tight">
                Your official email has been verified
              </h2>
              <p class="text-sm text-slate-500 leading-relaxed">
                {{ serverMessage }}
              </p>
            </div>

            <div v-if="verifiedAccount.email || verifiedAccount.username" class="p-4 rounded-2xl bg-slate-50 border border-slate-200/80 text-left space-y-1.5 text-xs">
              <div v-if="verifiedAccount.fullName" class="flex items-center justify-between gap-2">
                <span class="font-bold text-slate-400 uppercase tracking-wider text-[10px]">Officer Name</span>
                <span class="font-bold text-slate-800">{{ verifiedAccount.fullName }}</span>
              </div>
              <div v-if="verifiedAccount.username" class="flex items-center justify-between gap-2">
                <span class="font-bold text-slate-400 uppercase tracking-wider text-[10px]">Username</span>
                <span class="font-mono font-bold text-slate-800">@{{ verifiedAccount.username }}</span>
              </div>
              <div v-if="verifiedAccount.email" class="flex items-center justify-between gap-2">
                <span class="font-bold text-slate-400 uppercase tracking-wider text-[10px]">Verified Email</span>
                <span class="font-semibold text-[#008795]">{{ verifiedAccount.email }}</span>
              </div>
            </div>

            <div class="p-3.5 rounded-2xl bg-amber-50 border border-amber-200/80 text-left flex items-start gap-3">
              <div class="w-8 h-8 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center shrink-0 mt-0.5">
                <i class="fas fa-key text-xs"></i>
              </div>
              <div class="text-xs text-amber-900 leading-relaxed">
                <p class="font-bold">Next Step: First-Login Password Change</p>
                <p class="text-[11px] text-amber-800/90 mt-0.5">
                  Sign in using the temporary password from your welcome email. You will immediately be prompted to set a permanent personal password.
                </p>
              </div>
            </div>

            <button
              type="button"
              @click="goToLogin"
              class="w-full inline-flex items-center justify-center gap-2.5 px-6 py-3.5 rounded-xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-sm font-bold shadow-lg shadow-cyan-900/20 transition-all hover:-translate-y-0.5 cursor-pointer"
            >
              <span>Proceed to Sign In</span>
              <i class="fas fa-arrow-right text-xs"></i>
            </button>
          </div>

          <!-- STATE 3: ERROR / EXPIRED -->
          <div v-else class="py-2 space-y-5">
            <div class="w-16 h-16 rounded-2xl bg-rose-50 border border-rose-200 text-rose-600 flex items-center justify-center mx-auto shadow-sm">
              <i class="fas fa-exclamation-triangle text-2xl"></i>
            </div>

            <div class="space-y-1.5">
              <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-rose-50 border border-rose-200 text-rose-700 text-[11px] font-extrabold uppercase tracking-wider">
                Verification Failed
              </span>
              <h2 class="text-xl font-extrabold text-slate-900 tracking-tight">
                Unable to Verify Email Link
              </h2>
              <p class="text-sm text-rose-700 bg-rose-50/80 border border-rose-200/80 rounded-2xl p-3.5 font-semibold leading-relaxed">
                {{ errorMessage }}
              </p>
            </div>

            <p class="text-xs text-slate-500 leading-relaxed">
              If your verification link has expired (links remain valid for 24 hours), please ask your Super Administrator to click <strong>Resend Verification</strong> in CMS User Management.
            </p>

            <button
              type="button"
              @click="goToLogin"
              class="w-full inline-flex items-center justify-center gap-2 px-6 py-3 rounded-xl border border-slate-200 bg-slate-50 hover:bg-slate-100 text-slate-700 text-sm font-bold transition cursor-pointer"
            >
              <i class="fas fa-arrow-left text-xs"></i>
              <span>Back to Sign In</span>
            </button>
          </div>
        </div>
      </div>

      <div class="mt-6 text-center text-[11px] text-cyan-100/80 font-bold tracking-widest uppercase">
        Department of Development Finance • Ministry of Finance, Sri Lanka
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import axios from "../axiosInstance";

const route = useRoute();
const router = useRouter();

const status = ref("verifying"); // 'verifying' | 'success' | 'error'
const serverMessage = ref("Your account is now active and ready for sign-in.");
const errorMessage = ref("");
const verifiedAccount = reactive({
  username: "",
  fullName: "",
  email: "",
});

const verifyEmail = async () => {
  const token = typeof route.query.token === "string" ? route.query.token.trim() : "";
  if (!token) {
    status.value = "error";
    errorMessage.value = "Verification token is missing from the link. Please use the exact activation link sent to your email.";
    return;
  }

  status.value = "verifying";
  try {
    const res = await axios.get("/api/auth/verify-email", {
      params: { token },
    });
    verifiedAccount.username = res.data?.username || "";
    verifiedAccount.fullName = res.data?.fullName || "";
    verifiedAccount.email = res.data?.email || "";
    serverMessage.value =
      res.data?.message ||
      "Your official email has been verified. You may now sign in to the DFD CMS Portal.";
    status.value = "success";
  } catch (err) {
    status.value = "error";
    errorMessage.value =
      err.response?.data?.message ||
      "Invalid or expired verification token. Please contact your Super Administrator.";
  }
};

const goToLogin = () => {
  router.push({
    path: "/login",
    query: status.value === "success" ? { verified: "1" } : {},
  });
};

onMounted(verifyEmail);
</script>
