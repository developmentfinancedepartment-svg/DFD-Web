<template>
  <div class="hd">
    <navigation></navigation>
    <test></test>
  </div>

  <div class="rw">
    <router-view />

    <!-- Persistent Floating 1819 Hotline Widget -->
    <a
      :href="'tel:' + hotlineNumber"
      class="hotline-floating-widget fixed right-3 sm:right-6 top-52 sm:top-56 z-50 text-white shadow-xl px-2.5 py-1.5 sm:px-4 md:px-5 sm:py-2 md:py-3 rounded-full border-[1.5px] md:border-2 border-white/70 md:border-white/90 flex items-center gap-1.5 sm:gap-2.5 md:gap-3 cursor-pointer backdrop-blur-md md:backdrop-blur-none"
      :title="$t('common.callHotline')"
      :aria-label="$t('common.callHotline')"
    >
      <!-- Subtle glowing/blinking ping effect -->
      <span
        class="hotline-ping-ring animate-ping bg-[#00e5ff] opacity-30 md:opacity-40 rounded-full"
      ></span>

      <!-- Headset icon within a circular translucent badge with pulse -->
      <span
        class="hotline-icon-badge w-7 h-7 sm:w-9 sm:h-9 md:w-10 md:h-10 rounded-full bg-white/20 text-white flex items-center justify-center animate-pulse shrink-0"
      >
        <i class="fas fa-headset text-xs sm:text-base md:text-lg"></i>
      </span>

      <!-- Hotline Text & Number Stack -->
      <div class="hotline-text-stack flex flex-col leading-tight select-none">
        <span
          class="hotline-label text-[9px] sm:text-[10px] md:text-xs font-extrabold tracking-wider uppercase text-teal-200"
          >{{ $t('common.hotline') }}</span
        >
        <span class="hotline-number text-sm sm:text-lg md:text-2xl font-black text-white">{{ hotlineNumber }}</span>
      </div>
    </a>
  </div>

  <div class="ft">
    <Footer></Footer>
  </div>

  <Accessibility />

  <!-- Scroll to Top Button -->
  <transition name="fade-slide">
    <button
      v-show="showScrollTop"
      @click="scrollToTop"
      class="scroll-to-top-btn"
      :aria-label="$t('common.scrollToTop')"
      :title="$t('common.scrollToTop')"
    >
      <i class="fas fa-chevron-up"></i>
    </button>
  </transition>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { fetchSiteSettings, siteSettingsState } from '@/services/settingsService';
import { applyLocaleToDocument } from '@/i18n';

const { locale } = useI18n();
const showScrollTop = ref(false);

const hotlineNumber = computed(() => siteSettingsState.data?.hotline || '1819');

const handleScroll = () => {
  showScrollTop.value = window.scrollY > 300;
};

onMounted(() => {
  window.addEventListener('scroll', handleScroll);
  applyLocaleToDocument(locale.value);
  fetchSiteSettings(locale.value);
});

watch(locale, (newLocale) => {
  applyLocaleToDocument(newLocale);
  fetchSiteSettings(newLocale);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' });
};
</script>

<script>
import jQuery from "jquery";
window.$ = jQuery;

export default {
  data() {
    return {
      //global variables
    };
  },
  computed: {
    //computed data
  },
  methods: {
    //user methods
  },
};
</script>

<style>
.rw {
  height: auto;
  background: linear-gradient(to bottom, #ffffff, #9eb5cf);
  background-size: 100% 100%;
}

/* Scroll to Top Button Styles */
.scroll-to-top-btn {
  position: fixed;
  bottom: 96px;
  right: 24px;
  z-index: 39;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #008795;
  color: #ffffff;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
}

.scroll-to-top-btn:hover,
.scroll-to-top-btn:active {
  transform: translateY(-4px);
  background-color: #00a8b5;
}

/* fade-slide transition */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

/* Floating 1819 Hotline Widget */
.hotline-floating-widget {
  position: fixed !important;
  right: 0.75rem !important; /* right-3 */
  top: 13rem !important; /* top-52 (below navbar on upper right) */
  z-index: 50 !important;
  display: flex !important;
  align-items: center !important;
  gap: 0.375rem !important; /* gap-1.5 */
  background: linear-gradient(to right, rgba(0, 95, 115, 0.75), rgba(0, 135, 149, 0.75)) !important;
  backdrop-filter: blur(8px) !important;
  -webkit-backdrop-filter: blur(8px) !important;
  color: #ffffff !important;
  text-decoration: none !important;
  box-shadow: 0 10px 20px -5px rgba(0, 0, 0, 0.25) !important;
  border: 1.5px solid rgba(255, 255, 255, 0.75) !important;
  border-radius: 9999px !important;
  padding: 0.375rem 0.625rem !important; /* px-2.5 py-1.5 */
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

@media (min-width: 640px) {
  .hotline-floating-widget {
    right: 1.5rem !important; /* sm:right-6 */
    top: 14rem !important; /* sm:top-56 */
    gap: 0.5rem !important;
    padding: 0.5rem 1rem !important;
  }
}

@media (min-width: 768px) {
  .hotline-floating-widget {
    gap: 0.75rem !important;
    background: linear-gradient(to right, #005f73, #008795) !important;
    backdrop-filter: none !important;
    -webkit-backdrop-filter: none !important;
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.2), 0 8px 10px -6px rgba(0, 0, 0, 0.1) !important;
    border: 2px solid rgba(255, 255, 255, 0.9) !important;
    padding: 0.75rem 1.25rem !important; /* px-5 py-3 */
  }
}

.hotline-floating-widget:hover {
  transform: translateY(-2px) scale(1.04);
  background: linear-gradient(to right, rgba(0, 95, 115, 0.95), rgba(0, 135, 149, 0.95)) !important;
  box-shadow: 0 25px 35px -5px rgba(0, 95, 115, 0.6), 0 10px 12px -5px rgba(0, 0, 0, 0.3) !important;
  color: #ffffff !important;
}

@media (min-width: 768px) {
  .hotline-floating-widget:hover {
    background: linear-gradient(to right, #005f73, #008795) !important;
  }
}

.hotline-ping-ring {
  position: absolute;
  inset: 0;
  border-radius: 9999px;
  background-color: #00e5ff;
  opacity: 0.3;
  pointer-events: none;
  animation: hotline-ping 2s cubic-bezier(0, 0, 0.2, 1) infinite;
}

@media (min-width: 768px) {
  .hotline-ping-ring {
    opacity: 0.4;
  }
}

@keyframes hotline-ping {
  75%, 100% {
    transform: scale(1.25);
    opacity: 0;
  }
}

.hotline-icon-badge {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 1.75rem; /* w-7 = 28px on mobile */
  height: 1.75rem; /* h-7 = 28px on mobile */
  border-radius: 9999px;
  background-color: rgba(255, 255, 255, 0.2);
  color: #ffffff;
  font-size: 0.75rem; /* text-xs = 12px */
  flex-shrink: 0;
  animation: hotline-pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@media (min-width: 640px) {
  .hotline-icon-badge {
    width: 2.25rem;
    height: 2.25rem;
    font-size: 1rem;
  }
}

@media (min-width: 768px) {
  .hotline-icon-badge {
    width: 2.5rem; /* w-10 = 40px */
    height: 2.5rem; /* h-10 = 40px */
    font-size: 1.125rem; /* text-lg = 18px */
  }
}

@keyframes hotline-pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.75;
    transform: scale(0.94);
  }
}

.hotline-text-stack {
  position: relative;
  display: flex;
  flex-direction: column;
  line-height: 1.1;
  user-select: none;
}

.hotline-label {
  font-size: 9px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-weight: 800;
  color: #99f6e4; /* text-teal-200 */
}

@media (min-width: 640px) {
  .hotline-label {
    font-size: 10px;
  }
}

@media (min-width: 768px) {
  .hotline-label {
    font-size: 11px;
  }
}

.hotline-number {
  font-size: 0.875rem; /* text-sm = 14px on mobile */
  font-weight: 900; /* font-black */
  color: #ffffff;
  letter-spacing: 0.04em;
  line-height: 1;
}

@media (min-width: 640px) {
  .hotline-number {
    font-size: 1.125rem;
  }
}

@media (min-width: 768px) {
  .hotline-number {
    font-size: 1.5rem; /* text-2xl = 24px */
  }
}
</style>
