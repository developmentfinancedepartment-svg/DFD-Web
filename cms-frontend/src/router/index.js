import { createRouter, createWebHashHistory } from "vue-router";
import { useAuthStore } from "../Stores/authStore";
import { useToastStore } from "../Stores/toastStore";
import LoggingPage from "../components/Login.vue";
import HomePage from "../components/Home.vue";
import ActionPlan from "../components/ActionPlan.vue";
import PerformanceReport from "../components/PerformanceReport.vue";
import HomeView from "../components/HomeView.vue";
import Events from "../components/Events.vue";
import News from "../components/News.vue";
import HardwareSpecification from "../components/HardwareSpecification.vue";
import PageNotFound from "../components/PageNotFound.vue";
import Staff from "@/components/Staff.vue";
import StaffCategory from "@/components/StaffCategory.vue";
import StaffMember from "@/components/StaffMember.vue";
import EditStaff from "@/components/EditStaff.vue";
import UsersManagementView from "@/views/UsersManagementView.vue";
import ChangeInitialPasswordView from "@/views/ChangeInitialPasswordView.vue";
import VerifyEmailView from "@/views/VerifyEmailView.vue";
import AuditLogsView from "@/views/AuditLogsView.vue";
import ManageSchemes from "@/components/ManageSchemes.vue";
import ManageNewsView from "@/views/ManageNewsView.vue";
import AdminPublicationsView from "@/views/AdminPublicationsView.vue";
import AdminGalleryView from "@/views/AdminGalleryView.vue";
import AdminFieldVisitsView from "@/views/AdminFieldVisitsView.vue";
import ManageTeamView from "@/views/ManageTeamView.vue";

const ALL_CMS_ROLES = ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER"];
const EDITORIAL_ROLES = ["SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR"];
const ADMIN_ROLES = ["SUPER_ADMIN", "CONTENT_ADMIN"];
const SUPER_ADMIN_ONLY = ["SUPER_ADMIN"];

const router = createRouter({
  history: createWebHashHistory('/cms-dfd/'),
  routes: [
    {
      path: "/login",
      name: "login",
      component: LoggingPage,
      meta: {
        title: "Login | DFD CMS",
        requiresAuth: false,
      },
    },
    {
      path: "/verify-email",
      name: "verify-email",
      component: VerifyEmailView,
      meta: {
        title: "Verify Email | DFD CMS",
        requiresAuth: false,
      },
    },
    {
      path: "/change-initial-password",
      name: "change-initial-password",
      component: ChangeInitialPasswordView,
      meta: {
        title: "Change Temporary Password | DFD CMS",
        requiresAuth: true,
        isPasswordChangeRoute: true,
      },
    },
    {
      path: "/",
      redirect: "/login",
    },
    {
      path: "/home",
      name: "home",
      redirect: "/home/view",
    },
    {
      path: "/home/staff",
      redirect: "/home/staff/category",
    },
    {
      path: "/audit-logs",
      redirect: "/home/audit-logs",
    },
    {
      path: "/home",
      component: HomePage,
      meta: {
        requiresAuth: true,
      },
      children: [
        {
          path: "staff",
          name: "staff-home",
          component: Staff,
          meta: {
            title: "Staff Details",
            requiresAuth: true,
            allowedRoles: ADMIN_ROLES,
          },
          children: [
            {
              path: "members",
              name: "members-staff",
              component: StaffMember,
              meta: {
                title: "Staff Member",
                requiresAuth: true,
                allowedRoles: ADMIN_ROLES,
              },
            },
            {
              path: "category",
              name: "category-staff",
              component: StaffCategory,
              meta: {
                title: "Manage Category",
                requiresAuth: true,
                allowedRoles: ADMIN_ROLES,
              },
            },
            {
              path: "view-edit-staff",
              name: "view-edit-staff",
              component: EditStaff,
              meta: {
                title: "View Edit Staff",
                requiresAuth: true,
                allowedRoles: ADMIN_ROLES,
              },
            },
          ],
        },
        {
          path: "hardware_spec",
          name: "hardware-specification",
          component: HardwareSpecification,
          meta: {
            title: "Hardware Specification",
            requiresAuth: true,
            allowedRoles: ADMIN_ROLES,
          },
        },
        {
          path: "view",
          name: "view-home",
          component: HomeView,
          meta: {
            title: "Home",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
        {
          path: "action",
          name: "action-home",
          component: ActionPlan,
          meta: {
            title: "Action Plan",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "publications",
          name: "admin-publications",
          component: AdminPublicationsView,
          meta: {
            title: "Action Plans & Publications",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "performance",
          name: "performance-home",
          component: PerformanceReport,
          meta: {
            title: "Performance Report",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "event",
          name: "event-home",
          component: Events,
          meta: {
            title: "Events",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
        {
          path: "gallery",
          name: "admin-gallery-home",
          component: AdminGalleryView,
          meta: {
            title: "Gallery Management",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
        {
          path: "field-visits",
          name: "admin-field-visits-home",
          component: AdminFieldVisitsView,
          meta: {
            title: "Field Visits Management",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "team",
          name: "manage-team",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
            allowedRoles: ADMIN_ROLES,
          },
        },
        {
          path: "manage-team",
          name: "manage-team-alt",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
            allowedRoles: ADMIN_ROLES,
          },
        },
        {
          path: "news",
          name: "news-home",
          component: ManageNewsView,
          meta: {
            title: "News Ticker Headlines",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
        {
          path: "manage-news",
          name: "manage-news",
          component: ManageNewsView,
          meta: {
            title: "Manage News",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
        {
          path: "schemes",
          name: "manage-schemes",
          component: ManageSchemes,
          meta: {
            title: "Manage Schemes",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "services",
          name: "admin-services",
          component: ManageSchemes,
          meta: {
            title: "Manage Schemes",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
        {
          path: "users",
          name: "users-management",
          component: UsersManagementView,
          meta: {
            title: "CMS User Management",
            requiresAuth: true,
            allowedRoles: SUPER_ADMIN_ONLY,
          },
        },
        {
          path: "admin-management",
          name: "admin-management",
          redirect: "/home/users",
          meta: {
            requiresAuth: true,
            allowedRoles: SUPER_ADMIN_ONLY,
          },
        },
        {
          path: "audit-logs",
          name: "audit-logs",
          component: AuditLogsView,
          meta: {
            title: "Audit Logs",
            requiresAuth: true,
            allowedRoles: SUPER_ADMIN_ONLY,
          },
        }
      ],

    },
    {
      path: "/admin/gallery",
      component: HomePage,
      meta: {
        requiresAuth: true,
        allowedRoles: ALL_CMS_ROLES,
      },
      children: [
        {
          path: "",
          name: "admin-gallery",
          component: AdminGalleryView,
          meta: {
            title: "Gallery Management",
            requiresAuth: true,
            allowedRoles: ALL_CMS_ROLES,
          },
        },
      ],
    },
    {
      path: "/admin/field-visits",
      component: HomePage,
      meta: {
        requiresAuth: true,
        allowedRoles: EDITORIAL_ROLES,
      },
      children: [
        {
          path: "",
          name: "admin-field-visits",
          component: AdminFieldVisitsView,
          meta: {
            title: "Field Visits Management",
            requiresAuth: true,
            allowedRoles: EDITORIAL_ROLES,
          },
        },
      ],
    },
    {
      path: "/admin/team",
      component: HomePage,
      meta: {
        requiresAuth: true,
        allowedRoles: ADMIN_ROLES,
      },
      children: [
        {
          path: "",
          name: "admin-team-direct",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
            allowedRoles: ADMIN_ROLES,
          },
        },
      ],
    },
    {
      path: "/:catchAll(.*)",
      name: "notFound",
      component: PageNotFound,
      meta: {
        requiresAuth: false,
      },
    },
  ],
});

router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore();

  // 1. Check authentication & wall-clock idle timeout for protected routes
  if (to.meta.requiresAuth) {
    // Enforce wall-clock 15-minute idle timeout (catches laptop sleep / tab suspension / reloads)
    if (authStore.isIdleExpired()) {
      await authStore.logout();
      next({ path: "/login", query: { reason: "timeout" } });
      return;
    }

    const wasPreviouslyAuthenticated = authStore.isAuthenticated;

    // Verify active session via GET /api/auth/me (silent refresh runs automatically on 401)
    const isValidSession = await authStore.fetchCurrentUser();
    if (!isValidSession) {
      await authStore.logout();
      if (wasPreviouslyAuthenticated) {
        next({ path: "/login", query: { reason: "expired" } });
      } else {
        next("/login");
      }
      return;
    }

    // 2. Mandatory First-Login Password Change Gate
    if (authStore.mustChangePassword && !to.meta.isPasswordChangeRoute) {
      next("/change-initial-password");
      return;
    }
    if (!authStore.mustChangePassword && to.meta.isPasswordChangeRoute) {
      next("/home/view");
      return;
    }

    // 3. Granular Role-Based Access Control (RBAC) guard
    const allowedRoles = to.meta.allowedRoles;
    if (Array.isArray(allowedRoles) && allowedRoles.length > 0 && !allowedRoles.includes(authStore.role)) {
      const toast = useToastStore();
      toast.warning("Permission denied: You do not have access to that section.");
      next("/home/view");
      return;
    }

    authStore.touchActivity();
    next();
  } else {
    next();
  }
});

export default router;
