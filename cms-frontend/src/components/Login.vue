<template>
  <div class="min-h-screen flex relative bg-[linear-gradient(145deg,#002e35,#004d5a,#008795)] font-sans overflow-x-hidden selection:bg-cyan-500 selection:text-white">
    <!-- Full-screen Background Overlays -->
    <div class="absolute inset-0 bg-login-wallpaper bg-cover bg-center opacity-25 mix-blend-overlay pointer-events-none"></div>
    <div class="absolute inset-0 bg-gradient-to-br from-[#002e35]/95 via-[#004d5a]/85 to-[#002e35]/95 pointer-events-none"></div>

    <!-- Left Side: DFD Branding -->
    <div class="hidden md:flex md:w-1/2 relative z-10 overflow-hidden">
      <!-- Ambient glow on left hero -->
      <div class="absolute top-1/4 left-1/4 w-96 h-96 bg-cyan-500/10 rounded-full blur-3xl pointer-events-none"></div>

      <!-- Logo and Information -->
      <div class="relative z-10 p-10 lg:p-16 flex flex-col items-center justify-center w-full text-center h-full">
        <!-- Glowing Pill Badge -->
        <div class="mb-8 px-5 py-1.5 rounded-full bg-white/10 border border-white/20 backdrop-blur-sm text-white/90 text-xs font-bold tracking-widest uppercase shadow-[0_0_20px_rgba(255,255,255,0.15)] flex items-center gap-2">
          <i class="fas fa-shield-alt text-cyan-300"></i> OFFICIAL TREASURY PORTAL
        </div>

        <div class="mb-8 relative">
           <!-- Emblem glow effect -->
           <div class="absolute inset-0 bg-white/10 blur-2xl rounded-full scale-150"></div>
           <img src="/emblem.svg" alt="Sri Lanka National Emblem" class="relative z-10 w-36 h-36 object-contain mx-auto drop-shadow-2xl" />
        </div>
        <h1 class="text-4xl lg:text-5xl font-black text-white mb-4 tracking-tight uppercase leading-[1.1]">DEPARTMENT OF DEVELOPMENT FINANCE</h1>
        <p class="text-teal-100 font-bold tracking-[0.25em] uppercase text-xs lg:text-sm opacity-90 leading-relaxed max-w-lg">
          MINISTRY OF FINANCE, PLANNING AND ECONOMIC DEVELOPMENT
        </p>
        <div class="w-16 h-1 bg-cyan-400 rounded-full mt-10 shadow-[0_0_10px_rgba(34,211,238,0.5)]"></div>

        <!-- 3 Horizontal Security Indicators -->
        <div class="mt-auto pt-16 flex flex-col sm:flex-row items-center justify-center gap-3 sm:gap-6 text-cyan-50/70 text-[10px] font-bold tracking-widest uppercase">
          <div class="flex items-center gap-2"><i class="fas fa-lock text-cyan-400/80 text-sm"></i> 256-Bit TLS Encryption</div>
          <div class="hidden sm:block w-1 h-1 bg-cyan-400/50 rounded-full"></div>
          <div class="flex items-center gap-2"><i class="fas fa-user-shield text-cyan-400/80 text-sm"></i> Authorized Personnel Only</div>
          <div class="hidden sm:block w-1 h-1 bg-cyan-400/50 rounded-full"></div>
          <div class="flex items-center gap-2"><i class="fas fa-university text-cyan-400/80 text-sm"></i> Ministry of Finance</div>
        </div>
      </div>
    </div>

    <!-- Right Side: Login Form -->
    <div class="w-full md:w-1/2 flex flex-col items-center justify-center p-4 sm:p-8 relative z-10">
      <!-- Ambient glow on right form -->
      <div class="absolute top-1/3 right-1/4 w-80 h-80 bg-teal-500/10 rounded-full blur-3xl pointer-events-none"></div>

      <div class="w-full max-w-[28rem] relative z-10">
        <!-- Card -->
        <div class="bg-white rounded-[2rem] shadow-2xl shadow-black/25 border border-gray-100 p-8 sm:p-12 transition-all">
          <div class="mb-8 text-center">
            <div class="md:hidden flex flex-col items-center justify-center mb-6 gap-4">
               <img src="/emblem.svg" alt="Sri Lanka National Emblem" class="w-20 h-20 object-contain drop-shadow-md" />
               <div class="px-4 py-1.5 rounded-full bg-teal-50 border border-teal-100 text-teal-800 text-[10px] font-bold tracking-widest uppercase flex items-center gap-1.5 shadow-sm">
                 <i class="fas fa-shield-alt text-teal-600"></i> OFFICIAL TREASURY PORTAL
               </div>
            </div>
            <h2 class="text-3xl font-extrabold text-gray-900 tracking-tight text-center">Welcome</h2>
            <p class="text-gray-500 text-sm mt-2 font-medium text-center">Sign in to DFD Admin Panel</p>
          </div>

          <!-- Session Timeout / Expired Alert -->
          <div v-if="timeoutNotice || expiredNotice" class="mb-6 px-4 py-3 rounded-2xl bg-amber-50 text-amber-800 text-xs sm:text-sm font-semibold border border-amber-200 flex items-center gap-3 shadow-sm">
            <div class="w-8 h-8 rounded-full bg-amber-100 text-amber-700 flex items-center justify-center shrink-0">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
            <span v-if="timeoutNotice">Your session expired due to 15 minutes of inactivity. Please sign in again.</span>
            <span v-else>Your session has expired or was invalidated. Please sign in again.</span>
          </div>

          <!-- Credential Recovery Success Alert -->
          <div v-if="recoverySuccessBanner" class="mb-6 px-4 py-3 rounded-2xl bg-emerald-50 text-emerald-800 text-xs sm:text-sm font-semibold border border-emerald-200 flex items-center justify-between gap-3 shadow-sm animate-fade-in">
            <div class="flex items-center gap-2.5">
              <div class="w-7 h-7 rounded-full bg-emerald-100 text-emerald-700 flex items-center justify-center shrink-0">
                <i class="fas fa-check text-xs"></i>
              </div>
              <span>{{ recoverySuccessBanner }}</span>
            </div>
            <button @click="recoverySuccessBanner = ''" class="text-emerald-600 hover:text-emerald-900 font-bold text-xs">
              <i class="fas fa-times"></i>
            </button>
          </div>

          <form @submit.prevent="login" class="space-y-5">
            <!-- Username -->
            <div class="space-y-1.5">
              <label class="block text-sm font-bold text-gray-700 ml-1">Username</label>
              <div class="relative group">
                <div class="absolute inset-y-0 left-0 pl-5 flex items-center pointer-events-none text-gray-400 group-focus-within:text-[#008795] transition-colors">
                  <i class="fas fa-user-shield text-sm"></i>
                </div>
                <input
                  v-model="credentials.username"
                  type="text"
                  placeholder="Enter your username"
                  required
                  autocomplete="off"
                  autocapitalize="none"
                  spellcheck="false"
                  :disabled="isLockedOut"
                  class="custom-hover-input w-full pl-11 pr-4 py-2.5 text-sm bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 font-medium placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm disabled:opacity-60 disabled:cursor-not-allowed"
                />
              </div>
            </div>

            <!-- Password -->
            <div class="space-y-1.5">
              <label class="block text-sm font-bold text-gray-700 ml-1">Password</label>
              <div class="relative group">
                <div class="absolute inset-y-0 left-0 pl-5 flex items-center pointer-events-none text-gray-400 group-focus-within:text-[#008795] transition-colors">
                  <i class="fas fa-lock text-sm"></i>
                </div>
                <input
                  v-model="credentials.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="Enter your password"
                  required
                  autocomplete="off"
                  :disabled="isLockedOut"
                  class="custom-hover-input w-full pl-11 pr-11 py-2.5 text-sm bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 font-medium placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm disabled:opacity-60 disabled:cursor-not-allowed"
                />
                <button 
                  type="button"
                  @click="showPassword = !showPassword"
                  class="absolute right-3 top-1/2 -translate-y-1/2 p-2 text-gray-400 hover:text-[#008795] hover:bg-gray-100 rounded-xl transition-all"
                >
                  <svg v-if="!showPassword" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" /></svg>
                  <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l18 18" /></svg>
                </button>
              </div>
            </div>

            <!-- Human Verification Challenge (Offline Compatible Standard) -->
            <div class="space-y-1.5 pt-1">
              <div class="flex items-center justify-between ml-1">
                <label class="block text-sm font-bold text-gray-700">Security Verification</label>
                <span class="text-[10px] font-bold text-gray-400 uppercase tracking-wider">Human Challenge</span>
              </div>
              <div class="flex items-center gap-2.5">
                <!-- Visual Code Canvas -->
                <div class="relative shrink-0 rounded-2xl overflow-hidden border border-gray-200 bg-gray-50/90 shadow-sm flex items-center justify-center p-1">
                  <canvas
                    ref="captchaCanvasRef"
                    width="135"
                    height="40"
                    class="rounded-xl cursor-pointer select-none"
                    title="Click to refresh security code"
                    @click="generateCaptcha"
                  ></canvas>
                </div>

                <!-- Refresh Button -->
                <button
                  type="button"
                  @click="generateCaptcha"
                  class="p-2.5 rounded-2xl border border-gray-200 bg-gray-50 hover:bg-gray-100 text-gray-600 hover:text-[#008795] transition-all shrink-0 active:scale-95 shadow-sm"
                  title="Generate new verification code"
                >
                  <svg class="w-5 h-5 transition-transform duration-300 hover:rotate-180" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
                  </svg>
                </button>

                <!-- Verification Code Input -->
                <div class="flex-1">
                  <input
                    v-model="captchaInput"
                    type="text"
                    maxlength="5"
                    placeholder="Enter code"
                    required
                    autocomplete="off"
                    :disabled="isLockedOut"
                    class="custom-hover-input w-full px-3 py-2 text-center text-sm font-mono font-black tracking-widest uppercase bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm disabled:opacity-60 disabled:cursor-not-allowed"
                  />
                </div>
              </div>
              <p v-if="captchaError" class="text-xs text-red-600 font-bold ml-1 flex items-center gap-1.5 pt-0.5">
                <i class="fas fa-exclamation-circle text-xs"></i> {{ captchaError }}
              </p>
            </div>

            <!-- Remember Me & Forgot Password -->
            <div class="flex items-center justify-between pt-1">
              <label class="flex items-center gap-2.5 cursor-pointer group">
                <div class="relative flex items-center justify-center w-5 h-5">
                  <input
                    v-model="rememberDevice"
                    type="checkbox"
                    class="peer appearance-none w-5 h-5 border-2 border-gray-300 rounded-md bg-white checked:bg-[#008795] checked:border-[#008795] focus:outline-none focus:ring-4 focus:ring-[#008795]/20 transition-all cursor-pointer"
                  />
                  <i class="fas fa-check absolute text-white text-xs opacity-0 peer-checked:opacity-100 pointer-events-none transition-opacity"></i>
                </div>
                <span class="text-sm font-semibold text-gray-700 group-hover:text-gray-900 transition-colors select-none">Remember device</span>
              </label>
              <button
                type="button"
                @click="openRecoveryModal"
                class="text-sm font-bold text-[#008795] hover:text-[#006f7a] hover:underline transition-all cursor-pointer bg-transparent border-none p-0"
              >
                Forgot credentials?
              </button>
            </div>

            <!-- Lockout Countdown Banner -->
            <div v-if="isLockedOut" class="px-5 py-4 rounded-2xl bg-red-50 text-red-800 border border-red-200 space-y-2 shadow-sm animate-fade-in">
              <div class="flex items-center gap-3 font-bold text-sm text-red-900">
                <div class="w-8 h-8 rounded-full bg-red-100 flex items-center justify-center shrink-0">
                  <i class="fas fa-user-lock text-red-600"></i>
                </div>
                <span>Security Lockout Active</span>
              </div>
              <p class="text-xs text-red-700 font-medium leading-relaxed">
                Too many consecutive failed login attempts. To protect government infrastructure, access from your account/IP is temporarily locked.
              </p>
              <div class="pt-1.5 flex items-center justify-between text-xs font-bold text-red-900 bg-red-100/70 p-2.5 rounded-xl">
                <span>Lockout expires in:</span>
                <span class="font-mono text-base font-black text-red-700 px-2.5 py-0.5 bg-white rounded-lg shadow-sm border border-red-200">
                  {{ formattedLockoutTime }}
                </span>
              </div>
            </div>

            <!-- Generic Failed Error Message with Remaining Attempts Feedback -->
            <div v-else-if="errorMessage" class="px-5 py-4 rounded-2xl bg-red-50 text-red-700 text-sm font-bold border border-red-100 flex items-start gap-3 shadow-sm animate-fade-in">
              <div class="w-8 h-8 rounded-full bg-red-100 flex items-center justify-center shrink-0 mt-0.5">
                <i class="fas fa-exclamation-triangle text-red-600"></i>
              </div>
              <div class="flex-1">
                <p>{{ errorMessage }}</p>
                <div v-if="remainingAttempts !== null && remainingAttempts > 0" class="text-xs font-semibold text-amber-700 bg-amber-50 border border-amber-200 rounded-lg p-1.5 mt-2 flex items-center gap-1.5">
                  <i class="fas fa-shield-alt text-amber-600"></i>
                  <span><strong>{{ remainingAttempts }} attempt{{ remainingAttempts === 1 ? '' : 's' }} remaining</strong> before a 15-minute temporary lockout.</span>
                </div>
              </div>
            </div>

            <!-- Login Button -->
            <button
              type="submit"
              :disabled="isLoading || isLockedOut"
              class="w-full bg-[#008795] hover:bg-[#006f7a] text-white font-bold py-3 text-sm rounded-xl shadow-[0_8px_20px_rgba(0,135,149,0.3)] hover:shadow-[0_12px_25px_rgba(0,135,149,0.4)] transition-all duration-300 hover:-translate-y-1 active:translate-y-0 active:scale-[0.98] disabled:opacity-60 disabled:hover:translate-y-0 disabled:hover:scale-100 disabled:cursor-not-allowed flex items-center justify-center gap-3 group mt-4 relative overflow-hidden"
            >
              <div class="absolute inset-0 bg-white/20 translate-y-full group-hover:translate-y-0 transition-transform duration-300 ease-out"></div>
              
              <span v-if="isLockedOut" class="flex items-center gap-2 relative z-10 tracking-wide font-mono text-sm">
                <i class="fas fa-lock"></i> Locked ({{ formattedLockoutTime }})
              </span>
              <span v-else-if="!isLoading" class="flex items-center gap-2.5 relative z-10 tracking-wide text-base">
                Sign In 
                <i class="fas fa-arrow-right opacity-90 group-hover:translate-x-1.5 transition-transform duration-300"></i>
              </span>
              <div v-else class="flex items-center gap-3 relative z-10">
                <span class="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
                Authenticating...
              </div>
            </button>
          </form>
        </div>

        <!-- Footer Credit (Under the Card) -->
        <div class="mt-8 flex flex-col items-center justify-center gap-1.5 text-[11px] text-gray-300/80 font-bold tracking-[0.2em] uppercase">
          <div class="flex items-center gap-2">
            <i class="fas fa-lock text-cyan-400/80 text-sm"></i> OFFICIAL DFD CORPORATE PORTAL
          </div>
          <span class="text-[9px] text-gray-400/70 tracking-wider font-medium">V2.0.0 • HARDENED SECURE SESSION</span>
        </div>
      </div>
    </div>

    <!-- CREDENTIAL RECOVERY MODAL -->
    <div
      v-if="showRecoveryModal"
      @click.self="closeRecoveryModal"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black/65 backdrop-blur-md px-4 py-6 overflow-y-auto"
    >
      <div class="relative w-full max-w-lg rounded-[2rem] bg-white border border-cyan-500/30 p-6 sm:p-10 shadow-[0_25px_60px_rgba(0,0,0,0.5),0_0_30px_rgba(0,135,149,0.15)] overflow-hidden transition-all animate-fade-in my-auto">
        <!-- Ambient accents -->
        <div class="pointer-events-none absolute -top-16 -right-16 w-44 h-44 rounded-full bg-cyan-400/10 blur-3xl"></div>
        <div class="pointer-events-none absolute -bottom-16 -left-16 w-44 h-44 rounded-full bg-teal-500/10 blur-3xl"></div>

        <!-- Modal Header -->
        <div class="relative z-10 flex items-start justify-between pb-5 border-b border-gray-100">
          <div class="flex items-center gap-3.5">
            <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-[#003842] to-[#008795] border border-cyan-400/30 flex items-center justify-center shadow-md shadow-cyan-900/15 shrink-0">
              <img src="/emblem.svg" alt="Emblem" class="w-7 h-7 object-contain brightness-110" />
            </div>
            <div>
              <div class="flex items-center gap-2">
                <h3 class="text-lg font-black text-gray-900 tracking-tight">Credential Recovery</h3>
                <span class="px-2 py-0.5 text-[9px] font-extrabold uppercase tracking-wider rounded-full bg-teal-50 text-teal-800 border border-teal-200">Official</span>
              </div>
              <p class="text-xs text-gray-500 font-medium mt-0.5">DFD CMS Administrative Portal</p>
            </div>
          </div>
          <button
            @click="closeRecoveryModal"
            class="p-2 text-gray-400 hover:text-gray-700 hover:bg-gray-100 rounded-xl transition-all"
            title="Close"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <!-- Step Indicator (Only visible during Step 1 & 2) -->
        <div v-if="recoveryStep !== 3" class="relative z-10 grid grid-cols-2 gap-2 my-5 p-1 bg-gray-50 rounded-2xl border border-gray-100">
          <div
            :class="[
              'py-2 text-center text-xs font-bold rounded-xl transition-all flex items-center justify-center gap-2',
              recoveryStep === 1
                ? 'bg-[#008795] text-white shadow-sm'
                : 'text-gray-400'
            ]"
          >
            <span class="w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-black border"
                  :class="recoveryStep === 1 ? 'border-white/50 bg-white/20' : 'border-gray-300'">1</span>
            <span>Request OTP</span>
          </div>
          <div
            :class="[
              'py-2 text-center text-xs font-bold rounded-xl transition-all flex items-center justify-center gap-2',
              recoveryStep === 2
                ? 'bg-[#008795] text-white shadow-sm'
                : 'text-gray-400'
            ]"
          >
            <span class="w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-black border"
                  :class="recoveryStep === 2 ? 'border-white/50 bg-white/20' : 'border-gray-300'">2</span>
            <span>Verify &amp; Reset</span>
          </div>
        </div>

        <!-- Error Feedback Banner -->
        <div v-if="recoveryError" class="relative z-10 mb-4 p-3.5 rounded-2xl bg-red-50 text-red-700 text-xs font-bold border border-red-200 flex items-start gap-2.5 shadow-sm animate-fade-in">
          <i class="fas fa-exclamation-circle text-sm text-red-600 mt-0.5 shrink-0"></i>
          <span class="flex-1">{{ recoveryError }}</span>
        </div>

        <!-- Success Notice Banner (e.g. Code Dispatched) -->
        <div v-if="recoveryNotice && recoveryStep === 2" class="relative z-10 mb-4 p-3.5 rounded-2xl bg-teal-50 text-teal-800 text-xs font-medium border border-teal-200 flex items-start gap-2.5 shadow-sm animate-fade-in">
          <i class="fas fa-info-circle text-sm text-teal-600 mt-0.5 shrink-0"></i>
          <span class="flex-1">{{ recoveryNotice }}</span>
        </div>

        <!-- STEP 1 VIEW: Request Verification Code -->
        <form v-if="recoveryStep === 1" @submit.prevent="handleSendOtp" class="relative z-10 space-y-4">
          <p class="text-xs text-gray-600 leading-relaxed">
            Enter your administrative username or registered official government email address. A one-time 6-digit verification code will be dispatched.
          </p>

          <div class="space-y-1.5">
            <label class="block text-xs font-bold text-gray-700 ml-1">Admin Username or Registered Email</label>
            <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-gray-400 group-focus-within:text-[#008795] transition-colors">
                <i class="fas fa-user-shield text-sm"></i>
              </div>
              <input
                v-model="recoveryForm.identifier"
                type="text"
                placeholder="e.g. admin or admin@treasury.gov.lk"
                required
                autocomplete="off"
                autocapitalize="none"
                spellcheck="false"
                :disabled="recoveryLoading"
                class="w-full pl-11 pr-4 py-2.5 text-sm bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 font-medium placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm"
              />
            </div>
          </div>

          <div class="pt-2 space-y-3">
            <button
              type="submit"
              :disabled="recoveryLoading"
              class="w-full bg-[#008795] hover:bg-[#006f7a] text-white font-bold py-3 text-sm rounded-xl shadow-lg shadow-cyan-900/15 hover:shadow-cyan-900/25 transition-all duration-300 disabled:opacity-60 disabled:cursor-not-allowed flex items-center justify-center gap-2"
            >
              <span v-if="recoveryLoading" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
              <span>{{ recoveryLoading ? 'Dispatching Verification Code...' : 'Send Verification Code' }}</span>
            </button>

            <button
              type="button"
              @click="closeRecoveryModal"
              class="w-full py-2.5 text-xs font-bold text-gray-500 hover:text-gray-800 transition"
            >
              Back to Sign In
            </button>
          </div>
        </form>

        <!-- STEP 2 VIEW: Enter Code & New Password -->
        <form v-else-if="recoveryStep === 2" @submit.prevent="handleResetPassword" class="relative z-10 space-y-4">
          <!-- 6-Digit OTP Input -->
          <div class="space-y-1.5">
            <div class="flex items-center justify-between ml-1">
              <label class="block text-xs font-bold text-gray-700">6-Digit Verification Code</label>
              <button
                type="button"
                @click="resendOtp"
                :disabled="resendCooldown > 0 || recoveryLoading"
                class="text-[11px] font-bold text-[#008795] hover:text-[#006f7a] disabled:text-gray-400 transition"
              >
                {{ resendCooldown > 0 ? `Resend code in ${resendCooldown}s` : 'Resend code' }}
              </button>
            </div>
            <div class="relative">
              <input
                v-model="recoveryForm.otp"
                type="text"
                maxlength="32"
                placeholder="Enter 6-digit OTP"
                required
                autocomplete="off"
                spellcheck="false"
                :disabled="recoveryLoading"
                class="w-full px-4 py-2.5 text-center text-lg font-mono font-black tracking-[0.3em] uppercase bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm"
              />
            </div>
          </div>

          <!-- New Password -->
          <div class="space-y-1.5">
            <label class="block text-xs font-bold text-gray-700 ml-1">New Password</label>
            <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-gray-400 group-focus-within:text-[#008795] transition-colors">
                <i class="fas fa-key text-sm"></i>
              </div>
              <input
                v-model="recoveryForm.newPassword"
                :type="showNewPassword ? 'text' : 'password'"
                placeholder="Enter strong new password"
                required
                autocomplete="new-password"
                :disabled="recoveryLoading"
                class="w-full pl-11 pr-11 py-2.5 text-sm bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 font-medium placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm"
              />
              <button
                type="button"
                @click="showNewPassword = !showNewPassword"
                class="absolute inset-y-0 right-0 pr-4 flex items-center text-gray-400 hover:text-gray-600 transition-colors"
              >
                <i :class="showNewPassword ? 'fas fa-eye-slash' : 'fas fa-eye'" class="text-sm"></i>
              </button>
            </div>

            <!-- Live Password Strength Checklist -->
            <div class="p-3 bg-gray-50/80 rounded-2xl border border-gray-100 text-[11px] space-y-1 mt-1">
              <p class="font-bold text-gray-500 uppercase tracking-wider text-[9px] mb-1.5">Security Requirements</p>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-1.5">
                <div :class="['flex items-center gap-1.5 font-medium', passwordChecks.length ? 'text-emerald-700' : 'text-gray-400']">
                  <i :class="passwordChecks.length ? 'fas fa-check-circle text-emerald-500' : 'fas fa-circle text-[8px] text-gray-300'"></i>
                  <span>At least 8 characters</span>
                </div>
                <div :class="['flex items-center gap-1.5 font-medium', passwordChecks.uppercase ? 'text-emerald-700' : 'text-gray-400']">
                  <i :class="passwordChecks.uppercase ? 'fas fa-check-circle text-emerald-500' : 'fas fa-circle text-[8px] text-gray-300'"></i>
                  <span>1 uppercase letter (A-Z)</span>
                </div>
                <div :class="['flex items-center gap-1.5 font-medium', passwordChecks.lowercase ? 'text-emerald-700' : 'text-gray-400']">
                  <i :class="passwordChecks.lowercase ? 'fas fa-check-circle text-emerald-500' : 'fas fa-circle text-[8px] text-gray-300'"></i>
                  <span>1 lowercase letter (a-z)</span>
                </div>
                <div :class="['flex items-center gap-1.5 font-medium', passwordChecks.number ? 'text-emerald-700' : 'text-gray-400']">
                  <i :class="passwordChecks.number ? 'fas fa-check-circle text-emerald-500' : 'fas fa-circle text-[8px] text-gray-300'"></i>
                  <span>1 number (0-9)</span>
                </div>
                <div :class="['flex items-center gap-1.5 font-medium sm:col-span-2', passwordChecks.special ? 'text-emerald-700' : 'text-gray-400']">
                  <i :class="passwordChecks.special ? 'fas fa-check-circle text-emerald-500' : 'fas fa-circle text-[8px] text-gray-300'"></i>
                  <span>1 special symbol (!@#$%^&amp;*...)</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Confirm New Password -->
          <div class="space-y-1.5">
            <label class="block text-xs font-bold text-gray-700 ml-1">Confirm New Password</label>
            <div class="relative group">
              <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none text-gray-400 group-focus-within:text-[#008795] transition-colors">
                <i class="fas fa-lock text-sm"></i>
              </div>
              <input
                v-model="recoveryForm.confirmPassword"
                :type="showConfirmPassword ? 'text' : 'password'"
                placeholder="Re-enter new password"
                required
                autocomplete="new-password"
                :disabled="recoveryLoading"
                class="w-full pl-11 pr-11 py-2.5 text-sm bg-gray-50/70 border border-gray-200 rounded-2xl text-gray-900 font-medium placeholder-gray-400 focus:bg-white focus:border-[#008795] focus:ring-4 focus:ring-[#008795]/10 outline-none transition-all shadow-sm"
              />
              <button
                type="button"
                @click="showConfirmPassword = !showConfirmPassword"
                class="absolute inset-y-0 right-0 pr-4 flex items-center text-gray-400 hover:text-gray-600 transition-colors"
              >
                <i :class="showConfirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'" class="text-sm"></i>
              </button>
            </div>
            <!-- Match feedback -->
            <p v-if="recoveryForm.confirmPassword && !passwordsMatch" class="text-[11px] text-red-600 font-bold ml-1 flex items-center gap-1">
              <i class="fas fa-times-circle"></i> Passwords do not match
            </p>
            <p v-else-if="recoveryForm.confirmPassword && passwordsMatch" class="text-[11px] text-emerald-600 font-bold ml-1 flex items-center gap-1">
              <i class="fas fa-check-circle"></i> Passwords match
            </p>
          </div>

          <div class="pt-2 space-y-3">
            <button
              type="submit"
              :disabled="recoveryLoading || !isPasswordValid || !passwordsMatch || !recoveryForm.otp"
              class="w-full bg-[#008795] hover:bg-[#006f7a] text-white font-bold py-3 text-sm rounded-xl shadow-lg shadow-cyan-900/15 hover:shadow-cyan-900/25 transition-all duration-300 disabled:opacity-60 disabled:cursor-not-allowed flex items-center justify-center gap-2"
            >
              <span v-if="recoveryLoading" class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
              <span>{{ recoveryLoading ? 'Updating Credentials...' : 'Reset Credentials' }}</span>
            </button>

            <button
              type="button"
              @click="recoveryStep = 1"
              class="w-full py-2.5 text-xs font-bold text-gray-500 hover:text-gray-800 transition"
            >
              Back to Code Request
            </button>
          </div>
        </form>

        <!-- STEP 3 VIEW: Success Confirmation -->
        <div v-else-if="recoveryStep === 3" class="relative z-10 text-center py-4 space-y-5 animate-fade-in">
          <div class="w-16 h-16 rounded-full bg-emerald-50 border-2 border-emerald-200 text-emerald-600 flex items-center justify-center mx-auto shadow-lg shadow-emerald-500/15">
            <i class="fas fa-check text-2xl"></i>
          </div>

          <div>
            <h4 class="text-xl font-black text-gray-900 tracking-tight">Credentials Updated!</h4>
            <p class="text-xs text-gray-500 mt-2 max-w-sm mx-auto leading-relaxed">
              Your password has been successfully reset. Any active security lockouts for your account have been cleared.
            </p>
          </div>

          <button
            type="button"
            @click="finishRecovery"
            class="w-full bg-[#008795] hover:bg-[#006f7a] text-white font-bold py-3 text-sm rounded-xl shadow-lg shadow-cyan-900/15 transition-all duration-300 flex items-center justify-center gap-2"
          >
            <span>Proceed to Sign In</span>
            <i class="fas fa-arrow-right text-xs"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useAuthStore } from "../Stores/authStore";
import { computed, reactive, ref, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import baseURL from "../Services/baseURL";

export default {
  setup() {
    const authStore = useAuthStore();
    const router = useRouter();
    const route = useRoute();

    const showPassword = ref(false);
    const isLoading = ref(false);
    const rememberDevice = ref(false);

    const credentials = reactive({
      username: "",
      password: "",
    });

    // Verification Challenge State
    const captchaCanvasRef = ref(null);
    const captchaCode = ref("");
    const captchaInput = ref("");
    const captchaError = ref("");

    // Lockout & Error State
    const errorMessage = ref("");
    const remainingAttempts = ref(null);
    const isLockedOut = ref(false);
    const lockoutSecondsRemaining = ref(0);
    let lockoutInterval = null;

    // Credential Recovery Modal State
    const showRecoveryModal = ref(false);
    const recoveryStep = ref(1); // 1: Request Code, 2: Verify & Reset, 3: Success
    const recoveryLoading = ref(false);
    const recoveryError = ref("");
    const recoveryNotice = ref("");
    const recoverySuccessBanner = ref("");
    const showNewPassword = ref(false);
    const showConfirmPassword = ref(false);
    const resendCooldown = ref(0);
    let resendTimer = null;

    const recoveryForm = reactive({
      identifier: "",
      otp: "",
      newPassword: "",
      confirmPassword: "",
    });

    // Password strength criteria
    const passwordChecks = computed(() => {
      const p = recoveryForm.newPassword || "";
      return {
        length: p.length >= 8,
        uppercase: /[A-Z]/.test(p),
        lowercase: /[a-z]/.test(p),
        number: /[0-9]/.test(p),
        special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(p),
      };
    });

    const isPasswordValid = computed(() => {
      const c = passwordChecks.value;
      return c.length && c.uppercase && c.lowercase && c.number && c.special;
    });

    const passwordsMatch = computed(() => {
      return (
        recoveryForm.newPassword &&
        recoveryForm.newPassword === recoveryForm.confirmPassword
      );
    });

    // Session timeout / expired notices
    const timeoutNotice = computed(() => route.query.reason === "timeout");
    const expiredNotice = computed(() => route.query.reason === "expired");

    // Formatted countdown: MM:SS
    const formattedLockoutTime = computed(() => {
      const totalSec = lockoutSecondsRemaining.value;
      if (totalSec <= 0) return "00:00";
      const m = Math.floor(totalSec / 60);
      const s = totalSec % 60;
      return `${m.toString().padStart(2, "0")}:${s.toString().padStart(2, "0")}`;
    });

    const startLockoutCountdown = (seconds) => {
      isLockedOut.value = true;
      lockoutSecondsRemaining.value = seconds;
      sessionStorage.setItem("dfd_lockout_expiry", (Date.now() + seconds * 1000).toString());

      if (lockoutInterval) clearInterval(lockoutInterval);
      lockoutInterval = setInterval(() => {
        lockoutSecondsRemaining.value--;
        if (lockoutSecondsRemaining.value <= 0) {
          clearInterval(lockoutInterval);
          lockoutInterval = null;
          isLockedOut.value = false;
          sessionStorage.removeItem("dfd_lockout_expiry");
          errorMessage.value = "";
          remainingAttempts.value = null;
          generateCaptcha();
        }
      }, 1000);
    };

    const checkPersistedLockout = () => {
      const expiry = sessionStorage.getItem("dfd_lockout_expiry");
      if (expiry) {
        const remainingMs = parseInt(expiry, 10) - Date.now();
        if (remainingMs > 0) {
          startLockoutCountdown(Math.ceil(remainingMs / 1000));
        } else {
          sessionStorage.removeItem("dfd_lockout_expiry");
        }
      }
    };

    // Offline-compatible Canvas Security Code Challenge
    const generateCaptcha = () => {
      captchaInput.value = "";
      captchaError.value = "";

      // Character set without visually ambiguous glyphs (0, O, 1, I, L)
      const chars = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
      let code = "";
      for (let i = 0; i < 5; i++) {
        code += chars.charAt(Math.floor(Math.random() * chars.length));
      }
      captchaCode.value = code;

      // Draw onto Canvas
      const canvas = captchaCanvasRef.value;
      if (!canvas) return;
      const ctx = canvas.getContext("2d");
      if (!ctx) return;

      const width = canvas.width;
      const height = canvas.height;

      // Background gradient
      const bgGrad = ctx.createLinearGradient(0, 0, width, height);
      bgGrad.addColorStop(0, "#f0fdfa");
      bgGrad.addColorStop(1, "#e6fffa");
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, width, height);

      // Subtle security grid / noise lines
      ctx.strokeStyle = "rgba(0, 135, 149, 0.15)";
      ctx.lineWidth = 1;
      for (let i = 0; i < 4; i++) {
        ctx.beginPath();
        ctx.moveTo(Math.random() * width, Math.random() * height);
        ctx.bezierCurveTo(
          Math.random() * width, Math.random() * height,
          Math.random() * width, Math.random() * height,
          Math.random() * width, Math.random() * height
        );
        ctx.stroke();
      }

      // Noise dots
      for (let i = 0; i < 25; i++) {
        ctx.fillStyle = `rgba(0, 135, 149, ${Math.random() * 0.25})`;
        ctx.beginPath();
        ctx.arc(Math.random() * width, Math.random() * height, Math.random() * 1.5, 0, Math.PI * 2);
        ctx.fill();
      }

      // Draw distorted alphanumeric characters
      const charColors = ["#004d5a", "#006f7a", "#0e7490", "#0369a1", "#008795"];
      const charWidth = (width - 20) / code.length;

      ctx.font = "bold 22px 'Courier New', monospace";
      ctx.textBaseline = "middle";

      for (let i = 0; i < code.length; i++) {
        const char = code[i];
        const angle = (Math.random() - 0.5) * 0.35; // Slight rotation
        const x = 12 + i * charWidth + (Math.random() * 4 - 2);
        const y = height / 2 + (Math.random() * 4 - 2);

        ctx.save();
        ctx.translate(x, y);
        ctx.rotate(angle);
        ctx.fillStyle = charColors[i % charColors.length];
        ctx.fillText(char, 0, 0);
        ctx.restore();
      }
    };

    const login = async () => {
      if (isLockedOut.value) return;

      // 1. Validate Security Challenge (Human Verification)
      const enteredCode = captchaInput.value.trim().toUpperCase();
      if (!enteredCode) {
        captchaError.value = "Please enter the security verification code.";
        return;
      }
      if (enteredCode !== captchaCode.value.toUpperCase()) {
        captchaError.value = "Incorrect security code. Please try again.";
        generateCaptcha();
        return;
      }

      captchaError.value = "";
      errorMessage.value = "";
      isLoading.value = true;

      // Capture and immediately clear password state from view model for security
      const submittedPassword = credentials.password;
      credentials.password = "";

      try {
        await authStore.login(
          {
            username: credentials.username,
            password: submittedPassword,
          },
          rememberDevice.value
        );

        if (authStore.isAuthenticated) {
          sessionStorage.removeItem("dfd_lockout_expiry");
          if (authStore.mustChangePassword) {
            router.push("/change-initial-password");
          } else {
            router.push("/home/view");
          }
        }
      } catch (error) {
        console.error("Login failure:", error);
        generateCaptcha();

        const status = error.response ? error.response.status : null;
        const resData = error.response ? error.response.data : {};

        if (status === 429 || resData.locked) {
          // 15-minute Lockout triggered
          const retrySec =
            resData.remainingLockoutSeconds ||
            parseInt(error.response?.headers?.["retry-after"], 10) ||
            900;
          startLockoutCountdown(retrySec);
        } else {
          // Generic uniform error response
          errorMessage.value = resData.message || "Invalid credentials. Please check your username and password.";
          remainingAttempts.value =
            typeof resData.remainingAttempts === "number" ? resData.remainingAttempts : null;
        }
      } finally {
        isLoading.value = false;
      }
    };

    // Recovery Modal Handlers
    const openRecoveryModal = () => {
      recoveryForm.identifier = credentials.username || "";
      recoveryForm.otp = "";
      recoveryForm.newPassword = "";
      recoveryForm.confirmPassword = "";
      recoveryError.value = "";
      recoveryNotice.value = "";
      recoveryStep.value = 1;
      showRecoveryModal.value = true;
    };

    const closeRecoveryModal = () => {
      showRecoveryModal.value = false;
      recoveryError.value = "";
      recoveryNotice.value = "";
    };

    const startResendCooldown = (seconds) => {
      resendCooldown.value = seconds;
      if (resendTimer) clearInterval(resendTimer);
      resendTimer = setInterval(() => {
        resendCooldown.value--;
        if (resendCooldown.value <= 0) {
          clearInterval(resendTimer);
          resendTimer = null;
        }
      }, 1000);
    };

    const handleSendOtp = async () => {
      const id = recoveryForm.identifier.trim();
      if (!id) {
        recoveryError.value = "Please enter your username or registered email.";
        return;
      }
      recoveryError.value = "";
      recoveryNotice.value = "";
      recoveryLoading.value = true;

      try {
        const res = await baseURL.post("/api/auth/forgot-password", { identifier: id });
        recoveryNotice.value =
          res.data?.message ||
          "If an authorized account matches those details, a 6-digit verification code has been dispatched.";
        recoveryStep.value = 2;
        startResendCooldown(60);
      } catch (err) {
        if (err.response && err.response.status === 429) {
          recoveryError.value =
            err.response.data?.message ||
            "Too many password reset requests. Please wait before requesting another code.";
        } else {
          recoveryError.value =
            err.response?.data?.message ||
            "Failed to dispatch verification code. Please try again.";
        }
      } finally {
        recoveryLoading.value = false;
      }
    };

    const resendOtp = () => {
      if (resendCooldown.value > 0 || recoveryLoading.value) return;
      handleSendOtp();
    };

    const handleResetPassword = async () => {
      if (!recoveryForm.otp.trim()) {
        recoveryError.value = "Please enter the 6-digit verification code.";
        return;
      }
      if (!isPasswordValid.value) {
        recoveryError.value = "Please ensure your new password satisfies all security requirements.";
        return;
      }
      if (!passwordsMatch.value) {
        recoveryError.value = "New password and confirmation do not match.";
        return;
      }

      recoveryError.value = "";
      recoveryLoading.value = true;

      try {
        await baseURL.post("/api/auth/reset-password", {
          identifier: recoveryForm.identifier.trim(),
          otp: recoveryForm.otp.trim(),
          newPassword: recoveryForm.newPassword,
        });
        recoveryStep.value = 3;
      } catch (err) {
        recoveryError.value =
          err.response?.data?.message ||
          "Failed to reset password. Please verify the code and try again.";
      } finally {
        recoveryLoading.value = false;
      }
    };

    const finishRecovery = () => {
      const username = recoveryForm.identifier.trim();
      closeRecoveryModal();
      if (username) {
        credentials.username = username;
      }
      credentials.password = "";
      errorMessage.value = "";
      recoverySuccessBanner.value = "Credentials reset successfully. Please sign in with your new password.";
    };

    onMounted(() => {
      if (route.query.verified === "1") {
        recoverySuccessBanner.value =
          "Your official email has been verified. Please sign in with your username and temporary password.";
      }
      checkPersistedLockout();
      setTimeout(generateCaptcha, 100);
    });

    onUnmounted(() => {
      if (lockoutInterval) clearInterval(lockoutInterval);
      if (resendTimer) clearInterval(resendTimer);
    });

    return {
      credentials,
      login,
      showPassword,
      isLoading,
      rememberDevice,
      captchaCanvasRef,
      captchaInput,
      captchaError,
      generateCaptcha,
      errorMessage,
      remainingAttempts,
      isLockedOut,
      formattedLockoutTime,
      timeoutNotice,
      expiredNotice,
      showRecoveryModal,
      openRecoveryModal,
      closeRecoveryModal,
      recoveryStep,
      recoveryLoading,
      recoveryError,
      recoveryNotice,
      recoverySuccessBanner,
      recoveryForm,
      showNewPassword,
      showConfirmPassword,
      resendCooldown,
      passwordChecks,
      isPasswordValid,
      passwordsMatch,
      handleSendOtp,
      resendOtp,
      handleResetPassword,
      finishRecovery,
    };
  },
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap');

.font-sans {
  font-family: 'Inter', sans-serif;
}

.custom-hover-input:hover {
  border-color: #008795;
  box-shadow: 0 0 0 1px #008795;
}

.custom-hover-input:focus {
  border-color: #008795;
  box-shadow: 0 0 0 4px rgba(0, 135, 149, 0.15);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-4px); }
  to { opacity: 1; transform: translateY(0); }
}

.animate-fade-in {
  animation: fadeIn 0.25s ease-out forwards;
}
</style>
