<template>
  <div class="p-6 lg:p-8 bg-slate-50/60 min-h-screen">
    <div class="max-w-7xl mx-auto space-y-6">

      <!-- 1. HEADER & ACTIONS -->
      <div class="flex flex-col xl:flex-row xl:items-center xl:justify-between gap-6 pb-2">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-50 border border-cyan-200/80 text-cyan-800 text-xs font-bold uppercase tracking-wider mb-2">
            <span class="h-1.5 w-1.5 rounded-full bg-[#008795]"></span>
            DFD Security &amp; Compliance Audit
          </div>
          <h1 class="text-3xl lg:text-4xl font-extrabold text-slate-900 tracking-tight">
            System Audit Logs
          </h1>
          <p class="text-slate-500 mt-1 text-sm">
            Immutable administrative trail tracking authentication attempts, security lockouts, and content changes.
          </p>
        </div>

        <!-- Action Buttons -->
        <div class="flex flex-wrap items-center gap-3">
          <button
            @click="fetchData"
            :disabled="isLoading"
            class="inline-flex items-center gap-2 px-4 py-2.5 rounded-2xl bg-white border border-slate-200/80 hover:bg-slate-50 text-slate-700 text-xs font-bold shadow-sm transition-all"
            title="Refresh logs & statistics"
          >
            <svg
              :class="['w-4 h-4 text-slate-600', isLoading ? 'animate-spin' : '']"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
            <span>Refresh</span>
          </button>

          <button
            @click="exportCsv"
            :disabled="isExporting"
            class="inline-flex items-center gap-2 px-4 py-2.5 rounded-2xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-xs font-bold shadow-sm shadow-cyan-900/15 transition-all disabled:opacity-50"
            title="Export filtered records to CSV"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            <span>{{ isExporting ? 'Exporting...' : 'Export CSV' }}</span>
          </button>
        </div>
      </div>

      <!-- 2. SUMMARY STATS ROW -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <!-- KPI 1: Total Events -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-cyan-50 border border-cyan-100 flex items-center justify-center text-[#008795] shrink-0">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Total Events</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ stats.totalEvents || totalElements || 0 }}</span>
              <span class="text-[11px] font-bold text-cyan-700">Logged</span>
            </div>
          </div>
        </div>

        <!-- KPI 2: Successful Logins -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-emerald-50 border border-emerald-100 flex items-center justify-center text-emerald-600 shrink-0">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Successful Logins</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ stats.successfulLogins || 0 }}</span>
              <span class="text-[11px] font-bold text-emerald-600">Auth OK</span>
            </div>
          </div>
        </div>

        <!-- KPI 3: Failed / Blocked Attempts -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-rose-50 border border-rose-100 flex items-center justify-center text-rose-600 shrink-0">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Failed / Blocked</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ (stats.failedAttempts || 0) + (stats.lockedAttempts || 0) }}</span>
              <span class="text-[11px] font-bold text-rose-600">({{ stats.lockedAttempts || 0 }} Locked)</span>
            </div>
          </div>
        </div>

        <!-- KPI 4: Last Activity -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-amber-50 border border-amber-100 flex items-center justify-center text-amber-600 shrink-0">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
          <div class="overflow-hidden">
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Last Login Event</p>
            <div class="mt-0.5">
              <span class="text-xs font-mono font-bold text-slate-800 truncate block">
                {{ formatIpAddress(stats.lastLoginIp) }}
              </span>
              <span class="text-[10px] text-slate-400 font-medium">
                {{ formatDateTime(stats.lastLoginTime) || 'No logins recorded' }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 3. FILTER & SEARCH TOOLBAR -->
      <div class="bg-white rounded-3xl border border-slate-200/80 p-4 lg:p-5 shadow-sm space-y-4">
        <div class="flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
          
          <!-- Search input -->
          <div class="relative flex-1 max-w-lg">
            <span class="absolute inset-y-0 left-0 flex items-center pl-4 pointer-events-none text-slate-400">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
            </span>
            <input
              v-model="searchQuery"
              @keyup.enter="applySearch"
              type="text"
              placeholder="Search by username, IP address, action, or details..."
              class="w-full pl-10 pr-9 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800 placeholder-slate-400 font-medium"
            />
            <button
              v-if="searchQuery"
              @click="clearSearch"
              class="absolute inset-y-0 right-0 flex items-center pr-3 text-slate-400 hover:text-slate-600"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Status Filter Pills -->
          <div class="flex items-center gap-1.5 overflow-x-auto pb-1 md:pb-0">
            <button
              @click="setStatusFilter('')"
              :class="[
                'px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border shrink-0',
                selectedStatus === ''
                  ? 'bg-slate-900 text-white border-slate-900 shadow-sm'
                  : 'bg-slate-50 text-slate-600 border-slate-200 hover:bg-slate-100'
              ]"
            >
              All Statuses
            </button>
            <button
              @click="setStatusFilter('SUCCESS')"
              :class="[
                'px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border shrink-0 flex items-center gap-1.5',
                selectedStatus === 'SUCCESS'
                  ? 'bg-emerald-600 text-white border-emerald-600 shadow-sm'
                  : 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100'
              ]"
            >
              <span class="h-1.5 w-1.5 rounded-full bg-emerald-400"></span>
              Success
            </button>
            <button
              @click="setStatusFilter('FAILED')"
              :class="[
                'px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border shrink-0 flex items-center gap-1.5',
                selectedStatus === 'FAILED'
                  ? 'bg-rose-600 text-white border-rose-600 shadow-sm'
                  : 'bg-rose-50 text-rose-700 border-rose-200 hover:bg-rose-100'
              ]"
            >
              <span class="h-1.5 w-1.5 rounded-full bg-rose-400"></span>
              Failed
            </button>
            <button
              @click="setStatusFilter('WARNING')"
              :class="[
                'px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border shrink-0 flex items-center gap-1.5',
                selectedStatus === 'WARNING'
                  ? 'bg-amber-600 text-white border-amber-600 shadow-sm'
                  : 'bg-amber-50 text-amber-700 border-amber-200 hover:bg-amber-100'
              ]"
            >
              <span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>
              Locked / Warning
            </button>
          </div>
        </div>
      </div>

      <!-- 4. AUDIT LOGS TABLE CARD -->
      <div class="bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden flex flex-col">
        <!-- Error Banner -->
        <div v-if="error" class="bg-rose-50 border-b border-rose-200 text-rose-700 px-6 py-4 flex items-center justify-between text-xs font-bold">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5 text-rose-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <span>{{ error }}</span>
          </div>
          <button @click="fetchData" class="underline hover:text-rose-900">Retry</button>
        </div>

        <!-- Table Container -->
        <div class="overflow-x-auto min-h-[360px]">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="bg-slate-50/75 border-b border-slate-200/80 text-[11px] font-black uppercase tracking-wider text-slate-500">
                <th class="px-6 py-4">Timestamp</th>
                <th class="px-6 py-4">User / Principal</th>
                <th class="px-6 py-4">Action / Event</th>
                <th class="px-6 py-4 text-center">Status</th>
                <th class="px-6 py-4">IP Address &amp; Client</th>
                <th class="px-6 py-4 text-right">Details</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 text-xs">
              
              <!-- Loading Skeleton -->
              <tr v-if="isLoading" v-for="n in 6" :key="'skeleton-' + n" class="animate-pulse">
                <td class="px-6 py-4"><div class="h-4 bg-slate-200 rounded w-28"></div></td>
                <td class="px-6 py-4"><div class="h-4 bg-slate-200 rounded w-24"></div></td>
                <td class="px-6 py-4"><div class="h-5 bg-slate-200 rounded-full w-32"></div></td>
                <td class="px-6 py-4 text-center"><div class="h-5 bg-slate-200 rounded-full w-20 mx-auto"></div></td>
                <td class="px-6 py-4"><div class="h-4 bg-slate-200 rounded w-36"></div></td>
                <td class="px-6 py-4 text-right"><div class="h-4 bg-slate-200 rounded w-12 ml-auto"></div></td>
              </tr>

              <!-- Empty State -->
              <tr v-else-if="logs.length === 0">
                <td colspan="6" class="px-6 py-16 text-center text-slate-400">
                  <div class="flex flex-col items-center justify-center gap-3 max-w-sm mx-auto">
                    <div class="w-14 h-14 rounded-2xl bg-slate-100 flex items-center justify-center text-slate-300">
                      <svg class="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.8" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                      </svg>
                    </div>
                    <span class="font-bold text-slate-700 text-sm">No audit logs found</span>
                    <p class="text-xs text-slate-400">No events matched your current search filters or date range.</p>
                    <button
                      v-if="searchQuery || selectedStatus"
                      @click="resetFilters"
                      class="mt-2 px-4 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-bold rounded-xl transition"
                    >
                      Clear Filters
                    </button>
                  </div>
                </td>
              </tr>

              <!-- Log Rows -->
              <tr
                v-else
                v-for="log in logs"
                :key="log.id"
                class="hover:bg-slate-50/80 transition group"
              >
                <!-- 1. Timestamp -->
                <td class="px-6 py-4 whitespace-nowrap text-slate-600 font-mono text-[11px]">
                  {{ formatDateTime(log.timestamp) }}
                </td>

                <!-- 2. User / Principal -->
                <td class="px-6 py-4 whitespace-nowrap">
                  <div class="flex items-center gap-2.5">
                    <div class="w-7 h-7 rounded-lg bg-gradient-to-br from-[#003842] to-[#008795] flex items-center justify-center text-white text-[11px] font-black uppercase shadow-xs">
                      {{ (log.username || 'S')[0] }}
                    </div>
                    <div>
                      <span class="font-bold text-slate-800">{{ log.username || 'System' }}</span>
                      <span v-if="log.entityType" class="text-[10px] text-slate-400 block uppercase font-semibold">
                        {{ log.entityType }}
                      </span>
                    </div>
                  </div>
                </td>

                <!-- 3. Action / Event -->
                <td class="px-6 py-4 whitespace-nowrap">
                  <span
                    :class="[
                      'inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider border',
                      getActionClass(log.action)
                    ]"
                  >
                    <span :class="['h-1.5 w-1.5 rounded-full', getActionDotClass(log.action)]"></span>
                    {{ log.action }}
                  </span>
                </td>

                <!-- 4. Status Badge -->
                <td class="px-6 py-4 text-center whitespace-nowrap">
                  <span
                    :class="[
                      'inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-black uppercase tracking-wider border',
                      getStatusClass(log.status)
                    ]"
                  >
                    <svg v-if="log.status === 'SUCCESS'" class="w-3 h-3 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
                    </svg>
                    <svg v-else-if="log.status === 'FAILED'" class="w-3 h-3 text-rose-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                    <svg v-else class="w-3 h-3 text-amber-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                    </svg>
                    <span>{{ log.status }}</span>
                  </span>
                </td>

                <!-- 5. IP Address & Client -->
                <td class="px-6 py-4 whitespace-nowrap">
                  <div class="flex flex-col">
                    <span class="font-mono text-xs font-bold text-slate-800">{{ formatIpAddress(log.ipAddress) }}</span>
                    <span class="text-[10px] text-slate-400 font-medium">
                      {{ parseClient(log.userAgent) }}
                    </span>
                  </div>
                </td>

                <!-- 6. Details / Inspect -->
                <td class="px-6 py-4 text-right whitespace-nowrap">
                  <button
                    @click="inspectLog(log)"
                    class="px-2.5 py-1 rounded-xl bg-slate-100 hover:bg-[#008795] text-slate-600 hover:text-white text-[11px] font-bold transition-all"
                  >
                    View
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination Bar -->
        <div class="px-6 py-4 bg-slate-50/75 border-t border-slate-200/80 flex flex-col sm:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-3 text-xs text-slate-500">
            <span>Showing {{ pageStart }} - {{ pageEnd }} of {{ totalElements }} records</span>
            <span class="text-slate-300">•</span>
            <label class="flex items-center gap-1.5">
              <span>Per page:</span>
              <select
                v-model="pageSize"
                @change="onPageSizeChange"
                class="px-2 py-1 bg-white border border-slate-200 rounded-lg text-xs font-bold text-slate-700 outline-none focus:ring-1 focus:ring-[#008795]"
              >
                <option :value="10">10</option>
                <option :value="20">20</option>
                <option :value="50">50</option>
              </select>
            </label>
          </div>

          <div class="flex items-center gap-1.5">
            <button
              @click="goToPage(currentPage - 1)"
              :disabled="currentPage === 0 || isLoading"
              class="px-3 py-1.5 rounded-xl border border-slate-200 bg-white text-xs font-bold text-slate-600 hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition"
            >
              Previous
            </button>
            <span class="px-3 py-1.5 text-xs font-bold text-slate-700">
              Page {{ totalPages === 0 ? 0 : currentPage + 1 }} of {{ totalPages }}
            </span>
            <button
              @click="goToPage(currentPage + 1)"
              :disabled="currentPage >= totalPages - 1 || isLoading"
              class="px-3 py-1.5 rounded-xl border border-slate-200 bg-white text-xs font-bold text-slate-600 hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition"
            >
              Next
            </button>
          </div>
        </div>
      </div>

      <!-- 5. DETAILS INSPECT MODAL -->
      <div
        v-if="selectedLog"
        @click.self="selectedLog = null"
        class="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm px-4"
      >
        <div class="relative w-full max-w-2xl rounded-3xl bg-white border border-slate-200 p-6 sm:p-8 shadow-2xl overflow-hidden max-h-[90vh] flex flex-col">
          <!-- Modal Header -->
          <div class="flex items-center justify-between pb-4 border-b border-slate-100 shrink-0">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-cyan-50 border border-cyan-100 flex items-center justify-center text-[#008795]">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <div>
                <h3 class="text-base font-extrabold text-slate-900">Audit Event Details</h3>
                <p class="text-xs text-slate-400 font-mono">Record ID: #{{ selectedLog.id }}</p>
              </div>
            </div>
            <button
              @click="selectedLog = null"
              class="p-2 rounded-xl text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Modal Body -->
          <div class="py-5 overflow-y-auto space-y-4 text-xs flex-1">
            <div class="grid grid-cols-2 gap-4">
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Timestamp</span>
                <span class="font-mono font-bold text-slate-800">{{ formatDateTime(selectedLog.timestamp) }}</span>
              </div>
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Principal User</span>
                <span class="font-bold text-slate-800">{{ selectedLog.username || 'System' }}</span>
              </div>
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Action</span>
                <span class="font-mono font-extrabold text-cyan-800">{{ selectedLog.action }}</span>
              </div>
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Status</span>
                <span
                  :class="[
                    'inline-block px-2 py-0.5 rounded-full text-[10px] font-black uppercase tracking-wider mt-0.5',
                    getStatusClass(selectedLog.status)
                  ]"
                >
                  {{ selectedLog.status }}
                </span>
              </div>
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Client IP Address</span>
                <span class="font-mono font-bold text-slate-800">{{ formatIpAddress(selectedLog.ipAddress) }}</span>
              </div>
              <div class="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Entity Type</span>
                <span class="font-bold text-slate-800">{{ selectedLog.entityType || 'N/A' }}</span>
              </div>
            </div>

            <!-- Details Payload -->
            <div class="bg-slate-50 p-4 rounded-2xl border border-slate-100 space-y-1.5">
              <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Event Details / Narrative</span>
              <p class="font-mono text-slate-800 whitespace-pre-wrap leading-relaxed text-[11px] bg-white p-3 rounded-xl border border-slate-200/60">
                {{ selectedLog.details || 'No additional details logged.' }}
              </p>
            </div>

            <!-- Raw User Agent -->
            <div class="bg-slate-50 p-4 rounded-2xl border border-slate-100 space-y-1.5">
              <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">User-Agent Header</span>
              <p class="font-mono text-slate-600 break-all text-[11px] bg-white p-3 rounded-xl border border-slate-200/60">
                {{ selectedLog.userAgent || 'N/A' }}
              </p>
            </div>
          </div>

          <!-- Modal Footer -->
          <div class="pt-4 border-t border-slate-100 flex justify-end shrink-0">
            <button
              @click="selectedLog = null"
              class="px-5 py-2.5 rounded-2xl bg-slate-900 hover:bg-slate-800 text-white text-xs font-bold transition shadow-sm"
            >
              Close
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import axios from '../axiosInstance';

export default {
  name: 'AuditLogsView',
  setup() {
    const logs = ref([]);
    const stats = ref({
      totalEvents: 0,
      successfulLogins: 0,
      failedAttempts: 0,
      lockedAttempts: 0,
      lastLoginIp: '',
      lastLoginTime: null
    });

    const searchQuery = ref('');
    const selectedStatus = ref('');
    const currentPage = ref(0);
    const pageSize = ref(20);
    const totalElements = ref(0);
    const totalPages = ref(0);

    const isLoading = ref(false);
    const isExporting = ref(false);
    const error = ref(null);
    const selectedLog = ref(null);

    // Fetch paginated logs
    const fetchLogs = async () => {
      isLoading.value = true;
      error.value = null;
      try {
        const response = await axios.get('/api/admin/audit-logs', {
          params: {
            page: currentPage.value,
            size: pageSize.value,
            status: selectedStatus.value || undefined,
            search: searchQuery.value || undefined
          }
        });

        const data = response.data || {};
        const logList = data.logs || data.content || data.data || (Array.isArray(data) ? data : []);
        logs.value = Array.isArray(logList) ? logList : [];
        totalElements.value = data.totalElements ?? data.totalItems ?? logs.value.length;
        totalPages.value = data.totalPages ?? (totalElements.value > 0 ? Math.ceil(totalElements.value / pageSize.value) : 0);

        if (data.stats) {
          stats.value = { ...stats.value, ...data.stats };
        }
      } catch (err) {
        console.error('Failed to load audit logs:', err);
        error.value = 'Failed to load audit logs. Please verify your administrative permissions.';
      } finally {
        isLoading.value = false;
      }
    };

    // Fetch stats
    const fetchStats = async () => {
      try {
        const res = await axios.get('/api/admin/audit-logs/stats');
        if (res.data) {
          stats.value = res.data;
        }
      } catch (err) {
        console.warn('Failed to fetch audit log stats:', err);
      }
    };

    const fetchData = async () => {
      await Promise.all([fetchLogs(), fetchStats()]);
    };

    // Search and filters
    const applySearch = () => {
      currentPage.value = 0;
      fetchLogs();
    };

    const clearSearch = () => {
      searchQuery.value = '';
      currentPage.value = 0;
      fetchLogs();
    };

    const setStatusFilter = (status) => {
      selectedStatus.value = status;
      currentPage.value = 0;
      fetchLogs();
    };

    const resetFilters = () => {
      searchQuery.value = '';
      selectedStatus.value = '';
      currentPage.value = 0;
      fetchLogs();
    };

    const goToPage = (page) => {
      if (page >= 0 && page < totalPages.value) {
        currentPage.value = page;
        fetchLogs();
      }
    };

    const onPageSizeChange = () => {
      currentPage.value = 0;
      fetchLogs();
    };

    // CSV Export
    const exportCsv = async () => {
      isExporting.value = true;
      try {
        const res = await axios.get('/api/admin/audit-logs/export', {
          params: {
            status: selectedStatus.value || undefined,
            search: searchQuery.value || undefined
          },
          responseType: 'blob'
        });

        const blob = new Blob([res.data], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', `dfd-audit-logs-${new Date().toISOString().slice(0, 10)}.csv`);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
      } catch (err) {
        console.error('Failed to export CSV:', err);
        alert('Failed to export audit logs. Please try again.');
      } finally {
        isExporting.value = false;
      }
    };

    const inspectLog = (log) => {
      selectedLog.value = log;
    };

    // Formatters & helpers
    const formatDateTime = (dateStr) => {
      if (!dateStr) return '—';
      try {
        const d = new Date(dateStr);
        if (isNaN(d.getTime())) return dateStr;
        return d.toLocaleString('en-US', {
          year: 'numeric',
          month: 'short',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit',
          hour12: true
        });
      } catch {
        return dateStr;
      }
    };

    const formatIpAddress = (ip) => {
      if (!ip) return 'None';
      const cleanIp = String(ip).trim();
      if (cleanIp === '0:0:0:0:0:0:0:1' || cleanIp === '::1' || cleanIp === '127.0.0.1') {
        return '127.0.0.1 (Localhost)';
      }
      return cleanIp;
    };

    const parseClient = (ua) => {
      if (!ua) return 'Unknown Client';
      let browser = 'Browser';
      let os = 'OS';

      if (ua.includes('Edg/')) browser = 'Edge';
      else if (ua.includes('Chrome/')) browser = 'Chrome';
      else if (ua.includes('Safari/') && !ua.includes('Chrome/')) browser = 'Safari';
      else if (ua.includes('Firefox/')) browser = 'Firefox';
      else if (ua.includes('PostmanRuntime')) browser = 'Postman';
      else if (ua.includes('curl/')) browser = 'curl';

      if (ua.includes('Windows NT 10.0')) os = 'Windows';
      else if (ua.includes('Windows')) os = 'Windows';
      else if (ua.includes('Mac OS X')) os = 'macOS';
      else if (ua.includes('Android')) os = 'Android';
      else if (ua.includes('iPhone') || ua.includes('iPad')) os = 'iOS';
      else if (ua.includes('Linux')) os = 'Linux';

      return `${browser} on ${os}`;
    };

    const getStatusClass = (status) => {
      if (status === 'SUCCESS') {
        return 'bg-emerald-50 text-emerald-700 border-emerald-200/80';
      }
      if (status === 'FAILED') {
        return 'bg-rose-50 text-rose-700 border-rose-200/80';
      }
      return 'bg-amber-50 text-amber-700 border-amber-200/80';
    };

    const getActionClass = (action) => {
      if (!action) return 'bg-slate-100 text-slate-700 border-slate-200';
      const a = action.toUpperCase();
      if (a.includes('LOGIN_SUCCESS')) return 'bg-emerald-50 text-emerald-800 border-emerald-200/80';
      if (a.includes('LOGIN_FAILED') || a.includes('LOCKED')) return 'bg-rose-50 text-rose-800 border-rose-200/80';
      if (a.includes('CREATE') || a.includes('UPLOAD')) return 'bg-teal-50 text-teal-800 border-teal-200/80';
      if (a.includes('UPDATE')) return 'bg-cyan-50 text-cyan-800 border-cyan-200/80';
      if (a.includes('DELETE')) return 'bg-rose-50 text-rose-800 border-rose-200/80';
      return 'bg-slate-100 text-slate-700 border-slate-200';
    };

    const getActionDotClass = (action) => {
      if (!action) return 'bg-slate-400';
      const a = action.toUpperCase();
      if (a.includes('LOGIN_SUCCESS')) return 'bg-emerald-500';
      if (a.includes('LOGIN_FAILED') || a.includes('LOCKED')) return 'bg-rose-500';
      if (a.includes('CREATE') || a.includes('UPLOAD')) return 'bg-teal-500';
      if (a.includes('UPDATE')) return 'bg-cyan-500';
      if (a.includes('DELETE')) return 'bg-rose-500';
      return 'bg-slate-400';
    };

    const pageStart = computed(() => {
      if (totalElements.value === 0) return 0;
      return currentPage.value * pageSize.value + 1;
    });

    const pageEnd = computed(() => {
      return Math.min((currentPage.value + 1) * pageSize.value, totalElements.value);
    });

    onMounted(fetchData);

    return {
      logs,
      stats,
      searchQuery,
      selectedStatus,
      currentPage,
      pageSize,
      totalElements,
      totalPages,
      isLoading,
      isExporting,
      error,
      selectedLog,
      fetchData,
      applySearch,
      clearSearch,
      setStatusFilter,
      resetFilters,
      goToPage,
      onPageSizeChange,
      exportCsv,
      inspectLog,
      formatDateTime,
      formatIpAddress,
      parseClient,
      getStatusClass,
      getActionClass,
      getActionDotClass,
      pageStart,
      pageEnd
    };
  }
};
</script>