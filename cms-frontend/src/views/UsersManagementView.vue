<template>
  <div class="p-6 lg:p-8 bg-slate-50/60 min-h-screen font-sans">
    <div class="max-w-7xl mx-auto space-y-6">

      <!-- 1. HEADER & PRIMARY ACTION -->
      <div class="flex flex-col xl:flex-row xl:items-center xl:justify-between gap-6 pb-2">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-50 border border-cyan-200/80 text-cyan-800 text-xs font-bold uppercase tracking-wider mb-2">
            <span class="h-1.5 w-1.5 rounded-full bg-[#008795]"></span>
            DFD Identity &amp; Role-Based Access Control
          </div>
          <h1 class="text-3xl lg:text-4xl font-extrabold text-slate-900 tracking-tight">
            CMS User Management
          </h1>
          <p class="text-slate-500 mt-1 text-sm">
            Provision administrative accounts, assign granular RBAC roles, dispatch welcome credentials, and manage account security.
          </p>
        </div>

        <div class="flex flex-wrap items-center gap-3">
          <button
            type="button"
            @click="fetchUsers"
            :disabled="loading"
            class="inline-flex items-center gap-2 px-4 py-2.5 rounded-2xl bg-white border border-slate-200/80 hover:bg-slate-50 text-slate-700 text-xs font-bold shadow-sm transition cursor-pointer"
          >
            <i :class="['fas fa-sync-alt text-xs text-slate-500', loading ? 'fa-spin' : '']"></i>
            <span>Refresh</span>
          </button>

          <button
            type="button"
            @click="openCreateModal"
            class="inline-flex items-center gap-2.5 px-5 py-3 rounded-2xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-sm font-bold shadow-lg shadow-cyan-900/15 transition-all hover:-translate-y-0.5 active:translate-y-0 cursor-pointer"
          >
            <i class="fas fa-user-plus text-xs"></i>
            <span>Create New CMS User</span>
          </button>
        </div>
      </div>

      <!-- 2. SUMMARY KPI CARDS -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <!-- Total CMS Users -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-cyan-50 border border-cyan-100 flex items-center justify-center text-[#008795] shrink-0">
            <i class="fas fa-users text-lg"></i>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Total CMS Users</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ users.length }}</span>
              <span class="text-[11px] font-bold text-cyan-700">Accounts</span>
            </div>
          </div>
        </div>

        <!-- Active Accounts -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-emerald-50 border border-emerald-100 flex items-center justify-center text-emerald-600 shrink-0">
            <i class="fas fa-user-check text-lg"></i>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Active Accounts</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ activeUsersCount }}</span>
              <span class="text-[11px] font-bold text-emerald-600">Enabled</span>
            </div>
          </div>
        </div>

        <!-- Super Admins -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-amber-50 border border-amber-100 flex items-center justify-center text-amber-600 shrink-0">
            <i class="fas fa-user-shield text-lg"></i>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Super Admins</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ superAdminsCount }}</span>
              <span class="text-[11px] font-bold text-amber-700">Full Access</span>
            </div>
          </div>
        </div>

        <!-- Editors / Officers -->
        <div class="p-5 bg-white rounded-3xl border border-slate-200/80 shadow-sm flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-600 shrink-0">
            <i class="fas fa-user-edit text-lg"></i>
          </div>
          <div>
            <p class="text-[11px] font-bold text-slate-400 uppercase tracking-wider">Editors &amp; Officers</p>
            <div class="flex items-baseline gap-2 mt-0.5">
              <span class="text-2xl font-black text-slate-900">{{ editorsAndOfficersCount }}</span>
              <span class="text-[11px] font-bold text-indigo-600">Scoped RBAC</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ONE-TIME TEMPORARY CREDENTIALS CONFIRMATION BANNER -->
      <div
        v-if="recentCredentials"
        class="p-4 lg:p-5 rounded-3xl bg-emerald-50/90 border border-emerald-200 shadow-sm flex flex-col lg:flex-row lg:items-center justify-between gap-4"
      >
        <div class="flex items-start gap-3.5 min-w-0">
          <div class="w-10 h-10 rounded-2xl bg-emerald-100 border border-emerald-200 text-emerald-700 flex items-center justify-center shrink-0 mt-0.5">
            <i class="fas fa-key text-sm"></i>
          </div>
          <div class="min-w-0">
            <div class="flex flex-wrap items-center gap-2">
              <h3 class="text-sm font-extrabold text-emerald-950">
                {{ recentCredentials.isReset ? 'Temporary Password Reset Ready' : 'New CMS Account Provisioned' }}
              </h3>
              <span class="px-2 py-0.5 rounded-full bg-white border border-emerald-200 text-[10px] font-mono font-bold text-emerald-800">
                @{{ recentCredentials.username }}
              </span>
            </div>
            <p class="text-xs text-emerald-800 mt-1">
              {{ recentCredentials.emailNote }}
            </p>
            <div class="mt-2.5 flex flex-wrap items-center gap-2">
              <span class="text-[11px] font-bold text-emerald-900 uppercase tracking-wider">Temporary Password:</span>
              <code class="px-3 py-1 rounded-xl bg-white border border-emerald-300 text-slate-900 font-mono text-xs font-extrabold tracking-wide select-all">
                {{ recentCredentials.password }}
              </code>
              <button
                type="button"
                @click="copyTextToClipboard(recentCredentials.password, 'Temporary password')"
                class="inline-flex items-center gap-1.5 px-3 py-1 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-bold transition shadow-xs cursor-pointer"
              >
                <i class="fas fa-copy text-[10px]"></i>
                <span>Copy Temporary Password</span>
              </button>
            </div>
          </div>
        </div>
        <button
          type="button"
          @click="recentCredentials = null"
          class="self-start lg:self-center px-3 py-1.5 rounded-xl text-emerald-700 hover:bg-emerald-100 text-xs font-bold transition cursor-pointer shrink-0"
        >
          Dismiss
        </button>
      </div>

      <!-- 3. SEARCH & FILTER TOOLBAR -->
      <div class="bg-white rounded-3xl border border-slate-200/80 p-4 lg:p-5 shadow-sm">
        <div class="flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
          <div class="relative flex-1 max-w-lg">
            <span class="absolute inset-y-0 left-0 flex items-center pl-4 pointer-events-none text-slate-400">
              <i class="fas fa-search text-xs"></i>
            </span>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search by full name, username, or official email..."
              class="w-full pl-10 pr-9 py-2.5 text-xs bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] focus:border-[#008795] outline-none transition text-slate-800 placeholder-slate-400 font-medium"
            />
            <button
              v-if="searchQuery"
              type="button"
              @click="searchQuery = ''"
              class="absolute inset-y-0 right-0 flex items-center pr-3 text-slate-400 hover:text-slate-600 cursor-pointer"
            >
              <i class="fas fa-times text-xs"></i>
            </button>
          </div>

          <div class="flex flex-wrap items-center gap-2">
            <select
              v-model="roleFilter"
              class="px-3.5 py-2 text-xs font-bold bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] outline-none text-slate-700"
            >
              <option value="ALL">All Roles</option>
              <option value="SUPER_ADMIN">Super Admin</option>
              <option value="CONTENT_ADMIN">Content Admin</option>
              <option value="CONTENT_EDITOR">Content Editor</option>
              <option value="MEDIA_OFFICER">Media Officer</option>
            </select>

            <select
              v-model="statusFilter"
              class="px-3.5 py-2 text-xs font-bold bg-slate-50 border border-slate-200 rounded-2xl focus:bg-white focus:ring-2 focus:ring-[#008795] outline-none text-slate-700"
            >
              <option value="ALL">All Statuses</option>
              <option value="ACTIVE">Active Only</option>
              <option value="SUSPENDED">Suspended Only</option>
            </select>
          </div>
        </div>
      </div>

      <!-- 4. USERS DIRECTORY TABLE -->
      <div class="bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden">
        <div class="overflow-x-auto">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="bg-slate-50/80 border-b border-slate-200/80 text-[11px] font-black uppercase tracking-wider text-slate-500">
                <th class="px-5 py-4">User Details</th>
                <th class="px-4 py-4">Assigned Role</th>
                <th class="px-4 py-4 text-center">Email Verification</th>
                <th class="px-4 py-4 text-center">Password Status</th>
                <th class="px-4 py-4 text-center">Account Status</th>
                <th class="px-4 py-4">Last Login</th>
                <th class="px-5 py-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 text-xs">
              <!-- Loading Skeleton -->
              <tr v-if="loading" v-for="n in 4" :key="'sk-' + n" class="animate-pulse">
                <td class="px-5 py-4"><div class="h-4 bg-slate-200 rounded w-44"></div></td>
                <td class="px-4 py-4"><div class="h-5 bg-slate-200 rounded-full w-28"></div></td>
                <td class="px-4 py-4 text-center"><div class="h-5 bg-slate-200 rounded-full w-28 mx-auto"></div></td>
                <td class="px-4 py-4 text-center"><div class="h-5 bg-slate-200 rounded-full w-24 mx-auto"></div></td>
                <td class="px-4 py-4 text-center"><div class="h-5 bg-slate-200 rounded-full w-20 mx-auto"></div></td>
                <td class="px-4 py-4"><div class="h-4 bg-slate-200 rounded w-28"></div></td>
                <td class="px-5 py-4 text-right"><div class="h-7 bg-slate-200 rounded-xl w-24 ml-auto"></div></td>
              </tr>

              <!-- Empty State -->
              <tr v-else-if="filteredUsers.length === 0">
                <td colspan="7" class="px-6 py-16 text-center text-slate-400">
                  <div class="flex flex-col items-center justify-center gap-2 max-w-sm mx-auto">
                    <div class="w-14 h-14 rounded-2xl bg-slate-100 flex items-center justify-center text-slate-300">
                      <i class="fas fa-users text-2xl"></i>
                    </div>
                    <p class="text-sm font-bold text-slate-700">No CMS users match your filters</p>
                    <p class="text-xs text-slate-400">Try clearing the search query or create a new user account.</p>
                  </div>
                </td>
              </tr>

              <!-- User Rows -->
              <tr
                v-else
                v-for="u in filteredUsers"
                :key="u.userId"
                class="hover:bg-slate-50/80 transition group"
              >
                <!-- User Details -->
                <td class="px-5 py-4">
                  <div class="flex items-center gap-3 min-w-0">
                    <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-[#003842] to-[#008795] text-white flex items-center justify-center font-black text-sm uppercase shrink-0 shadow-xs">
                      {{ getInitials(u.fullName || u.username) }}
                    </div>
                    <div class="min-w-0">
                      <div class="flex items-center gap-2">
                        <p class="font-extrabold text-slate-900 truncate">{{ u.fullName || u.username }}</p>
                        <span
                          v-if="u.username === authStore.username"
                          class="px-1.5 py-0.5 rounded-md bg-cyan-50 border border-cyan-200 text-cyan-700 text-[9px] font-extrabold uppercase tracking-wider shrink-0"
                        >
                          You
                        </span>
                      </div>
                      <p class="text-[11px] text-slate-500 font-mono truncate">
                        @{{ u.username }} <span class="text-slate-300 mx-1">•</span> {{ u.email || 'No email' }}
                      </p>
                    </div>
                  </div>
                </td>

                <!-- Role Badge -->
                <td class="px-4 py-4 whitespace-nowrap">
                  <span
                    :class="[
                      'inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider border',
                      roleBadgeClass(u.role)
                    ]"
                  >
                    <span :class="['h-1.5 w-1.5 rounded-full', roleDotClass(u.role)]"></span>
                    {{ formatRoleLabel(u.role) }}
                  </span>
                </td>

                <!-- Email Verification Status -->
                <td class="px-4 py-4 text-center whitespace-nowrap">
                  <div v-if="u.emailVerified === false" class="inline-flex flex-col items-center gap-1.5">
                    <span class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider bg-amber-50 text-amber-800 border border-amber-200">
                      <i class="fas fa-envelope-open text-[9px] text-amber-600"></i>
                      Awaiting Email Verification
                    </span>
                    <button
                      type="button"
                      :disabled="resendingUserId === u.userId"
                      @click="handleResendVerification(u)"
                      class="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-lg bg-cyan-50 hover:bg-cyan-100 text-[#008795] border border-cyan-200 text-[10px] font-bold transition disabled:opacity-50 cursor-pointer"
                    >
                      <i :class="resendingUserId === u.userId ? 'fas fa-spinner fa-spin text-[9px]' : 'fas fa-paper-plane text-[9px]'"></i>
                      <span>{{ resendingUserId === u.userId ? 'Sending...' : 'Resend Verification' }}</span>
                    </button>
                  </div>
                  <span
                    v-else
                    class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider bg-emerald-50 text-emerald-700 border border-emerald-200"
                  >
                    <i class="fas fa-envelope-circle-check text-[10px] text-emerald-500"></i>
                    Email Verified
                  </span>
                </td>

                <!-- Password Status -->
                <td class="px-4 py-4 text-center whitespace-nowrap">
                  <span
                    v-if="u.mustChangePassword"
                    class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider bg-amber-50 text-amber-800 border border-amber-200"
                  >
                    <i class="fas fa-key text-[9px] text-amber-600"></i>
                    Pending First Login
                  </span>
                  <span
                    v-else
                    class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider bg-emerald-50 text-emerald-700 border border-emerald-200"
                  >
                    <i class="fas fa-check-circle text-[10px] text-emerald-500"></i>
                    Active
                  </span>
                </td>

                <!-- Account Status -->
                <td class="px-4 py-4 text-center whitespace-nowrap">
                  <span
                    :class="[
                      'inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider border',
                      u.active
                        ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                        : 'bg-rose-50 text-rose-700 border-rose-200'
                    ]"
                  >
                    <span :class="['h-1.5 w-1.5 rounded-full', u.active ? 'bg-emerald-500' : 'bg-rose-500']"></span>
                    {{ u.active ? 'Active' : 'Suspended' }}
                  </span>
                </td>

                <!-- Last Login -->
                <td class="px-4 py-4 whitespace-nowrap text-slate-500 font-mono text-[11px]">
                  {{ formatDateTime(u.lastLoginAt) }}
                </td>

                <!-- Actions -->
                <td class="px-5 py-4 text-right whitespace-nowrap">
                  <div class="inline-flex items-center justify-end gap-1.5">
                    <button
                      type="button"
                      @click="openEditModal(u)"
                      class="p-2 rounded-xl text-slate-500 hover:text-[#008795] hover:bg-cyan-50 border border-transparent hover:border-cyan-200/80 transition cursor-pointer"
                      title="Edit Role & Details"
                    >
                      <i class="fas fa-user-cog text-xs"></i>
                    </button>

                    <button
                      type="button"
                      @click="openResetModal(u)"
                      class="p-2 rounded-xl text-slate-500 hover:text-amber-700 hover:bg-amber-50 border border-transparent hover:border-amber-200/80 transition cursor-pointer"
                      title="Reset & Email Temporary Password"
                    >
                      <i class="fas fa-key text-xs"></i>
                    </button>

                    <button
                      type="button"
                      @click="openStatusConfirmModal(u)"
                      :class="[
                        'p-2 rounded-xl border border-transparent transition cursor-pointer',
                        u.active
                          ? 'text-slate-500 hover:text-rose-600 hover:bg-rose-50 hover:border-rose-200/80'
                          : 'text-slate-500 hover:text-emerald-600 hover:bg-emerald-50 hover:border-emerald-200/80'
                      ]"
                      :title="u.active ? 'Suspend Account' : 'Activate Account'"
                    >
                      <i :class="u.active ? 'fas fa-user-slash text-xs' : 'fas fa-user-check text-xs'"></i>
                    </button>

                    <button
                      v-if="u.emailVerified === false"
                      type="button"
                      @click="openRevokeModal(u)"
                      class="p-2 rounded-xl text-rose-500 hover:text-rose-700 hover:bg-rose-50 border border-transparent hover:border-rose-200/80 transition cursor-pointer"
                      title="Delete / Revoke Unverified Account"
                    >
                      <i class="fas fa-trash-alt text-xs"></i>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="px-6 py-4 bg-slate-50/70 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
          <span>Showing <strong class="text-slate-800">{{ filteredUsers.length }}</strong> of <strong class="text-slate-800">{{ users.length }}</strong> CMS accounts</span>
          <span class="text-[11px] text-slate-400">All role changes and credential resets are permanently recorded in System Audit Logs.</span>
        </div>
      </div>
    </div>

    <!-- MODAL 1: CREATE NEW CMS USER -->
    <Teleport to="body">
      <div
        v-if="showCreateModal"
        @click.self="!submittingCreate && closeCreateModal()"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="bg-white rounded-3xl w-full max-w-xl max-h-[88vh] flex flex-col shadow-2xl border border-slate-100 overflow-hidden">
          <!-- Sticky Header -->
          <div class="flex items-center justify-between px-6 py-4 sm:px-7 sm:py-5 border-b border-slate-100 bg-white shrink-0">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-cyan-50 border border-cyan-100 flex items-center justify-center text-[#008795]">
                <i class="fas fa-user-plus text-sm"></i>
              </div>
              <div>
                <h2 class="text-lg font-extrabold text-slate-900">Create New CMS User</h2>
                <p class="text-xs text-slate-400">Provision a role-scoped admin account with email onboarding</p>
              </div>
            </div>
            <button
              type="button"
              :disabled="submittingCreate"
              @click="closeCreateModal"
              class="p-2 text-slate-400 hover:text-slate-600 rounded-xl hover:bg-slate-100 transition cursor-pointer"
            >
              <i class="fas fa-times text-sm"></i>
            </button>
          </div>

          <!-- Scrollable Body -->
          <form id="createCmsUserForm" @submit.prevent="submitCreateUser" class="p-6 sm:p-7 overflow-y-auto flex-1 space-y-4 custom-scrollbar">
            <!-- Inline Server / Email Validation Error Banner -->
            <div
              v-if="createModalError"
              class="p-3.5 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs flex items-start gap-2.5"
            >
              <i class="fas fa-exclamation-circle text-rose-600 mt-0.5 shrink-0"></i>
              <div class="flex-1 leading-relaxed font-semibold">{{ createModalError }}</div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
                  Full Name <span class="text-rose-500">*</span>
                </label>
                <input
                  v-model="createForm.fullName"
                  type="text"
                  required
                  placeholder="e.g. Kasun Perera"
                  class="w-full px-3.5 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition"
                />
              </div>
              <div>
                <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
                  Username <span class="text-rose-500">*</span>
                </label>
                <input
                  v-model="createForm.username"
                  type="text"
                  required
                  autocomplete="off"
                  placeholder="e.g. kasun.editor"
                  class="w-full px-3.5 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition font-mono"
                />
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
                Official Email Address <span class="text-rose-500">*</span>
              </label>
              <input
                v-model="createForm.email"
                type="email"
                required
                placeholder="e.g. kasun@treasury.gov.lk"
                class="w-full px-3.5 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition"
              />
            </div>

            <!-- Role Selector with Clear Permission Summary -->
            <div>
              <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-2">
                Assigned RBAC Role <span class="text-rose-500">*</span>
              </label>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                <button
                  v-for="roleOption in roleCatalog"
                  :key="roleOption.value"
                  type="button"
                  @click="createForm.role = roleOption.value"
                  :class="[
                    'p-3 rounded-2xl border text-left transition-all cursor-pointer',
                    createForm.role === roleOption.value
                      ? 'border-[#008795] bg-cyan-50/70 ring-2 ring-[#008795]/20 shadow-xs'
                      : 'border-slate-200 bg-slate-50/70 hover:border-slate-300'
                  ]"
                >
                  <div class="flex items-center justify-between gap-2">
                    <span class="text-xs font-extrabold text-slate-900">{{ roleOption.label }}</span>
                    <span
                      :class="[
                        'w-2.5 h-2.5 rounded-full',
                        createForm.role === roleOption.value ? 'bg-[#008795]' : 'bg-slate-300'
                      ]"
                    ></span>
                  </div>
                  <p class="text-[11px] text-slate-500 mt-1 leading-snug">{{ roleOption.summary }}</p>
                </button>
              </div>
            </div>

            <!-- Temporary Password + Generator + Copy -->
            <div>
              <div class="flex flex-wrap items-center justify-between gap-2 mb-1.5">
                <label class="block text-xs font-bold uppercase tracking-wider text-slate-700">
                  Temporary Password <span class="text-rose-500">*</span>
                </label>
                <div class="flex items-center gap-1.5">
                  <button
                    type="button"
                    @click="copyTextToClipboard(createForm.temporaryPassword, 'Temporary password')"
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 text-[11px] font-bold transition cursor-pointer"
                  >
                    <i class="fas fa-copy text-[10px]"></i>
                    <span>Copy</span>
                  </button>
                  <button
                    type="button"
                    @click="generateTempPasswordForCreate"
                    class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-teal-50 hover:bg-teal-100 text-[#008795] border border-teal-200 text-[11px] font-bold transition cursor-pointer"
                  >
                    <i class="fas fa-magic text-[10px]"></i>
                    <span>Generate Strong Password</span>
                  </button>
                </div>
              </div>

              <div class="relative">
                <input
                  v-model="createForm.temporaryPassword"
                  :type="showCreatePassword ? 'text' : 'password'"
                  required
                  autocomplete="new-password"
                  placeholder="Min 8 chars, upper, lower, digit & special"
                  class="w-full pl-3.5 pr-11 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition font-mono"
                />
                <button
                  type="button"
                  @click="showCreatePassword = !showCreatePassword"
                  class="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-slate-400 hover:text-[#008795] cursor-pointer"
                >
                  <i :class="showCreatePassword ? 'fas fa-eye-slash text-xs' : 'fas fa-eye text-xs'"></i>
                </button>
              </div>
              <p class="text-[11px] text-slate-400 mt-1">
                Must be at least 8 characters with uppercase, lowercase, a number, and a special character.
              </p>
            </div>

            <!-- Automatic Email Onboarding Indicator -->
            <div class="p-3.5 rounded-2xl bg-cyan-50/80 border border-cyan-200/80 flex items-start gap-3">
              <div class="w-8 h-8 rounded-xl bg-cyan-100 text-[#008795] flex items-center justify-center shrink-0">
                <i class="fas fa-envelope-open-text text-xs"></i>
              </div>
              <div class="text-xs text-cyan-900 leading-relaxed">
                <p class="font-bold">Automated Email Verification &amp; Credentials Dispatch</p>
                <p class="text-[11px] text-cyan-800/90 mt-0.5">
                  The email domain is verified via live DNS MX lookup. An activation link and temporary credentials will be emailed automatically—the user must verify their inbox before signing in and changing their password.
                </p>
              </div>
            </div>
          </form>

          <!-- Sticky Footer -->
          <div class="flex items-center justify-end gap-3 px-6 py-4 sm:px-7 border-t border-slate-100 bg-slate-50/60 shrink-0">
            <button
              type="button"
              :disabled="submittingCreate"
              @click="closeCreateModal"
              class="px-4 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-100 text-slate-700 text-xs font-bold transition cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              form="createCmsUserForm"
              :disabled="submittingCreate"
              class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-xs font-bold shadow-md transition disabled:opacity-50 cursor-pointer"
            >
              <i v-if="submittingCreate" class="fas fa-spinner fa-spin text-xs"></i>
              <i v-else class="fas fa-paper-plane text-xs"></i>
              <span>{{ submittingCreate ? 'Creating & Emailing...' : 'Create User & Send Email' }}</span>
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- MODAL 2: EDIT USER ROLE / DETAILS -->
    <Teleport to="body">
      <div
        v-if="showEditModal"
        @click.self="!submittingEdit && closeEditModal()"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="bg-white rounded-3xl w-full max-w-xl max-h-[88vh] flex flex-col shadow-2xl border border-slate-100 overflow-hidden">
          <div class="flex items-center justify-between px-6 py-4 sm:px-7 sm:py-5 border-b border-slate-100 bg-white shrink-0">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-cyan-50 border border-cyan-100 flex items-center justify-center text-[#008795]">
                <i class="fas fa-user-cog text-sm"></i>
              </div>
              <div>
                <h2 class="text-lg font-extrabold text-slate-900">Edit CMS User</h2>
                <p class="text-xs text-slate-400 font-mono">@{{ editForm.username }}</p>
              </div>
            </div>
            <button
              type="button"
              :disabled="submittingEdit"
              @click="closeEditModal"
              class="p-2 text-slate-400 hover:text-slate-600 rounded-xl hover:bg-slate-100 transition cursor-pointer"
            >
              <i class="fas fa-times text-sm"></i>
            </button>
          </div>

          <form id="editCmsUserForm" @submit.prevent="submitEditUser" class="p-6 sm:p-7 overflow-y-auto flex-1 space-y-4 custom-scrollbar">
            <!-- Inline Server / Email Validation Error Banner -->
            <div
              v-if="editModalError"
              class="p-3.5 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs flex items-start gap-2.5"
            >
              <i class="fas fa-exclamation-circle text-rose-600 mt-0.5 shrink-0"></i>
              <div class="flex-1 leading-relaxed font-semibold">{{ editModalError }}</div>
            </div>

            <div>
              <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
                Full Name <span class="text-rose-500">*</span>
              </label>
              <input
                v-model="editForm.fullName"
                type="text"
                required
                class="w-full px-3.5 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition"
              />
            </div>

            <div>
              <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-1.5">
                Official Email <span class="text-rose-500">*</span>
              </label>
              <input
                v-model="editForm.email"
                type="email"
                required
                class="w-full px-3.5 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-[#008795]/20 focus:border-[#008795] outline-none transition"
              />
            </div>

            <div>
              <label class="block text-xs font-bold uppercase tracking-wider text-slate-700 mb-2">
                Assigned RBAC Role <span class="text-rose-500">*</span>
              </label>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                <button
                  v-for="roleOption in roleCatalog"
                  :key="'edit-' + roleOption.value"
                  type="button"
                  @click="editForm.role = roleOption.value"
                  :class="[
                    'p-3 rounded-2xl border text-left transition-all cursor-pointer',
                    editForm.role === roleOption.value
                      ? 'border-[#008795] bg-cyan-50/70 ring-2 ring-[#008795]/20 shadow-xs'
                      : 'border-slate-200 bg-slate-50/70 hover:border-slate-300'
                  ]"
                >
                  <div class="flex items-center justify-between gap-2">
                    <span class="text-xs font-extrabold text-slate-900">{{ roleOption.label }}</span>
                    <span
                      :class="[
                        'w-2.5 h-2.5 rounded-full',
                        editForm.role === roleOption.value ? 'bg-[#008795]' : 'bg-slate-300'
                      ]"
                    ></span>
                  </div>
                  <p class="text-[11px] text-slate-500 mt-1 leading-snug">{{ roleOption.summary }}</p>
                </button>
              </div>
            </div>

            <div class="flex items-center justify-between p-3.5 rounded-2xl bg-slate-50 border border-slate-200">
              <div>
                <p class="text-xs font-bold text-slate-800">Account Active</p>
                <p class="text-[11px] text-slate-500">Suspended accounts cannot sign in or refresh sessions.</p>
              </div>
              <input
                v-model="editForm.active"
                type="checkbox"
                class="w-4 h-4 text-[#008795] rounded border-slate-300 focus:ring-[#008795]"
              />
            </div>
          </form>

          <div class="flex items-center justify-end gap-3 px-6 py-4 sm:px-7 border-t border-slate-100 bg-slate-50/60 shrink-0">
            <button
              type="button"
              :disabled="submittingEdit"
              @click="closeEditModal"
              class="px-4 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-100 text-slate-700 text-xs font-bold transition cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              form="editCmsUserForm"
              :disabled="submittingEdit"
              class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-gradient-to-r from-[#008795] to-[#006071] hover:from-[#009fb0] hover:to-[#007c91] text-white text-xs font-bold shadow-md transition disabled:opacity-50 cursor-pointer"
            >
              <i v-if="submittingEdit" class="fas fa-spinner fa-spin text-xs"></i>
              <span>{{ submittingEdit ? 'Saving...' : 'Save Changes' }}</span>
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- MODAL 3: RESET & EMAIL TEMPORARY PASSWORD -->
    <Teleport to="body">
      <div
        v-if="showResetModal"
        @click.self="!submittingReset && closeResetModal()"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="bg-white rounded-3xl w-full max-w-md max-h-[88vh] flex flex-col shadow-2xl border border-slate-100 overflow-hidden">
          <div class="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-white shrink-0">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl bg-amber-50 border border-amber-200 flex items-center justify-center text-amber-600">
                <i class="fas fa-key text-sm"></i>
              </div>
              <div>
                <h2 class="text-base font-extrabold text-slate-900">Reset Temporary Password</h2>
                <p class="text-xs text-slate-400 truncate">{{ resetTarget?.fullName || resetTarget?.username }}</p>
              </div>
            </div>
            <button
              type="button"
              :disabled="submittingReset"
              @click="closeResetModal"
              class="p-2 text-slate-400 hover:text-slate-600 rounded-xl hover:bg-slate-100 transition cursor-pointer"
            >
              <i class="fas fa-times text-sm"></i>
            </button>
          </div>

          <form id="resetTempPassForm" @submit.prevent="submitResetPassword" class="p-6 overflow-y-auto flex-1 space-y-4">
            <div class="p-3.5 rounded-2xl bg-amber-50 border border-amber-200/80 text-xs text-amber-900 leading-relaxed">
              This will immediately replace the user's password, clear any login lockouts, revoke active sessions, email the new temporary password to <strong>{{ resetTarget?.email }}</strong>, and require a password change on next login.
            </div>

            <div>
              <div class="flex flex-wrap items-center justify-between gap-2 mb-1.5">
                <label class="block text-xs font-bold uppercase tracking-wider text-slate-700">
                  New Temporary Password <span class="text-rose-500">*</span>
                </label>
                <div class="flex items-center gap-1.5">
                  <button
                    type="button"
                    @click="copyTextToClipboard(resetPasswordValue, 'Temporary password')"
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 border border-slate-200 text-[11px] font-bold transition cursor-pointer"
                  >
                    <i class="fas fa-copy text-[10px]"></i>
                    <span>Copy</span>
                  </button>
                  <button
                    type="button"
                    @click="generateTempPasswordForReset"
                    class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-800 border border-amber-200 text-[11px] font-bold transition cursor-pointer"
                  >
                    <i class="fas fa-magic text-[10px]"></i>
                    <span>Generate</span>
                  </button>
                </div>
              </div>
              <div class="relative">
                <input
                  v-model="resetPasswordValue"
                  :type="showResetPassword ? 'text' : 'password'"
                  required
                  autocomplete="new-password"
                  placeholder="Enter strong temporary password"
                  class="w-full pl-3.5 pr-11 py-2.5 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:ring-2 focus:ring-amber-500/20 focus:border-amber-500 outline-none transition font-mono"
                />
                <button
                  type="button"
                  @click="showResetPassword = !showResetPassword"
                  class="absolute right-3 top-1/2 -translate-y-1/2 p-1.5 text-slate-400 hover:text-amber-600 cursor-pointer"
                >
                  <i :class="showResetPassword ? 'fas fa-eye-slash text-xs' : 'fas fa-eye text-xs'"></i>
                </button>
              </div>
            </div>
          </form>

          <div class="flex items-center justify-end gap-3 px-6 py-4 border-t border-slate-100 bg-slate-50/60 shrink-0">
            <button
              type="button"
              :disabled="submittingReset"
              @click="closeResetModal"
              class="px-4 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-100 text-slate-700 text-xs font-bold transition cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              form="resetTempPassForm"
              :disabled="submittingReset"
              class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-gradient-to-r from-amber-500 to-orange-600 hover:from-amber-600 hover:to-orange-700 text-white text-xs font-bold shadow-md transition disabled:opacity-50 cursor-pointer"
            >
              <i v-if="submittingReset" class="fas fa-spinner fa-spin text-xs"></i>
              <i v-else class="fas fa-paper-plane text-xs"></i>
              <span>{{ submittingReset ? 'Resetting...' : 'Reset & Email Password' }}</span>
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- MODAL 4: ACTIVATE / SUSPEND CONFIRMATION -->
    <Teleport to="body">
      <div
        v-if="showStatusModal"
        @click.self="!submittingStatus && closeStatusModal()"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="w-full max-w-md rounded-3xl bg-white border border-slate-200 p-6 sm:p-7 shadow-2xl text-center">
          <div
            :class="[
              'w-14 h-14 rounded-2xl mx-auto mb-4 flex items-center justify-center border shadow-sm',
              statusTarget?.active
                ? 'bg-rose-50 border-rose-200 text-rose-600'
                : 'bg-emerald-50 border-emerald-200 text-emerald-600'
            ]"
          >
            <i :class="statusTarget?.active ? 'fas fa-user-slash text-xl' : 'fas fa-user-check text-xl'"></i>
          </div>

          <h3 class="text-lg font-extrabold text-slate-900">
            {{ statusTarget?.active ? 'Suspend CMS Account?' : 'Reactivate CMS Account?' }}
          </h3>
          <p class="text-xs sm:text-sm text-slate-500 mt-2 leading-relaxed">
            <template v-if="statusTarget?.active">
              Suspending <strong class="text-slate-800">{{ statusTarget?.fullName || statusTarget?.username }}</strong> will immediately revoke their sessions and block CMS sign-in.
            </template>
            <template v-else>
              Reactivating <strong class="text-slate-800">{{ statusTarget?.fullName || statusTarget?.username }}</strong> will restore their portal access under their assigned role.
            </template>
          </p>

          <div class="flex items-center gap-3 mt-6">
            <button
              type="button"
              :disabled="submittingStatus"
              @click="closeStatusModal"
              class="flex-1 px-4 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-50 text-slate-700 font-bold text-sm transition cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="button"
              :disabled="submittingStatus"
              @click="confirmToggleStatus"
              :class="[
                'flex-1 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl text-white font-bold text-sm shadow-md transition disabled:opacity-60 cursor-pointer',
                statusTarget?.active
                  ? 'bg-gradient-to-r from-rose-600 to-red-600 hover:from-rose-700 hover:to-red-700'
                  : 'bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-700 hover:to-teal-700'
              ]"
            >
              <i v-if="submittingStatus" class="fas fa-spinner fa-spin text-xs"></i>
              <span>{{ statusTarget?.active ? 'Suspend' : 'Activate' }}</span>
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- MODAL 5: REVOKE & DELETE UNVERIFIED USER -->
    <ConfirmDeleteModal
      :show="showRevokeModal"
      title="Revoke & Delete Unverified User?"
      message="This account is still awaiting email verification. Revoking this invitation will permanently remove the user record and invalidate its activation link."
      :item-name="revokeTarget ? `${revokeTarget.fullName || revokeTarget.username}` : ''"
      :item-meta="revokeTarget ? `@${revokeTarget.username} • ${revokeTarget.email || 'No email'}` : ''"
      confirm-text="Revoke & Delete"
      :is-deleting="submittingRevoke"
      @cancel="closeRevokeModal"
      @confirm="confirmRevokeUnverifiedUser"
    />

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import axios from "../axiosInstance";
import { useAuthStore } from "../Stores/authStore";
import { useToastStore } from "../Stores/toastStore";
import ConfirmDeleteModal from "../components/ConfirmDeleteModal.vue";

const authStore = useAuthStore();
const toast = useToastStore();

const users = ref([]);
const loading = ref(false);
const searchQuery = ref("");
const roleFilter = ref("ALL");
const statusFilter = ref("ALL");

const roleCatalog = [
  {
    value: "SUPER_ADMIN",
    label: "Super Admin",
    summary: "Full system access: Users, Audit Logs, Homepage Metrics, and all CRUD + Delete operations.",
  },
  {
    value: "CONTENT_ADMIN",
    label: "Content Admin",
    summary: "Full CRUD + Delete across Publications, Gallery, Our Team, News, Schemes & Metrics. No Users or Audit Logs.",
  },
  {
    value: "CONTENT_EDITOR",
    label: "Content Editor",
    summary: "Create & Edit Publications, Gallery, News, and Schemes only. No Delete permissions or Our Team.",
  },
  {
    value: "MEDIA_OFFICER",
    label: "Media Officer",
    summary: "Create & Edit Gallery albums and News Ticker headlines only. No Delete permissions.",
  },
];

// Create Modal
const showCreateModal = ref(false);
const submittingCreate = ref(false);
const showCreatePassword = ref(true);
const createModalError = ref("");
const createForm = reactive({
  fullName: "",
  username: "",
  email: "",
  role: "CONTENT_EDITOR",
  temporaryPassword: "",
});

// Edit Modal
const showEditModal = ref(false);
const submittingEdit = ref(false);
const editModalError = ref("");
const editForm = reactive({
  userId: "",
  username: "",
  fullName: "",
  email: "",
  role: "CONTENT_EDITOR",
  active: true,
});

// Reset Password Modal
const showResetModal = ref(false);
const submittingReset = ref(false);
const resetTarget = ref(null);
const resetPasswordValue = ref("");
const showResetPassword = ref(true);

// One-time Copy Temporary Password Confirmation Banner
const recentCredentials = ref(null);

// Resend Verification State
const resendingUserId = ref(null);

// Status Confirmation Modal
const showStatusModal = ref(false);
const submittingStatus = ref(false);
const statusTarget = ref(null);

// Revoke / Delete Unverified User Modal
const showRevokeModal = ref(false);
const submittingRevoke = ref(false);
const revokeTarget = ref(null);

const BLOCKED_EMAIL_DOMAINS = new Set([
  "tempmail.com",
  "temp-mail.org",
  "temp-mail.io",
  "tempmailo.com",
  "tempinbox.com",
  "mailinator.com",
  "10minutemail.com",
  "10minutemail.net",
  "guerrillamail.com",
  "guerrillamail.org",
  "guerrillamail.net",
  "guerrillamailblock.com",
  "yopmail.com",
  "yopmail.fr",
  "yopmail.net",
  "trashmail.com",
  "trashmail.net",
  "trashmail.me",
  "fakeinbox.com",
  "fakemail.net",
  "fakeemail.com",
  "dispostable.com",
  "maildrop.cc",
  "getnada.com",
  "throwawaymail.com",
  "sharklasers.com",
  "grr.la",
  "spam4.me",
  "example.com",
  "example.org",
  "example.net",
  "test.com",
  "fake.com",
  "dummy.com",
  "invalid.com",
  "nomail.com",
]);

const RESERVED_TLDS = new Set(["test", "example", "invalid", "localhost", "local", "internal", "fake"]);

const validateOfficialEmailClient = (rawEmail) => {
  const email = (rawEmail || "").trim().toLowerCase();
  const rfcRegex =
    /^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+$/;
  if (!email || email.length > 254 || !rfcRegex.test(email)) {
    return "Invalid email address format. Please provide an active official email address.";
  }
  const [localPart, domain] = email.split("@");
  if (!localPart || localPart.startsWith(".") || localPart.endsWith(".") || localPart.includes("..")) {
    return "Invalid email address format. Please provide an active official email address.";
  }
  const parts = domain.split(".");
  const tld = parts[parts.length - 1] || "";
  if (tld.length < 2 || !/^[a-z]+$/.test(tld)) {
    return "Invalid email domain extension. Please provide an active official email address.";
  }
  if (RESERVED_TLDS.has(tld) || BLOCKED_EMAIL_DOMAINS.has(domain)) {
    return "Disposable, temporary, or fake email domains are not allowed. Please provide an active official email address.";
  }
  for (const blocked of BLOCKED_EMAIL_DOMAINS) {
    if (domain.endsWith(`.${blocked}`)) {
      return "Disposable, temporary, or fake email domains are not allowed. Please provide an active official email address.";
    }
  }
  return "";
};

const copyTextToClipboard = async (text, label = "Text") => {
  if (!text) return;
  try {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      await navigator.clipboard.writeText(text);
    } else {
      const ta = document.createElement("textarea");
      ta.value = text;
      ta.style.position = "fixed";
      ta.style.opacity = "0";
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
    }
    toast.success(`${label} copied to clipboard!`);
  } catch {
    toast.error("Could not access clipboard. Please copy manually.");
  }
};

// Computed KPI stats
const activeUsersCount = computed(() => users.value.filter((u) => u.active).length);
const superAdminsCount = computed(() => users.value.filter((u) => u.role === "SUPER_ADMIN").length);
const editorsAndOfficersCount = computed(() =>
  users.value.filter((u) => ["CONTENT_EDITOR", "MEDIA_OFFICER"].includes(u.role)).length
);

const filteredUsers = computed(() => {
  return users.value.filter((u) => {
    if (roleFilter.value !== "ALL" && u.role !== roleFilter.value) return false;
    if (statusFilter.value === "ACTIVE" && !u.active) return false;
    if (statusFilter.value === "SUSPENDED" && u.active) return false;

    const q = searchQuery.value.trim().toLowerCase();
    if (!q) return true;
    return (
      (u.fullName || "").toLowerCase().includes(q) ||
      (u.username || "").toLowerCase().includes(q) ||
      (u.email || "").toLowerCase().includes(q)
    );
  });
});

// Strong Password Generator (guaranteed >= 1 upper, lower, digit, special, 14 chars)
const generateStrongPassword = () => {
  const upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
  const lower = "abcdefghjkmnpqrstuvwxyz";
  const digits = "23456789";
  const specials = "!@#$%&*?";
  const all = upper + lower + digits + specials;

  const pick = (chars) => {
    const arr = new Uint32Array(1);
    crypto.getRandomValues(arr);
    return chars[arr[0] % chars.length];
  };

  const chars = [
    pick(upper),
    pick(upper),
    pick(lower),
    pick(lower),
    pick(digits),
    pick(digits),
    pick(specials),
    pick(specials),
  ];
  for (let i = chars.length; i < 14; i++) {
    chars.push(pick(all));
  }
  // Fisher-Yates shuffle
  for (let i = chars.length - 1; i > 0; i--) {
    const arr = new Uint32Array(1);
    crypto.getRandomValues(arr);
    const j = arr[0] % (i + 1);
    [chars[i], chars[j]] = [chars[j], chars[i]];
  }
  return chars.join("");
};

const generateTempPasswordForCreate = () => {
  createForm.temporaryPassword = generateStrongPassword();
  showCreatePassword.value = true;
};

const generateTempPasswordForReset = () => {
  resetPasswordValue.value = generateStrongPassword();
  showResetPassword.value = true;
};

// API Handlers
const fetchUsers = async () => {
  loading.value = true;
  try {
    const res = await axios.get("/api/admin/users");
    users.value = Array.isArray(res.data) ? res.data : [];
  } catch (err) {
    console.error("Failed to fetch CMS users:", err);
    toast.error(err.response?.data?.message || "Failed to load CMS users.");
  } finally {
    loading.value = false;
  }
};

const openCreateModal = () => {
  createForm.fullName = "";
  createForm.username = "";
  createForm.email = "";
  createForm.role = "CONTENT_EDITOR";
  createForm.temporaryPassword = generateStrongPassword();
  createModalError.value = "";
  showCreatePassword.value = true;
  showCreateModal.value = true;
};

const closeCreateModal = () => {
  showCreateModal.value = false;
  createModalError.value = "";
};

const submitCreateUser = async () => {
  createModalError.value = "";
  const clientEmailErr = validateOfficialEmailClient(createForm.email);
  if (clientEmailErr) {
    createModalError.value = clientEmailErr;
    return;
  }

  submittingCreate.value = true;
  try {
    const submittedUsername = createForm.username.trim();
    const submittedEmail = createForm.email.trim();
    const submittedPassword = createForm.temporaryPassword;

    const res = await axios.post("/api/admin/users", {
      fullName: createForm.fullName.trim(),
      username: submittedUsername,
      email: submittedEmail,
      role: createForm.role,
      temporaryPassword: submittedPassword,
    });
    showCreateModal.value = false;
    createModalError.value = "";
    recentCredentials.value = {
      isReset: false,
      username: submittedUsername,
      password: submittedPassword,
      emailNote: res.data?.emailDispatched
        ? `Verification link & welcome credentials emailed to ${submittedEmail}. The user must verify their email before signing in.`
        : `Verification link & credentials logged to server console for ${submittedEmail}.`,
    };
    await fetchUsers();
    toast.success(res.data?.message || "CMS user created successfully!");
  } catch (err) {
    const msg = err.response?.data?.message || "Failed to create CMS user.";
    createModalError.value = msg;
    toast.error(msg);
  } finally {
    submittingCreate.value = false;
  }
};

const openEditModal = (u) => {
  editForm.userId = u.userId;
  editForm.username = u.username;
  editForm.fullName = u.fullName || "";
  editForm.email = u.email || "";
  editForm.role = u.role || "CONTENT_EDITOR";
  editForm.active = Boolean(u.active);
  editModalError.value = "";
  showEditModal.value = true;
};

const closeEditModal = () => {
  showEditModal.value = false;
  editModalError.value = "";
};

const submitEditUser = async () => {
  editModalError.value = "";
  const clientEmailErr = validateOfficialEmailClient(editForm.email);
  if (clientEmailErr) {
    editModalError.value = clientEmailErr;
    return;
  }

  submittingEdit.value = true;
  try {
    await axios.put(`/api/admin/users/${editForm.userId}`, {
      fullName: editForm.fullName.trim(),
      email: editForm.email.trim(),
      role: editForm.role,
      active: editForm.active,
    });
    showEditModal.value = false;
    editModalError.value = "";
    await fetchUsers();
    toast.success(`Updated account "${editForm.username}" successfully!`);
  } catch (err) {
    const msg = err.response?.data?.message || "Failed to update CMS user.";
    editModalError.value = msg;
    toast.error(msg);
  } finally {
    submittingEdit.value = false;
  }
};

const handleResendVerification = async (u) => {
  if (!u || !u.userId) return;
  resendingUserId.value = u.userId;
  try {
    const res = await axios.post(`/api/admin/users/${u.userId}/resend-verification`);
    toast.success(res.data?.message || `Verification link resent to ${u.email}.`);
    await fetchUsers();
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to resend verification email.");
  } finally {
    resendingUserId.value = null;
  }
};

const openResetModal = (u) => {
  resetTarget.value = u;
  resetPasswordValue.value = generateStrongPassword();
  showResetPassword.value = true;
  showResetModal.value = true;
};

const closeResetModal = () => {
  showResetModal.value = false;
  resetTarget.value = null;
  resetPasswordValue.value = "";
};

const submitResetPassword = async () => {
  if (!resetTarget.value) return;
  submittingReset.value = true;
  try {
    const targetUsername = resetTarget.value.username;
    const targetEmail = resetTarget.value.email;
    const submittedPassword = resetPasswordValue.value;

    const res = await axios.post(`/api/admin/users/${resetTarget.value.userId}/reset-password`, {
      temporaryPassword: submittedPassword,
    });
    showResetModal.value = false;
    resetTarget.value = null;
    recentCredentials.value = {
      isReset: true,
      username: targetUsername,
      password: submittedPassword,
      emailNote: res.data?.emailDispatched
        ? `Temporary password reset email sent to ${targetEmail}.`
        : `Temporary password reset logged to server console for ${targetEmail}.`,
    };
    await fetchUsers();
    toast.success(res.data?.message || "Temporary password reset and emailed!");
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to reset temporary password.");
  } finally {
    submittingReset.value = false;
  }
};

const openStatusConfirmModal = (u) => {
  statusTarget.value = u;
  showStatusModal.value = true;
};

const closeStatusModal = () => {
  showStatusModal.value = false;
  statusTarget.value = null;
};

const openRevokeModal = (u) => {
  revokeTarget.value = u;
  showRevokeModal.value = true;
};

const closeRevokeModal = () => {
  showRevokeModal.value = false;
  revokeTarget.value = null;
};

const confirmRevokeUnverifiedUser = async () => {
  if (!revokeTarget.value) return;
  submittingRevoke.value = true;
  try {
    const targetUsername = revokeTarget.value.username;
    const res = await axios.delete(`/api/admin/users/${revokeTarget.value.userId}`);
    showRevokeModal.value = false;
    revokeTarget.value = null;
    if (recentCredentials.value?.username === targetUsername) {
      recentCredentials.value = null;
    }
    await fetchUsers();
    toast.success(
      res.data?.message || `Unverified invitation for "${targetUsername}" revoked and removed.`
    );
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to revoke unverified user account.");
  } finally {
    submittingRevoke.value = false;
  }
};

const confirmToggleStatus = async () => {
  if (!statusTarget.value) return;
  submittingStatus.value = true;
  try {
    const nextActive = !statusTarget.value.active;
    const targetName = statusTarget.value.fullName || statusTarget.value.username;
    await axios.put(`/api/admin/users/${statusTarget.value.userId}`, {
      active: nextActive,
    });
    showStatusModal.value = false;
    statusTarget.value = null;
    await fetchUsers();
    toast.success(`Account "${targetName}" ${nextActive ? "reactivated" : "suspended"}.`);
  } catch (err) {
    toast.error(err.response?.data?.message || "Failed to update account status.");
  } finally {
    submittingStatus.value = false;
  }
};

// Display Helpers
const getInitials = (name) => {
  if (!name) return "U";
  const parts = String(name).trim().split(/\s+/);
  if (parts.length >= 2) return (parts[0][0] + parts[1][0]).toUpperCase();
  return parts[0].slice(0, 2).toUpperCase();
};

const formatRoleLabel = (role) => {
  if (role === "SUPER_ADMIN") return "Super Admin";
  if (role === "CONTENT_ADMIN") return "Content Admin";
  if (role === "CONTENT_EDITOR") return "Content Editor";
  if (role === "MEDIA_OFFICER") return "Media Officer";
  return role || "User";
};

const roleBadgeClass = (role) => {
  if (role === "SUPER_ADMIN") return "bg-amber-50 text-amber-800 border-amber-200";
  if (role === "CONTENT_ADMIN") return "bg-cyan-50 text-cyan-800 border-cyan-200";
  if (role === "CONTENT_EDITOR") return "bg-indigo-50 text-indigo-800 border-indigo-200";
  return "bg-purple-50 text-purple-800 border-purple-200";
};

const roleDotClass = (role) => {
  if (role === "SUPER_ADMIN") return "bg-amber-500";
  if (role === "CONTENT_ADMIN") return "bg-[#008795]";
  if (role === "CONTENT_EDITOR") return "bg-indigo-500";
  return "bg-purple-500";
};

const formatDateTime = (dt) => {
  if (!dt) return "Never";
  try {
    const d = new Date(dt);
    if (isNaN(d.getTime())) return dt;
    return d.toLocaleString("en-US", {
      year: "numeric",
      month: "short",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  } catch {
    return dt;
  }
};

onMounted(fetchUsers);
</script>

<style scoped>
.custom-scrollbar {
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 9999px;
}
</style>
