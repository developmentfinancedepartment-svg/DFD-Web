<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="max-w-6xl mx-auto">
      <div class="flex justify-between items-center mb-8">
        <div>
          <h1 class="text-3xl font-bold text-gray-800">Admin Management</h1>
          <p class="text-gray-600">Create, edit and manage administrative users</p>
        </div>
        <button 
          @click="openAddModal"
          class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg font-semibold transition flex items-center gap-2 shadow-lg hover:shadow-blue-200"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
          </svg>
          Add New Admin
        </button>
      </div>

      <!-- Admin Table -->
      <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-gray-50 border-b border-gray-100 font-semibold text-gray-700">
              <th class="px-6 py-4">Username</th>
              <th class="px-6 py-4">Email</th>
              <th class="px-6 py-4 text-center">Status</th>
              <th class="px-6 py-4 text-right">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-50">
            <tr v-for="admin in admins" :key="admin.userId" class="hover:bg-blue-50/30 transition">
              <td class="px-6 py-4 font-medium text-gray-800">{{ admin.username }}</td>
              <td class="px-6 py-4 text-gray-600">{{ admin.email }}</td>
              <td class="px-6 py-4 text-center">
                <button 
                  @click="toggleStatus(admin)"
                  :class="[
                    'px-3 py-1 rounded-full text-[10px] font-black uppercase tracking-wider transition-all duration-300 border',
                    admin.active 
                      ? 'bg-green-100 text-green-700 hover:bg-green-200 border-green-200' 
                      : 'bg-red-100 text-red-700 hover:bg-red-200 border-red-200'
                  ]"
                >
                  {{ admin.active ? 'ACTIVE' : 'INACTIVE' }}
                </button>
              </td>
              <td class="px-6 py-4 text-right flex justify-end gap-3">
                <button 
                  @click="openEditModal(admin)"
                  class="p-2 text-blue-600 hover:bg-blue-100 rounded-lg transition"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                  </svg>
                </button>
                <button 
                  @click="openDeleteModal(admin)"
                  class="p-2 text-red-600 hover:bg-red-100 rounded-lg transition cursor-pointer"
                >
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                </button>
              </td>
            </tr>
            <tr v-if="admins.length === 0">
              <td colspan="4" class="px-6 py-10 text-center text-gray-500 italic">No admins found.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal for Add/Edit -->
    <Teleport to="body">
      <div
        v-if="showModal"
        @click.self="showModal = false"
        class="fixed inset-0 z-[1000] flex items-center justify-center p-4 overflow-y-auto bg-slate-900/60 backdrop-blur-sm"
      >
        <div class="bg-white rounded-3xl w-full max-w-md max-h-[88vh] flex flex-col shadow-2xl border border-slate-100 overflow-hidden animate-in fade-in zoom-in duration-200">
          <!-- Sticky Header -->
          <div class="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-white shrink-0">
            <h2 class="text-xl font-bold text-slate-800">{{ isEdit ? 'Edit Admin' : 'Add New Admin' }}</h2>
            <button
              type="button"
              @click="showModal = false"
              class="p-2 text-slate-400 hover:text-slate-600 rounded-xl hover:bg-slate-100 transition cursor-pointer"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Scrollable Form Body -->
          <form id="adminAccountForm" @submit.prevent="saveAdmin" class="p-6 overflow-y-auto flex-1 space-y-4">
            <div>
              <label class="block text-sm font-semibold text-gray-700 mb-1">Username</label>
              <input 
                v-model="form.username" 
                type="text" 
                required 
                class="w-full px-4 py-2 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none transition"
                :disabled="isEdit"
              />
            </div>
            <div>
              <label class="block text-sm font-semibold text-gray-700 mb-1">Email</label>
              <input 
                v-model="form.email" 
                type="email" 
                required 
                class="w-full px-4 py-2 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none transition"
              />
            </div>
            <div v-if="!isEdit">
              <label class="block text-sm font-semibold text-gray-700 mb-1">Password</label>
              <input 
                v-model="form.password" 
                type="password" 
                required 
                class="w-full px-4 py-2 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none transition"
              />
            </div>
            <div v-if="isEdit">
              <label class="block text-sm font-semibold text-gray-700 mb-1">New Password (Leave blank to keep current)</label>
              <input 
                v-model="form.password" 
                type="password" 
                placeholder="••••••••"
                class="w-full px-4 py-2 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none transition"
              />
            </div>
            
            <div class="flex items-center gap-2 pt-2">
              <input 
                id="active-check" 
                v-model="form.active" 
                type="checkbox" 
                class="w-4 h-4 text-blue-600 rounded"
              />
              <label for="active-check" class="text-sm font-semibold text-gray-700">Account Active</label>
            </div>
          </form>

          <!-- Sticky Footer -->
          <div class="flex gap-3 px-6 py-4 border-t border-slate-100 bg-slate-50/60 shrink-0">
            <button 
              type="button" 
              @click="showModal = false"
              class="flex-1 px-4 py-2.5 border border-slate-200 text-slate-600 rounded-xl font-semibold hover:bg-slate-100 transition cursor-pointer"
            >
              Cancel
            </button>
            <button 
              type="submit"
              form="adminAccountForm"
              class="flex-1 px-4 py-2.5 bg-blue-600 text-white rounded-xl font-semibold hover:bg-blue-700 transition shadow-md cursor-pointer"
            >
              {{ isEdit ? 'Save Changes' : 'Create' }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- Unified Delete Confirmation Modal -->
    <ConfirmDeleteModal
      :show="showDeleteModal"
      title="Delete Admin Account?"
      message="Are you sure you want to permanently remove this administrative user?"
      :item-name="adminToDelete?.username || ''"
      :item-meta="adminToDelete?.email || ''"
      :is-deleting="isDeleting"
      @cancel="closeDeleteModal"
      @confirm="executeDelete"
    />
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import axios from '../axiosInstance'
import { useToastStore } from '../Stores/toastStore'
import ConfirmDeleteModal from './ConfirmDeleteModal.vue'

export default {
  name: 'AdminManagement',
  components: { ConfirmDeleteModal },
  setup() {
    const toast = useToastStore()
    const admins = ref([])
    const showModal = ref(false)
    const isEdit = ref(false)
    const targetId = ref('')
    const showDeleteModal = ref(false)
    const adminToDelete = ref(null)
    const isDeleting = ref(false)
    const form = ref({
      username: '',
      email: '',
      password: '',
      active: true
    })

    const fetchAdmins = async () => {
      try {
        const res = await axios.get('/api/superadmin/admins')
        admins.value = res.data
      } catch (err) {
        console.error('Failed to fetch admins:', err)
        toast.error('Error loading admins. Make sure you have Super Admin privileges.')
      }
    }

    const openAddModal = () => {
      isEdit.value = false
      form.value = { username: '', email: '', password: '', active: true }
      showModal.value = true
    }

    const openEditModal = (admin) => {
      isEdit.value = true
      targetId.value = admin.userId
      form.value = { 
        username: admin.username, 
        email: admin.email, 
        password: '', 
        active: admin.active 
      }
      showModal.value = true
    }

    const saveAdmin = async () => {
      try {
        if (isEdit.value) {
          await axios.put(`/api/superadmin/admins/${targetId.value}`, form.value)
        } else {
          await axios.post('/api/superadmin/admins/create', form.value)
        }
        showModal.value = false
        await fetchAdmins()
        toast.success(isEdit.value ? 'Admin account updated successfully!' : 'New admin account created successfully!')
      } catch (err) {
        toast.error(err.response?.data?.message || err.response?.data || 'Failed to save admin account.')
      }
    }

    const toggleStatus = async (admin) => {
      try {
        const nextActive = !admin.active
        await axios.put(`/api/superadmin/admins/${admin.userId}/status`, { active: nextActive })
        await fetchAdmins()
        toast.success(`Admin "${admin.username}" ${nextActive ? 'activated' : 'deactivated'}.`)
      } catch (err) {
        toast.error('Failed to update admin status.')
      }
    }

    const openDeleteModal = (admin) => {
      adminToDelete.value = admin
      showDeleteModal.value = true
    }

    const closeDeleteModal = () => {
      if (isDeleting.value) return
      showDeleteModal.value = false
      adminToDelete.value = null
    }

    const executeDelete = async () => {
      if (!adminToDelete.value) return
      isDeleting.value = true
      try {
        const deletedUsername = adminToDelete.value.username
        await axios.delete(`/api/superadmin/admins/${adminToDelete.value.userId}`)
        showDeleteModal.value = false
        adminToDelete.value = null
        await fetchAdmins()
        toast.success(`Admin "${deletedUsername}" deleted permanently.`)
      } catch (err) {
        toast.error('Failed to delete admin account.')
      } finally {
        isDeleting.value = false
      }
    }

    onMounted(fetchAdmins)

    return {
      admins, showModal, isEdit, form,
      showDeleteModal, adminToDelete, isDeleting,
      openAddModal, openEditModal, saveAdmin, toggleStatus,
      openDeleteModal, closeDeleteModal, executeDelete
    }
  }
}
</script>
