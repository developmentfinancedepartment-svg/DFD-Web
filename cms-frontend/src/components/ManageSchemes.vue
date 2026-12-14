<template>
  <div class="h-screen overflow-hidden flex flex-col p-6 lg:p-8 bg-slate-50/60">
    <div class="max-w-7xl mx-auto space-y-6 flex-1 min-h-0 flex flex-col w-full">
      
      <!-- 1. HEADER & METRIC STATS -->
      <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-6 shrink-0">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-50 border border-cyan-200/80 text-cyan-800 text-xs font-bold uppercase tracking-wider mb-2">
            <span class="h-1.5 w-1.5 rounded-full bg-[#008795]"></span>
            {{ t('schemes.badge') }}
          </div>
          <h1 class="text-3xl lg:text-4xl font-extrabold text-slate-900 tracking-tight">
            {{ t('schemes.title') }}
          </h1>
          <p class="text-slate-500 mt-1 text-sm">
            {{ t('schemes.subtitle') }}
          </p>
        </div>

        <!-- Metric Badges & Primary Action -->
        <div class="flex flex-wrap items-center gap-3">
          <div class="hidden sm:flex items-center gap-2 px-4 py-2.5 rounded-2xl bg-white border border-slate-200/80 shadow-sm text-xs font-bold">
            <span class="text-slate-400">Total:</span>
            <span class="text-slate-800 font-extrabold">{{ schemes.length }}</span>
            <span class="text-slate-300">•</span>
            <span class="text-emerald-600 font-extrabold">{{ activeCount }} {{ t('common.active') }}</span>
            <span class="text-slate-300">•</span>
            <span class="text-amber-600 font-extrabold">{{ comingSoonCount }} {{ t('common.comingSoon') }}</span>
            <span class="text-slate-300">•</span>
            <span class="text-slate-500 font-extrabold">{{ draftCount }} {{ t('common.draft') }}</span>
          </div>

          <button
            @click="openAddModal"
            class="inline-flex items-center gap-2.5 px-5 py-3 rounded-2xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-sm font-bold shadow-lg shadow-cyan-900/15 transition-all hover:-translate-y-0.5 active:translate-y-0"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
            </svg>
            {{ t('schemes.addBtn') }}
          </button>
        </div>
      </div>

      <!-- 2. SEARCH & FILTER TOOLBAR (ROUNDED-3XL CARD) -->
      <div class="bg-white rounded-3xl border border-slate-200/80 p-4 lg:p-5 shadow-sm space-y-4 sm:space-y-0 sm:flex sm:items-center sm:justify-between sm:gap-4 shrink-0">
        <!-- Search Input -->
        <div class="relative flex-1 max-w-md">
          <span class="absolute inset-y-0 left-0 flex items-center pl-4 pointer-events-none text-slate-400">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </span>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="Search schemes or services by title, category, description..."
            class="w-full pl-10 pr-9 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800 placeholder-slate-400"
          />
          <button
            v-if="searchQuery"
            @click="searchQuery = ''"
            type="button"
            class="absolute inset-y-0 right-0 flex items-center pr-3 text-slate-400 hover:text-slate-600"
            title="Clear search"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- Filters & Page Size -->
        <div class="flex flex-wrap items-center gap-3">
          <!-- Type Filter -->
          <div class="flex items-center gap-2">
            <label class="text-xs font-bold text-slate-500 uppercase tracking-wider hidden md:inline">Type:</label>
            <select
              v-model="selectedTypeFilter"
              class="px-3.5 py-2.5 text-sm font-semibold bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-700"
            >
              <option value="ALL">All Types</option>
              <option value="LOAN">Loan Schemes (LOAN)</option>
              <option value="SERVICE">Non-Loan Facilities (OTHER)</option>
            </select>
          </div>

          <!-- Category Dropdown -->
          <div class="flex items-center gap-2">
            <label class="text-xs font-bold text-slate-500 uppercase tracking-wider hidden md:inline">Category:</label>
            <select
              v-model="selectedCategoryFilter"
              class="px-3.5 py-2.5 text-sm font-semibold bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-700"
            >
              <option value="All Categories">All Categories</option>
              <option value="Interest Subsidy Loan Schemes">Interest Subsidy Loan Schemes</option>
              <option value="MSME Revitalization">MSME Revitalization</option>
              <option value="Agriculture & Livestock">Agriculture &amp; Livestock</option>
              <option value="Green Energy">Green Energy</option>
              <option value="Preservation & Storage">Preservation &amp; Storage</option>
              <option
                v-for="cat in customCategories"
                :key="cat"
                :value="cat"
              >
                {{ cat }}
              </option>
            </select>
          </div>

          <!-- Page Size Dropdown -->
          <div class="flex items-center gap-2">
            <label class="text-xs font-bold text-slate-500 uppercase tracking-wider hidden md:inline">Show:</label>
            <select
              v-model.number="pageSize"
              class="px-3 py-2.5 text-sm font-semibold bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-700"
            >
              <option :value="5">5 per page</option>
              <option :value="10">10 per page</option>
              <option :value="20">20 per page</option>
            </select>
          </div>
        </div>
      </div>

      <!-- 3. BALANCED 6-COLUMN TABLE CONTAINER -->
      <div class="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden p-4 lg:p-5 flex-1 min-h-0 flex flex-col">
        <div class="flex-1 min-h-0 overflow-y-auto overflow-x-auto sm:overflow-x-visible custom-scrollbar">
          <table class="w-full text-left border-collapse">
            <thead class="sticky top-0 z-10 bg-slate-50/95 backdrop-blur-sm border-b border-slate-200">
              <tr class="text-[11px] font-bold text-slate-500 tracking-wider uppercase">
                <th class="py-3 px-4 min-w-[240px]">Scheme / Program</th>
                <th class="py-3 px-4 whitespace-nowrap">Category</th>
                <th class="py-3 px-4 whitespace-nowrap">Facility / Scope</th>
                <th class="py-3 px-4 whitespace-nowrap">Interest / Terms</th>
                <th class="py-3 px-4 text-center whitespace-nowrap">Status</th>
                <th class="py-3 px-4 text-right whitespace-nowrap">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 text-sm">
              <tr
                v-for="scheme in paginatedSchemes"
                :key="scheme.id"
                class="hover:bg-slate-50/80 transition-colors group"
              >
                <!-- 1. Scheme / Program (Icon + Title + Type Pill) -->
                <td class="py-3.5 px-4 min-w-[240px]">
                  <div class="flex items-center gap-3 min-w-0">
                    <div
                      :class="[
                        'w-10 h-10 rounded-xl flex items-center justify-center shrink-0 shadow-sm text-white',
                        isOtherFacility(scheme)
                          ? 'bg-gradient-to-br from-amber-500 to-amber-700'
                          : 'bg-gradient-to-br from-[#008795] to-[#006071]'
                      ]"
                    >
                      <i :class="scheme.icon || (isOtherFacility(scheme) ? 'fas fa-warehouse' : 'fas fa-hand-holding-usd')" class="text-sm"></i>
                    </div>
                    <div class="min-w-0 flex-1">
                      <div class="font-bold text-slate-800 text-sm truncate" :title="scheme.title">
                        {{ scheme.title }}
                      </div>
                      <div class="mt-0.5 flex items-center gap-1.5 flex-wrap">
                        <span
                          v-if="isOtherFacility(scheme)"
                          class="inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-bold bg-amber-50 text-amber-700 border border-amber-200/80 uppercase tracking-wider whitespace-nowrap"
                        >
                          OTHER FACILITY
                        </span>
                        <span
                          v-else
                          class="inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-bold bg-teal-50 text-teal-700 border border-teal-200/80 uppercase tracking-wider whitespace-nowrap"
                        >
                          LOAN
                        </span>
                        <span
                          v-if="scheme.showOtherBadge || scheme.show_other_badge"
                          class="inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-black bg-amber-500 text-white uppercase tracking-wider whitespace-nowrap shadow-2xs"
                          title="OTHER badge enabled on public portal"
                        >
                          OTHER BADGE
                        </span>
                        <span
                          v-if="scheme.titleSi"
                          class="inline-flex items-center px-1.5 py-0.5 rounded text-[9px] font-extrabold bg-emerald-50 text-emerald-700 border border-emerald-200 whitespace-nowrap"
                          :title="scheme.titleSi"
                        >
                          සිං
                        </span>
                        <span
                          v-if="scheme.titleTa"
                          class="inline-flex items-center px-1.5 py-0.5 rounded text-[9px] font-extrabold bg-purple-50 text-purple-700 border border-purple-200 whitespace-nowrap"
                          :title="scheme.titleTa"
                        >
                          தமி
                        </span>
                      </div>
                    </div>
                  </div>
                </td>

                <!-- 2. Category Badge -->
                <td class="py-3.5 px-4 whitespace-nowrap">
                  <span class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold bg-slate-100 text-slate-700 border border-slate-200/70 whitespace-nowrap">
                    {{ scheme.category }}
                  </span>
                </td>

                <!-- 3. Facility / Scope -->
                <td class="py-3.5 px-4 whitespace-nowrap">
                  <template v-if="isOtherFacility(scheme)">
                    <span class="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-700 whitespace-nowrap">
                      <svg class="w-3.5 h-3.5 text-indigo-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                      </svg>
                      {{ getLocationsDisplay(scheme) }}
                    </span>
                  </template>
                  <template v-else>
                    <span class="font-semibold text-slate-800 text-sm whitespace-nowrap">
                      {{ scheme.maxAmount || '—' }}
                    </span>
                  </template>
                </td>

                <!-- 4. Interest / Terms -->
                <td class="py-3.5 px-4 whitespace-nowrap">
                  <template v-if="isOtherFacility(scheme)">
                    <span class="text-xs text-slate-400 font-medium whitespace-nowrap">Non-Financial Facility</span>
                  </template>
                  <template v-else>
                    <div class="font-bold text-[#007c91] text-sm whitespace-nowrap">
                      {{ scheme.interestRate || '—' }}
                    </div>
                    <div v-if="(scheme.subsidyBadge && scheme.subsidyBadge.trim()) || (scheme.subsidy_badge && scheme.subsidy_badge.trim()) || (!('subsidyBadge' in scheme) && !('subsidy_badge' in scheme) && scheme.subsidyDetails && scheme.subsidyDetails.trim())" class="text-[10px] text-teal-600 font-medium whitespace-nowrap truncate max-w-[160px]" :title="scheme.subsidyBadge || scheme.subsidy_badge || scheme.subsidyDetails">
                      + {{ scheme.subsidyBadge || scheme.subsidy_badge || scheme.subsidyDetails }}
                    </div>
                  </template>
                </td>

                <!-- 5. Status Pill with 3 States -->
                <td class="py-3.5 px-4 text-center whitespace-nowrap">
                  <button
                    type="button"
                    @click="cycleStatus(scheme)"
                    :title="`Current: ${getSchemeStatus(scheme)}. Click to toggle status.`"
                    :class="[
                      'inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold whitespace-nowrap transition-all border shadow-2xs',
                      getSchemeStatus(scheme) === 'ACTIVE'
                        ? 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100'
                        : getSchemeStatus(scheme) === 'COMING_SOON'
                        ? 'bg-amber-50 text-amber-700 border-amber-200 hover:bg-amber-100'
                        : 'bg-slate-100 text-slate-600 border-slate-200 hover:bg-slate-200'
                    ]"
                  >
                    <span v-if="getSchemeStatus(scheme) === 'ACTIVE'">🟢 Active</span>
                    <span v-else-if="getSchemeStatus(scheme) === 'COMING_SOON'">🟡 Coming Soon</span>
                    <span v-else>⚪ Draft</span>
                  </button>
                </td>

                <!-- 6. Actions -->
                <td class="py-3.5 px-4 text-right whitespace-nowrap">
                  <div class="inline-flex items-center justify-end gap-1">
                    <button
                      @click="openEditModal(scheme)"
                      class="p-1.5 text-slate-500 hover:text-[#008795] hover:bg-cyan-50 rounded-lg transition"
                      title="Edit Scheme / Service"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                      </svg>
                    </button>
                    <button
                      v-if="authStore.canDelete"
                      @click="openDeleteModal(scheme)"
                      class="p-1.5 text-slate-500 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition"
                      title="Delete Scheme / Service"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>

              <!-- Loading State -->
              <tr v-if="loading" class="bg-white">
                <td colspan="6" class="py-12 px-4 text-center text-slate-500">
                  <div class="inline-flex items-center gap-3">
                    <svg class="animate-spin h-5 w-5 text-[#008795]" fill="none" viewBox="0 0 24 24">
                      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"></path>
                    </svg>
                    <span class="font-bold text-slate-600">Loading financing schemes &amp; services...</span>
                  </div>
                </td>
              </tr>

              <!-- No Results State -->
              <tr v-if="!loading && filteredSchemes.length === 0" class="bg-white">
                <td colspan="6" class="py-12 px-4 text-center text-slate-500">
                  <div class="flex flex-col items-center justify-center max-w-sm mx-auto space-y-3">
                    <div class="w-12 h-12 rounded-2xl bg-slate-100 flex items-center justify-center text-slate-400">
                      <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                      </svg>
                    </div>
                    <p class="font-bold text-slate-700">No matching schemes or services found</p>
                    <p class="text-xs text-slate-400">
                      Try clearing or adjusting your search query, type or category filter.
                    </p>
                    <button
                      v-if="searchQuery || selectedCategoryFilter !== 'All Categories' || selectedTypeFilter !== 'ALL'"
                      @click="resetFilters"
                      class="px-4 py-2 text-xs font-bold text-[#008795] bg-cyan-50 hover:bg-cyan-100 rounded-xl transition"
                    >
                      Reset Filters
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 4. DYNAMIC PAGINATION CONTROLS -->
        <div
          v-if="!loading && filteredSchemes.length > 0"
          class="mt-4 pt-4 border-t border-slate-100 flex flex-col sm:flex-row items-center justify-between gap-4 shrink-0"
        >
          <!-- Showing count -->
          <div class="text-xs font-semibold text-slate-500">
            Showing
            <span class="font-bold text-slate-800">{{ paginationStart }}</span>
            to
            <span class="font-bold text-slate-800">{{ paginationEnd }}</span>
            of
            <span class="font-bold text-slate-800">{{ filteredSchemes.length }}</span>
            records
            <span v-if="filteredSchemes.length !== schemes.length" class="text-slate-400 font-normal">
              (filtered from {{ schemes.length }} total)
            </span>
          </div>

          <!-- Page Navigation Buttons -->
          <div class="inline-flex items-center gap-1.5">
            <!-- Previous Button -->
            <button
              :disabled="currentPage === 1"
              @click="currentPage--"
              class="px-3.5 py-2 rounded-xl text-xs font-bold transition flex items-center gap-1 border border-slate-200 bg-white text-slate-700 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:bg-white"
            >
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M15 19l-7-7 7-7" />
              </svg>
              <span>Prev</span>
            </button>

            <!-- Numbered Page Pills -->
            <button
              v-for="page in totalPages"
              :key="page"
              @click="currentPage = page"
              :class="[
                'min-w-[36px] h-9 px-2.5 rounded-xl text-xs font-bold transition flex items-center justify-center',
                currentPage === page
                  ? 'bg-[#008795] text-white shadow-md shadow-cyan-900/20'
                  : 'bg-white border border-slate-200 text-slate-700 hover:bg-slate-100'
              ]"
            >
              {{ page }}
            </button>

            <!-- Next Button -->
            <button
              :disabled="currentPage >= totalPages"
              @click="currentPage++"
              class="px-3.5 py-2 rounded-xl text-xs font-bold transition flex items-center gap-1 border border-slate-200 bg-white text-slate-700 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:bg-white"
            >
              <span>Next</span>
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>
      </div>

    </div>

    <!-- MODAL FOR ADD / EDIT SCHEME -->
    <Teleport to="body">
      <div
        v-if="showModal"
        @click.self="closeModal"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="bg-white rounded-3xl w-full max-w-3xl max-h-[88vh] flex flex-col shadow-2xl border border-slate-100 overflow-hidden animate-in fade-in zoom-in duration-200">
          <!-- Sticky Header -->
          <div class="flex items-center justify-between px-6 py-4 sm:px-7 sm:py-5 border-b border-slate-100 bg-white shrink-0">
            <div>
              <h2 class="text-xl sm:text-2xl font-extrabold text-slate-900">
                {{ isEdit ? (form.schemeType === 'SERVICE' ? 'Edit Institutional Service' : 'Edit Financing Scheme') : 'Add New Scheme / Service' }}
              </h2>
              <p class="text-xs text-slate-500 mt-0.5">
                {{ isEdit ? 'Update details for this public program' : 'Configure and publish a development loan scheme or institutional service' }}
              </p>
            </div>
            <button
              type="button"
              @click="closeModal"
              class="text-slate-400 hover:text-slate-600 p-2 rounded-xl hover:bg-slate-100 transition cursor-pointer"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Sticky Trilingual Language Tabs Bar -->
          <div class="px-6 py-3 sm:px-7 border-b border-slate-100 bg-white shrink-0">
            <TrilingualTabs
              v-model="activeLang"
              :translating="isTranslating"
              :has-sinhala="hasSchemeSinhala"
              :has-tamil="hasSchemeTamil"
              :auto-fill-disabled="!form.title?.trim() && !form.description?.trim()"
              compact
              @auto-fill="autoFillSchemeTranslations"
            />
          </div>

          <!-- Scrollable Form Body -->
          <form id="manageSchemeForm" @submit.prevent="saveScheme" class="p-6 sm:p-7 overflow-y-auto flex-1 space-y-6 custom-scrollbar">
          <!-- SINHALA / TAMIL TRANSLATION PANEL -->
          <div v-if="activeLang !== 'en'" class="space-y-5">
            <!-- Localized Basic Information -->
            <div
              class="rounded-2xl p-4 border space-y-4"
              :class="activeLang === 'si' ? 'bg-emerald-50/40 border-emerald-200/80' : 'bg-purple-50/40 border-purple-200/80'"
            >
              <h3 class="text-xs font-bold uppercase tracking-wider flex items-center gap-2" :class="activeLang === 'si' ? 'text-emerald-800' : 'text-purple-800'">
                <span class="w-2 h-2 rounded-full" :class="activeLang === 'si' ? 'bg-emerald-500' : 'bg-purple-500'"></span>
                Basic Information ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
              </h3>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1">
                  {{ isOtherFacility(form) ? 'Service / Program Title' : 'Scheme Title' }} ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
                </label>
                <p v-if="form.title" class="text-[11px] text-slate-400 mb-1.5 truncate">EN: {{ form.title }}</p>
                <input
                  v-if="activeLang === 'si'"
                  v-model="form.titleSi"
                  type="text"
                  placeholder="සිංහල යෝජනා ක්‍රමයේ මාතෘකාව..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-emerald-200 rounded-2xl focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 outline-none transition text-slate-800"
                />
                <input
                  v-else
                  v-model="form.titleTa"
                  type="text"
                  placeholder="தமிழ் திட்டத் தலைப்பு..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-purple-200 rounded-2xl focus:ring-2 focus:ring-purple-500 focus:border-purple-500 outline-none transition text-slate-800"
                />
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1">
                  Category ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
                </label>
                <p v-if="form.category" class="text-[11px] text-slate-400 mb-1.5 truncate">EN: {{ form.category }}</p>
                <input
                  v-if="activeLang === 'si'"
                  v-model="form.categorySi"
                  type="text"
                  placeholder="සිංහල ප්‍රවර්ගය..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-emerald-200 rounded-2xl focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 outline-none transition text-slate-800"
                />
                <input
                  v-else
                  v-model="form.categoryTa"
                  type="text"
                  placeholder="தமிழ் வகை..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-purple-200 rounded-2xl focus:ring-2 focus:ring-purple-500 focus:border-purple-500 outline-none transition text-slate-800"
                />
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1">
                  Brief Summary Description ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
                </label>
                <p v-if="form.description" class="text-[11px] text-slate-400 mb-1.5 line-clamp-2">EN: {{ form.description }}</p>
                <textarea
                  v-if="activeLang === 'si'"
                  v-model="form.descriptionSi"
                  rows="3"
                  placeholder="සිංහල කෙටි සාරාංශ විස්තරය..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-emerald-200 rounded-2xl focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 outline-none transition text-slate-800"
                ></textarea>
                <textarea
                  v-else
                  v-model="form.descriptionTa"
                  rows="3"
                  placeholder="தமிழ் சுருக்க விளக்கம்..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-purple-200 rounded-2xl focus:ring-2 focus:ring-purple-500 focus:border-purple-500 outline-none transition text-slate-800"
                ></textarea>
              </div>
            </div>

            <!-- Localized Loan Terms (LOAN) -->
            <div v-if="!isOtherFacility(form)" class="bg-slate-50/70 rounded-2xl p-4 border border-slate-200/80 space-y-4">
              <h3 class="text-xs font-bold text-slate-600 uppercase tracking-wider flex items-center gap-2">
                <i class="fas fa-coins text-[#008795]"></i>
                Loan Financing Terms ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
              </h3>

              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Max Loan Amount</label>
                  <p v-if="form.maxAmount" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.maxAmount }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.maxAmountSi" type="text" placeholder="උදා: උපරිම රු. මිලියන 25" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.maxAmountTa" type="text" placeholder="உ.ம்: அதிகபட்சம் ரூ. 25 மில்லியன்" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Max Loan Subtext</label>
                  <p v-if="form.maxLoanSubtext" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.maxLoanSubtext }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.maxLoanSubtextSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.maxLoanSubtextTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Customer Interest Rate</label>
                  <p v-if="form.interestRate" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.interestRate }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.interestRateSi" type="text" placeholder="උදා: 5% වාර්ෂිකව" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.interestRateTa" type="text" placeholder="உ.ம்: ஆண்டுக்கு 5%" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Interest Rate Subtext</label>
                  <p v-if="form.interestSubtext" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.interestSubtext }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.interestSubtextSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.interestSubtextTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Govt. Subsidy Badge</label>
                  <p v-if="form.subsidyBadge" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.subsidyBadge }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.subsidyBadgeSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.subsidyBadgeTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Rate Footnote</label>
                  <p v-if="form.rateFootnote" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.rateFootnote }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.rateFootnoteSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.rateFootnoteTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Repayment Period</label>
                  <p v-if="form.repaymentPeriod" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.repaymentPeriod }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.repaymentPeriodSi" type="text" placeholder="උදා: උපරිම මාස 60" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.repaymentPeriodTa" type="text" placeholder="உ.ம்: அதிகபட்சம் 60 மாதங்கள்" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Repayment Subtext</label>
                  <p v-if="form.repaymentSubtext" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.repaymentSubtext }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.repaymentSubtextSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.repaymentSubtextTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Grace Period Heading / Label</label>
                  <p v-if="form.gracePeriodLabel" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.gracePeriodLabel }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.gracePeriodLabelSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.gracePeriodLabelTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Grace Period Term / Value</label>
                  <p v-if="form.gracePeriod" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.gracePeriod }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.gracePeriodSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.gracePeriodTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Grace Subtext</label>
                  <p v-if="form.graceSubtext" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.graceSubtext }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.graceSubtextSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.graceSubtextTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Nature of Loan</label>
                  <p v-if="form.natureOfLoan" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.natureOfLoan }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.natureOfLoanSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.natureOfLoanTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
              </div>

              <div>
                <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Participating Financial Institutions (PFIs)</label>
                <p v-if="selectedBanks.length" class="text-[10px] text-slate-400 mb-1 line-clamp-2">EN: {{ selectedBanks.join(', ') }}</p>
                <textarea v-if="activeLang === 'si'" v-model="form.participatingBanksSi" rows="2" placeholder="සහභාගී වන මූල්‍ය ආයතන (කොමාවෙන් වෙන් කරන්න)..." class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800"></textarea>
                <textarea v-else v-model="form.participatingBanksTa" rows="2" placeholder="பங்கேற்கும் நிதி நிறுவனங்கள் (கால்புள்ளியால் பிரிக்கவும்)..." class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800"></textarea>
              </div>
            </div>

            <!-- Localized Institutional Facility Fields (OTHER) -->
            <div v-else class="bg-amber-50/40 rounded-2xl p-4 border border-amber-200/80 space-y-4">
              <h3 class="text-xs font-bold text-amber-900 uppercase tracking-wider flex items-center gap-2">
                <i class="fas fa-warehouse text-amber-700"></i>
                Institutional Facility Details ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }})
              </h3>
              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Operational Locations</label>
                <p v-if="form.locations" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.locations }}</p>
                <input v-if="activeLang === 'si'" v-model="form.locationsSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                <input v-else v-model="form.locationsTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
              </div>
              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Services &amp; Facilities Provided (one per line)</label>
                <textarea v-if="activeLang === 'si'" v-model="form.servicesProvidedSi" rows="3" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800"></textarea>
                <textarea v-else v-model="form.servicesProvidedTa" rows="3" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800"></textarea>
              </div>
              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Managing Partner &amp; Supervision</label>
                <p v-if="form.implementationArrangements" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.implementationArrangements }}</p>
                <input v-if="activeLang === 'si'" v-model="form.implementationArrangementsSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                <input v-else v-model="form.implementationArrangementsTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
              </div>
            </div>

            <!-- Localized Guidelines & Specifications -->
            <div class="bg-slate-50/70 rounded-2xl p-4 border border-slate-200/80 space-y-4">
              <h3 class="text-xs font-bold text-slate-600 uppercase tracking-wider">
                Guidelines &amp; Specifications ({{ activeLang === 'si' ? 'සිංහල' : 'தமிழ்' }} — one bullet per line)
              </h3>

              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Target Beneficiaries</label>
                <textarea v-if="activeLang === 'si'" v-model="form.beneficiariesSi" rows="3" placeholder="ඉලක්කගත ප්‍රතිලාභීන් (පේළියකට එක බැගින්)..." class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800"></textarea>
                <textarea v-else v-model="form.beneficiariesTa" rows="3" placeholder="இலக்குப் பயனாளிகள் (வரிக்கு ஒன்று)..." class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800"></textarea>
              </div>

              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Scheme Purpose &amp; Objectives</label>
                <textarea v-if="activeLang === 'si'" v-model="form.purposeSi" rows="3" placeholder="යෝජනා ක්‍රමයේ අරමුණු (පේළියකට එක බැගින්)..." class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800"></textarea>
                <textarea v-else v-model="form.purposeTa" rows="3" placeholder="திட்டத்தின் நோக்கங்கள் (வரிக்கு ஒன்று)..." class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800"></textarea>
              </div>

              <div>
                <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Eligibility &amp; Document Requirements</label>
                <textarea v-if="activeLang === 'si'" v-model="form.eligibilitySi" rows="3" placeholder="සුදුසුකම් සහ ලේඛන අවශ්‍යතා (පේළියකට එක බැගින්)..." class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800"></textarea>
                <textarea v-else v-model="form.eligibilityTa" rows="3" placeholder="தகுதி மற்றும் ஆவணத் தேவைகள் (வரிக்கு ஒன்று)..." class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800"></textarea>
              </div>

              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div>
                  <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Related Initiatives / Programs</label>
                  <p v-if="form.otherInitiatives" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.otherInitiatives }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.otherInitiativesSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.otherInitiativesTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-700 uppercase tracking-wider mb-1">Contact Information / Helpdesk</label>
                  <p v-if="form.contactInfo" class="text-[10px] text-slate-400 mb-1 truncate">EN: {{ form.contactInfo }}</p>
                  <input v-if="activeLang === 'si'" v-model="form.contactInfoSi" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-emerald-200 rounded-xl focus:ring-2 focus:ring-emerald-500 outline-none text-slate-800" />
                  <input v-else v-model="form.contactInfoTa" type="text" class="w-full px-3.5 py-2 text-xs bg-white border border-purple-200 rounded-xl focus:ring-2 focus:ring-purple-500 outline-none text-slate-800" />
                </div>
              </div>
            </div>
          </div>

          <!-- ENGLISH PRIMARY FORM SECTIONS -->
          <div v-show="activeLang === 'en'" class="space-y-6">
          <!-- 1. SCHEME TYPE SELECTOR (SEGMENTED CARDS) -->
          <div>
            <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-2">
              Scheme / Program Type *
            </label>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <button
                type="button"
                @click="setSchemeType('LOAN')"
                :class="[
                  'flex items-start gap-3 p-3.5 rounded-2xl border text-left transition-all',
                  form.schemeType === 'LOAN'
                    ? 'bg-cyan-50/70 border-[#008795] ring-2 ring-[#008795]/20 shadow-sm'
                    : 'bg-white border-slate-200 hover:border-slate-300'
                ]"
              >
                <div
                  :class="[
                    'w-10 h-10 rounded-xl flex items-center justify-center shrink-0 mt-0.5 transition-colors',
                    form.schemeType === 'LOAN' ? 'bg-[#008795] text-white shadow-sm' : 'bg-slate-100 text-slate-600'
                  ]"
                >
                  <i class="fas fa-hand-holding-usd text-base"></i>
                </div>
                <div>
                  <div class="flex items-center gap-2">
                    <span class="text-sm font-bold" :class="form.schemeType === 'LOAN' ? 'text-[#007c91]' : 'text-slate-800'">
                      Concessionary Loan Scheme
                    </span>
                    <span class="inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-extrabold bg-teal-100 text-teal-800 border border-teal-200 uppercase tracking-wider">
                      LOAN
                    </span>
                  </div>
                  <div class="text-xs text-slate-500 mt-0.5">
                    Borrower financing, interest subsidies, refinancing &amp; credit lines
                  </div>
                </div>
              </button>

              <button
                type="button"
                @click="setSchemeType('OTHER')"
                :class="[
                  'flex items-start gap-3 p-3.5 rounded-2xl border text-left transition-all',
                  isOtherFacility(form)
                    ? 'bg-amber-50/70 border-amber-500 ring-2 ring-amber-500/20 shadow-sm'
                    : 'bg-white border-slate-200 hover:border-slate-300'
                ]"
              >
                <div
                  :class="[
                    'w-10 h-10 rounded-xl flex items-center justify-center shrink-0 mt-0.5 transition-colors',
                    isOtherFacility(form) ? 'bg-amber-500 text-white shadow-sm' : 'bg-slate-100 text-slate-600'
                  ]"
                >
                  <i class="fas fa-warehouse text-base"></i>
                </div>
                <div>
                  <div class="flex items-center gap-2">
                    <span class="text-sm font-bold" :class="isOtherFacility(form) ? 'text-amber-800' : 'text-slate-800'">
                      Institutional Service / Program
                    </span>
                    <span class="inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-extrabold bg-amber-100 text-amber-800 border border-amber-200 uppercase tracking-wider">
                      OTHER
                    </span>
                  </div>
                  <div class="text-xs text-slate-500 mt-0.5">
                    Grain preservation centers, silos &amp; non-loan development services
                  </div>
                </div>
              </button>
            </div>
          </div>

          <!-- 2. BASIC INFORMATION (SHARED) -->
          <div class="bg-slate-50/70 rounded-2xl p-4 border border-slate-200/80 space-y-4">
            <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider flex items-center gap-2">
              <span class="w-2 h-2 rounded-full bg-[#008795]"></span>
              Basic Information
            </h3>

            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                {{ isOtherFacility(form) ? 'Service / Program Title *' : 'Scheme Title *' }}
              </label>
              <input
                v-model="form.title"
                type="text"
                :required="activeLang === 'en'"
                :placeholder="isOtherFacility(form) ? 'e.g. Government Grain Preservation & Silo Centers' : 'e.g. Re-MSME Plus Loan Scheme'"
                class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
              />
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">Category *</label>
                <select
                  v-model="form.category"
                  :required="activeLang === 'en'"
                  class="w-full px-4 py-2.5 text-sm font-semibold bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                >
                  <option value="" disabled>Select a category</option>
                  <option value="Interest Subsidy Loan Schemes">Interest Subsidy Loan Schemes</option>
                  <option value="MSME Revitalization">MSME Revitalization</option>
                  <option value="Agriculture & Livestock">Agriculture &amp; Livestock</option>
                  <option value="Green Energy">Green Energy</option>
                  <option value="Preservation & Storage">Preservation &amp; Storage</option>
                </select>
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">FontAwesome Icon Class *</label>
                <div class="flex items-center gap-3">
                  <div
                    :class="[
                      'w-11 h-11 rounded-2xl flex items-center justify-center shrink-0 shadow-sm text-white',
                      isOtherFacility(form) ? 'bg-amber-500' : 'bg-gradient-to-br from-[#008795] to-[#005a66]'
                    ]"
                  >
                    <i :class="form.icon || (isOtherFacility(form) ? 'fas fa-warehouse' : 'fas fa-hand-holding-usd')" class="text-base"></i>
                  </div>
                  <input
                    v-model="form.icon"
                    type="text"
                    :required="activeLang === 'en'"
                    :placeholder="isOtherFacility(form) ? 'fas fa-warehouse' : 'fas fa-hand-holding-usd'"
                    class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800 font-mono"
                  />
                </div>
              </div>
            </div>
          </div>

          <!-- 3. LOAN-SPECIFIC FINANCIAL FIELDS (SHOWN ONLY IF SCHEME TYPE IS 'LOAN') -->
          <div v-if="!isOtherFacility(form)" class="bg-cyan-50/40 rounded-2xl p-5 border border-cyan-100 space-y-5">
            <div class="flex items-center justify-between">
              <h3 class="text-xs font-bold text-[#007c91] uppercase tracking-wider flex items-center gap-2">
                <i class="fas fa-coins text-sm"></i>
                Loan Financing Terms &amp; Summary Metrics
              </h3>
              <span class="text-[11px] text-slate-400 font-medium">Configures the 4 summary metric cards on the public portal</span>
            </div>

            <!-- Metric 1: Max Loan Facility (Primary + Subtext) -->
            <div class="p-4 rounded-xl bg-white border border-cyan-100/80 shadow-xs space-y-3">
              <div class="flex items-center gap-2 text-xs font-bold text-slate-800">
                <span class="w-5 h-5 rounded-full bg-cyan-100 text-[#008795] flex items-center justify-center text-[10px]">1</span>
                <span>Max Loan Amount (Summary Card 1)</span>
              </div>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Primary Display Value *</label>
                  <input
                    v-model="form.maxAmount"
                    type="text"
                    :required="activeLang === 'en' && form.schemeType === 'LOAN'"
                    placeholder="e.g. Up to Rs. 25M or Up to Rs. 3M"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Bold primary figure shown at top of Card 1</p>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Subtext / Breakdown (Optional)</label>
                  <input
                    v-model="form.maxLoanSubtext"
                    type="text"
                    placeholder="e.g. Short-Term: Rs. 3M | Nurseries: Rs. 500k | Home: Rs. 100k"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Secondary breakdown rendered below the primary amount</p>
                </div>
              </div>
            </div>

            <!-- Metric 2: Interest Rate, Subsidy Badge & Rate Footnote -->
            <div class="p-4 rounded-xl bg-white border border-cyan-100/80 shadow-xs space-y-3">
              <div class="flex items-center gap-2 text-xs font-bold text-slate-800">
                <span class="w-5 h-5 rounded-full bg-cyan-100 text-[#008795] flex items-center justify-center text-[10px]">2</span>
                <span>Interest Rate, Subsidy &amp; Footnote (Summary Card 2)</span>
              </div>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Customer Interest Rate *</label>
                  <input
                    v-model="form.interestRate"
                    type="text"
                    :required="activeLang === 'en' && form.schemeType === 'LOAN'"
                    placeholder="e.g. 6% (Current) * or 5% p.a."
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Bold primary interest rate displayed to borrowers</p>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Interest Rate Subtext (Optional)</label>
                  <input
                    v-model="form.interestSubtext"
                    type="text"
                    placeholder="e.g. Effective rate for borrowers"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Subtext or qualifying label beside or below the rate</p>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Govt. Subsidy Badge (Optional)</label>
                  <input
                    v-model="form.subsidyBadge"
                    type="text"
                    placeholder="e.g. 5% p.a. Government Interest Subsidy or 4% Govt. Subsidy"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Renders as a dedicated highlight badge on Card 2</p>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Rate Disclaimer / Footnote (Optional)</label>
                  <input
                    v-model="form.rateFootnote"
                    type="text"
                    placeholder="e.g. * Rate could be varied for each semi-annual allocation"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Displays as a clean footnote at the bottom of the Interest Card</p>
                </div>
              </div>
            </div>

            <!-- Metric 3 & 4: Repayment Period & Grace Period -->
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <!-- Metric 3: Repayment Period -->
              <div class="p-4 rounded-xl bg-white border border-cyan-100/80 shadow-xs space-y-3">
                <div class="flex items-center gap-2 text-xs font-bold text-slate-800">
                  <span class="w-5 h-5 rounded-full bg-cyan-100 text-[#008795] flex items-center justify-center text-[10px]">3</span>
                  <span>Repayment Period (Summary Card 3)</span>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Repayment Term</label>
                  <input
                    v-model="form.repaymentPeriod"
                    type="text"
                    placeholder="e.g. Up to 60 Months or 120 months / 24 months"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Repayment Subtext (Optional)</label>
                  <input
                    v-model="form.repaymentSubtext"
                    type="text"
                    placeholder="e.g. (Investment & Joint Loans / Working Capital)"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                </div>
              </div>

              <!-- Metric 4: Grace Period / Custom 4th Metric -->
              <div class="p-4 rounded-xl bg-white border border-cyan-100/80 shadow-xs space-y-3">
                <div class="flex items-center gap-2 text-xs font-bold text-slate-800">
                  <span class="w-5 h-5 rounded-full bg-cyan-100 text-[#008795] flex items-center justify-center text-[10px]">4</span>
                  <span>{{ form.gracePeriodLabel || 'Grace Period' }} (Summary Card 4)</span>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Card 4 Heading / Label (Optional)</label>
                  <input
                    v-model="form.gracePeriodLabel"
                    type="text"
                    placeholder="e.g. Grace Period or Maximum Daily Milling Capacity (defaults to 'GRACE PERIOD')"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <p class="text-[11px] text-slate-400 mt-1">Customizes Card 4 header on public portal (defaults to "GRACE PERIOD" if blank)</p>
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">{{ form.gracePeriodLabel ? form.gracePeriodLabel + ' Value' : 'Grace Period Term / Value' }}</label>
                  <input
                    v-model="form.gracePeriod"
                    type="text"
                    placeholder="e.g. Up to 6 Months or 25 MT (leave blank if none)"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                </div>
                <div>
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Subtext / Sub-label (Optional)</label>
                  <input
                    v-model="form.graceSubtext"
                    type="text"
                    placeholder="e.g. Applicable for capital investments or (Maximum)"
                    class="w-full px-3.5 py-2 text-sm bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                </div>
              </div>
            </div>

            <!-- Nature of Loan -->
            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">Nature of Loan</label>
              <input
                v-model="form.natureOfLoan"
                type="text"
                placeholder="e.g. Working Capital or Investment & Machinery"
                class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
              />
              <p class="text-[11px] text-slate-400 mt-1">Displays in its own dedicated section (Nature of the Loan) on the public portal</p>
            </div>

            <!-- Participating Financial Institutions (PFIs) -->
            <div class="space-y-3 p-4 rounded-xl bg-white border border-cyan-100/80 shadow-xs">
              <div class="flex items-center justify-between">
                <div>
                  <label class="block text-xs font-bold text-slate-800 uppercase tracking-wider flex items-center gap-2">
                    <i class="fas fa-university text-[#008795]"></i>
                    Participating Financial Institutions (PFIs)
                    <span class="text-slate-400 font-normal">({{ selectedBanks.length }} selected)</span>
                  </label>
                  <p class="text-[11px] text-slate-500 mt-0.5">
                    Click quick-select chips or type custom institutions below. Full bank names render on single lines.
                  </p>
                </div>
              </div>

              <!-- Quick-Select Common Banks Chips -->
              <div class="space-y-1.5">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Quick-Select Common Banks:</span>
                <div class="flex flex-wrap gap-1.5">
                  <button
                    v-for="bank in commonBanks"
                    :key="bank"
                    type="button"
                    @click="toggleBank(bank)"
                    class="px-2.5 py-1 text-xs rounded-lg border transition font-medium flex items-center gap-1.5"
                    :class="selectedBanks.includes(bank)
                      ? 'bg-[#008795] text-white border-[#008795] shadow-xs'
                      : 'bg-slate-50 text-slate-700 border-slate-200 hover:bg-slate-100 hover:border-slate-300'"
                  >
                    <i v-if="selectedBanks.includes(bank)" class="fas fa-check text-[10px]"></i>
                    <i v-else class="fas fa-plus text-[10px] text-slate-400"></i>
                    <span>{{ bank }}</span>
                  </button>
                </div>
              </div>

              <!-- Custom Bank Addition Input -->
              <div class="flex items-center gap-2 pt-1">
                <input
                  v-model="customBankInput"
                  @keydown.enter.prevent="addCustomBank"
                  type="text"
                  placeholder="Type other bank / institution name..."
                  class="flex-1 px-3 py-1.5 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                />
                <button
                  type="button"
                  @click="addCustomBank"
                  class="px-3 py-1.5 text-xs font-bold bg-cyan-50 text-[#008795] hover:bg-cyan-100 border border-cyan-200 rounded-xl transition"
                >
                  + Add Bank
                </button>
              </div>

              <!-- Selected Banks Display Pills -->
              <div v-if="selectedBanks.length > 0" class="pt-2 border-t border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-1.5">Selected Banks for Scheme:</span>
                <div class="flex flex-wrap gap-1.5">
                  <span
                    v-for="(bank, bIdx) in selectedBanks"
                    :key="bIdx"
                    class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium bg-cyan-50 text-[#006071] border border-cyan-200"
                  >
                    <span>{{ bank }}</span>
                    <button
                      type="button"
                      @click="removeBank(bIdx)"
                      class="text-cyan-600 hover:text-rose-600 transition"
                      title="Remove"
                    >
                      <i class="fas fa-times text-[10px]"></i>
                    </button>
                  </span>
                </div>
              </div>
            </div>
          </div>

          <!-- 4. SERVICE-SPECIFIC PROGRAM FIELDS (SHOWN ONLY IF SCHEME TYPE IS 'OTHER' / 'SERVICE') -->
          <div v-if="isOtherFacility(form)" class="bg-amber-50/50 rounded-2xl p-5 border border-amber-200/80 space-y-5">
            <div class="flex items-center justify-between">
              <h3 class="text-xs font-bold text-amber-800 uppercase tracking-wider flex items-center gap-2">
                <i class="fas fa-warehouse text-sm"></i>
                Institutional Facility &amp; Operational Scope
              </h3>
              <span class="text-[11px] text-amber-700/80 font-medium">Configures top highlight cards and operational infrastructure</span>
            </div>

            <!-- 4 Custom Highlight Cards Builder -->
            <div class="space-y-3 p-4 rounded-xl bg-white border border-amber-200/80 shadow-xs">
              <div>
                <label class="block text-xs font-bold text-amber-900 uppercase tracking-wider flex items-center gap-2">
                  <i class="fas fa-th-large text-amber-700"></i>
                  Top 4 Summary Highlight Cards
                </label>
                <p class="text-[11px] text-slate-500 mt-0.5">
                  Customize the 4 primary metric cards displayed across the top of the service details page.
                </p>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-3.5">
                <div
                  v-for="(card, cIdx) in customMetricsRows"
                  :key="cIdx"
                  class="p-3 rounded-xl bg-amber-50/30 border border-amber-200/70 space-y-2.5"
                >
                  <div class="flex items-center justify-between text-xs font-bold text-amber-950">
                    <span class="flex items-center gap-1.5">
                      <span class="w-5 h-5 rounded-full bg-amber-200 text-amber-900 flex items-center justify-center text-[10px]">{{ cIdx + 1 }}</span>
                      <span>Card {{ cIdx + 1 }}: {{ card.label || `Highlight ${cIdx + 1}` }}</span>
                    </span>
                    <i :class="card.icon || 'fas fa-info-circle'" class="text-amber-700"></i>
                  </div>
                  <div class="grid grid-cols-2 gap-2">
                    <div>
                      <label class="block text-[10px] font-bold text-slate-500 uppercase">Card Label</label>
                      <input
                        v-model="card.label"
                        type="text"
                        placeholder="e.g. Coverage / Locations"
                        class="w-full px-2.5 py-1.5 text-xs bg-white border border-slate-200 rounded-lg focus:ring-1 focus:ring-amber-500 outline-none text-slate-800"
                      />
                    </div>
                    <div>
                      <label class="block text-[10px] font-bold text-slate-500 uppercase">Primary Value</label>
                      <input
                        v-model="card.value"
                        type="text"
                        placeholder="e.g. 5 Key Districts (6 Warehouses)"
                        class="w-full px-2.5 py-1.5 text-xs bg-white border border-slate-200 rounded-lg focus:ring-1 focus:ring-amber-500 outline-none text-slate-800"
                      />
                    </div>
                  </div>
                  <div class="grid grid-cols-2 gap-2">
                    <div>
                      <label class="block text-[10px] font-bold text-slate-500 uppercase">Subtext (Optional)</label>
                      <input
                        v-model="card.subtext"
                        type="text"
                        placeholder="e.g. Managed by RDB"
                        class="w-full px-2.5 py-1.5 text-xs bg-white border border-slate-200 rounded-lg focus:ring-1 focus:ring-amber-500 outline-none text-slate-800"
                      />
                    </div>
                    <div>
                      <label class="block text-[10px] font-bold text-slate-500 uppercase">FontAwesome Icon</label>
                      <input
                        v-model="card.icon"
                        type="text"
                        placeholder="e.g. fas fa-warehouse"
                        class="w-full px-2.5 py-1.5 text-xs bg-white border border-slate-200 rounded-lg focus:ring-1 focus:ring-amber-500 outline-none text-slate-800"
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                Center / Operational Locations (Districts or Summary)
              </label>
              <input
                v-model="form.locations"
                type="text"
                placeholder="e.g. Polonnaruwa, Anuradhapura, Monaragala, Kilinochchi, Mannar"
                class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
              />
              <p class="text-[11px] text-slate-400 mt-1">Summary of covered districts or regions</p>
            </div>

            <!-- Warehouse / Center Locations Table Builder -->
            <div class="space-y-3 pt-3 border-t border-amber-200/70">
              <div class="flex items-center justify-between">
                <div>
                  <label class="block text-xs font-bold text-amber-900 uppercase tracking-wider flex items-center gap-2">
                    <i class="fas fa-table-list text-amber-700"></i>
                    Warehouse / Center Locations Table
                    <span class="text-amber-700/80 font-normal">({{ centerLocationRows.length }} {{ centerLocationRows.length === 1 ? 'entry' : 'entries' }})</span>
                  </label>
                  <p class="text-[11px] text-slate-500 mt-0.5">
                    Build structured warehouse location rows with address, capacity in metric tons (MT), and direct contact numbers.
                  </p>
                </div>
                <button
                  type="button"
                  @click="addCenterLocationRow"
                  class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-amber-800 hover:text-amber-900 bg-amber-100 hover:bg-amber-200/80 rounded-xl border border-amber-300/80 transition shadow-xs"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                  </svg>
                  + Add Center Location
                </button>
              </div>

              <!-- Repeater Rows -->
              <div class="space-y-3">
                <div
                  v-for="(row, idx) in centerLocationRows"
                  :key="idx"
                  class="p-3.5 rounded-2xl bg-white border border-amber-200/80 shadow-xs space-y-3 relative group"
                >
                  <div class="flex items-center justify-between">
                    <div class="flex items-center gap-2">
                      <span class="w-6 h-6 rounded-full bg-amber-100 text-amber-800 text-xs font-bold flex items-center justify-center shrink-0">
                        {{ idx + 1 }}
                      </span>
                      <span class="text-xs font-bold text-slate-700">
                        {{ row.warehouseName || row.district ? `${row.warehouseName || 'Location'} (${row.district || 'Unassigned'})` : `Center Location #${idx + 1}` }}
                      </span>
                    </div>

                    <button
                      v-if="centerLocationRows.length > 1"
                      type="button"
                      @click="removeCenterLocationRow(idx)"
                      class="text-xs font-semibold text-slate-400 hover:text-rose-600 p-1.5 rounded-lg hover:bg-rose-50 transition flex items-center gap-1"
                      title="Remove this location"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                      </svg>
                      <span class="text-[11px] hidden sm:inline">Remove</span>
                    </button>
                  </div>

                  <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-3">
                    <!-- District -->
                    <div class="sm:col-span-1 lg:col-span-3">
                      <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">
                        District *
                      </label>
                      <input
                        v-model="row.district"
                        type="text"
                        placeholder="e.g. Polonnaruwa"
                        class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                      />
                    </div>

                    <!-- Location -->
                    <div class="sm:col-span-1 lg:col-span-4">
                      <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">
                        Location *
                      </label>
                      <input
                        v-model="row.warehouseName"
                        type="text"
                        placeholder="e.g. Gal-Oya Central Silo Complex"
                        class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                      />
                    </div>

                    <!-- Storage Capacity (MT) -->
                    <div class="sm:col-span-1 lg:col-span-2">
                      <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">
                        Storage Capacity (MT)
                      </label>
                      <input
                        v-model="row.storageCapacity"
                        type="text"
                        placeholder="e.g. 5,000"
                        class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                      />
                    </div>

                    <!-- Contact Number -->
                    <div class="sm:col-span-1 lg:col-span-3">
                      <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">
                        Contact Number
                      </label>
                      <input
                        v-model="row.contactNumber"
                        type="text"
                        placeholder="e.g. 027-2245890"
                        class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                      />
                    </div>

                    <!-- Address (Full Width within card) -->
                    <div class="col-span-full">
                      <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">
                        Address
                      </label>
                      <input
                        v-model="row.address"
                        type="text"
                        placeholder="e.g. Minneriya Road, Gal-Oya Junction, Polonnaruwa"
                        class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                      />
                    </div>
                  </div>
                </div>

                <div class="pt-1">
                  <button
                    type="button"
                    @click="addCenterLocationRow"
                    class="w-full py-2.5 border-2 border-dashed border-amber-300/80 hover:border-amber-400 rounded-2xl text-xs font-bold text-amber-800 hover:text-amber-900 bg-amber-50/40 hover:bg-amber-100/60 transition flex items-center justify-center gap-2"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                    </svg>
                    + Add Center Location Row
                  </button>
                </div>
              </div>
            </div>

            <!-- Services & Facilities Provided with List Builder Mode -->
            <div class="space-y-2">
              <div class="flex items-center justify-between">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                  Services &amp; Facilities Provided
                  <span class="text-slate-400 font-normal ml-1">
                    ({{ isServicesListMode ? `${servicesProvidedPoints.filter(p => p.trim()).length} facilities` : 'Multi-line / text' }})
                  </span>
                </label>
                <button
                  type="button"
                  @click="toggleServicesFieldMode"
                  class="text-[11px] font-semibold text-amber-800 hover:text-amber-900 transition flex items-center gap-1"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                  </svg>
                  {{ isServicesListMode ? 'Switch to Multi-line / Text' : 'Switch to Points Builder' }}
                </button>
              </div>

              <!-- List Builder Mode -->
              <div v-if="isServicesListMode" class="space-y-2">
                <div
                  v-for="(point, idx) in servicesProvidedPoints"
                  :key="idx"
                  class="flex items-center gap-2"
                >
                  <span class="w-6 h-6 rounded-full bg-amber-100 border border-amber-300 text-amber-800 text-xs font-bold flex items-center justify-center shrink-0">
                    {{ idx + 1 }}
                  </span>
                  <input
                    v-model="servicesProvidedPoints[idx]"
                    @paste="handlePointPaste($event, servicesProvidedPoints, idx)"
                    type="text"
                    placeholder="e.g. Post-Harvest Facilities (Drying, Cleaning & Testing)"
                    class="flex-1 px-3.5 py-2 text-sm bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                  />
                  <button
                    v-if="servicesProvidedPoints.length > 1"
                    @click="removePoint(servicesProvidedPoints, idx)"
                    type="button"
                    class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition"
                    title="Remove item"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </div>
                <div class="flex items-center justify-between pt-1">
                  <button
                    type="button"
                    @click="addPoint(servicesProvidedPoints)"
                    class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-amber-800 hover:text-amber-900 bg-amber-100 hover:bg-amber-200/80 rounded-xl border border-amber-300 transition"
                  >
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                    </svg>
                    + Add Facility Item
                  </button>
                </div>
              </div>

              <!-- Raw Text Mode (Multi-line separated, preserves commas inside parentheses) -->
              <div v-else>
                <textarea
                  v-model="form.servicesProvided"
                  rows="4"
                  placeholder="e.g. Safe and Quality Storage Facilities&#10;Post-Harvest Facilities (Drying, Cleaning & Testing)&#10;Warehouse Receipt Financing (WRF)"
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
                ></textarea>
                <p class="text-[11px] text-slate-400 mt-1">Enter each facility or service on a new line (one item per line).</p>
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                Managing Partner &amp; Supervision
              </label>
              <input
                v-model="form.implementationArrangements"
                type="text"
                placeholder="e.g. Managed by Regional Development Bank (RDB) under supervision of District Secretaries"
                class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-amber-500 focus:border-amber-500 outline-none transition text-slate-800"
              />
            </div>
          </div>

          <!-- 5. DETAILED SPECIFICATIONS (SHARED) -->
          <div class="bg-slate-50/70 rounded-2xl p-4 border border-slate-200/80 space-y-5">
            <div class="flex items-center justify-between">
              <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider flex items-center gap-2">
                <span class="w-2 h-2 rounded-full bg-slate-400"></span>
                Guidelines &amp; Program Specifications
              </h3>
              <span class="text-[11px] text-slate-400 font-medium">Multiple points render as verified bullet lists on public portal</span>
            </div>

            <!-- 1. Target Beneficiaries -->
            <div class="space-y-2">
              <div class="flex items-center justify-between">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                  Target Beneficiaries
                  <span class="text-slate-400 font-normal ml-1">
                    ({{ isBeneficiariesListMode ? `${beneficiariesPoints.filter(p => p.trim()).length} criteria` : 'Multi-line text' }})
                  </span>
                </label>
                <button
                  type="button"
                  @click="toggleFieldMode('beneficiaries')"
                  class="text-[11px] font-semibold text-[#008795] hover:text-[#006071] transition flex items-center gap-1"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                  </svg>
                  {{ isBeneficiariesListMode ? 'Switch to Multi-line Text' : 'Switch to Points Builder' }}
                </button>
              </div>

              <!-- List Builder Mode -->
              <div v-if="isBeneficiariesListMode" class="space-y-2">
                <div
                  v-for="(point, idx) in beneficiariesPoints"
                  :key="idx"
                  class="flex items-center gap-2"
                >
                  <span class="w-6 h-6 rounded-full bg-cyan-50 border border-cyan-200 text-[#008795] text-xs font-bold flex items-center justify-center shrink-0">
                    {{ idx + 1 }}
                  </span>
                  <input
                    v-model="beneficiariesPoints[idx]"
                    @paste="handlePointPaste($event, beneficiariesPoints, idx)"
                    type="text"
                    placeholder="e.g. Registered MSMEs, Farmers, Women Entrepreneurs, Small Rice Millers"
                    class="flex-1 px-3.5 py-2 text-sm bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <button
                    v-if="beneficiariesPoints.length > 1"
                    @click="removePoint(beneficiariesPoints, idx)"
                    type="button"
                    class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition"
                    title="Remove criterion"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </div>
                <div class="flex items-center justify-between pt-1">
                  <button
                    type="button"
                    @click="addPoint(beneficiariesPoints)"
                    class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-[#008795] hover:text-[#006071] bg-cyan-50/80 hover:bg-cyan-100 rounded-xl border border-cyan-200/70 transition"
                  >
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                    </svg>
                    + Add Beneficiary Point
                  </button>
                  <span class="text-[11px] text-slate-400">Paste multiple lines to automatically split points</span>
                </div>
              </div>

              <!-- Multi-line Textarea Mode -->
              <div v-else>
                <textarea
                  v-model="form.beneficiaries"
                  rows="3"
                  placeholder="Enter target beneficiaries (each line renders as a verified bullet point on the public portal)..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                ></textarea>
                <p class="text-[11px] text-slate-400 mt-1">Each line renders as a bullet item on the public portal.</p>
              </div>
            </div>

            <!-- 2. Program Purpose & Objectives -->
            <div class="space-y-2">
              <div class="flex items-center justify-between">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                  Scheme Purpose &amp; Objectives
                  <span class="text-slate-400 font-normal ml-1">
                    ({{ isPurposeListMode ? `${purposePoints.filter(p => p.trim()).length} objectives` : 'Multi-line text' }})
                  </span>
                </label>
                <button
                  type="button"
                  @click="toggleFieldMode('purpose')"
                  class="text-[11px] font-semibold text-[#008795] hover:text-[#006071] transition flex items-center gap-1"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                  </svg>
                  {{ isPurposeListMode ? 'Switch to Multi-line Text' : 'Switch to Points Builder' }}
                </button>
              </div>

              <!-- List Builder Mode -->
              <div v-if="isPurposeListMode" class="space-y-2">
                <div
                  v-for="(point, idx) in purposePoints"
                  :key="idx"
                  class="flex items-center gap-2"
                >
                  <span class="w-6 h-6 rounded-full bg-cyan-50 border border-cyan-200 text-[#008795] text-xs font-bold flex items-center justify-center shrink-0">
                    {{ idx + 1 }}
                  </span>
                  <input
                    v-model="purposePoints[idx]"
                    @paste="handlePointPaste($event, purposePoints, idx)"
                    type="text"
                    placeholder="e.g. Provide working capital facilities to revitalize MSMEs..."
                    class="flex-1 px-3.5 py-2 text-sm bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <button
                    v-if="purposePoints.length > 1"
                    @click="removePoint(purposePoints, idx)"
                    type="button"
                    class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition"
                    title="Remove objective"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </div>
                <div class="flex items-center justify-between pt-1">
                  <button
                    type="button"
                    @click="addPoint(purposePoints)"
                    class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-[#008795] hover:text-[#006071] bg-cyan-50/80 hover:bg-cyan-100 rounded-xl border border-cyan-200/70 transition"
                  >
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                    </svg>
                    + Add Objective
                  </button>
                  <span class="text-[11px] text-slate-400">Paste multiple lines to automatically split points</span>
                </div>
              </div>

              <!-- Multi-line Textarea Mode -->
              <div v-else>
                <textarea
                  v-model="form.purpose"
                  rows="3"
                  placeholder="Describe the scheme's main purpose and policy objectives (each line renders as a verified point on public portal)..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                ></textarea>
                <p class="text-[11px] text-slate-400 mt-1">Each line renders as a bullet item on the public portal.</p>
              </div>
            </div>

            <!-- 3. Eligibility & Document Requirements -->
            <div class="space-y-2">
              <div class="flex items-center justify-between">
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                  Eligibility &amp; Document Requirements
                  <span class="text-slate-400 font-normal ml-1">
                    ({{ isRequirementsListMode ? `${requirementsPoints.filter(p => p.trim()).length} requirements` : 'Multi-line text' }})
                  </span>
                </label>
                <button
                  type="button"
                  @click="toggleFieldMode('requirements')"
                  class="text-[11px] font-semibold text-[#008795] hover:text-[#006071] transition flex items-center gap-1"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                  </svg>
                  {{ isRequirementsListMode ? 'Switch to Multi-line Text' : 'Switch to Points Builder' }}
                </button>
              </div>

              <!-- List Builder Mode -->
              <div v-if="isRequirementsListMode" class="space-y-2">
                <div
                  v-for="(point, idx) in requirementsPoints"
                  :key="idx"
                  class="flex items-center gap-2"
                >
                  <span class="w-6 h-6 rounded-full bg-cyan-50 border border-cyan-200 text-[#008795] text-xs font-bold flex items-center justify-center shrink-0">
                    {{ idx + 1 }}
                  </span>
                  <input
                    v-model="requirementsPoints[idx]"
                    @paste="handlePointPaste($event, requirementsPoints, idx)"
                    type="text"
                    placeholder="e.g. Valid Business Registration (BR) copy..."
                    class="flex-1 px-3.5 py-2 text-sm bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                  />
                  <button
                    v-if="requirementsPoints.length > 1"
                    @click="removePoint(requirementsPoints, idx)"
                    type="button"
                    class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition"
                    title="Remove requirement"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </div>
                <div class="flex items-center justify-between pt-1">
                  <button
                    type="button"
                    @click="addPoint(requirementsPoints)"
                    class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-[#008795] hover:text-[#006071] bg-cyan-50/80 hover:bg-cyan-100 rounded-xl border border-cyan-200/70 transition"
                  >
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                    </svg>
                    + Add Requirement
                  </button>
                  <span class="text-[11px] text-slate-400">Paste multiple lines to automatically split points</span>
                </div>
              </div>

              <!-- Multi-line Textarea Mode -->
              <div v-else>
                <textarea
                  v-model="form.eligibility"
                  rows="3"
                  placeholder="List eligibility criteria and documentation requirements (each line renders as a verified requirement on public portal)..."
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                ></textarea>
                <p class="text-[11px] text-slate-400 mt-1">Each line renders as a verified requirement on public portal.</p>
              </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Related Initiatives / Programs
                </label>
                <input
                  v-model="form.otherInitiatives"
                  type="text"
                  placeholder="e.g. Accelerated Paddy Purchasing Program - Yala Season 2026"
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                />
              </div>

              <div>
                <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Contact Information / Helpdesk
                </label>
                <input
                  v-model="form.contactInfo"
                  type="text"
                  placeholder="e.g. Department of Development Finance or RDB District Desks"
                  class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
                />
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                Brief Summary Description *
              </label>
              <textarea
                v-model="form.description"
                rows="3"
                :required="activeLang === 'en'"
                placeholder="Enter a concise description shown on catalog cards..."
                class="w-full px-4 py-2.5 text-sm bg-white border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800"
              ></textarea>
            </div>
          </div>

          <!-- 5B. DYNAMIC CUSTOM SECTIONS BUILDER (AVAILABLE FOR BOTH LOAN & OTHER) -->
          <div class="bg-indigo-50/40 rounded-2xl p-5 border border-indigo-100 space-y-4">
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-xs font-bold text-indigo-900 uppercase tracking-wider flex items-center gap-2">
                  <i class="fas fa-layer-group text-indigo-600"></i>
                  Custom Sections Builder (Optional)
                  <span class="text-indigo-600 font-normal">({{ customSectionRows.length }} {{ customSectionRows.length === 1 ? 'section' : 'sections' }})</span>
                </h3>
                <p class="text-[11px] text-slate-500 mt-0.5">
                  Add dynamic scheme-specific sections (e.g. "Special Terms", "Collateral Details", "Subsidy Formula") rendered on the public portal.
                </p>
              </div>
              <button
                type="button"
                @click="addCustomSection"
                class="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-bold text-indigo-700 hover:text-indigo-800 bg-indigo-100 hover:bg-indigo-200/80 rounded-xl border border-indigo-200 transition shadow-xs"
              >
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4" />
                </svg>
                + Add Custom Section
              </button>
            </div>

            <!-- Repeater for Custom Sections -->
            <div v-if="customSectionRows.length > 0" class="space-y-4">
              <div
                v-for="(sec, sIdx) in customSectionRows"
                :key="sIdx"
                class="p-4 rounded-xl bg-white border border-indigo-100 shadow-xs space-y-3"
              >
                <div class="flex items-center justify-between">
                  <div class="flex items-center gap-2">
                    <span class="w-6 h-6 rounded-full bg-indigo-100 text-indigo-800 text-xs font-bold flex items-center justify-center shrink-0">
                      {{ sIdx + 1 }}
                    </span>
                    <span class="text-xs font-bold text-slate-800">
                      {{ sec.title || `Custom Section #${sIdx + 1}` }}
                    </span>
                    <span class="px-2 py-0.5 text-[10px] font-semibold rounded-full bg-slate-100 text-slate-600 uppercase">
                      {{ sec.type }}
                    </span>
                  </div>

                  <div class="flex items-center gap-1">
                    <button
                      type="button"
                      @click="moveCustomSectionUp(sIdx)"
                      :disabled="sIdx === 0"
                      class="p-1.5 text-slate-400 hover:text-slate-700 disabled:opacity-30 rounded hover:bg-slate-100 transition"
                      title="Move Up"
                    >
                      <i class="fas fa-chevron-up text-xs"></i>
                    </button>
                    <button
                      type="button"
                      @click="moveCustomSectionDown(sIdx)"
                      :disabled="sIdx === customSectionRows.length - 1"
                      class="p-1.5 text-slate-400 hover:text-slate-700 disabled:opacity-30 rounded hover:bg-slate-100 transition"
                      title="Move Down"
                    >
                      <i class="fas fa-chevron-down text-xs"></i>
                    </button>
                    <button
                      type="button"
                      @click="removeCustomSection(sIdx)"
                      class="p-1.5 text-slate-400 hover:text-rose-600 rounded hover:bg-rose-50 transition ml-1"
                      title="Delete Section"
                    >
                      <i class="fas fa-trash-alt text-xs"></i>
                    </button>
                  </div>
                </div>

                <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  <div class="sm:col-span-2">
                    <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Section Title *</label>
                    <input
                      v-model="sec.title"
                      type="text"
                      placeholder="e.g. Special Concessionary Terms & Conditions"
                      class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition text-slate-800"
                    />
                  </div>
                  <div>
                    <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider mb-1">Display Format</label>
                    <select
                      v-model="sec.type"
                      class="w-full px-3 py-2 text-xs bg-slate-50/50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition text-slate-800"
                    >
                      <option value="bullets">Bullet Points Checklist</option>
                      <option value="callout">Highlighted Callout Card</option>
                      <option value="text">Standard Text Paragraph</option>
                    </select>
                  </div>
                </div>

                <!-- Bullets Mode -->
                <div v-if="sec.type === 'bullets'" class="space-y-2 pt-2 border-t border-slate-100">
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider">Bullet Items</label>
                  <div
                    v-for="(item, itmIdx) in sec.items"
                    :key="itmIdx"
                    class="flex items-center gap-2"
                  >
                    <span class="w-5 h-5 rounded-full bg-slate-100 text-slate-600 text-[10px] font-bold flex items-center justify-center shrink-0">
                      {{ itmIdx + 1 }}
                    </span>
                    <input
                      v-model="sec.items[itmIdx]"
                      type="text"
                      placeholder="e.g. Refinance facility provided directly through Central Bank of Sri Lanka"
                      class="flex-1 px-3 py-1.5 text-xs bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none text-slate-800"
                    />
                    <button
                      v-if="sec.items.length > 1"
                      @click="removeCustomSectionItem(sec, itmIdx)"
                      type="button"
                      class="p-1.5 text-slate-400 hover:text-rose-600 rounded hover:bg-rose-50 transition"
                      title="Remove item"
                    >
                      <i class="fas fa-trash-alt text-[11px]"></i>
                    </button>
                  </div>
                  <div class="pt-1">
                    <button
                      type="button"
                      @click="addCustomSectionItem(sec)"
                      class="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-bold text-indigo-700 bg-indigo-50 hover:bg-indigo-100 rounded-lg border border-indigo-200 transition"
                    >
                      <i class="fas fa-plus text-[10px]"></i> Add Bullet Item
                    </button>
                  </div>
                </div>

                <!-- Callout or Text Mode -->
                <div v-else class="space-y-1.5 pt-2 border-t border-slate-100">
                  <label class="block text-[11px] font-bold text-slate-600 uppercase tracking-wider">
                    {{ sec.type === 'callout' ? 'Callout Content Text' : 'Section Paragraph Content' }}
                  </label>
                  <textarea
                    v-model="sec.content"
                    rows="3"
                    placeholder="Enter section text content..."
                    class="w-full px-3 py-2 text-xs bg-white border border-slate-200 rounded-xl focus:ring-2 focus:ring-indigo-500 outline-none text-slate-800"
                  ></textarea>
                </div>
              </div>
            </div>

            <!-- Empty state for custom sections -->
            <div v-else class="text-center py-4 bg-white/60 rounded-xl border border-dashed border-indigo-200 text-xs text-slate-500">
              No custom sections added yet. Click "+ Add Custom Section" above to add scheme-specific subsections.
            </div>
          </div>

          <!-- 6. OPERATIONAL GUIDELINES (PDF) UPLOAD -->
          <div class="space-y-3 p-5 rounded-2xl bg-slate-50 border border-slate-200/80">
            <div class="flex items-center justify-between">
              <div>
                <label class="block text-xs font-bold text-slate-800 uppercase tracking-wider flex items-center gap-2">
                  <i class="fas fa-file-pdf text-red-500 text-sm"></i>
                  Operational Guidelines (PDF)
                </label>
                <p class="text-[11px] text-slate-500 mt-0.5">
                  Attach official guidelines, circular, or scheme manual (PDF format only, max 25MB)
                </p>
              </div>
              <span v-if="form.operationalGuidelineUrl || selectedGuidelineFile" class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-bold bg-teal-100 text-teal-800 border border-teal-200">
                <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                  <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
                </svg>
                PDF Attached
              </span>
            </div>

            <!-- Existing Guideline PDF Display (when not replacing with newly selected file) -->
            <div
              v-if="form.operationalGuidelineUrl && !selectedGuidelineFile"
              class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-4 rounded-xl bg-white border border-teal-200/80 shadow-xs"
            >
              <div class="flex items-center gap-3 min-w-0">
                <div class="w-10 h-10 rounded-xl bg-red-50 border border-red-100 text-red-600 flex items-center justify-center shrink-0">
                  <i class="fas fa-file-pdf text-lg"></i>
                </div>
                <div class="min-w-0">
                  <div class="text-xs font-bold text-slate-900 truncate" :title="form.operationalGuidelineFileName || getFileNameFromUrl(form.operationalGuidelineUrl)">
                    {{ form.operationalGuidelineFileName || getFileNameFromUrl(form.operationalGuidelineUrl) || 'Operational_Guidelines.pdf' }}
                  </div>
                  <div class="text-[11px] text-teal-700 font-medium flex items-center gap-2 mt-0.5">
                    <span>Uploaded Guideline</span>
                    <span>&bull;</span>
                    <a
                      :href="getGuidelineDownloadUrl(form.operationalGuidelineUrl)"
                      target="_blank"
                      download
                      class="text-[#008795] hover:text-[#006071] underline font-semibold flex items-center gap-1"
                    >
                      <span>Preview / Download</span>
                      <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
                      </svg>
                    </a>
                  </div>
                </div>
              </div>

              <div class="flex items-center gap-2 self-end sm:self-center shrink-0">
                <button
                  type="button"
                  @click="triggerGuidelineFileInput"
                  class="px-3 py-1.5 rounded-lg border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50 hover:border-slate-300 transition flex items-center gap-1.5"
                >
                  <svg class="w-3.5 h-3.5 text-slate-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12" />
                  </svg>
                  Replace PDF
                </button>
                <button
                  type="button"
                  @click="removeGuidelineFile"
                  class="px-3 py-1.5 rounded-lg border border-red-200 text-xs font-semibold text-red-600 hover:bg-red-50 transition flex items-center gap-1.5"
                  title="Remove this PDF guideline"
                >
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                  Remove
                </button>
              </div>
            </div>

            <!-- Newly Selected File Preview (Ready to upload on save) -->
            <div
              v-else-if="selectedGuidelineFile"
              class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 p-4 rounded-xl bg-teal-50/60 border border-teal-300 shadow-xs"
            >
              <div class="flex items-center gap-3 min-w-0">
                <div class="w-10 h-10 rounded-xl bg-teal-100 text-teal-700 flex items-center justify-center shrink-0">
                  <i class="fas fa-file-pdf text-lg"></i>
                </div>
                <div class="min-w-0">
                  <div class="text-xs font-bold text-slate-900 truncate" :title="selectedGuidelineFile.name">
                    {{ selectedGuidelineFile.name }}
                  </div>
                  <div class="text-[11px] text-teal-800 font-medium flex items-center gap-2 mt-0.5">
                    <span>{{ formatBytes(selectedGuidelineFile.size) }}</span>
                    <span>&bull;</span>
                    <span class="text-amber-700 font-semibold">Ready to upload on save</span>
                  </div>
                </div>
              </div>

              <div class="flex items-center gap-2 self-end sm:self-center shrink-0">
                <button
                  type="button"
                  @click="triggerGuidelineFileInput"
                  class="px-3 py-1.5 rounded-lg border border-teal-200 text-xs font-semibold text-teal-800 hover:bg-teal-100 transition"
                >
                  Change
                </button>
                <button
                  type="button"
                  @click="cancelSelectedGuidelineFile"
                  class="px-3 py-1.5 rounded-lg border border-red-200 text-xs font-semibold text-red-600 hover:bg-red-50 transition"
                >
                  Cancel
                </button>
              </div>
            </div>

            <!-- Empty Dropzone / File Picker (when no PDF attached and none selected) -->
            <div
              v-else
              @click="triggerGuidelineFileInput"
              class="border-2 border-dashed border-slate-200 hover:border-[#008795] rounded-xl p-5 text-center cursor-pointer bg-white hover:bg-cyan-50/20 transition-all group"
            >
              <div class="w-10 h-10 mx-auto rounded-full bg-slate-100 group-hover:bg-cyan-100 text-slate-500 group-hover:text-[#008795] flex items-center justify-center transition-colors mb-2">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                </svg>
              </div>
              <p class="text-xs font-bold text-slate-700 group-hover:text-[#008795] transition-colors mb-0.5">
                Click to select Operational Guidelines PDF
              </p>
              <p class="text-[11px] text-slate-400 mb-0">
                Adobe Acrobat Document (.pdf) up to 25 MB
              </p>
            </div>

            <!-- Hidden Actual File Input -->
            <input
              type="file"
              ref="guidelineFileInput"
              accept=".pdf,application/pdf"
              @change="onGuidelineFileSelected"
              class="hidden"
            />
          </div>

          <!-- 7. PUBLISH / 3-STATE STATUS SELECTOR -->
          <div class="space-y-2 pt-1">
            <div class="flex items-center justify-between">
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                Publication Status *
              </label>
              <span class="text-[11px] text-slate-400 font-medium">Controls public portal visibility &amp; action state</span>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
              <!-- ACTIVE -->
              <label
                :class="[
                  'relative flex items-start gap-3 p-3.5 rounded-2xl border cursor-pointer transition-all',
                  form.status === 'ACTIVE'
                    ? 'bg-emerald-50/70 border-emerald-500 ring-2 ring-emerald-500/20 shadow-sm'
                    : 'bg-white border-slate-200 hover:border-slate-300 hover:bg-slate-50/50'
                ]"
              >
                <input
                  type="radio"
                  name="scheme-status"
                  v-model="form.status"
                  value="ACTIVE"
                  class="sr-only"
                />
                <span class="text-lg leading-none mt-0.5 select-none">🟢</span>
                <div class="min-w-0 flex-1">
                  <div class="text-xs font-bold" :class="form.status === 'ACTIVE' ? 'text-emerald-800' : 'text-slate-800'">
                    Active
                  </div>
                  <div class="text-[11px] text-slate-500 mt-0.5 leading-snug">
                    Published &amp; clickable on public portal
                  </div>
                </div>
              </label>

              <!-- COMING_SOON -->
              <label
                :class="[
                  'relative flex items-start gap-3 p-3.5 rounded-2xl border cursor-pointer transition-all',
                  form.status === 'COMING_SOON'
                    ? 'bg-amber-50/70 border-amber-500 ring-2 ring-amber-500/20 shadow-sm'
                    : 'bg-white border-slate-200 hover:border-slate-300 hover:bg-slate-50/50'
                ]"
              >
                <input
                  type="radio"
                  name="scheme-status"
                  v-model="form.status"
                  value="COMING_SOON"
                  class="sr-only"
                />
                <span class="text-lg leading-none mt-0.5 select-none">🟡</span>
                <div class="min-w-0 flex-1">
                  <div class="text-xs font-bold" :class="form.status === 'COMING_SOON' ? 'text-amber-800' : 'text-slate-800'">
                    Coming Soon
                  </div>
                  <div class="text-[11px] text-slate-500 mt-0.5 leading-snug">
                    Upcoming teaser &amp; non-clickable details
                  </div>
                </div>
              </label>

              <!-- DRAFT -->
              <label
                :class="[
                  'relative flex items-start gap-3 p-3.5 rounded-2xl border cursor-pointer transition-all',
                  form.status === 'DRAFT'
                    ? 'bg-slate-100/90 border-slate-400 ring-2 ring-slate-400/20 shadow-sm'
                    : 'bg-white border-slate-200 hover:border-slate-300 hover:bg-slate-50/50'
                ]"
              >
                <input
                  type="radio"
                  name="scheme-status"
                  v-model="form.status"
                  value="DRAFT"
                  class="sr-only"
                />
                <span class="text-lg leading-none mt-0.5 select-none">⚪</span>
                <div class="min-w-0 flex-1">
                  <div class="text-xs font-bold" :class="form.status === 'DRAFT' ? 'text-slate-800' : 'text-slate-700'">
                    Draft
                  </div>
                  <div class="text-[11px] text-slate-500 mt-0.5 leading-snug">
                    Hidden from public portal
                  </div>
                </div>
              </label>
            </div>
          </div>

          <!-- 8. PUBLIC CARD BADGES (OTHER BADGE TOGGLE) -->
          <div class="space-y-2 pt-1">
            <div class="flex items-center justify-between">
              <label class="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                Public Card Badges
              </label>
              <span class="text-[11px] text-slate-400 font-medium">Controls highlight badges displayed on the public card</span>
            </div>

            <label
              :class="[
                'relative flex items-center justify-between p-3.5 rounded-2xl border cursor-pointer transition-all select-none',
                form.showOtherBadge
                  ? 'bg-amber-50/70 border-amber-500 ring-2 ring-amber-500/20 shadow-sm'
                  : 'bg-white border-slate-200 hover:border-slate-300 hover:bg-slate-50/50'
              ]"
            >
              <div class="flex items-center gap-3 min-w-0">
                <span class="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-extrabold bg-amber-100 text-amber-800 border border-amber-300 uppercase tracking-wider shadow-2xs">
                  OTHER
                </span>
                <div>
                  <div class="text-xs font-bold" :class="form.showOtherBadge ? 'text-amber-800' : 'text-slate-800'">
                    Show "OTHER" Badge on Card
                  </div>
                  <div class="text-[11px] text-slate-500 mt-0.5 leading-snug">
                    Displays the prominent amber "OTHER" badge on top of this scheme card on public pages
                  </div>
                </div>
              </div>

              <!-- Toggle Switch -->
              <div class="relative inline-flex items-center shrink-0 ml-4">
                <input
                  type="checkbox"
                  v-model="form.showOtherBadge"
                  class="sr-only peer"
                />
                <div class="w-11 h-6 bg-slate-200 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-slate-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-amber-500"></div>
              </div>
            </label>
          </div>

          </div>
          </form>

          <!-- STICKY FOOTER ACTIONS -->
          <div class="flex gap-3 px-6 py-4 sm:px-7 border-t border-slate-100 bg-slate-50/60 shrink-0">
            <button
              type="button"
              @click="closeModal"
              class="flex-1 px-4 py-2.5 border border-slate-200 bg-white text-slate-600 rounded-2xl font-bold hover:bg-slate-100 transition cursor-pointer"
            >
              {{ t('common.cancel') }}
            </button>
            <button
              type="submit"
              form="manageSchemeForm"
              class="flex-1 px-4 py-2.5 bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white rounded-2xl font-bold transition shadow-md shadow-cyan-900/15 cursor-pointer"
            >
              {{ isEdit ? t('common.saveChanges') : (form.schemeType === 'SERVICE' ? t('schemes.createServiceBtn') : t('schemes.createLoanBtn')) }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- UNIFIED DELETE CONFIRMATION MODAL -->
    <ConfirmDeleteModal
      :show="showDeleteModal"
      :title="`Delete ${schemeToDelete?.schemeType === 'SERVICE' ? 'Service' : 'Financing Scheme'}?`"
      :message="`Are you sure you want to permanently delete this ${schemeToDelete?.schemeType === 'SERVICE' ? 'institutional service' : 'development financing scheme'}?`"
      :item-name="schemeToDelete?.title || ''"
      :item-meta="schemeToDelete ? `${schemeToDelete.category || 'Scheme'} • ${schemeToDelete.schemeType === 'SERVICE' ? 'Institutional Service' : (schemeToDelete.maxAmount || '')}` : ''"
      :is-deleting="isDeleting"
      @cancel="closeDeleteModal"
      @confirm="confirmDeleteScheme"
    />
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import axios from '../axiosInstance';
import { useAuthStore } from '../Stores/authStore';
import { useToastStore } from '../Stores/toastStore';
import ConfirmDeleteModal from './ConfirmDeleteModal.vue';
import TrilingualTabs from './TrilingualTabs.vue';
import { translateFieldsBatch, lookupGlossaryTerm } from '../Services/translateService';

const { t } = useI18n();
const authStore = useAuthStore();
const toast = useToastStore();

// Main Reactive State
const schemes = ref([]);
const loading = ref(false);
const showModal = ref(false);
const isEdit = ref(false);
const editingId = ref(null);
const activeLang = ref('en');
const isTranslating = ref(false);

// Search & Filtering State
const searchQuery = ref('');
const selectedTypeFilter = ref('ALL');
const selectedCategoryFilter = ref('All Categories');
const pageSize = ref(5);
const currentPage = ref(1);

// Delete Modal Reactive States
const showDeleteModal = ref(false);
const schemeToDelete = ref(null);
const isDeleting = ref(false);

// Helper to clean accidental citation artifacts (e.g. [cite: ...], 【...】)
const cleanCitations = (str) => {
  if (!str || typeof str !== 'string') return str;
  return str
    .replace(/\[cite:\s*[^\]]+\]/gi, '')
    .replace(/【[^】]+】/g, '')
    .replace(/\s{2,}/g, ' ')
    .trim();
};

// Common PFIs quick-select list
const commonBanks = [
  "Bank of Ceylon",
  "People's Bank",
  "Commercial Bank of Ceylon PLC",
  "Hatton National Bank PLC",
  "Sampath Bank PLC",
  "Seylan Bank PLC",
  "DFCC Bank PLC",
  "National Development Bank PLC",
  "Nations Trust Bank PLC",
  "Regional Development Bank",
  "Sanasa Development Bank PLC",
  "Pan Asia Banking Corporation PLC",
  "Union Bank of Colombo PLC",
  "State Mortgage and Investment Bank",
  "Cargills Bank PLC",
  "Amana Bank PLC"
];

const selectedBanks = ref([]);
const customBankInput = ref('');

const toggleBank = (bank) => {
  const idx = selectedBanks.value.indexOf(bank);
  if (idx >= 0) {
    selectedBanks.value.splice(idx, 1);
  } else {
    selectedBanks.value.push(bank);
  }
};

const addCustomBank = () => {
  const trimmed = cleanCitations(customBankInput.value);
  if (trimmed && !selectedBanks.value.includes(trimmed)) {
    selectedBanks.value.push(trimmed);
  }
  customBankInput.value = '';
};

const removeBank = (index) => {
  selectedBanks.value.splice(index, 1);
};

// 4 Custom Highlight Cards for Institutional Services (OTHER)
const defaultCustomMetrics = () => [
  { label: 'Coverage / Locations', value: '', subtext: '', icon: 'fas fa-map-marked-alt' },
  { label: 'Managing Partner', value: '', subtext: '', icon: 'fas fa-landmark' },
  { label: 'Supervision', value: '', subtext: '', icon: 'fas fa-user-shield' },
  { label: 'Core Facilities', value: '', subtext: '', icon: 'fas fa-warehouse' }
];

const customMetricsRows = ref(defaultCustomMetrics());

const parseCustomMetrics = (raw) => {
  const defaults = defaultCustomMetrics();
  if (!raw) return defaults;
  let list = [];
  if (Array.isArray(raw)) {
    list = raw;
  } else if (typeof raw === 'string') {
    const trimmed = raw.trim();
    if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
      try {
        const parsed = JSON.parse(trimmed);
        if (Array.isArray(parsed)) list = parsed;
      } catch (e) {}
    }
  }
  if (!list.length) return defaults;
  return list.map((item, idx) => ({
    label: item.label || defaults[idx]?.label || `Highlight ${idx + 1}`,
    value: item.value || '',
    subtext: item.subtext || '',
    icon: item.icon || defaults[idx]?.icon || 'fas fa-info-circle'
  }));
};

// Dynamic Custom Sections Builder State
const customSectionRows = ref([]);

const parseCustomSections = (raw) => {
  if (!raw) return [];
  let list = [];
  if (Array.isArray(raw)) {
    list = raw;
  } else if (typeof raw === 'string') {
    const trimmed = raw.trim();
    if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
      try {
        const parsed = JSON.parse(trimmed);
        if (Array.isArray(parsed)) list = parsed;
      } catch (e) {}
    }
  }
  return list.map(s => ({
    title: s.title || '',
    type: s.type || 'bullets',
    items: Array.isArray(s.items) && s.items.length ? s.items : [''],
    content: s.content || ''
  }));
};

const addCustomSection = () => {
  customSectionRows.value.push({
    title: '',
    type: 'bullets',
    items: [''],
    content: ''
  });
};

const removeCustomSection = (idx) => {
  customSectionRows.value.splice(idx, 1);
};

const moveCustomSectionUp = (idx) => {
  if (idx <= 0) return;
  const temp = customSectionRows.value[idx];
  customSectionRows.value[idx] = customSectionRows.value[idx - 1];
  customSectionRows.value[idx - 1] = temp;
};

const moveCustomSectionDown = (idx) => {
  if (idx >= customSectionRows.value.length - 1) return;
  const temp = customSectionRows.value[idx];
  customSectionRows.value[idx] = customSectionRows.value[idx + 1];
  customSectionRows.value[idx + 1] = temp;
};

const addCustomSectionItem = (section) => {
  if (!section.items) section.items = [];
  section.items.push('');
};

const removeCustomSectionItem = (section, itemIdx) => {
  if (section.items.length > 1) {
    section.items.splice(itemIdx, 1);
  } else {
    section.items[0] = '';
  }
};

// Services Provided Points Builder
const servicesProvidedPoints = ref(['']);
const isServicesListMode = ref(true);

const toggleServicesFieldMode = () => {
  isServicesListMode.value = !isServicesListMode.value;
  if (isServicesListMode.value) {
    servicesProvidedPoints.value = parseServicesProvided(form.value.servicesProvided);
  } else {
    form.value.servicesProvided = listToRaw(servicesProvidedPoints.value);
  }
};

const defaultForm = () => {
  const defaultCatGlossary = lookupGlossaryTerm('MSME Revitalization') || { si: '', ta: '' };
  return {
    schemeType: 'LOAN',
    title: '',
    titleSi: '',
    titleTa: '',
    category: 'MSME Revitalization',
    categorySi: defaultCatGlossary.si,
    categoryTa: defaultCatGlossary.ta,
    maxAmount: '',
    maxAmountSi: '',
    maxAmountTa: '',
    maxLoanSubtext: '',
    maxLoanSubtextSi: '',
    maxLoanSubtextTa: '',
    interestRate: '',
    interestRateSi: '',
    interestRateTa: '',
    interestSubtext: '',
    interestSubtextSi: '',
    interestSubtextTa: '',
    subsidyDetails: '',
    subsidyDetailsSi: '',
    subsidyDetailsTa: '',
    subsidyBadge: '',
    subsidyBadgeSi: '',
    subsidyBadgeTa: '',
    rateFootnote: '',
    rateFootnoteSi: '',
    rateFootnoteTa: '',
    natureOfLoan: '',
    natureOfLoanSi: '',
    natureOfLoanTa: '',
    repaymentPeriod: '',
    repaymentPeriodSi: '',
    repaymentPeriodTa: '',
    repaymentSubtext: '',
    repaymentSubtextSi: '',
    repaymentSubtextTa: '',
    gracePeriod: '',
    gracePeriodSi: '',
    gracePeriodTa: '',
    graceSubtext: '',
    graceSubtextSi: '',
    graceSubtextTa: '',
    gracePeriodLabel: '',
    gracePeriodLabelSi: '',
    gracePeriodLabelTa: '',
    beneficiaries: '',
    beneficiariesSi: '',
    beneficiariesTa: '',
    requirements: '',
    requirementsSi: '',
    requirementsTa: '',
    locations: '',
    locationsSi: '',
    locationsTa: '',
    servicesProvided: '',
    servicesProvidedSi: '',
    servicesProvidedTa: '',
    implementationArrangements: '',
    implementationArrangementsSi: '',
    implementationArrangementsTa: '',
    centerLocationsTable: [],
    locationsTable: [],
    customMetrics: [],
    customSections: [],
    otherInitiatives: '',
    otherInitiativesSi: '',
    otherInitiativesTa: '',
    contactInfo: '',
    contactInfoSi: '',
    contactInfoTa: '',
    operationalGuidelineUrl: '',
    operationalGuidelineFileName: '',
    purpose: '',
    purposeSi: '',
    purposeTa: '',
    eligibility: '',
    eligibilitySi: '',
    eligibilityTa: '',
    participatingBanks: '',
    participatingBanksSi: '',
    participatingBanksTa: '',
    description: '',
    descriptionSi: '',
    descriptionTa: '',
    icon: 'fas fa-hand-holding-usd',
    showOtherBadge: false,
    status: 'ACTIVE',
    active: true
  };
};

const form = ref(defaultForm());

const hasSchemeSinhala = computed(() =>
  Boolean(
    form.value.titleSi?.trim() ||
    form.value.descriptionSi?.trim() ||
    form.value.beneficiariesSi?.trim() ||
    form.value.purposeSi?.trim()
  )
);

const hasSchemeTamil = computed(() =>
  Boolean(
    form.value.titleTa?.trim() ||
    form.value.descriptionTa?.trim() ||
    form.value.beneficiariesTa?.trim() ||
    form.value.purposeTa?.trim()
  )
);

watch(() => form.value.category, (newCat) => {
  const glossary = lookupGlossaryTerm(newCat);
  if (glossary) {
    form.value.categorySi = glossary.si;
    form.value.categoryTa = glossary.ta;
  }
});

const autoFillSchemeTranslations = async () => {
  if (isBeneficiariesListMode.value) {
    form.value.beneficiaries = listToRaw(beneficiariesPoints.value);
  }
  if (isPurposeListMode.value) {
    form.value.purpose = listToRaw(purposePoints.value);
  }
  if (isRequirementsListMode.value) {
    form.value.eligibility = listToRaw(requirementsPoints.value);
  }
  if (isServicesListMode.value) {
    form.value.servicesProvided = listToRaw(servicesProvidedPoints.value);
  }
  form.value.participatingBanks = selectedBanks.value.join(', ');

  const sourceFields = {
    title: form.value.title,
    category: form.value.category,
    description: form.value.description,
    maxAmount: form.value.maxAmount,
    maxLoanSubtext: form.value.maxLoanSubtext,
    interestRate: form.value.interestRate,
    interestSubtext: form.value.interestSubtext,
    subsidyBadge: form.value.subsidyBadge,
    rateFootnote: form.value.rateFootnote,
    natureOfLoan: form.value.natureOfLoan,
    repaymentPeriod: form.value.repaymentPeriod,
    repaymentSubtext: form.value.repaymentSubtext,
    gracePeriodLabel: form.value.gracePeriodLabel,
    gracePeriod: form.value.gracePeriod,
    graceSubtext: form.value.graceSubtext,
    beneficiaries: form.value.beneficiaries,
    purpose: form.value.purpose,
    eligibility: form.value.eligibility,
    otherInitiatives: form.value.otherInitiatives,
    contactInfo: form.value.contactInfo,
    participatingBanks: isOtherFacility(form.value) ? '' : form.value.participatingBanks,
    locations: isOtherFacility(form.value) ? form.value.locations : '',
    servicesProvided: isOtherFacility(form.value) ? form.value.servicesProvided : '',
    implementationArrangements: isOtherFacility(form.value) ? form.value.implementationArrangements : ''
  };

  if (!Object.values(sourceFields).some((v) => String(v || '').trim())) {
    toast.warning(t('trilingual.emptySourceWarning'));
    return;
  }

  isTranslating.value = true;
  try {
    const res = await translateFieldsBatch(sourceFields);
    Object.keys(sourceFields).forEach((key) => {
      if (res.si[key]) form.value[`${key}Si`] = res.si[key];
      if (res.ta[key]) form.value[`${key}Ta`] = res.ta[key];
    });

    const catGlossary = lookupGlossaryTerm(form.value.category);
    if (catGlossary) {
      form.value.categorySi = catGlossary.si;
      form.value.categoryTa = catGlossary.ta;
    }

    form.value.subsidyDetailsSi = form.value.subsidyBadgeSi;
    form.value.subsidyDetailsTa = form.value.subsidyBadgeTa;
    form.value.requirementsSi = form.value.eligibilitySi;
    form.value.requirementsTa = form.value.eligibilityTa;

    if (res.failed) {
      toast.error(res.errorMessage || t('trilingual.autoFillError'));
    } else if (res.partial || res.offline) {
      toast.warning(t('trilingual.autoFillPartial'));
    } else {
      toast.success(t('trilingual.autoFillSuccess'));
    }
  } catch (err) {
    console.error('Scheme translation failed:', err);
    toast.error(t('trilingual.autoFillError'));
  } finally {
    isTranslating.value = false;
  }
};

// Structured Center Locations Repeater State
const centerLocationRows = ref([
  { district: '', warehouseName: '', address: '', storageCapacity: '', contactNumber: '' }
]);

const parseCenterLocations = (raw) => {
  if (!raw) return [{ district: '', warehouseName: '', address: '', storageCapacity: '', contactNumber: '' }];
  let list = [];
  if (Array.isArray(raw)) {
    list = raw;
  } else if (typeof raw === 'string') {
    const trimmed = raw.trim();
    if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
      try {
        const parsed = JSON.parse(trimmed);
        if (Array.isArray(parsed)) list = parsed;
      } catch (e) {}
    }
  }
  if (!list.length) {
    return [{ district: '', warehouseName: '', address: '', storageCapacity: '', contactNumber: '' }];
  }
  return list.map(item => ({
    district: item.district || item.District || '',
    warehouseName: item.facilityName || item.facility_name || item.warehouseName || item.warehouse_name || item['Warehouse Name'] || item['Location'] || item.location || item.name || '',
    address: item.address || item.Address || '',
    storageCapacity: item.capacity || item.capacityMt || item.storageCapacity || item.storage_capacity || item['Storage Capacity (MT)'] || '',
    contactNumber: item.contactNumber || item.contact_number || item['Contact Number'] || item.phone || item.contact || ''
  }));
};

const addCenterLocationRow = () => {
  centerLocationRows.value.push({
    district: '',
    warehouseName: '',
    address: '',
    storageCapacity: '',
    contactNumber: ''
  });
};

const removeCenterLocationRow = (index) => {
  if (centerLocationRows.value.length > 1) {
    centerLocationRows.value.splice(index, 1);
  } else {
    centerLocationRows.value[0] = {
      district: '',
      warehouseName: '',
      address: '',
      storageCapacity: '',
      contactNumber: ''
    };
  }
};

// Guideline PDF File State & Helpers
const selectedGuidelineFile = ref(null);
const guidelineFileInput = ref(null);

const triggerGuidelineFileInput = () => {
  if (guidelineFileInput.value) {
    guidelineFileInput.value.click();
  }
};

const onGuidelineFileSelected = (e) => {
  const file = e.target?.files?.[0];
  if (!file) return;
  if (!file.name.toLowerCase().endsWith('.pdf') && file.type !== 'application/pdf') {
    toast.warning('Please select a valid PDF file for the Operational Guidelines.');
    if (e.target) e.target.value = '';
    return;
  }
  selectedGuidelineFile.value = file;
};

const cancelSelectedGuidelineFile = () => {
  selectedGuidelineFile.value = null;
  if (guidelineFileInput.value) guidelineFileInput.value.value = '';
};

const removeGuidelineFile = () => {
  form.value.operationalGuidelineUrl = '';
  form.value.operationalGuidelineFileName = '';
  selectedGuidelineFile.value = null;
  if (guidelineFileInput.value) guidelineFileInput.value.value = '';
};

const getFileNameFromUrl = (url) => {
  if (!url || typeof url !== 'string') return '';
  const parts = url.split('/');
  const raw = parts[parts.length - 1] || '';
  return raw.replace(/^\d+_/, '');
};

const getGuidelineDownloadUrl = (url) => {
  if (!url) return '#';
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  const apiBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8096';
  return `${apiBase.replace(/\/$/, '')}/${url.replace(/^\//, '')}`;
};

const formatBytes = (bytes) => {
  if (!bytes || isNaN(bytes)) return '0 B';
  if (bytes >= 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  if (bytes >= 1024) return (bytes / 1024).toFixed(0) + ' KB';
  return bytes + ' B';
};

// Helper to determine normalized 3-state status with backward compatibility
const getSchemeStatus = (scheme) => {
  if (!scheme) return 'ACTIVE';
  if (scheme.status && typeof scheme.status === 'string') {
    const s = scheme.status.trim().toUpperCase();
    if (['ACTIVE', 'COMING_SOON', 'DRAFT'].includes(s)) return s;
  }
  return scheme.active !== false ? 'ACTIVE' : 'DRAFT';
};

// Helper to determine if an entry is a non-loan institutional facility (OTHER)
const isOtherFacility = (scheme) => {
  if (!scheme) return false;
  const t = (scheme.schemeType || scheme.type || '').toUpperCase();
  return t === 'SERVICE' || t === 'OTHER';
};

const setSchemeType = (type) => {
  if (type === 'SERVICE' || type === 'OTHER') {
    form.value.schemeType = 'OTHER';
    if (form.value.icon === 'fas fa-hand-holding-usd') {
      form.value.icon = 'fas fa-warehouse';
    }
    if (form.value.category === 'MSME Revitalization') {
      form.value.category = 'Preservation & Storage';
    }
  } else {
    form.value.schemeType = 'LOAN';
    if (form.value.icon === 'fas fa-warehouse') {
      form.value.icon = 'fas fa-hand-holding-usd';
    }
  }
};

// Computed Stats
const activeCount = computed(() => schemes.value.filter(s => getSchemeStatus(s) === 'ACTIVE').length);
const comingSoonCount = computed(() => schemes.value.filter(s => getSchemeStatus(s) === 'COMING_SOON').length);
const draftCount = computed(() => schemes.value.filter(s => getSchemeStatus(s) === 'DRAFT').length);

const customCategories = computed(() => {
  const standard = [
    'Interest Subsidy Loan Schemes',
    'MSME Revitalization',
    'Agriculture & Livestock',
    'Green Energy',
    'Preservation & Storage'
  ];
  const found = schemes.value.map(s => s.category).filter(c => c && !standard.includes(c));
  return [...new Set(found)];
});

const getLocationsDisplay = (scheme) => {
  const locTable = scheme.center_locations_table || scheme.centerLocationsTable;
  if (locTable) {
    if (Array.isArray(locTable) && locTable.length > 0) {
      return `${locTable.length} Warehouses`;
    }
    if (typeof locTable === 'string') {
      try {
        const parsed = JSON.parse(locTable);
        if (Array.isArray(parsed) && parsed.length > 0) return `${parsed.length} Warehouses`;
      } catch (e) {}
    }
  }
  if (scheme.locations) {
    if (Array.isArray(scheme.locations) && scheme.locations.length > 0) {
      return `${scheme.locations.length} Districts`;
    }
    if (typeof scheme.locations === 'string') {
      try {
        const parsed = JSON.parse(scheme.locations);
        if (Array.isArray(parsed) && parsed.length > 0) return `${parsed.length} Districts`;
      } catch (e) {
        const parts = scheme.locations.split(',').map(s => s.trim()).filter(Boolean);
        if (parts.length > 0) return `${parts.length} Districts`;
      }
    }
  }
  return 'Island-wide';
};

// Real-Time Filtering Logic
const filteredSchemes = computed(() => {
  return schemes.value.filter(scheme => {
    // 1. Type match
    if (selectedTypeFilter.value !== 'ALL') {
      const isOther = isOtherFacility(scheme);
      if (selectedTypeFilter.value === 'SERVICE' || selectedTypeFilter.value === 'OTHER') {
        if (!isOther) return false;
      } else if (selectedTypeFilter.value === 'LOAN') {
        if (isOther) return false;
      }
    }

    // 2. Category match
    const matchesCategory =
      selectedCategoryFilter.value === 'All Categories' ||
      scheme.category === selectedCategoryFilter.value;

    if (!matchesCategory) return false;

    // 3. Search query match (title, category, and description)
    if (!searchQuery.value.trim()) return true;

    const query = searchQuery.value.toLowerCase().trim();
    const titleMatch =
      (scheme.title || '').toLowerCase().includes(query) ||
      (scheme.titleSi || '').toLowerCase().includes(query) ||
      (scheme.titleTa || '').toLowerCase().includes(query);
    const descMatch =
      (scheme.description || '').toLowerCase().includes(query) ||
      (scheme.descriptionSi || '').toLowerCase().includes(query) ||
      (scheme.descriptionTa || '').toLowerCase().includes(query);
    const catMatch =
      (scheme.category || '').toLowerCase().includes(query) ||
      (scheme.categorySi || '').toLowerCase().includes(query) ||
      (scheme.categoryTa || '').toLowerCase().includes(query);

    return titleMatch || descMatch || catMatch;
  });
});

// Dynamic Pagination Computation
const totalPages = computed(() => {
  return Math.ceil(filteredSchemes.value.length / pageSize.value) || 1;
});

const paginatedSchemes = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredSchemes.value.slice(start, start + pageSize.value);
});

const paginationStart = computed(() => {
  if (filteredSchemes.value.length === 0) return 0;
  return (currentPage.value - 1) * pageSize.value + 1;
});

const paginationEnd = computed(() => {
  return Math.min(currentPage.value * pageSize.value, filteredSchemes.value.length);
});

// Reset to page 1 whenever search, filter, or page size changes
watch([searchQuery, selectedTypeFilter, selectedCategoryFilter, pageSize], () => {
  currentPage.value = 1;
});

// If current page exceeds total pages, clamp it
watch(totalPages, (newTotal) => {
  if (currentPage.value > newTotal) {
    currentPage.value = newTotal;
  }
});

const resetFilters = () => {
  searchQuery.value = '';
  selectedTypeFilter.value = 'ALL';
  selectedCategoryFilter.value = 'All Categories';
  currentPage.value = 1;
};

// Data Fetching
const fetchSchemes = async () => {
  loading.value = true;
  try {
    const response = await axios.get('/api/v1/services', { params: { lang: 'en' } });
    schemes.value = response.data || [];
  } catch (error) {
    console.error('Failed to fetch schemes:', error);
    toast.error('Failed to load schemes.');
  } finally {
    loading.value = false;
  }
};

// Helper to stringify arrays for form inputs
const formatArrayField = (raw) => {
  if (!raw) return '';
  if (Array.isArray(raw)) return raw.join(', ');
  if (typeof raw === 'string') {
    try {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) return parsed.join(', ');
    } catch (e) {
      // not json, return as-is
    }
    return raw;
  }
  return String(raw);
};

// Modal Actions
// Dynamic Multi-Point Builder States
const beneficiariesPoints = ref(['']);
const purposePoints = ref(['']);
const requirementsPoints = ref(['']);

const isBeneficiariesListMode = ref(true);
const isPurposeListMode = ref(true);
const isRequirementsListMode = ref(true);

const parseRawToList = (raw) => {
  if (!raw) return [''];
  if (Array.isArray(raw)) {
    const cleaned = raw.map(s => String(s).trim()).filter(Boolean);
    return cleaned.length > 0 ? cleaned : [''];
  }
  if (typeof raw !== 'string' || !raw.trim()) return [''];
  const trimmed = raw.trim();
  if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed.map(s => String(s).trim()).filter(Boolean);
      }
    } catch {}
  }
  // Split ONLY by newlines (\r?\n) - NEVER split by commas (,)
  if (trimmed.includes('\n') || trimmed.includes('\r')) {
    const lines = trimmed
      .split(/\r?\n+/)
      .map(l => l.trim().replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, ''))
      .filter(Boolean);
    if (lines.length > 0) return lines;
  }
  if (/[\u2022\u25CF\u25E6•]/.test(trimmed)) {
    const parts = trimmed
      .split(/[\u2022\u25CF\u25E6•]/)
      .map(p => p.trim().replace(/^[-*?✓✔]\s*/, ''))
      .filter(Boolean);
    if (parts.length > 1) return parts;
  }
  if (trimmed.includes(';')) {
    const parts = trimmed.split(';').map(p => p.trim()).filter(Boolean);
    if (parts.length > 1) return parts;
  }
  // Single sentence with commas stays intact as ONE single bullet item
  return [trimmed.replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, '')];
};

const listToRaw = (list) => {
  if (!Array.isArray(list)) return '';
  return list.map(s => (s || '').trim()).filter(Boolean).join('\n');
};

const healParenthesesArray = (arr) => {
  if (!Array.isArray(arr)) return [];
  const merged = [];
  let buffer = '';
  for (const item of arr) {
    const s = String(item || '').trim();
    if (!s) continue;
    if (buffer) {
      buffer += ', ' + s;
      const opens = (buffer.match(/\(/g) || []).length;
      const closes = (buffer.match(/\)/g) || []).length;
      if (opens <= closes) {
        merged.push(buffer);
        buffer = '';
      }
    } else {
      const opens = (s.match(/\(/g) || []).length;
      const closes = (s.match(/\)/g) || []).length;
      if (opens > closes) {
        buffer = s;
      } else {
        merged.push(s);
      }
    }
  }
  if (buffer) {
    merged.push(buffer);
  }
  return merged;
};

const parseServicesProvided = (rawVal) => {
  if (!rawVal) return [''];

  if (Array.isArray(rawVal)) {
    const healed = healParenthesesArray(rawVal).map(s => String(s).trim()).filter(Boolean);
    return healed.length > 0 ? healed : [''];
  }

  if (typeof rawVal !== 'string' || !rawVal.trim()) return [''];
  const trimmed = rawVal.trim();

  if (trimmed.startsWith('[') && trimmed.endsWith(']')) {
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed) && parsed.length > 0) {
        const healed = healParenthesesArray(parsed).map(s => String(s).trim()).filter(Boolean);
        return healed.length > 0 ? healed : [''];
      }
    } catch {}
  }

  // 1. If multiline string, split by newlines (\r?\n)
  if (trimmed.includes('\n') || trimmed.includes('\r')) {
    const lines = trimmed
      .split(/\r?\n+/)
      .map(s => s.trim().replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, ''))
      .filter(Boolean);
    const healed = healParenthesesArray(lines);
    return healed.length > 0 ? healed : [''];
  }

  // 2. If semicolon separated
  if (trimmed.includes(';')) {
    const parts = trimmed
      .split(';')
      .map(s => s.trim().replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, ''))
      .filter(Boolean);
    const healed = healParenthesesArray(parts);
    return healed.length > 0 ? healed : [''];
  }

  // 3. If delimited by explicit bullet symbols (•, \u2022, etc.)
  if (/[\u2022\u25CF\u25E6•]/.test(trimmed)) {
    const points = trimmed
      .split(/[\u2022\u25CF\u25E6•]/)
      .map(p => p.trim().replace(/^[-*?✓✔]\s*/, '').replace(/^\d+[\.\)]\s*/, ''))
      .filter(Boolean);
    if (points.length > 1) {
      const healed = healParenthesesArray(points);
      return healed.length > 0 ? healed : [''];
    }
  }

  // 4. If comma separated, split ONLY on commas outside parentheses
  const items = [];
  let current = '';
  let depth = 0;
  for (let i = 0; i < trimmed.length; i++) {
    const char = trimmed[i];
    if (char === '(') depth++;
    else if (char === ')') depth = Math.max(0, depth - 1);

    if (char === ',' && depth === 0) {
      const clean = current.trim().replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, '');
      if (clean) items.push(clean);
      current = '';
    } else {
      current += char;
    }
  }
  const lastClean = current.trim().replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, '');
  if (lastClean) items.push(lastClean);

  const healed = healParenthesesArray(items);
  return healed.length > 0 ? healed : [trimmed.replace(/^[-•*?✓✔\u2022\u25E6\u25AA\u25CF]\s*/, '').replace(/^\d+[\.\)]\s*/, '')];
};

const addPoint = (targetList) => {
  targetList.push('');
};

const removePoint = (targetList, index) => {
  if (targetList.length > 1) {
    targetList.splice(index, 1);
  } else {
    targetList[0] = '';
  }
};

const handlePointPaste = (event, targetList, currentIndex) => {
  const pasteText = (event.clipboardData || window.clipboardData)?.getData('text') || '';
  if (pasteText.includes('\n') || /[\u2022\u25CF\u25E6•;]/.test(pasteText)) {
    event.preventDefault();
    const parsed = parseRawToList(pasteText);
    if (parsed.length > 0) {
      targetList.splice(currentIndex, 1, ...parsed);
    }
  }
};

const toggleFieldMode = (field) => {
  if (field === 'beneficiaries') {
    isBeneficiariesListMode.value = !isBeneficiariesListMode.value;
    if (isBeneficiariesListMode.value) {
      beneficiariesPoints.value = parseRawToList(form.value.beneficiaries);
    } else {
      form.value.beneficiaries = listToRaw(beneficiariesPoints.value);
    }
  } else if (field === 'purpose') {
    isPurposeListMode.value = !isPurposeListMode.value;
    if (isPurposeListMode.value) {
      purposePoints.value = parseRawToList(form.value.purpose);
    } else {
      form.value.purpose = listToRaw(purposePoints.value);
    }
  } else if (field === 'requirements') {
    isRequirementsListMode.value = !isRequirementsListMode.value;
    if (isRequirementsListMode.value) {
      requirementsPoints.value = parseRawToList(form.value.eligibility || form.value.requirements);
    } else {
      form.value.eligibility = listToRaw(requirementsPoints.value);
      form.value.requirements = form.value.eligibility;
    }
  }
};

const openAddModal = () => {
  isEdit.value = false;
  editingId.value = null;
  activeLang.value = 'en';
  selectedGuidelineFile.value = null;
  if (guidelineFileInput.value) guidelineFileInput.value.value = '';
  form.value = defaultForm();
  centerLocationRows.value = [{ district: '', warehouseName: '', address: '', storageCapacity: '', contactNumber: '' }];
  beneficiariesPoints.value = [''];
  purposePoints.value = [''];
  requirementsPoints.value = [''];
  servicesProvidedPoints.value = [''];
  selectedBanks.value = [];
  customBankInput.value = '';
  customMetricsRows.value = defaultCustomMetrics();
  customSectionRows.value = [];
  isBeneficiariesListMode.value = true;
  isPurposeListMode.value = true;
  isRequirementsListMode.value = true;
  isServicesListMode.value = true;
  showModal.value = true;
};

const openEditModal = (scheme) => {
  isEdit.value = true;
  editingId.value = scheme.id;
  activeLang.value = 'en';
  selectedGuidelineFile.value = null;
  if (guidelineFileInput.value) guidelineFileInput.value.value = '';
  const rawBeneficiaries = scheme.beneficiariesEn || scheme.beneficiaries || '';
  const rawPurpose = scheme.purposeEn || scheme.purpose || '';
  const rawRequirements = scheme.eligibilityEn || scheme.eligibility || scheme.requirementsEn || scheme.requirements || '';

  const rawCenterLocations = scheme.locationsTable || scheme.locations_table || scheme.center_locations_table || scheme.centerLocationsTable;
  centerLocationRows.value = parseCenterLocations(rawCenterLocations);

  beneficiariesPoints.value = parseRawToList(rawBeneficiaries);
  purposePoints.value = parseRawToList(rawPurpose);
  requirementsPoints.value = parseRawToList(rawRequirements);
  servicesProvidedPoints.value = parseServicesProvided(scheme.servicesProvidedEn || scheme.servicesProvided || scheme.services_provided);

  selectedBanks.value = (scheme.participatingBanksEn || scheme.participatingBanks || '')
    .split(/[,;\n]/)
    .map(b => b.trim())
    .filter(Boolean);
  customBankInput.value = '';

  customMetricsRows.value = parseCustomMetrics(scheme.customMetrics || scheme.custom_metrics);
  customSectionRows.value = parseCustomSections(scheme.customSections || scheme.custom_sections);

  isBeneficiariesListMode.value = true;
  isPurposeListMode.value = true;
  isRequirementsListMode.value = true;
  isServicesListMode.value = true;

  const baseCategory = scheme.categoryEn || scheme.category || 'MSME Revitalization';
  const catGlossary = lookupGlossaryTerm(baseCategory);
  const rawServicesSi = listToRaw(parseServicesProvided(scheme.servicesProvidedSi));
  const rawServicesTa = listToRaw(parseServicesProvided(scheme.servicesProvidedTa));

  form.value = {
    schemeType: scheme.schemeType || 'LOAN',
    title: scheme.titleEn || scheme.title || '',
    titleSi: scheme.titleSi || '',
    titleTa: scheme.titleTa || '',
    category: baseCategory,
    categorySi: scheme.categorySi || catGlossary?.si || '',
    categoryTa: scheme.categoryTa || catGlossary?.ta || '',
    maxAmount: scheme.maxAmountEn || scheme.maxAmount || '',
    maxAmountSi: scheme.maxAmountSi || '',
    maxAmountTa: scheme.maxAmountTa || '',
    maxLoanSubtext: scheme.maxLoanSubtextEn || scheme.maxLoanSubtext || scheme.max_loan_subtext || '',
    maxLoanSubtextSi: scheme.maxLoanSubtextSi || '',
    maxLoanSubtextTa: scheme.maxLoanSubtextTa || '',
    interestRate: scheme.interestRateEn || scheme.interestRate || '',
    interestRateSi: scheme.interestRateSi || '',
    interestRateTa: scheme.interestRateTa || '',
    interestSubtext: scheme.interestSubtextEn || scheme.interestSubtext || scheme.interest_subtext || '',
    interestSubtextSi: scheme.interestSubtextSi || '',
    interestSubtextTa: scheme.interestSubtextTa || '',
    subsidyDetails: (scheme.subsidyBadgeEn !== undefined && scheme.subsidyBadgeEn !== null)
      ? scheme.subsidyBadgeEn
      : ((scheme.subsidyBadge !== undefined && scheme.subsidyBadge !== null)
        ? scheme.subsidyBadge
        : (scheme.subsidy_badge !== undefined && scheme.subsidy_badge !== null
          ? scheme.subsidy_badge
          : (scheme.subsidyDetailsEn || scheme.subsidyDetails || scheme.subsidy_details || ''))),
    subsidyDetailsSi: scheme.subsidyBadgeSi || scheme.subsidyDetailsSi || '',
    subsidyDetailsTa: scheme.subsidyBadgeTa || scheme.subsidyDetailsTa || '',
    subsidyBadge: (scheme.subsidyBadgeEn !== undefined && scheme.subsidyBadgeEn !== null)
      ? scheme.subsidyBadgeEn
      : ((scheme.subsidyBadge !== undefined && scheme.subsidyBadge !== null)
        ? scheme.subsidyBadge
        : (scheme.subsidy_badge !== undefined && scheme.subsidy_badge !== null
          ? scheme.subsidy_badge
          : (scheme.subsidyDetailsEn || scheme.subsidyDetails || scheme.subsidy_details || ''))),
    subsidyBadgeSi: scheme.subsidyBadgeSi || scheme.subsidyDetailsSi || '',
    subsidyBadgeTa: scheme.subsidyBadgeTa || scheme.subsidyDetailsTa || '',
    rateFootnote: scheme.rateFootnoteEn || scheme.rateFootnote || scheme.rate_footnote || '',
    rateFootnoteSi: scheme.rateFootnoteSi || '',
    rateFootnoteTa: scheme.rateFootnoteTa || '',
    natureOfLoan: scheme.natureOfLoanEn || scheme.natureOfLoan || '',
    natureOfLoanSi: scheme.natureOfLoanSi || '',
    natureOfLoanTa: scheme.natureOfLoanTa || '',
    repaymentPeriod: scheme.repaymentPeriodEn || scheme.repaymentPeriod || '',
    repaymentPeriodSi: scheme.repaymentPeriodSi || '',
    repaymentPeriodTa: scheme.repaymentPeriodTa || '',
    repaymentSubtext: scheme.repaymentSubtextEn || scheme.repaymentSubtext || scheme.repayment_subtext || '',
    repaymentSubtextSi: scheme.repaymentSubtextSi || '',
    repaymentSubtextTa: scheme.repaymentSubtextTa || '',
    gracePeriod: scheme.gracePeriodEn || scheme.gracePeriod || '',
    gracePeriodSi: scheme.gracePeriodSi || '',
    gracePeriodTa: scheme.gracePeriodTa || '',
    graceSubtext: scheme.graceSubtextEn || scheme.graceSubtext || scheme.grace_subtext || '',
    graceSubtextSi: scheme.graceSubtextSi || '',
    graceSubtextTa: scheme.graceSubtextTa || '',
    gracePeriodLabel: scheme.gracePeriodLabelEn || scheme.gracePeriodLabel || scheme.grace_period_label || '',
    gracePeriodLabelSi: scheme.gracePeriodLabelSi || '',
    gracePeriodLabelTa: scheme.gracePeriodLabelTa || '',
    beneficiaries: rawBeneficiaries,
    beneficiariesSi: scheme.beneficiariesSi || '',
    beneficiariesTa: scheme.beneficiariesTa || '',
    requirements: rawRequirements,
    requirementsSi: scheme.eligibilitySi || scheme.requirementsSi || '',
    requirementsTa: scheme.eligibilityTa || scheme.requirementsTa || '',
    locations: formatArrayField(scheme.locationsEn || scheme.locations),
    locationsSi: formatArrayField(scheme.locationsSi),
    locationsTa: formatArrayField(scheme.locationsTa),
    servicesProvided: listToRaw(servicesProvidedPoints.value),
    servicesProvidedSi: rawServicesSi,
    servicesProvidedTa: rawServicesTa,
    implementationArrangements: scheme.implementationArrangementsEn || scheme.implementationArrangements || '',
    implementationArrangementsSi: scheme.implementationArrangementsSi || '',
    implementationArrangementsTa: scheme.implementationArrangementsTa || '',
    centerLocationsTable: rawCenterLocations || [],
    locationsTable: rawCenterLocations || [],
    customMetrics: scheme.customMetrics || scheme.custom_metrics || [],
    customSections: scheme.customSections || scheme.custom_sections || [],
    otherInitiatives: scheme.otherInitiativesEn || scheme.otherInitiatives || '',
    otherInitiativesSi: scheme.otherInitiativesSi || '',
    otherInitiativesTa: scheme.otherInitiativesTa || '',
    contactInfo: scheme.contactInfoEn || scheme.contactInfo || '',
    contactInfoSi: scheme.contactInfoSi || '',
    contactInfoTa: scheme.contactInfoTa || '',
    operationalGuidelineUrl: scheme.operationalGuidelineUrl || scheme.guidelineFileUrl || '',
    operationalGuidelineFileName: scheme.operationalGuidelineFileName || scheme.guidelineFileName || '',
    purpose: rawPurpose,
    purposeSi: scheme.purposeSi || '',
    purposeTa: scheme.purposeTa || '',
    eligibility: rawRequirements,
    eligibilitySi: scheme.eligibilitySi || scheme.requirementsSi || '',
    eligibilityTa: scheme.eligibilityTa || scheme.requirementsTa || '',
    participatingBanks: isOtherFacility(scheme) ? '' : (scheme.participatingBanksEn || scheme.participatingBanks || ''),
    participatingBanksSi: isOtherFacility(scheme) ? '' : (scheme.participatingBanksSi || ''),
    participatingBanksTa: isOtherFacility(scheme) ? '' : (scheme.participatingBanksTa || ''),
    description: scheme.descriptionEn || scheme.description || '',
    descriptionSi: scheme.descriptionSi || '',
    descriptionTa: scheme.descriptionTa || '',
    icon: scheme.icon || (isOtherFacility(scheme) ? 'fas fa-warehouse' : 'fas fa-hand-holding-usd'),
    showOtherBadge: Boolean(scheme.showOtherBadge || scheme.show_other_badge),
    status: getSchemeStatus(scheme),
    active: getSchemeStatus(scheme) !== 'DRAFT'
  };
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  selectedGuidelineFile.value = null;
};

const saveScheme = async () => {
  if (!form.value.title?.trim() || !form.value.description?.trim()) {
    activeLang.value = 'en';
    toast.warning('Please enter the required English title and summary description.');
    return;
  }
  if (!isOtherFacility(form.value) && (!form.value.maxAmount?.trim() || !form.value.interestRate?.trim())) {
    activeLang.value = 'en';
    toast.warning('Please enter the required English Max Loan Amount and Interest Rate.');
    return;
  }

  try {
    // Synchronize dynamic list builders to form properties
    if (isBeneficiariesListMode.value) {
      form.value.beneficiaries = listToRaw(beneficiariesPoints.value);
    }
    if (isPurposeListMode.value) {
      form.value.purpose = listToRaw(purposePoints.value);
    }
    if (isRequirementsListMode.value) {
      form.value.eligibility = listToRaw(requirementsPoints.value);
      form.value.requirements = form.value.eligibility;
    } else {
      if (!form.value.requirements && form.value.eligibility) {
        form.value.requirements = form.value.eligibility;
      }
      if (!form.value.eligibility && form.value.requirements) {
        form.value.eligibility = form.value.requirements;
      }
    }
    if (isServicesListMode.value) {
      form.value.servicesProvided = listToRaw(servicesProvidedPoints.value);
    }

    form.value.participatingBanks = selectedBanks.value.join(', ');

    const payload = { ...form.value };
    payload.showOtherBadge = Boolean(form.value.showOtherBadge);

    // Sanitize citation artifacts from all text inputs (EN, SI, TA)
    const trilingualCleanFields = [
      'title', 'category', 'maxAmount', 'maxLoanSubtext', 'interestRate',
      'interestSubtext', 'rateFootnote', 'natureOfLoan', 'repaymentPeriod',
      'repaymentSubtext', 'gracePeriod', 'graceSubtext', 'gracePeriodLabel',
      'description', 'purpose', 'beneficiaries', 'eligibility',
      'implementationArrangements', 'otherInitiatives', 'contactInfo',
      'participatingBanks'
    ];
    for (const f of trilingualCleanFields) {
      payload[f] = cleanCitations(payload[f] || '');
      payload[`${f}Si`] = cleanCitations(payload[`${f}Si`] || '');
      payload[`${f}Ta`] = cleanCitations(payload[`${f}Ta`] || '');
    }

    payload.requirements = payload.eligibility;
    payload.requirementsSi = payload.eligibilitySi;
    payload.requirementsTa = payload.eligibilityTa;

    const cleanedSubsidyBadge = cleanCitations(payload.subsidyBadge || '').trim();
    const cleanedSubsidyBadgeSi = cleanCitations(payload.subsidyBadgeSi || '').trim();
    const cleanedSubsidyBadgeTa = cleanCitations(payload.subsidyBadgeTa || '').trim();
    payload.subsidyBadge = cleanedSubsidyBadge;
    payload.subsidyBadgeSi = cleanedSubsidyBadgeSi;
    payload.subsidyBadgeTa = cleanedSubsidyBadgeTa;
    payload.subsidy_badge = cleanedSubsidyBadge;
    payload.subsidyDetails = cleanedSubsidyBadge;
    payload.subsidyDetailsSi = cleanedSubsidyBadgeSi;
    payload.subsidyDetailsTa = cleanedSubsidyBadgeTa;
    payload.subsidy_details = cleanedSubsidyBadge;
    payload.operationalCostNote = '';
    payload.operationalArrangements = '';
    payload.operational_arrangements = '';

    // Handle Operational Guideline PDF file upload if a new file was chosen
    if (selectedGuidelineFile.value) {
      const formData = new FormData();
      formData.append('file', selectedGuidelineFile.value);
      const uploadRes = await axios.post('/api/v1/services/upload-guideline', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      if (uploadRes.data?.url || uploadRes.data?.operationalGuidelineUrl) {
        const fileUrl = uploadRes.data.url || uploadRes.data.operationalGuidelineUrl;
        const fileName = uploadRes.data.fileName || uploadRes.data.operationalGuidelineFileName || selectedGuidelineFile.value.name;
        payload.operationalGuidelineUrl = fileUrl;
        payload.operationalGuidelineFileName = fileName;
        form.value.operationalGuidelineUrl = fileUrl;
        form.value.operationalGuidelineFileName = fileName;
      }
    } else {
      payload.operationalGuidelineUrl = form.value.operationalGuidelineUrl || null;
      payload.operationalGuidelineFileName = form.value.operationalGuidelineFileName || null;
    }

    // Format locations as JSON array string (EN, SI, TA)
    if (payload.locations && typeof payload.locations === 'string') {
      const locArray = payload.locations.split(',').map(s => cleanCitations(s)).filter(Boolean);
      payload.locations = locArray.length > 0 ? JSON.stringify(locArray) : null;
    }
    if (payload.locationsSi && typeof payload.locationsSi === 'string') {
      const locArraySi = payload.locationsSi.split(',').map(s => cleanCitations(s)).filter(Boolean);
      payload.locationsSi = locArraySi.length > 0 ? JSON.stringify(locArraySi) : null;
    } else {
      payload.locationsSi = null;
    }
    if (payload.locationsTa && typeof payload.locationsTa === 'string') {
      const locArrayTa = payload.locationsTa.split(',').map(s => cleanCitations(s)).filter(Boolean);
      payload.locationsTa = locArrayTa.length > 0 ? JSON.stringify(locArrayTa) : null;
    } else {
      payload.locationsTa = null;
    }

    // Format servicesProvided as clean array items (EN, SI, TA)
    const rawServices = isServicesListMode.value ? servicesProvidedPoints.value : form.value.servicesProvided;
    const srvArray = parseServicesProvided(rawServices)
      .map(s => cleanCitations(s).trim())
      .filter(Boolean);
    payload.servicesProvided = srvArray.length > 0 ? JSON.stringify(srvArray) : null;
    payload.services_provided = payload.servicesProvided;

    const srvArraySi = parseServicesProvided(form.value.servicesProvidedSi)
      .map(s => cleanCitations(s).trim())
      .filter(Boolean);
    payload.servicesProvidedSi = srvArraySi.length > 0 ? JSON.stringify(srvArraySi) : null;

    const srvArrayTa = parseServicesProvided(form.value.servicesProvidedTa)
      .map(s => cleanCitations(s).trim())
      .filter(Boolean);
    payload.servicesProvidedTa = srvArrayTa.length > 0 ? JSON.stringify(srvArrayTa) : null;

    // Serialize custom sections
    const validSections = customSectionRows.value
      .map(s => ({
        title: cleanCitations(s.title),
        type: s.type || 'bullets',
        items: Array.isArray(s.items) ? s.items.map(it => cleanCitations(it)).filter(Boolean) : [],
        content: cleanCitations(s.content)
      }))
      .filter(s => s.title && ((s.type === 'bullets' && s.items.length > 0) || (s.type !== 'bullets' && s.content)));
    payload.customSections = validSections.length > 0 ? validSections : null;

    // Default financial terms for non-loan institutional services and strictly remove banks
    if (isOtherFacility(payload)) {
      if (!payload.maxAmount) payload.maxAmount = 'N/A';
      if (!payload.interestRate) payload.interestRate = 'N/A';
      payload.participatingBanks = ''; // Strictly clear PFIs for Institutional Services

      const validMetrics = customMetricsRows.value
        .map(m => ({
          label: cleanCitations(m.label),
          value: cleanCitations(m.value),
          subtext: cleanCitations(m.subtext),
          icon: (m.icon || 'fas fa-info-circle').trim()
        }))
        .filter(m => m.label || m.value);
      payload.customMetrics = validMetrics.length > 0 ? validMetrics : null;

      const validRows = centerLocationRows.value
        .map(r => ({
          district: cleanCitations(r.district || ''),
          warehouseName: cleanCitations(r.warehouseName || r.facilityName || ''),
          facilityName: cleanCitations(r.warehouseName || r.facilityName || ''),
          address: cleanCitations(r.address || ''),
          storageCapacity: cleanCitations(r.storageCapacity || r.capacity || ''),
          capacity: cleanCitations(r.storageCapacity || r.capacity || ''),
          contactNumber: cleanCitations(r.contactNumber || '')
        }))
        .filter(r => r.district || r.warehouseName || r.facilityName || r.address || r.storageCapacity || r.capacity || r.contactNumber);

      payload.center_locations_table = validRows;
      payload.centerLocationsTable = validRows;
      payload.locationsTable = validRows;

      // Auto populate locations summary if locations is empty
      if (!payload.locations && validRows.length > 0) {
        const uniqueDistricts = [...new Set(validRows.map(r => r.district).filter(Boolean))];
        if (uniqueDistricts.length > 0) {
          payload.locations = JSON.stringify(uniqueDistricts);
        }
      }
    } else {
      payload.customMetrics = null;
    }

    // Ensure status and active synchronization
    payload.status = form.value.status || (form.value.active !== false ? 'ACTIVE' : 'DRAFT');
    payload.active = payload.status !== 'DRAFT';

    const wasEdit = isEdit.value && editingId.value !== null;
    const savedTitle = payload.title || 'Scheme';
    if (wasEdit) {
      await axios.put(`/api/v1/services/${editingId.value}`, payload);
    } else {
      await axios.post('/api/v1/services', payload);
    }
    showModal.value = false;
    selectedGuidelineFile.value = null;
    await fetchSchemes();
    toast.success(wasEdit ? `"${savedTitle}" updated successfully!` : `"${savedTitle}" created and published!`);
  } catch (error) {
    console.error('Failed to save scheme:', error);
    toast.error(error.response?.data?.message || 'Failed to save scheme.');
  }
};

const cycleStatus = async (scheme) => {
  const current = getSchemeStatus(scheme);
  const next = current === 'ACTIVE' ? 'COMING_SOON' : current === 'COMING_SOON' ? 'DRAFT' : 'ACTIVE';
  try {
    const updatedPayload = {
      ...scheme,
      status: next,
      active: next !== 'DRAFT'
    };
    await axios.put(`/api/v1/services/${scheme.id}`, updatedPayload);
    await fetchSchemes();
    toast.success(`"${scheme.title}" status changed to ${next.replace('_', ' ')}.`);
  } catch (error) {
    console.error('Failed to cycle scheme status:', error);
    toast.error('Failed to update scheme status.');
  }
};

const toggleActiveStatus = async (scheme) => {
  await cycleStatus(scheme);
};

// Delete Modal Handlers
const openDeleteModal = (scheme) => {
  schemeToDelete.value = scheme;
  showDeleteModal.value = true;
};

const closeDeleteModal = () => {
  if (isDeleting.value) return;
  showDeleteModal.value = false;
  schemeToDelete.value = null;
};

const confirmDeleteScheme = async () => {
  if (!schemeToDelete.value) return;
  isDeleting.value = true;
  try {
    const deletedTitle = schemeToDelete.value.title;
    await axios.delete(`/api/v1/services/${schemeToDelete.value.id}`);
    schemes.value = schemes.value.filter((s) => s.id !== schemeToDelete.value.id);
    showDeleteModal.value = false;
    schemeToDelete.value = null;
    toast.success(`"${deletedTitle}" permanently deleted.`);
  } catch (error) {
    console.error('Failed to delete scheme:', error);
    toast.error('Failed to delete scheme.');
  } finally {
    isDeleting.value = false;
  }
};

onMounted(fetchSchemes);
</script>

<style scoped>
/* Subtle, slim custom scrollbar matching the UI */
.custom-scrollbar {
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 9999px;
  transition: background-color 0.2s ease;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: #008795;
}

/* Ensure sticky header background stays opaque across browsers */
thead.sticky th {
  background-color: #f1f5f9;
}
</style>
