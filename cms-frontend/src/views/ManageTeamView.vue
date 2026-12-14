<template>
  <div class="p-6 lg:p-8 bg-slate-50/60 min-h-screen">
    <div class="max-w-7xl mx-auto space-y-6">

      <!-- 1. TOP HEADER & METRIC KPI STATS -->
      <div class="flex flex-col xl:flex-row xl:items-center xl:justify-between gap-6 pb-2">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-50 border border-cyan-200/80 text-cyan-800 text-xs font-bold uppercase tracking-wider mb-2">
            <span class="h-1.5 w-1.5 rounded-full bg-[#008795]"></span>
            {{ t('team.badge') }}
          </div>
          <h1 class="text-3xl lg:text-4xl font-extrabold text-slate-900 tracking-tight">
            {{ t('team.title') }}
          </h1>
          <p class="text-slate-500 mt-1 text-sm">
            {{ t('team.subtitle') }}
          </p>
        </div>

        <!-- Metric KPI Cards -->
        <div class="grid grid-cols-2 sm:grid-cols-4 gap-3.5 w-full xl:w-auto">
          <!-- Total Officials -->
          <div class="flex items-center gap-3 px-4 py-3 bg-white rounded-2xl border border-slate-200/80 shadow-sm">
            <div class="w-10 h-10 rounded-xl bg-teal-50 border border-teal-100 flex items-center justify-center text-[#008795] shrink-0">
              <i class="fas fa-users text-sm"></i>
            </div>
            <div>
              <p class="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Total Officials</p>
              <span class="text-lg font-extrabold text-slate-900">{{ teamMembers.length }}</span>
            </div>
          </div>

          <!-- Divisions -->
          <div class="flex items-center gap-3 px-4 py-3 bg-white rounded-2xl border border-slate-200/80 shadow-sm">
            <div class="w-10 h-10 rounded-xl bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-600 shrink-0">
              <i class="fas fa-sitemap text-sm"></i>
            </div>
            <div>
              <p class="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Divisions</p>
              <span class="text-lg font-extrabold text-slate-900">{{ distinctDivisionsCount }}</span>
            </div>
          </div>

          <!-- Leadership -->
          <div class="flex items-center gap-3 px-4 py-3 bg-white rounded-2xl border border-slate-200/80 shadow-sm">
            <div class="w-10 h-10 rounded-xl bg-amber-50 border border-amber-100 flex items-center justify-center text-amber-600 shrink-0">
              <i class="fas fa-user-tie text-sm"></i>
            </div>
            <div>
              <p class="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Leadership</p>
              <span class="text-lg font-extrabold text-slate-900">{{ leadershipCount }}</span>
            </div>
          </div>

          <!-- Extensions -->
          <div class="flex items-center gap-3 px-4 py-3 bg-white rounded-2xl border border-slate-200/80 shadow-sm">
            <div class="w-10 h-10 rounded-xl bg-emerald-50 border border-emerald-100 flex items-center justify-center text-emerald-600 shrink-0">
              <i class="fas fa-phone-alt text-sm"></i>
            </div>
            <div>
              <p class="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Extensions</p>
              <span class="text-lg font-extrabold text-slate-900">{{ extensionsCount }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 2. MAIN SPLIT GRID -->
      <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">

        <!-- LEFT COLUMN: ADD OFFICIAL FORM -->
        <div class="lg:col-span-5 bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm sticky top-6">
          <div class="flex items-center justify-between pb-4 border-b border-slate-100 mb-5">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-teal-50 border border-teal-100 flex items-center justify-center text-[#008795]">
                <i class="fas fa-user-plus text-sm"></i>
              </div>
              <div>
                <h2 class="text-lg font-bold text-slate-800">{{ t('team.addTitle') }}</h2>
                <p class="text-xs text-slate-400">{{ t('team.addSubtitle') }}</p>
              </div>
            </div>
          </div>

          <form @submit.prevent="handleCreate" class="space-y-4">
            <!-- Trilingual Language Tabs -->
            <TrilingualTabs
              v-model="createLang"
              :translating="isTranslatingCreate"
              :has-sinhala="Boolean(form.nameSi?.trim() || form.designationSi?.trim() || form.divisionSi?.trim() || form.roomSi?.trim())"
              :has-tamil="Boolean(form.nameTa?.trim() || form.designationTa?.trim() || form.divisionTa?.trim() || form.roomTa?.trim())"
              :auto-fill-disabled="!form.name?.trim() && !form.designation?.trim() && !form.division?.trim()"
              compact
              @auto-fill="autoFillCreateTranslations"
            />

            <!-- Full Name (Trilingual) -->
            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                <template v-if="createLang === 'en'">
                  Full Name <span class="text-rose-500">*</span>
                </template>
                <template v-else-if="createLang === 'si'">
                  Full Name (සිංහල)
                </template>
                <template v-else>
                  Full Name (தமிழ்)
                </template>
              </label>
              <div class="relative">
                <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                  <i class="fas fa-user text-xs"></i>
                </div>
                <input
                  v-if="createLang === 'en'"
                  v-model="form.name"
                  type="text"
                  required
                  placeholder="e.g. Mr. P.M.K. Hettiarachchi"
                  class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                />
                <input
                  v-else-if="createLang === 'si'"
                  v-model="form.nameSi"
                  type="text"
                  placeholder="උදා: පී.එම්.කේ. හෙට්ටිආරච්චි මහතා"
                  class="w-full pl-10 pr-4 py-2.5 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                />
                <input
                  v-else
                  v-model="form.nameTa"
                  type="text"
                  placeholder="உ.ம்: திரு. பி.எம்.கே. ஹெட்டியாரச்சி"
                  class="w-full pl-10 pr-4 py-2.5 text-xs bg-purple-50/30 border border-purple-200 rounded-xl hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                />
              </div>
            </div>

            <!-- Designation & Division (Localized inputs for SI / TA) -->
            <div v-if="createLang !== 'en'" class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  {{ createLang === 'si' ? 'Designation (සිංහල)' : 'Designation (தமிழ்)' }}
                </label>
                <input
                  v-if="createLang === 'si'"
                  v-model="form.designationSi"
                  type="text"
                  placeholder="උදා: අධ්‍යක්ෂ ජනරාල්"
                  class="w-full px-3.5 py-2.5 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                />
                <input
                  v-else
                  v-model="form.designationTa"
                  type="text"
                  placeholder="உ.ம்: பணிப்பாளர் நாயகம்"
                  class="w-full px-3.5 py-2.5 text-xs bg-purple-50/30 border border-purple-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                />
              </div>
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  {{ createLang === 'si' ? 'Division (සිංහල)' : 'Division (தமிழ்)' }}
                </label>
                <input
                  v-if="createLang === 'si'"
                  v-model="form.divisionSi"
                  type="text"
                  placeholder="උදා: මූල්‍ය විසඳුම් අංශය"
                  class="w-full px-3.5 py-2.5 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                />
                <input
                  v-else
                  v-model="form.divisionTa"
                  type="text"
                  placeholder="உ.ம்: நிதித் தீர்வுப் பிரிவு"
                  class="w-full px-3.5 py-2.5 text-xs bg-purple-50/30 border border-purple-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                />
              </div>
            </div>

            <!-- Designation & Division (Side-by-Side 2 Columns - English) -->
            <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <!-- Designation Dropdown -->
              <div class="relative" ref="designationDropdownRef">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Designation / Role Title <span class="text-rose-500">*</span>
                </label>
                <!-- Trigger Button -->
                <button
                  type="button"
                  @click="toggleDesignationDropdown"
                  class="w-full flex items-center justify-between rounded-xl border border-slate-200 px-3.5 py-2.5 bg-slate-50 hover:bg-white text-xs hover:border-[#008795] focus:outline-none focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] transition text-left cursor-pointer shadow-xs"
                  :class="{ 'border-[#008795] ring-2 ring-[#008795]/20 bg-white': isDesignationDropdownOpen }"
                >
                  <div class="flex items-center gap-2.5 truncate">
                    <i class="fas fa-id-badge text-xs text-[#008795]"></i>
                    <span
                      class="text-xs truncate"
                      :class="form.designation ? 'font-semibold text-slate-800' : 'text-slate-400 font-medium'"
                    >
                      {{ form.designation || 'Select Designation' }}
                    </span>
                  </div>
                  <svg
                    class="w-4 h-4 text-slate-400 transition-transform duration-200 shrink-0 ml-2"
                    :class="{ 'rotate-180 text-[#008795]': isDesignationDropdownOpen }"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                  </svg>
                </button>

                <!-- Floating Dropdown Popover -->
                <div
                  v-if="isDesignationDropdownOpen"
                  class="absolute left-0 right-0 top-full mt-1.5 bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-50 max-h-64 overflow-y-auto custom-scrollbar animate-in fade-in zoom-in-95 duration-150"
                >
                  <div class="px-1.5 space-y-0.5">
                    <div
                      v-for="role in designationOptions"
                      :key="role"
                      @click="selectDesignation(role)"
                      class="flex items-center justify-between px-4 py-2.5 text-sm rounded-xl transition-colors cursor-pointer"
                      :class="form.designation === role
                        ? 'bg-teal-50 text-teal-700 font-semibold'
                        : 'text-slate-700 hover:bg-teal-50/70 hover:text-teal-700 font-medium'"
                    >
                      <div class="flex items-center gap-2.5 truncate">
                        <span
                          v-if="form.designation === role"
                          class="w-1.5 h-1.5 rounded-full bg-[#008795] shrink-0"
                        ></span>
                        <span class="truncate">{{ role }}</span>
                      </div>
                      <svg
                        v-if="form.designation === role"
                        class="w-4 h-4 text-[#008795] shrink-0 ml-2"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                      >
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                      </svg>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Division Dropdown -->
              <div class="relative" ref="divisionDropdownRef">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Division <span class="text-rose-500">*</span>
                </label>
                <!-- Trigger Button -->
                <button
                  type="button"
                  @click="toggleDivisionDropdown"
                  class="w-full flex items-center justify-between rounded-xl border border-slate-200 px-3.5 py-2.5 bg-slate-50 hover:bg-white text-xs hover:border-[#008795] focus:outline-none focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] transition text-left cursor-pointer shadow-xs"
                  :class="{ 'border-[#008795] ring-2 ring-[#008795]/20 bg-white': isDivisionDropdownOpen }"
                >
                  <div class="flex items-center gap-2.5 truncate">
                    <i class="fas fa-sitemap text-xs text-[#008795]"></i>
                    <span
                      class="text-xs truncate"
                      :class="form.division ? 'font-semibold text-slate-800' : 'text-slate-400 font-medium'"
                    >
                      {{ form.division || 'Select Division' }}
                    </span>
                  </div>
                  <svg
                    class="w-4 h-4 text-slate-400 transition-transform duration-200 shrink-0 ml-2"
                    :class="{ 'rotate-180 text-[#008795]': isDivisionDropdownOpen }"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                  </svg>
                </button>

                <!-- Floating Dropdown Popover -->
                <div
                  v-if="isDivisionDropdownOpen"
                  class="absolute left-0 right-0 top-full mt-1.5 bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-50 max-h-64 overflow-y-auto custom-scrollbar animate-in fade-in zoom-in-95 duration-150"
                >
                  <div class="px-1.5 space-y-0.5">
                    <div
                      v-for="div in divisionOptions"
                      :key="div"
                      @click="selectDivision(div)"
                      class="flex items-center justify-between px-4 py-2.5 text-sm rounded-xl transition-colors cursor-pointer"
                      :class="form.division === div
                        ? 'bg-teal-50 text-teal-700 font-semibold'
                        : 'text-slate-700 hover:bg-teal-50/70 hover:text-teal-700 font-medium'"
                    >
                      <div class="flex items-center gap-2.5 truncate">
                        <span
                          v-if="form.division === div"
                          class="w-1.5 h-1.5 rounded-full bg-[#008795] shrink-0"
                        ></span>
                        <span class="truncate">{{ div }}</span>
                      </div>
                      <svg
                        v-if="form.division === div"
                        class="w-4 h-4 text-[#008795] shrink-0 ml-2"
                        fill="none"
                        stroke="currentColor"
                        viewBox="0 0 24 24"
                      >
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                      </svg>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Responsibility Subject & Display Order (2 Columns) -->
            <div class="grid grid-cols-1 sm:grid-cols-3 gap-3.5">
              <div class="sm:col-span-2">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  <template v-if="createLang === 'en'">Responsibility Subject</template>
                  <template v-else-if="createLang === 'si'">Responsibility Subject (සිංහල)</template>
                  <template v-else>Responsibility Subject (தமிழ்)</template>
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-briefcase text-xs"></i>
                  </div>
                  <input
                    v-if="createLang === 'en'"
                    v-model="form.room"
                    type="text"
                    placeholder="e.g. Agricultural Credit & Refinance Schemes"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else-if="createLang === 'si'"
                    v-model="form.roomSi"
                    type="text"
                    placeholder="උදා: කෘෂිකාර්මික ණය සහ ප්‍රතිමූල්‍යකරණ යෝජනා ක්‍රම"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else
                    v-model="form.roomTa"
                    type="text"
                    placeholder="உ.ம்: விவசாயக் கடன் மற்றும் மீள்நிதித் திட்டங்கள்"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-purple-50/30 border border-purple-200 rounded-xl hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Display Order
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-sort-numeric-down text-xs"></i>
                  </div>
                  <input
                    v-model.number="form.displayOrder"
                    @input="isDisplayOrderManuallyOverridden = true"
                    type="number"
                    min="1"
                    placeholder="1"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>
            </div>

            <!-- Contact Numbers (Office & Intercom Ext) -->
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Office Phone
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-phone text-xs"></i>
                  </div>
                  <input
                    v-model="form.officePhone"
                    type="text"
                    placeholder="+94 11 248 4511"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Extension (Intercom)
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-phone-volume text-xs"></i>
                  </div>
                  <input
                    v-model="form.extension"
                    type="text"
                    placeholder="1400"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>
            </div>

            <!-- Mobile Phone & Fax Number (Clean 2-Column Side-by-Side Grid) -->
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Mobile Phone
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-mobile-alt text-xs"></i>
                  </div>
                  <input
                    v-model="form.mobilePhone"
                    type="text"
                    placeholder="+94 71 845 2100"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <div>
                <div class="flex items-center justify-between mb-1.5">
                  <label class="block text-xs font-bold uppercase tracking-wider" :class="isDgSelectedInAddForm ? 'text-slate-700' : 'text-slate-400'">
                    Fax Number
                  </label>
                  <span v-if="!isDgSelectedInAddForm" class="text-[10px] font-semibold text-slate-400 bg-slate-100 px-1.5 py-0.5 rounded">DG Only</span>
                </div>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none" :class="isDgSelectedInAddForm ? 'text-slate-400' : 'text-slate-300'">
                    <i class="fas fa-fax text-xs"></i>
                  </div>
                  <input
                    v-model="form.fax"
                    type="text"
                    :disabled="!isDgSelectedInAddForm"
                    :placeholder="isDgSelectedInAddForm ? '+94 11 248 4512' : 'Applies to Director General only'"
                    class="w-full pl-10 pr-4 py-2.5 text-xs rounded-xl outline-none transition font-medium border"
                    :class="isDgSelectedInAddForm ? 'bg-slate-50 border-slate-200 hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] text-slate-800' : 'bg-slate-100 border-slate-200 text-slate-400 cursor-not-allowed select-none opacity-75'"
                  />
                </div>
              </div>
            </div>

            <!-- Emails (Primary & Secondary) -->
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Primary Email
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-envelope text-xs"></i>
                  </div>
                  <input
                    v-model="form.primaryEmail"
                    type="email"
                    placeholder="dgdf@dfd.treasury.gov.lk"
                    class="w-full pl-10 pr-4 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <div>
                <div class="flex items-center justify-between mb-1.5">
                  <label class="block text-xs font-bold uppercase tracking-wider" :class="isDgSelectedInAddForm ? 'text-slate-700' : 'text-slate-400'">
                    Secondary / Alt Email
                  </label>
                  <span v-if="!isDgSelectedInAddForm" class="text-[10px] font-semibold text-slate-400 bg-slate-100 px-1.5 py-0.5 rounded">DG Only</span>
                </div>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none" :class="isDgSelectedInAddForm ? 'text-slate-400' : 'text-slate-300'">
                    <i class="fas fa-at text-xs"></i>
                  </div>
                  <input
                    v-model="form.secondaryEmail"
                    type="email"
                    :disabled="!isDgSelectedInAddForm"
                    :placeholder="isDgSelectedInAddForm ? 'hettiarachchi.pmk@treasury.gov.lk' : 'Applies to Director General only'"
                    class="w-full pl-10 pr-4 py-2.5 text-xs rounded-xl outline-none transition font-medium border"
                    :class="isDgSelectedInAddForm ? 'bg-slate-50 border-slate-200 hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] text-slate-800' : 'bg-slate-100 border-slate-200 text-slate-400 cursor-not-allowed select-none opacity-75'"
                  />
                </div>
              </div>
            </div>

            <!-- Description / Mandate (Trilingual) -->
            <div>
              <div class="flex items-center justify-between mb-1.5">
                <label class="block text-xs font-bold uppercase tracking-wider" :class="isDgSelectedInAddForm ? 'text-slate-700' : 'text-slate-400'">
                  <template v-if="createLang === 'en'">Role Description / Mandate</template>
                  <template v-else-if="createLang === 'si'">Role Description / Mandate (සිංහල)</template>
                  <template v-else>Role Description / Mandate (தமிழ்)</template>
                </label>
                <span v-if="!isDgSelectedInAddForm" class="text-[10px] font-semibold text-slate-400 bg-slate-100 px-1.5 py-0.5 rounded">DG Only</span>
              </div>
              <textarea
                v-if="createLang === 'en'"
                v-model="form.description"
                rows="2"
                :disabled="!isDgSelectedInAddForm"
                :placeholder="isDgSelectedInAddForm ? 'Brief summary of official responsibilities or executive mandate...' : 'Applies to Director General only'"
                class="w-full p-3 text-xs rounded-xl outline-none transition font-medium resize-none border"
                :class="isDgSelectedInAddForm ? 'bg-slate-50 border-slate-200 hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] text-slate-800' : 'bg-slate-100 border-slate-200 text-slate-400 cursor-not-allowed select-none opacity-75'"
              ></textarea>
              <textarea
                v-else-if="createLang === 'si'"
                v-model="form.descriptionSi"
                rows="2"
                :disabled="!isDgSelectedInAddForm"
                :placeholder="isDgSelectedInAddForm ? 'නිල වගකීම් හෝ විධායක බලතල පිළිබඳ කෙටි සාරාංශය...' : 'අධ්‍යක්ෂ ජනරාල් සඳහා පමණි'"
                class="w-full p-3 text-xs rounded-xl outline-none transition font-medium resize-none border"
                :class="isDgSelectedInAddForm ? 'bg-emerald-50/30 border-emerald-200 hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 text-slate-800' : 'bg-slate-100 border-slate-200 text-slate-400 cursor-not-allowed select-none opacity-75'"
              ></textarea>
              <textarea
                v-else
                v-model="form.descriptionTa"
                rows="2"
                :disabled="!isDgSelectedInAddForm"
                :placeholder="isDgSelectedInAddForm ? 'அதிகாரப்பூர்வ பொறுப்புகள் அல்லது நிறைவேற்றுப் பணி பற்றிய சுருக்கம்...' : 'பணிப்பாளர் நாயகத்திற்கு மட்டுமே'"
                class="w-full p-3 text-xs rounded-xl outline-none transition font-medium resize-none border"
                :class="isDgSelectedInAddForm ? 'bg-purple-50/30 border-purple-200 hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 text-slate-800' : 'bg-slate-100 border-slate-200 text-slate-400 cursor-not-allowed select-none opacity-75'"
              ></textarea>
            </div>

            <!-- Submit Button -->
            <button
              type="submit"
              :disabled="isSubmitting"
              class="w-full py-3 px-4 bg-gradient-to-r from-[#008795] to-[#003842] hover:opacity-95 text-white font-bold text-xs uppercase tracking-wider rounded-xl shadow-md transition disabled:opacity-50 flex items-center justify-center gap-2 cursor-pointer"
            >
              <svg v-if="isSubmitting" class="animate-spin h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path>
              </svg>
              <span>{{ isSubmitting ? t('team.savingBtn') : t('team.saveBtn') }}</span>
            </button>
          </form>
        </div>

        <!-- RIGHT COLUMN: OFFICIALS DIRECTORY LIST -->
        <div class="lg:col-span-7 bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-5">
          <!-- Search & Filter Bar -->
          <div class="space-y-3.5">
            <div class="flex items-center justify-between">
              <div>
                <h2 class="text-lg font-bold text-slate-800">Department Officials</h2>
                <p class="text-xs text-slate-400">Search and manage officials across all DFD divisions</p>
              </div>
              <span class="text-xs font-semibold px-2.5 py-1 rounded-full bg-slate-100 text-slate-600">
                {{ filteredOfficials.length }} of {{ teamMembers.length }}
              </span>
            </div>

            <!-- Smart Search Input -->
            <div class="relative">
              <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                <i class="fas fa-search text-xs"></i>
              </div>
              <input
                v-model="searchQuery"
                type="text"
                placeholder="Search by name, designation, division, subject, extension, or email..."
                class="w-full pl-10 pr-9 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800"
              />
              <button
                v-if="searchQuery"
                @click="searchQuery = ''"
                type="button"
                class="absolute inset-y-0 right-0 pr-3 flex items-center text-slate-400 hover:text-slate-600 cursor-pointer"
              >
                <i class="fas fa-times text-xs"></i>
              </button>
            </div>

            <!-- Quick Division Filter Pills -->
            <div class="flex flex-wrap items-center gap-1.5 pt-1">
              <button
                type="button"
                @click="selectedDivisionFilter = 'ALL'"
                :class="[
                  'px-3 py-1.5 rounded-xl text-[11px] font-bold transition-all cursor-pointer',
                  selectedDivisionFilter === 'ALL'
                    ? 'bg-[#008795] text-white shadow-xs'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                ]"
              >
                All Divisions
              </button>
              <button
                v-for="div in divisionOptions"
                :key="div"
                type="button"
                @click="selectedDivisionFilter = div"
                :class="[
                  'px-3 py-1.5 rounded-xl text-[11px] font-bold transition-all cursor-pointer',
                  selectedDivisionFilter === div
                    ? 'bg-[#008795] text-white shadow-xs'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                ]"
              >
                {{ div }}
              </button>
            </div>
          </div>

          <!-- Loading State -->
          <div v-if="loading" class="py-16 text-center">
            <div class="w-10 h-10 border-3 border-teal-500 border-t-transparent rounded-full animate-spin mx-auto mb-3"></div>
            <p class="text-xs font-semibold text-slate-500">Loading department officials...</p>
          </div>

          <!-- Empty State -->
          <div v-else-if="filteredOfficials.length === 0" class="py-16 text-center bg-slate-50/50 rounded-2xl border border-dashed border-slate-200">
            <div class="w-12 h-12 mx-auto rounded-2xl bg-slate-100 flex items-center justify-center text-slate-400 mb-3">
              <i class="fas fa-user-slash text-base"></i>
            </div>
            <h3 class="text-sm font-bold text-slate-700">No Officials Found</h3>
            <p class="text-xs text-slate-400 mt-1 max-w-xs mx-auto">
              No official matches your search query or filter. Adjust your filter or add a new official.
            </p>
          </div>

          <!-- Officials Cards Scroll Container -->
          <div v-else class="max-h-[calc(100vh-320px)] overflow-y-auto pr-1.5 space-y-3.5 custom-scrollbar">
            <div
              v-for="member in filteredOfficials"
              :key="member.id"
              class="p-4 rounded-2xl border border-slate-200/90 hover:border-[#008795]/50 bg-white hover:shadow-md transition-all group"
            >
              <div class="flex items-start justify-between gap-3">
                <div class="space-y-1.5 min-w-0 flex-1">
                  <!-- Badges: Division & Order (Hierarchy Pill Badges Removed) -->
                  <div class="flex flex-wrap items-center gap-1.5">
                    <span class="px-2.5 py-0.5 rounded-md text-[10px] font-bold bg-teal-50 text-teal-800 border border-teal-200/80">
                      {{ member.division }}
                    </span>
                    <span v-if="member.displayOrder" class="px-1.5 py-0.5 rounded-md text-[10px] font-mono text-slate-400 bg-slate-50 border border-slate-100">
                      #{{ member.displayOrder }}
                    </span>
                  </div>

                  <!-- Name & Designation -->
                  <h3 class="text-sm font-bold text-slate-900 group-hover:text-[#008795] transition-colors truncate flex items-center gap-1.5">
                    <span class="truncate">{{ member.name }}</span>
                    <span v-if="member.nameSi || member.designationSi" class="px-1.5 py-0.5 rounded text-[9px] font-extrabold bg-emerald-50 text-emerald-700 border border-emerald-200 shrink-0" :title="member.nameSi || member.designationSi">සිං</span>
                    <span v-if="member.nameTa || member.designationTa" class="px-1.5 py-0.5 rounded text-[9px] font-extrabold bg-purple-50 text-purple-700 border border-purple-200 shrink-0" :title="member.nameTa || member.designationTa">தமி</span>
                  </h3>
                  <p class="text-xs text-slate-600 font-medium">
                    {{ member.designation }}
                  </p>

                  <!-- Location & Contacts Tags (Residence Phone Removed) -->
                  <div class="flex flex-wrap items-center gap-2 pt-1 text-[11px] text-slate-500">
                    <span v-if="member.room" class="inline-flex items-center gap-1.5 bg-slate-50 px-2 py-0.5 rounded-md border border-slate-100 max-w-full">
                      <i class="fas fa-briefcase text-teal-600 text-[10px] shrink-0"></i>
                      <span class="truncate">{{ member.room }}</span>
                    </span>

                    <span v-if="member.extension" class="inline-flex items-center gap-1 bg-cyan-50 text-cyan-800 px-2 py-0.5 rounded-md border border-cyan-100 font-semibold">
                      <i class="fas fa-phone-volume text-[10px]"></i>
                      <span>Ext: {{ member.extension }}</span>
                    </span>

                    <span v-if="member.officePhone" class="inline-flex items-center gap-1 bg-slate-50 px-2 py-0.5 rounded-md border border-slate-100">
                      <i class="fas fa-phone text-slate-400 text-[10px]"></i>
                      <span>{{ member.officePhone }}</span>
                    </span>

                    <span v-if="member.mobilePhone" class="inline-flex items-center gap-1 bg-slate-50 px-2 py-0.5 rounded-md border border-slate-100">
                      <i class="fas fa-mobile-alt text-slate-400 text-[10px]"></i>
                      <span>{{ member.mobilePhone }}</span>
                    </span>

                    <span v-if="member.fax" class="inline-flex items-center gap-1 bg-slate-50 px-2 py-0.5 rounded-md border border-slate-100">
                      <i class="fas fa-fax text-slate-400 text-[10px]"></i>
                      <span>Fax: {{ member.fax }}</span>
                    </span>

                    <span v-if="member.primaryEmail" class="inline-flex items-center gap-1 bg-slate-50 px-2 py-0.5 rounded-md border border-slate-100 truncate max-w-xs">
                      <i class="fas fa-envelope text-slate-400 text-[10px]"></i>
                      <span class="truncate">{{ member.primaryEmail }}</span>
                    </span>
                  </div>
                </div>

                <!-- Action Buttons: Edit & Delete -->
                <div class="flex items-center gap-1.5 shrink-0 pt-0.5">
                  <button
                    type="button"
                    @click="openEditModal(member)"
                    class="p-2 rounded-xl text-slate-400 hover:text-[#008795] hover:bg-teal-50 transition cursor-pointer"
                    title="Edit Official"
                  >
                    <i class="fas fa-edit text-xs"></i>
                  </button>
                  <button
                    v-if="authStore.canDelete"
                    type="button"
                    @click="openDeleteModal(member)"
                    class="p-2 rounded-xl text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition cursor-pointer"
                    title="Delete Official"
                  >
                    <i class="fas fa-trash-alt text-xs"></i>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>

      <!-- 3. EDIT OFFICIAL MODAL (Compact, Viewport-Fitted, High z-index, Pinned Header & Footer) -->
      <Teleport to="body">
        <div
          v-if="isEditModalOpen"
          @click.self="closeEditModal(false)"
          class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
        >
          <div class="relative w-full max-w-2xl max-h-[88vh] flex flex-col rounded-3xl bg-white shadow-2xl border border-slate-100 transform transition-all animate-in fade-in zoom-in-95 duration-150 overflow-hidden">
          
          <!-- Fixed Modal Header -->
          <div class="flex items-center justify-between px-6 py-4 border-b border-slate-100 flex-shrink-0 bg-white">
            <div class="flex items-center gap-3">
              <div class="w-9 h-9 rounded-xl bg-teal-50 border border-teal-100 flex items-center justify-center text-[#008795]">
                <i class="fas fa-user-edit text-xs"></i>
              </div>
              <div>
                <h3 class="text-base font-bold text-slate-800">{{ t('team.editTitle') }}</h3>
                <p class="text-[11px] text-slate-400">{{ t('team.editSubtitle') }}</p>
              </div>
            </div>
            <button
              type="button"
              :disabled="isUpdating"
              @click="closeEditModal(false)"
              class="p-1.5 text-slate-400 hover:text-slate-600 rounded-xl hover:bg-slate-100 transition disabled:opacity-50 cursor-pointer"
            >
              <i class="fas fa-times text-sm"></i>
            </button>
          </div>

          <!-- Scrollable Form Body -->
          <div class="p-5 sm:p-6 overflow-y-auto space-y-3.5 flex-1 custom-scrollbar">
            <form id="editOfficialForm" @submit.prevent="handleUpdate" class="space-y-3.5">
              <!-- Trilingual Language Tabs (Edit Modal) -->
              <TrilingualTabs
                v-model="editLang"
                :translating="isTranslatingEdit"
                :has-sinhala="Boolean(editForm.nameSi?.trim() || editForm.designationSi?.trim() || editForm.divisionSi?.trim() || editForm.roomSi?.trim())"
                :has-tamil="Boolean(editForm.nameTa?.trim() || editForm.designationTa?.trim() || editForm.divisionTa?.trim() || editForm.roomTa?.trim())"
                :auto-fill-disabled="!editForm.name?.trim() && !editForm.designation?.trim() && !editForm.division?.trim()"
                compact
                @auto-fill="autoFillEditTranslations"
              />

              <!-- Full Name (Trilingual) -->
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  <template v-if="editLang === 'en'">
                    Full Name <span class="text-rose-500">*</span>
                  </template>
                  <template v-else-if="editLang === 'si'">
                    Full Name (සිංහල)
                  </template>
                  <template v-else>
                    Full Name (தமிழ்)
                  </template>
                </label>
                <div class="relative">
                  <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                    <i class="fas fa-user text-xs"></i>
                  </div>
                  <input
                    v-if="editLang === 'en'"
                    v-model="editForm.name"
                    type="text"
                    required
                    class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else-if="editLang === 'si'"
                    v-model="editForm.nameSi"
                    type="text"
                    placeholder="සිංහල සම්පූර්ණ නම..."
                    class="w-full pl-10 pr-4 py-2 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else
                    v-model="editForm.nameTa"
                    type="text"
                    placeholder="தமிழ் முழுப் பெயர்..."
                    class="w-full pl-10 pr-4 py-2 text-xs bg-purple-50/30 border border-purple-200 rounded-xl hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <!-- Designation & Division (Localized inputs for SI / TA) -->
              <div v-if="editLang !== 'en'" class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    {{ editLang === 'si' ? 'Designation (සිංහල)' : 'Designation (தமிழ்)' }}
                  </label>
                  <input
                    v-if="editLang === 'si'"
                    v-model="editForm.designationSi"
                    type="text"
                    placeholder="උදා: අධ්‍යක්ෂ ජනරාල්"
                    class="w-full px-3.5 py-2 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else
                    v-model="editForm.designationTa"
                    type="text"
                    placeholder="உ.ம்: பணிப்பாளர் நாயகம்"
                    class="w-full px-3.5 py-2 text-xs bg-purple-50/30 border border-purple-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                  />
                </div>
                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    {{ editLang === 'si' ? 'Division (සිංහල)' : 'Division (தமிழ்)' }}
                  </label>
                  <input
                    v-if="editLang === 'si'"
                    v-model="editForm.divisionSi"
                    type="text"
                    placeholder="උදා: මූල්‍ය විසඳුම් අංශය"
                    class="w-full px-3.5 py-2 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                  />
                  <input
                    v-else
                    v-model="editForm.divisionTa"
                    type="text"
                    placeholder="உ.ம்: நிதித் தீர்வுப் பிரிவு"
                    class="w-full px-3.5 py-2 text-xs bg-purple-50/30 border border-purple-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                  />
                </div>
              </div>

              <!-- Designation & Division (Side-by-Side 2 Columns - English) -->
              <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <!-- Edit Designation Dropdown -->
                <div class="relative" ref="editDesignationDropdownRef">
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Designation / Role Title <span class="text-rose-500">*</span>
                  </label>
                  <button
                    type="button"
                    @click="toggleEditDesignationDropdown"
                    class="w-full flex items-center justify-between rounded-xl border border-slate-200 px-3.5 py-2 bg-slate-50 hover:bg-white text-xs hover:border-[#008795] focus:outline-none focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] transition text-left cursor-pointer shadow-xs"
                    :class="{ 'border-[#008795] ring-2 ring-[#008795]/20 bg-white': isEditDesignationDropdownOpen }"
                  >
                    <div class="flex items-center gap-2.5 truncate">
                      <i class="fas fa-id-badge text-xs text-[#008795]"></i>
                      <span
                        class="text-xs truncate"
                        :class="editForm.designation ? 'font-semibold text-slate-800' : 'text-slate-400 font-medium'"
                      >
                        {{ editForm.designation || 'Select Designation' }}
                      </span>
                    </div>
                    <svg
                      class="w-4 h-4 text-slate-400 transition-transform duration-200 shrink-0 ml-2"
                      :class="{ 'rotate-180 text-[#008795]': isEditDesignationDropdownOpen }"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                    </svg>
                  </button>

                  <!-- Popover Card -->
                  <div
                    v-if="isEditDesignationDropdownOpen"
                    class="absolute left-0 right-0 top-full mt-1.5 bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-50 max-h-64 overflow-y-auto custom-scrollbar animate-in fade-in zoom-in-95 duration-150"
                  >
                    <div class="px-1.5 space-y-0.5">
                      <div
                        v-for="role in editDesignationOptions"
                        :key="role"
                        @click="selectEditDesignation(role)"
                        class="flex items-center justify-between px-4 py-2.5 text-sm rounded-xl transition-colors cursor-pointer"
                        :class="editForm.designation === role
                          ? 'bg-teal-50 text-teal-700 font-semibold'
                          : 'text-slate-700 hover:bg-teal-50/70 hover:text-teal-700 font-medium'"
                      >
                        <div class="flex items-center gap-2.5 truncate">
                          <span
                            v-if="editForm.designation === role"
                            class="w-1.5 h-1.5 rounded-full bg-[#008795] shrink-0"
                          ></span>
                          <span class="truncate">{{ role }}</span>
                        </div>
                        <svg
                          v-if="editForm.designation === role"
                          class="w-4 h-4 text-[#008795] shrink-0 ml-2"
                          fill="none"
                          stroke="currentColor"
                          viewBox="0 0 24 24"
                        >
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                        </svg>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Edit Division Dropdown -->
                <div class="relative" ref="editDivisionDropdownRef">
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Division <span class="text-rose-500">*</span>
                  </label>
                  <button
                    type="button"
                    @click="toggleEditDivisionDropdown"
                    class="w-full flex items-center justify-between rounded-xl border border-slate-200 px-3.5 py-2 bg-slate-50 hover:bg-white text-xs hover:border-[#008795] focus:outline-none focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] transition text-left cursor-pointer shadow-xs"
                    :class="{ 'border-[#008795] ring-2 ring-[#008795]/20 bg-white': isEditDivisionDropdownOpen }"
                  >
                    <div class="flex items-center gap-2.5 truncate">
                      <i class="fas fa-sitemap text-xs text-[#008795]"></i>
                      <span
                        class="text-xs truncate"
                        :class="editForm.division ? 'font-semibold text-slate-800' : 'text-slate-400 font-medium'"
                      >
                        {{ editForm.division || 'Select Division' }}
                      </span>
                    </div>
                    <svg
                      class="w-4 h-4 text-slate-400 transition-transform duration-200 shrink-0 ml-2"
                      :class="{ 'rotate-180 text-[#008795]': isEditDivisionDropdownOpen }"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                    </svg>
                  </button>

                  <!-- Popover Card -->
                  <div
                    v-if="isEditDivisionDropdownOpen"
                    class="absolute left-0 right-0 top-full mt-1.5 bg-white rounded-2xl shadow-xl border border-slate-100 py-2 z-50 max-h-64 overflow-y-auto custom-scrollbar animate-in fade-in zoom-in-95 duration-150"
                  >
                    <div class="px-1.5 space-y-0.5">
                      <div
                        v-for="div in divisionOptions"
                        :key="div"
                        @click="selectEditDivision(div)"
                        class="flex items-center justify-between px-4 py-2.5 text-sm rounded-xl transition-colors cursor-pointer"
                        :class="editForm.division === div
                          ? 'bg-teal-50 text-teal-700 font-semibold'
                          : 'text-slate-700 hover:bg-teal-50/70 hover:text-teal-700 font-medium'"
                      >
                        <div class="flex items-center gap-2.5 truncate">
                          <span
                            v-if="editForm.division === div"
                            class="w-1.5 h-1.5 rounded-full bg-[#008795] shrink-0"
                          ></span>
                          <span class="truncate">{{ div }}</span>
                        </div>
                        <svg
                          v-if="editForm.division === div"
                          class="w-4 h-4 text-[#008795] shrink-0 ml-2"
                          fill="none"
                          stroke="currentColor"
                          viewBox="0 0 24 24"
                        >
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                        </svg>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Responsibility Subject & Display Order (2 Columns) -->
              <div class="grid grid-cols-1 sm:grid-cols-3 gap-3.5">
                <div class="sm:col-span-2">
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Responsibility Subject
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-briefcase text-xs"></i>
                    </div>
                    <input
                      v-if="editLang === 'en'"
                      v-model="editForm.room"
                      type="text"
                      placeholder="e.g. Agricultural Credit & Refinance Schemes"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                    <input
                      v-else-if="editLang === 'si'"
                      v-model="editForm.roomSi"
                      type="text"
                      placeholder="වගකීම් විෂය (සිංහල)..."
                      class="w-full pl-10 pr-4 py-2 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium"
                    />
                    <input
                      v-else
                      v-model="editForm.roomTa"
                      type="text"
                      placeholder="பொறுப்பு விடயம் (தமிழ்)..."
                      class="w-full pl-10 pr-4 py-2 text-xs bg-purple-50/30 border border-purple-200 rounded-xl hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>

                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Display Order
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-sort-numeric-down text-xs"></i>
                    </div>
                    <input
                      v-model.number="editForm.displayOrder"
                      type="number"
                      min="1"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>
              </div>

              <!-- Contact Numbers (Office & Intercom Ext) -->
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Office Phone
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-phone text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.officePhone"
                      type="text"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>

                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Extension (Intercom)
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-phone-volume text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.extension"
                      type="text"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>
              </div>

              <!-- Mobile Phone & Fax Number (Fax applies exclusively to Director General) -->
              <div :class="isDgSelectedInEditForm ? 'grid grid-cols-1 sm:grid-cols-2 gap-3.5' : ''">
                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Mobile Phone
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-mobile-alt text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.mobilePhone"
                      type="text"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>

                <div v-if="isDgSelectedInEditForm">
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Fax Number
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-fax text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.fax"
                      type="text"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>
              </div>

              <!-- Primary & Secondary Emails (Secondary Email applies exclusively to Director General) -->
              <div :class="isDgSelectedInEditForm ? 'grid grid-cols-1 sm:grid-cols-2 gap-3.5' : ''">
                <div>
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Primary Email
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-envelope text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.primaryEmail"
                      type="email"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>

                <div v-if="isDgSelectedInEditForm">
                  <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Secondary / Alt Email
                  </label>
                  <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                      <i class="fas fa-at text-xs"></i>
                    </div>
                    <input
                      v-model="editForm.secondaryEmail"
                      type="email"
                      class="w-full pl-10 pr-4 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium"
                    />
                  </div>
                </div>
              </div>

              <!-- Description / Mandate (Applies exclusively to Director General) -->
              <div v-if="isDgSelectedInEditForm">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  <template v-if="editLang === 'en'">Role Description / Mandate</template>
                  <template v-else-if="editLang === 'si'">Role Description / Mandate (සිංහල)</template>
                  <template v-else>Role Description / Mandate (தமிழ்)</template>
                </label>
                <textarea
                  v-if="editLang === 'en'"
                  v-model="editForm.description"
                  rows="2"
                  class="w-full p-2.5 text-xs bg-slate-50 border border-slate-200 rounded-xl hover:border-[#008795] focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition text-slate-800 font-medium resize-none"
                ></textarea>
                <textarea
                  v-else-if="editLang === 'si'"
                  v-model="editForm.descriptionSi"
                  rows="2"
                  placeholder="විධායක බලතල විස්තරය (සිංහල)..."
                  class="w-full p-2.5 text-xs bg-emerald-50/30 border border-emerald-200 rounded-xl hover:border-emerald-500 focus:bg-white focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-500 outline-none transition text-slate-800 font-medium resize-none"
                ></textarea>
                <textarea
                  v-else
                  v-model="editForm.descriptionTa"
                  rows="2"
                  placeholder="நிறைவேற்றுப் பணி விளக்கம் (தமிழ்)..."
                  class="w-full p-2.5 text-xs bg-purple-50/30 border border-purple-200 rounded-xl hover:border-purple-500 focus:bg-white focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500 outline-none transition text-slate-800 font-medium resize-none"
                ></textarea>
              </div>
            </form>
          </div>

          <!-- Fixed Modal Footer (Always Visible at Viewport Bottom) -->
          <div class="px-6 py-3.5 bg-slate-50 border-t border-slate-100 flex items-center justify-end gap-3 flex-shrink-0">
            <button
              type="button"
              :disabled="isUpdating"
              @click="closeEditModal(false)"
              class="px-4 py-2 rounded-xl border border-slate-200 text-xs font-bold text-slate-600 hover:bg-slate-100 transition disabled:opacity-50 cursor-pointer"
            >
              {{ t('common.cancel') }}
            </button>
            <button
              type="submit"
              form="editOfficialForm"
              :disabled="isUpdating"
              class="px-5 py-2 bg-gradient-to-r from-[#008795] to-[#003842] hover:opacity-95 text-white text-xs font-bold uppercase tracking-wider rounded-xl shadow-md transition disabled:opacity-50 flex items-center gap-2 cursor-pointer"
            >
              <svg v-if="isUpdating" class="animate-spin h-3.5 w-3.5 text-white" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path>
              </svg>
              <span>{{ isUpdating ? t('common.savingChanges') : t('common.saveChanges') }}</span>
            </button>
          </div>
        </div>
      </div>
      </Teleport>

      <!-- 4. UNIFIED DELETE CONFIRMATION MODAL -->
      <ConfirmDeleteModal
        :show="showDeleteModal"
        title="Delete Official?"
        message="Are you sure you want to remove this official from the department directory?"
        :item-name="itemToDelete?.name || ''"
        :item-meta="itemToDelete ? `${itemToDelete.designation}${itemToDelete.division ? ' • ' + itemToDelete.division : ''}` : ''"
        :is-deleting="isDeleting"
        @cancel="closeDeleteModal"
        @confirm="confirmDelete"
      />

    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue';
import { useI18n } from 'vue-i18n';
import axios from '../axiosInstance';
import { useAuthStore } from '../Stores/authStore';
import { useToastStore } from '../Stores/toastStore';
import ConfirmDeleteModal from '../components/ConfirmDeleteModal.vue';
import TrilingualTabs from '../components/TrilingualTabs.vue';
import { translateFieldsBatch, lookupGlossaryTerm } from '../Services/translateService';

const { t } = useI18n();
const authStore = useAuthStore();
const toast = useToastStore();

// Trilingual Tab States
const createLang = ref('en');
const isTranslatingCreate = ref(false);
const editLang = ref('en');
const isTranslatingEdit = ref(false);

// State
const teamMembers = ref([]);
const loading = ref(false);
const isSubmitting = ref(false);
const isUpdating = ref(false);
const isDeleting = ref(false);

const searchQuery = ref('');
const selectedDivisionFilter = ref('ALL');

const successMessage = ref('');
const showSuccessAlert = ref(false);
let successTimeout = null;

const errorMessage = ref('');
const editErrorMessage = ref('');

const showDeleteModal = ref(false);
const itemToDelete = ref(null);

const isEditModalOpen = ref(false);
const isEditing = computed(() => isEditModalOpen.value);

const originalEditDivision = ref('');
const originalEditDisplayOrder = ref(null);
const isDisplayOrderManuallyOverridden = ref(false);

// Custom Dropdown States & Refs
const isDesignationDropdownOpen = ref(false);
const isDivisionDropdownOpen = ref(false);
const isEditDesignationDropdownOpen = ref(false);
const isEditDivisionDropdownOpen = ref(false);

const designationDropdownRef = ref(null);
const divisionDropdownRef = ref(null);
const editDesignationDropdownRef = ref(null);
const editDivisionDropdownRef = ref(null);

const designationOptions = [
  'Director General',
  'Additional Director General',
  'Director',
  'Director (Acting)',
  'Deputy Director',
  'Assistant Director',
  'Director Admin',
  'Director Finance',
  'Deputy Director Finance',
  'Development Officer',
  'Chief Management Service Officer',
  'Information Officer'
];

const divisionOptions = [
  'Executive Directorate',
  'Financial Solution',
  'Market Access & Development',
  'Admin and Accounts',
  'RTI'
];

// Role helpers strictly for Director General
const isDirectorGeneralRole = (role) => String(role || '').trim() === 'Director General';

// Dropdown Toggle Handlers
const toggleDesignationDropdown = () => {
  isDesignationDropdownOpen.value = !isDesignationDropdownOpen.value;
  if (isDesignationDropdownOpen.value) {
    isDivisionDropdownOpen.value = false;
  }
};

const toggleDivisionDropdown = () => {
  isDivisionDropdownOpen.value = !isDivisionDropdownOpen.value;
  if (isDivisionDropdownOpen.value) {
    isDesignationDropdownOpen.value = false;
  }
};

const toggleEditDesignationDropdown = () => {
  isEditDesignationDropdownOpen.value = !isEditDesignationDropdownOpen.value;
  if (isEditDesignationDropdownOpen.value) {
    isEditDivisionDropdownOpen.value = false;
  }
};

const toggleEditDivisionDropdown = () => {
  isEditDivisionDropdownOpen.value = !isEditDivisionDropdownOpen.value;
  if (isEditDivisionDropdownOpen.value) {
    isEditDesignationDropdownOpen.value = false;
  }
};

// Selection Handlers
const selectDesignation = (role) => {
  form.value.designation = role;
  const g = lookupGlossaryTerm(role);
  if (g) {
    form.value.designationSi = g.si;
    form.value.designationTa = g.ta;
  }
  if (!isDirectorGeneralRole(role)) {
    form.value.fax = '';
    form.value.secondaryEmail = '';
    form.value.description = '';
    form.value.descriptionSi = '';
    form.value.descriptionTa = '';
  }
  isDesignationDropdownOpen.value = false;
};

const selectDivision = (div) => {
  form.value.division = div;
  const g = lookupGlossaryTerm(div);
  if (g) {
    form.value.divisionSi = g.si;
    form.value.divisionTa = g.ta;
  }
  isDivisionDropdownOpen.value = false;
  handleDivisionChange();
};

const selectEditDesignation = (role) => {
  editForm.value.designation = role;
  const g = lookupGlossaryTerm(role);
  if (g) {
    editForm.value.designationSi = g.si;
    editForm.value.designationTa = g.ta;
  }
  if (!isDirectorGeneralRole(role)) {
    editForm.value.fax = '';
    editForm.value.secondaryEmail = '';
    editForm.value.description = '';
    editForm.value.descriptionSi = '';
    editForm.value.descriptionTa = '';
  }
  isEditDesignationDropdownOpen.value = false;
};

const selectEditDivision = (div) => {
  editForm.value.division = div;
  const g = lookupGlossaryTerm(div);
  if (g) {
    editForm.value.divisionSi = g.si;
    editForm.value.divisionTa = g.ta;
  }
  isEditDivisionDropdownOpen.value = false;
  handleEditDivisionChange();
};

// Close dropdowns on outside click
const handleClickOutside = (e) => {
  if (designationDropdownRef.value && !designationDropdownRef.value.contains(e.target)) {
    isDesignationDropdownOpen.value = false;
  }
  if (divisionDropdownRef.value && !divisionDropdownRef.value.contains(e.target)) {
    isDivisionDropdownOpen.value = false;
  }
  if (editDesignationDropdownRef.value && !editDesignationDropdownRef.value.contains(e.target)) {
    isEditDesignationDropdownOpen.value = false;
  }
  if (editDivisionDropdownRef.value && !editDivisionDropdownRef.value.contains(e.target)) {
    isEditDivisionDropdownOpen.value = false;
  }
};

// Helper: Calculate next display order for a division (highest displayOrder + 1, or 1 if none)
const calculateNextDisplayOrder = (division, excludeId = null) => {
  if (!division) return 1;

  const targetDiv = division.trim().toLowerCase();
  const officialsInDivision = teamMembers.value.filter((m) => {
    if (excludeId && m.id === excludeId) return false;
    return (m.division || '').trim().toLowerCase() === targetDiv;
  });

  if (!officialsInDivision.length) return 1;

  const validOrders = officialsInDivision
    .map((m) => {
      if (m.displayOrder === null || m.displayOrder === undefined || m.displayOrder === '') {
        return null;
      }
      const num = Number(m.displayOrder);
      return Number.isFinite(num) && num > 0 ? num : null;
    })
    .filter((order) => order !== null);

  if (!validOrders.length) return 1;

  const maxOrder = Math.max(...validOrders);
  return maxOrder + 1;
};

// Form state
const initialForm = (defaultDivision = 'Financial Solution') => {
  const divGlossary = lookupGlossaryTerm(defaultDivision) || { si: '', ta: '' };
  return {
    name: '',
    nameSi: '',
    nameTa: '',
    designation: '',
    designationSi: '',
    designationTa: '',
    division: defaultDivision,
    divisionSi: divGlossary.si,
    divisionTa: divGlossary.ta,
    room: '',
    roomSi: '',
    roomTa: '',
    description: '',
    descriptionSi: '',
    descriptionTa: '',
    officePhone: '',
    extension: '',
    mobilePhone: '',
    fax: '',
    primaryEmail: '',
    secondaryEmail: '',
    displayOrder: calculateNextDisplayOrder(defaultDivision)
  };
};

const form = ref(initialForm());

const initialEditForm = () => ({
  id: null,
  name: '',
  nameSi: '',
  nameTa: '',
  designation: '',
  designationSi: '',
  designationTa: '',
  division: 'Financial Solution',
  divisionSi: '',
  divisionTa: '',
  room: '',
  roomSi: '',
  roomTa: '',
  description: '',
  descriptionSi: '',
  descriptionTa: '',
  officePhone: '',
  extension: '',
  mobilePhone: '',
  fax: '',
  primaryEmail: '',
  secondaryEmail: '',
  displayOrder: 1
});

const editForm = ref(initialEditForm());

const autoFillCreateTranslations = async () => {
  const fields = {
    name: form.value.name,
    designation: form.value.designation,
    division: form.value.division,
    room: form.value.room,
    description: isDgSelectedInAddForm.value ? form.value.description : ''
  };
  if (!Object.values(fields).some((v) => String(v || '').trim())) {
    toast.warning(t('trilingual.emptySourceWarning'));
    return;
  }
  isTranslatingCreate.value = true;
  try {
    const res = await translateFieldsBatch(fields);
    if (res.si.name) form.value.nameSi = res.si.name;
    if (res.ta.name) form.value.nameTa = res.ta.name;
    const desGlossary = lookupGlossaryTerm(form.value.designation);
    form.value.designationSi = desGlossary?.si || res.si.designation || form.value.designationSi;
    form.value.designationTa = desGlossary?.ta || res.ta.designation || form.value.designationTa;
    const divGlossary = lookupGlossaryTerm(form.value.division);
    form.value.divisionSi = divGlossary?.si || res.si.division || form.value.divisionSi;
    form.value.divisionTa = divGlossary?.ta || res.ta.division || form.value.divisionTa;
    if (res.si.room) form.value.roomSi = res.si.room;
    if (res.ta.room) form.value.roomTa = res.ta.room;
    if (isDgSelectedInAddForm.value) {
      if (res.si.description) form.value.descriptionSi = res.si.description;
      if (res.ta.description) form.value.descriptionTa = res.ta.description;
    }
    if (res.failed) {
      toast.error(res.errorMessage || t('trilingual.autoFillError'));
    } else if (res.partial || res.offline) {
      toast.warning(t('trilingual.autoFillPartial'));
    } else {
      toast.success(t('trilingual.autoFillSuccess'));
    }
  } catch (err) {
    console.error('Team translation failed:', err);
    toast.error(t('trilingual.autoFillError'));
  } finally {
    isTranslatingCreate.value = false;
  }
};

const autoFillEditTranslations = async () => {
  const fields = {
    name: editForm.value.name,
    designation: editForm.value.designation,
    division: editForm.value.division,
    room: editForm.value.room,
    description: isDgSelectedInEditForm.value ? editForm.value.description : ''
  };
  if (!Object.values(fields).some((v) => String(v || '').trim())) {
    toast.warning(t('trilingual.emptySourceWarning'));
    return;
  }
  isTranslatingEdit.value = true;
  try {
    const res = await translateFieldsBatch(fields);
    if (res.si.name) editForm.value.nameSi = res.si.name;
    if (res.ta.name) editForm.value.nameTa = res.ta.name;
    const desGlossary = lookupGlossaryTerm(editForm.value.designation);
    editForm.value.designationSi = desGlossary?.si || res.si.designation || editForm.value.designationSi;
    editForm.value.designationTa = desGlossary?.ta || res.ta.designation || editForm.value.designationTa;
    const divGlossary = lookupGlossaryTerm(editForm.value.division);
    editForm.value.divisionSi = divGlossary?.si || res.si.division || editForm.value.divisionSi;
    editForm.value.divisionTa = divGlossary?.ta || res.ta.division || editForm.value.divisionTa;
    if (res.si.room) editForm.value.roomSi = res.si.room;
    if (res.ta.room) editForm.value.roomTa = res.ta.room;
    if (isDgSelectedInEditForm.value) {
      if (res.si.description) editForm.value.descriptionSi = res.si.description;
      if (res.ta.description) editForm.value.descriptionTa = res.ta.description;
    }
    if (res.failed) {
      toast.error(res.errorMessage || t('trilingual.autoFillError'));
    } else if (res.partial || res.offline) {
      toast.warning(t('trilingual.autoFillPartial'));
    } else {
      toast.success(t('trilingual.autoFillSuccess'));
    }
  } catch (err) {
    console.error('Team edit translation failed:', err);
    toast.error(t('trilingual.autoFillError'));
  } finally {
    isTranslatingEdit.value = false;
  }
};

// Backward compatibility: If an official has a legacy or custom designation, keep it available in the edit list
const editDesignationOptions = computed(() => {
  const current = (editForm.value.designation || '').trim();
  if (current && !designationOptions.some(d => d.toLowerCase() === current.toLowerCase())) {
    return [current, ...designationOptions];
  }
  return designationOptions;
});

// Role helpers & conditional fields strictly for Director General
const isDgSelectedInAddForm = computed(() => isDirectorGeneralRole(form.value.designation));
const isDgSelectedInEditForm = computed(() => isDirectorGeneralRole(editForm.value.designation));

// Auto-clear Director General exclusive fields when role switches away from Director General
watch(() => form.value.designation, (newRole) => {
  if (!isDirectorGeneralRole(newRole)) {
    form.value.fax = '';
    form.value.secondaryEmail = '';
    form.value.description = '';
  }
});

watch(() => editForm.value.designation, (newRole) => {
  if (!isDirectorGeneralRole(newRole)) {
    editForm.value.fax = '';
    editForm.value.secondaryEmail = '';
    editForm.value.description = '';
  }
});

// Division change handlers
const handleDivisionChange = () => {
  isDisplayOrderManuallyOverridden.value = false;
  form.value.displayOrder = calculateNextDisplayOrder(form.value.division);
};

// Watch division changes on Add form to always update displayOrder unless manually overridden
watch(
  () => form.value.division,
  (newDivision, oldDivision) => {
    if (newDivision && newDivision !== oldDivision) {
      isDisplayOrderManuallyOverridden.value = false;
      form.value.displayOrder = calculateNextDisplayOrder(newDivision);
    }
  }
);

const handleEditDivisionChange = () => {
  if (editForm.value.division === originalEditDivision.value) {
    editForm.value.displayOrder = originalEditDisplayOrder.value;
  } else {
    editForm.value.displayOrder = calculateNextDisplayOrder(editForm.value.division, editForm.value.id);
  }
};

// Notifications (Global Toast)
const showSuccess = (msg) => {
  toast.success(msg);
};

// Computed Stats
const distinctDivisionsCount = computed(() => {
  const set = new Set(teamMembers.value.map(m => m.division).filter(Boolean));
  return set.size;
});

const leadershipCount = computed(() => {
  return teamMembers.value.filter(m => {
    const des = (m.designation || '').toLowerCase();
    return des.includes('director') || des.includes('adg') || des.includes('head');
  }).length;
});

const extensionsCount = computed(() => {
  return teamMembers.value.filter(m => m.extension && m.extension.trim().length > 0).length;
});

// Filtered List
const filteredOfficials = computed(() => {
  let list = teamMembers.value;

  if (selectedDivisionFilter.value !== 'ALL') {
    list = list.filter(m => m.division === selectedDivisionFilter.value);
  }

  const query = searchQuery.value.trim().toLowerCase();
  if (query) {
    list = list.filter(m => {
      const matchName =
        (m.name && m.name.toLowerCase().includes(query)) ||
        (m.nameSi && m.nameSi.toLowerCase().includes(query)) ||
        (m.nameTa && m.nameTa.toLowerCase().includes(query));
      const matchDesig =
        (m.designation && m.designation.toLowerCase().includes(query)) ||
        (m.designationSi && m.designationSi.toLowerCase().includes(query)) ||
        (m.designationTa && m.designationTa.toLowerCase().includes(query));
      const matchDiv =
        (m.division && m.division.toLowerCase().includes(query)) ||
        (m.divisionSi && m.divisionSi.toLowerCase().includes(query)) ||
        (m.divisionTa && m.divisionTa.toLowerCase().includes(query));
      const matchRoom =
        (m.room && m.room.toLowerCase().includes(query)) ||
        (m.roomSi && m.roomSi.toLowerCase().includes(query)) ||
        (m.roomTa && m.roomTa.toLowerCase().includes(query));
      const matchExt = m.extension && m.extension.toLowerCase().includes(query);
      const matchOffice = m.officePhone && m.officePhone.toLowerCase().includes(query);
      const matchMobile = m.mobilePhone && m.mobilePhone.toLowerCase().includes(query);
      const matchFax = m.fax && m.fax.toLowerCase().includes(query);
      const matchEmail1 = m.primaryEmail && m.primaryEmail.toLowerCase().includes(query);
      const matchEmail2 = m.secondaryEmail && m.secondaryEmail.toLowerCase().includes(query);

      return matchName || matchDesig || matchDiv || matchRoom || matchExt || matchOffice || matchMobile || matchFax || matchEmail1 || matchEmail2;
    });
  }

  return list;
});

// API Calls
const fetchTeamMembers = async () => {
  loading.value = true;
  errorMessage.value = '';
  try {
    const res = await axios.get('/api/v1/team-members', { params: { lang: 'en' } });
    if (Array.isArray(res.data)) {
      teamMembers.value = res.data;
    } else if (res.data && Array.isArray(res.data.members)) {
      teamMembers.value = res.data.members;
    }
    teamMembers.value.sort((a, b) => (Number(a.displayOrder) || 0) - (Number(b.displayOrder) || 0));

    // Update Add form's display order on initial load or data refresh if not manually overridden
    if (!isDisplayOrderManuallyOverridden.value) {
      form.value.displayOrder = calculateNextDisplayOrder(form.value.division);
    }
  } catch (error) {
    console.error('Failed to fetch team members:', error);
    toast.error('Failed to load team directory. Please check backend connection.');
  } finally {
    loading.value = false;
  }
};

const handleCreate = async () => {
  if (!form.value.name?.trim() || !form.value.designation?.trim()) {
    createLang.value = 'en';
    toast.warning('Please provide official full name and designation in English.');
    return;
  }

  isSubmitting.value = true;
  errorMessage.value = '';
  isDesignationDropdownOpen.value = false;
  isDivisionDropdownOpen.value = false;

  try {
    const selectedDivision = form.value.division;
    const finalDisplayOrder = Number(form.value.displayOrder) > 0
      ? Number(form.value.displayOrder)
      : calculateNextDisplayOrder(selectedDivision);

    const isDg = isDirectorGeneralRole(form.value.designation);

    const payload = {
      name: form.value.name.trim(),
      nameSi: form.value.nameSi ? form.value.nameSi.trim() : null,
      nameTa: form.value.nameTa ? form.value.nameTa.trim() : null,
      designation: form.value.designation.trim(),
      designationSi: form.value.designationSi ? form.value.designationSi.trim() : null,
      designationTa: form.value.designationTa ? form.value.designationTa.trim() : null,
      division: selectedDivision,
      divisionSi: form.value.divisionSi ? form.value.divisionSi.trim() : null,
      divisionTa: form.value.divisionTa ? form.value.divisionTa.trim() : null,
      room: form.value.room ? form.value.room.trim() : null,
      roomSi: form.value.roomSi ? form.value.roomSi.trim() : null,
      roomTa: form.value.roomTa ? form.value.roomTa.trim() : null,
      description: isDg && form.value.description ? form.value.description.trim() : null,
      descriptionSi: isDg && form.value.descriptionSi ? form.value.descriptionSi.trim() : null,
      descriptionTa: isDg && form.value.descriptionTa ? form.value.descriptionTa.trim() : null,
      officePhone: form.value.officePhone ? form.value.officePhone.trim() : null,
      extension: form.value.extension ? form.value.extension.trim() : null,
      mobilePhone: form.value.mobilePhone ? form.value.mobilePhone.trim() : null,
      fax: isDg && form.value.fax ? form.value.fax.trim() : null,
      primaryEmail: form.value.primaryEmail ? form.value.primaryEmail.trim() : null,
      secondaryEmail: isDg && form.value.secondaryEmail ? form.value.secondaryEmail.trim() : null,
      displayOrder: finalDisplayOrder
    };

    const res = await axios.post('/api/v1/team-members', payload);
    if (res.data) {
      teamMembers.value.push(res.data);
      teamMembers.value.sort((a, b) => (Number(a.displayOrder) || 0) - (Number(b.displayOrder) || 0));
    }
    showSuccess(`Official "${payload.name}" added successfully.`);
    
    // Clear form inputs, preserve the currently selected division, and calculate the next displayOrder for smooth back-to-back additions
    createLang.value = 'en';
    isDisplayOrderManuallyOverridden.value = false;
    form.value = {
      ...initialForm(selectedDivision),
      division: selectedDivision,
      displayOrder: calculateNextDisplayOrder(selectedDivision)
    };
    await fetchTeamMembers();
    form.value.displayOrder = calculateNextDisplayOrder(form.value.division);
  } catch (error) {
    console.error('Failed to create team member:', error);
    toast.error(error.response?.data?.message || 'Failed to save official to directory.');
  } finally {
    isSubmitting.value = false;
  }
};

const openEditModal = (member) => {
  editLang.value = 'en';
  editErrorMessage.value = '';
  isEditDesignationDropdownOpen.value = false;
  isEditDivisionDropdownOpen.value = false;
  originalEditDivision.value = member.division || 'Financial Solution';
  const savedOrder = (member.displayOrder !== null && member.displayOrder !== undefined && member.displayOrder !== '')
    ? Number(member.displayOrder)
    : calculateNextDisplayOrder(originalEditDivision.value, member.id);
  originalEditDisplayOrder.value = savedOrder;

  const baseDesignation = member.designationEn || member.designation || '';
  const baseDivision = member.divisionEn || member.division || 'Financial Solution';
  const isDg = isDirectorGeneralRole(baseDesignation);
  const desGlossary = lookupGlossaryTerm(baseDesignation);
  const divGlossary = lookupGlossaryTerm(baseDivision);

  editForm.value = {
    id: member.id,
    name: member.nameEn || member.name || '',
    nameSi: member.nameSi || '',
    nameTa: member.nameTa || '',
    designation: baseDesignation,
    designationSi: member.designationSi || desGlossary?.si || '',
    designationTa: member.designationTa || desGlossary?.ta || '',
    division: baseDivision,
    divisionSi: member.divisionSi || divGlossary?.si || '',
    divisionTa: member.divisionTa || divGlossary?.ta || '',
    room: member.roomEn || member.room || '',
    roomSi: member.roomSi || '',
    roomTa: member.roomTa || '',
    description: isDg ? (member.descriptionEn || member.responsibilitySubjectEn || member.description || '') : '',
    descriptionSi: isDg ? (member.descriptionSi || member.responsibilitySubjectSi || '') : '',
    descriptionTa: isDg ? (member.descriptionTa || member.responsibilitySubjectTa || '') : '',
    officePhone: member.officePhone || '',
    extension: member.extension || '',
    mobilePhone: member.mobilePhone || '',
    fax: isDg ? (member.fax || '') : '',
    primaryEmail: member.primaryEmail || '',
    secondaryEmail: isDg ? (member.secondaryEmail || '') : '',
    displayOrder: savedOrder
  };
  isEditModalOpen.value = true;
};

const closeEditModal = (force = false) => {
  if (isUpdating.value && !force) return;
  isEditModalOpen.value = false;
  isEditDesignationDropdownOpen.value = false;
  isEditDivisionDropdownOpen.value = false;
  editErrorMessage.value = '';
  originalEditDivision.value = '';
  originalEditDisplayOrder.value = null;
  editForm.value = initialEditForm();
};

const handleUpdate = async () => {
  if (!editForm.value.name?.trim() || !editForm.value.designation?.trim()) {
    editLang.value = 'en';
    toast.warning('Please provide official full name and designation in English.');
    return;
  }

  isUpdating.value = true;
  editErrorMessage.value = '';
  isEditDesignationDropdownOpen.value = false;
  isEditDivisionDropdownOpen.value = false;

  try {
    const finalDisplayOrder = Number(editForm.value.displayOrder) > 0
      ? Number(editForm.value.displayOrder)
      : (originalEditDisplayOrder.value || 1);

    const isDg = isDirectorGeneralRole(editForm.value.designation);

    const payload = {
      name: editForm.value.name.trim(),
      nameSi: editForm.value.nameSi ? editForm.value.nameSi.trim() : null,
      nameTa: editForm.value.nameTa ? editForm.value.nameTa.trim() : null,
      designation: editForm.value.designation.trim(),
      designationSi: editForm.value.designationSi ? editForm.value.designationSi.trim() : null,
      designationTa: editForm.value.designationTa ? editForm.value.designationTa.trim() : null,
      division: editForm.value.division,
      divisionSi: editForm.value.divisionSi ? editForm.value.divisionSi.trim() : null,
      divisionTa: editForm.value.divisionTa ? editForm.value.divisionTa.trim() : null,
      room: editForm.value.room ? editForm.value.room.trim() : null,
      roomSi: editForm.value.roomSi ? editForm.value.roomSi.trim() : null,
      roomTa: editForm.value.roomTa ? editForm.value.roomTa.trim() : null,
      description: isDg && editForm.value.description ? editForm.value.description.trim() : null,
      descriptionSi: isDg && editForm.value.descriptionSi ? editForm.value.descriptionSi.trim() : null,
      descriptionTa: isDg && editForm.value.descriptionTa ? editForm.value.descriptionTa.trim() : null,
      officePhone: editForm.value.officePhone ? editForm.value.officePhone.trim() : null,
      extension: editForm.value.extension ? editForm.value.extension.trim() : null,
      mobilePhone: editForm.value.mobilePhone ? editForm.value.mobilePhone.trim() : null,
      fax: isDg && editForm.value.fax ? editForm.value.fax.trim() : null,
      primaryEmail: editForm.value.primaryEmail ? editForm.value.primaryEmail.trim() : null,
      secondaryEmail: isDg && editForm.value.secondaryEmail ? editForm.value.secondaryEmail.trim() : null,
      displayOrder: finalDisplayOrder
    };

    await axios.put(`/api/v1/team-members/${editForm.value.id}`, payload);
    closeEditModal(true); // Auto-close modal immediately upon success
    await fetchTeamMembers(); // Refresh officials list
    showSuccess(`Official "${payload.name}" updated successfully.`);
  } catch (error) {
    console.error('Failed to update team member:', error);
    toast.error(error.response?.data?.message || 'Failed to update official record.');
  } finally {
    isUpdating.value = false;
  }
};

const openDeleteModal = (member) => {
  itemToDelete.value = member;
  showDeleteModal.value = true;
};

const closeDeleteModal = () => {
  if (isDeleting.value) return;
  showDeleteModal.value = false;
  itemToDelete.value = null;
};

const confirmDelete = async () => {
  if (!itemToDelete.value) return;
  isDeleting.value = true;

  try {
    const deletedName = itemToDelete.value.name;
    await axios.delete(`/api/v1/team-members/${itemToDelete.value.id}`);
    showDeleteModal.value = false;
    itemToDelete.value = null;
    await fetchTeamMembers();
    showSuccess(`Official "${deletedName}" removed from directory.`);
  } catch (error) {
    console.error('Failed to delete team member:', error);
    toast.error('Failed to delete official. Please try again.');
  } finally {
    isDeleting.value = false;
  }
};

onMounted(() => {
  fetchTeamMembers();
  document.addEventListener('click', handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});
</script>

<style scoped>
.custom-scrollbar {
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 9999px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: #94a3b8;
}
</style>
