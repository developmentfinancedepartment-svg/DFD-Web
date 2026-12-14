<template>
  <div
    class="rounded-2xl border border-slate-200/90 bg-slate-50/90 p-2 sm:p-2.5 space-y-2"
    :class="compact ? 'p-2' : 'p-2.5'"
  >
    <div class="flex flex-wrap items-center justify-between gap-2">
      <!-- Language Segmented Tabs -->
      <div
        class="inline-flex items-center gap-1 rounded-xl bg-white p-1 border border-slate-200/80 shadow-2xs"
        role="tablist"
        aria-label="Content language tabs"
      >
        <button
          type="button"
          role="tab"
          :aria-selected="modelValue === 'en'"
          @click="$emit('update:modelValue', 'en')"
          :class="[
            'inline-flex items-center gap-1.5 rounded-lg font-bold transition-all cursor-pointer whitespace-nowrap',
            compact ? 'px-2.5 py-1 text-[11px]' : 'px-3 py-1.5 text-xs',
            modelValue === 'en'
              ? 'bg-[#008795] text-white shadow-sm'
              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900',
          ]"
        >
          <span
            :class="[
              'px-1.5 py-0.5 rounded text-[9px] font-extrabold uppercase leading-none',
              modelValue === 'en'
                ? 'bg-white/20 text-white'
                : 'bg-blue-100 text-blue-800',
            ]"
          >
            EN
          </span>
          <span>{{ t('trilingual.enLabel') }}</span>
        </button>

        <button
          type="button"
          role="tab"
          :aria-selected="modelValue === 'si'"
          @click="$emit('update:modelValue', 'si')"
          :class="[
            'inline-flex items-center gap-1.5 rounded-lg font-bold transition-all cursor-pointer whitespace-nowrap',
            compact ? 'px-2.5 py-1 text-[11px]' : 'px-3 py-1.5 text-xs',
            modelValue === 'si'
              ? 'bg-emerald-600 text-white shadow-sm'
              : 'text-slate-600 hover:bg-emerald-50 hover:text-emerald-800',
          ]"
        >
          <span
            :class="[
              'px-1.5 py-0.5 rounded text-[9px] font-extrabold uppercase leading-none',
              modelValue === 'si'
                ? 'bg-white/20 text-white'
                : 'bg-emerald-100 text-emerald-800',
            ]"
          >
            SI
          </span>
          <span>{{ t('trilingual.siLabel') }}</span>
          <span
            v-if="hasSinhala"
            class="h-1.5 w-1.5 rounded-full shrink-0"
            :class="modelValue === 'si' ? 'bg-emerald-200' : 'bg-emerald-500'"
            :title="t('trilingual.translatedBadge')"
          ></span>
        </button>

        <button
          type="button"
          role="tab"
          :aria-selected="modelValue === 'ta'"
          @click="$emit('update:modelValue', 'ta')"
          :class="[
            'inline-flex items-center gap-1.5 rounded-lg font-bold transition-all cursor-pointer whitespace-nowrap',
            compact ? 'px-2.5 py-1 text-[11px]' : 'px-3 py-1.5 text-xs',
            modelValue === 'ta'
              ? 'bg-purple-600 text-white shadow-sm'
              : 'text-slate-600 hover:bg-purple-50 hover:text-purple-800',
          ]"
        >
          <span
            :class="[
              'px-1.5 py-0.5 rounded text-[9px] font-extrabold uppercase leading-none',
              modelValue === 'ta'
                ? 'bg-white/20 text-white'
                : 'bg-purple-100 text-purple-800',
            ]"
          >
            TA
          </span>
          <span>{{ t('trilingual.taLabel') }}</span>
          <span
            v-if="hasTamil"
            class="h-1.5 w-1.5 rounded-full shrink-0"
            :class="modelValue === 'ta' ? 'bg-purple-200' : 'bg-purple-500'"
            :title="t('trilingual.translatedBadge')"
          ></span>
        </button>
      </div>

      <!-- Auto-Fill Sinhala & Tamil Action Button -->
      <button
        v-if="showAutoFill"
        type="button"
        :disabled="translating || autoFillDisabled"
        @click="$emit('auto-fill')"
        :title="t('trilingual.autoFillTooltip')"
        :class="[
          'inline-flex items-center gap-1.5 rounded-xl font-bold transition-all border shadow-xs cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed whitespace-nowrap',
          compact ? 'px-2.5 py-1.5 text-[11px]' : 'px-3 py-1.5 text-xs',
          'bg-gradient-to-r from-amber-50 via-teal-50 to-cyan-50 hover:from-amber-100 hover:via-teal-100 hover:to-cyan-100 text-[#006071] border-teal-200/90 hover:border-[#008795]',
        ]"
      >
        <i v-if="translating" class="fas fa-circle-notch fa-spin text-[#008795] text-xs"></i>
        <span v-else class="text-xs leading-none">✨</span>
        <span>{{ translating ? t('trilingual.translating') : t('trilingual.autoFill') }}</span>
      </button>
    </div>

    <!-- Contextual Active Language Hint -->
    <div v-if="!hideHint" class="flex items-center justify-between px-1 text-[11px]">
      <span
        v-if="modelValue === 'en'"
        class="text-slate-500 font-medium flex items-center gap-1.5"
      >
        <span class="h-1.5 w-1.5 rounded-full bg-[#008795]"></span>
        {{ t('trilingual.editingHintEn') }}
      </span>
      <span
        v-else-if="modelValue === 'si'"
        class="text-emerald-700 font-medium flex items-center gap-1.5"
      >
        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
        {{ t('trilingual.editingHintSi') }}
      </span>
      <span
        v-else
        class="text-purple-700 font-medium flex items-center gap-1.5"
      >
        <span class="h-1.5 w-1.5 rounded-full bg-purple-500"></span>
        {{ t('trilingual.editingHintTa') }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from "vue-i18n";

const { t } = useI18n();

defineProps({
  modelValue: {
    type: String,
    default: "en",
  },
  translating: {
    type: Boolean,
    default: false,
  },
  hasSinhala: {
    type: Boolean,
    default: false,
  },
  hasTamil: {
    type: Boolean,
    default: false,
  },
  showAutoFill: {
    type: Boolean,
    default: true,
  },
  autoFillDisabled: {
    type: Boolean,
    default: false,
  },
  compact: {
    type: Boolean,
    default: false,
  },
  hideHint: {
    type: Boolean,
    default: false,
  },
});

defineEmits(["update:modelValue", "auto-fill"]);
</script>
