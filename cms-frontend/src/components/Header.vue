<template>
  <nav class="bg-[#002025]/95 backdrop-blur-md border-b border-cyan-500/20 sticky top-0 z-[100] shadow-[0_10px_30px_rgba(0,0,0,0.45)]">
    <div class="max-w-7xl mx-auto px-3 sm:px-4 xl:px-6">
      <div class="flex h-20 items-center justify-between gap-2 xl:gap-4">
        
        <!-- BRANDING -->
        <router-link to="/home/view" class="flex items-center gap-2.5 xl:gap-3 group shrink-0">
          <div class="w-9 h-9 xl:w-10 xl:h-10 bg-gradient-to-br from-[#003842] to-[#008795] border border-cyan-400/30 rounded-xl flex items-center justify-center text-white shadow-[0_0_20px_rgba(0,135,149,0.35)] group-hover:scale-105 transition-transform shrink-0">
            <img src="../assets/emblem.svg" class="h-5 xl:h-6 object-contain brightness-110" alt="Logo" />
          </div>
          <div class="flex flex-col">
            <div class="flex items-center gap-1.5">
              <span class="text-xs xl:text-sm font-black text-white uppercase tracking-widest leading-none whitespace-nowrap">{{ t('brand.cms') }}</span>
              <span class="px-1.5 py-0.5 text-[8px] xl:text-[9px] font-extrabold uppercase tracking-wider rounded-full bg-cyan-500/15 text-cyan-300 border border-cyan-400/25 whitespace-nowrap">{{ t('brand.portal') }}</span>
            </div>
            <span class="hidden xl:block text-[9.5px] font-semibold text-cyan-200/70 uppercase tracking-wide mt-1 whitespace-nowrap">{{ t('brand.department') }}</span>
          </div>
        </router-link>

        <!-- NAVIGATION LINKS (Role-Based Visibility) -->
        <div class="hidden lg:flex items-center gap-0.5 xl:gap-1 shrink-0">
          <router-link :to="{ name: 'view-home' }" class="nav-link">{{ t('nav.overview') }}</router-link>
          <router-link v-if="authStore.canManagePublications" :to="{ name: 'admin-publications' }" class="nav-link">{{ t('nav.publications') }}</router-link>
          <router-link v-if="authStore.canManageGallery" to="/admin/gallery" class="nav-link">{{ t('nav.gallery') }}</router-link>
          <router-link v-if="authStore.canManageTeam" :to="{ name: 'manage-team' }" class="nav-link">{{ t('nav.team') }}</router-link>
          <router-link v-if="authStore.canManageNews" :to="{ name: 'news-home' }" class="nav-link">{{ t('nav.news') }}</router-link>
          <router-link v-if="authStore.canManageSchemes" :to="{ name: 'manage-schemes' }" class="nav-link">{{ t('nav.schemes') }}</router-link>

          <!-- SUPER_ADMIN ONLY SECTION (Users & Audit Logs) -->
          <div v-if="authStore.isSuperAdmin" class="flex items-center gap-0.5 xl:gap-1 ml-1 pl-1.5 xl:pl-2 border-l border-cyan-500/20">
            <router-link :to="{ name: 'users-management' }" class="nav-link-special">{{ t('nav.users') }}</router-link>
            <router-link :to="{ name: 'audit-logs' }" class="nav-link">{{ t('nav.auditLogs') }}</router-link>
          </div>
        </div>

        <!-- USER SECTION + CMS UI LANGUAGE TOGGLE -->
        <div class="flex items-center gap-2 xl:gap-2.5 shrink-0">
          <!-- Compact EN | සිං | தமி CMS UI Language Toggle -->
          <div
            class="inline-flex items-center rounded-xl bg-[#003842]/90 border border-cyan-500/25 p-0.5 shrink-0"
            role="group"
            aria-label="CMS UI Language"
          >
            <button
              v-for="lang in uiLanguages"
              :key="lang.code"
              type="button"
              @click="switchUiLocale(lang.code)"
              :title="lang.name"
              :class="[
                'px-2 py-1 text-[10px] font-extrabold rounded-lg transition-all cursor-pointer leading-none whitespace-nowrap',
                locale === lang.code
                  ? 'bg-[#008795] text-white shadow-[0_0_10px_rgba(0,135,149,0.5)]'
                  : 'text-cyan-200/75 hover:text-white hover:bg-white/5',
              ]"
            >
              {{ lang.shortLabel }}
            </button>
          </div>

          <div class="hidden sm:flex items-center gap-2 px-2.5 py-1.5 rounded-xl bg-[#003842]/90 border border-cyan-500/25 shrink-0 whitespace-nowrap">
            <span class="h-2 w-2 rounded-full bg-emerald-400 shadow-[0_0_8px_#34d399] shrink-0"></span>
            <div class="flex flex-col items-end">
              <span class="text-[9px] font-extrabold text-cyan-300 uppercase tracking-wider leading-none whitespace-nowrap">
                {{ authStore.roleDisplayName }}
              </span>
              <span class="text-[11px] font-bold text-white mt-0.5 whitespace-nowrap max-w-[130px] truncate">{{ authStore.fullName || authStore.username || 'Administrator' }}</span>
            </div>
          </div>
          <button
            @click="showLogoutModal = true"
            :title="t('nav.terminateSession')"
            class="p-2 bg-red-500/15 text-red-300 hover:text-white hover:bg-gradient-to-r hover:from-red-600 hover:to-rose-500 rounded-xl transition-all shadow-[0_0_15px_rgba(239,68,68,0.2)] border border-red-500/30 shrink-0 cursor-pointer"
          >
            <svg class="w-4 h-4 xl:w-5 xl:h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" /></svg>
          </button>
        </div>

      </div>
    </div>

    <!-- LOGOUT CONFIRMATION MODAL -->
    <Teleport to="body">
      <div
        v-if="showLogoutModal"
        @click.self="showLogoutModal = false"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="relative w-full max-w-md rounded-2xl bg-[#003842] border border-cyan-500/30 p-7 shadow-[0_20px_60px_rgba(0,0,0,0.6),0_0_30px_rgba(6,182,212,0.15)] overflow-hidden">
          <!-- Glowing ambient accents -->
          <div class="pointer-events-none absolute -top-16 -right-16 w-40 h-40 rounded-full bg-cyan-400/15 blur-3xl"></div>
          <div class="pointer-events-none absolute -bottom-16 -left-16 w-40 h-40 rounded-full bg-red-500/15 blur-3xl"></div>

          <div class="relative z-10 flex flex-col items-center text-center">
            <!-- Red logout icon badge -->
            <div class="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-red-500/15 border border-red-500/30 text-red-400 shadow-[0_0_20px_rgba(239,68,68,0.25)]">
              <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
              </svg>
            </div>

            <!-- Title & Subtitle -->
            <h3 class="text-xl font-extrabold tracking-tight text-white">
              {{ t('nav.logoutTitle') }}
            </h3>
            <p class="mt-2 text-sm text-cyan-100/80 leading-relaxed">
              {{ t('nav.logoutConfirmText') }}
            </p>

            <!-- Actions -->
            <div class="mt-7 flex w-full items-center gap-3">
              <button
                type="button"
                @click="showLogoutModal = false"
                class="flex-1 rounded-xl border border-cyan-400/25 bg-white/5 px-4 py-2.5 text-sm font-bold text-cyan-100 hover:bg-white/10 hover:text-white transition-all cursor-pointer"
              >
                {{ t('common.cancel') }}
              </button>
              <button
                type="button"
                @click="confirmLogout"
                class="flex-1 rounded-xl bg-gradient-to-r from-red-600 to-rose-500 hover:from-red-500 hover:to-rose-600 px-4 py-2.5 text-sm font-bold text-white shadow-[0_8px_20px_rgba(225,29,72,0.35)] hover:shadow-[0_10px_25px_rgba(225,29,72,0.5)] transition-all cursor-pointer"
              >
                {{ t('nav.terminate') }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </Teleport>
  </nav>
</template>

<script>
import { ref } from "vue";
import { useI18n } from "vue-i18n";
import { setCmsUiLocale } from "../i18n";
import { useAuthStore } from "../Stores/authStore";
import router from "@/router";

export default {
  setup() {
    const authStore = useAuthStore();
    const { t, locale } = useI18n();
    const showLogoutModal = ref(false);

    const uiLanguages = [
      { code: "en", shortLabel: "EN", name: "English" },
      { code: "si", shortLabel: "සිං", name: "සිංහල" },
      { code: "ta", shortLabel: "தமி", name: "தமிழ்" },
    ];

    const switchUiLocale = (langCode) => {
      setCmsUiLocale(langCode);
    };

    const confirmLogout = async () => {
      showLogoutModal.value = false;
      await authStore.logout();
      router.push("/login");
    };

    return {
      authStore,
      t,
      locale,
      uiLanguages,
      switchUiLocale,
      showLogoutModal,
      confirmLogout,
    };
  },
};
</script>

<style scoped lang="postcss">
.nav-link {
  @apply px-2 xl:px-2.5 py-1.5 text-[11px] font-bold uppercase tracking-wide text-cyan-100/80 hover:text-white hover:bg-[#003842] rounded-xl transition-all whitespace-nowrap;
}

.nav-link.router-link-active,
.nav-link-special.router-link-active {
  @apply text-white bg-[#008795]/40 border border-cyan-400/30 shadow-[0_0_15px_rgba(0,135,149,0.3)];
}

.nav-link-special {
  @apply px-2 xl:px-2.5 py-1.5 text-[11px] font-bold uppercase tracking-wide text-amber-300 hover:text-amber-200 hover:bg-amber-400/10 rounded-xl transition-all whitespace-nowrap;
}
</style>
