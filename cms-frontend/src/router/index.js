import { createRouter, createWebHashHistory } from "vue-router";
import { useAuthStore } from "../Stores/authStore";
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
import AdminManagement from "@/components/AdminManagement.vue"
import AuditLogs from "@/components/AuditLogs.vue"
import AuditLogsView from "@/views/AuditLogsView.vue"
import ManageSchemes from "@/components/ManageSchemes.vue"
import ManageNewsView from "@/views/ManageNewsView.vue"
import AdminPublicationsView from "@/views/AdminPublicationsView.vue"
import AdminGalleryView from "@/views/AdminGalleryView.vue"
import AdminFieldVisitsView from "@/views/AdminFieldVisitsView.vue"
import ManageTeamView from "@/views/ManageTeamView.vue"


const router = createRouter({
  history: createWebHashHistory('/cms-dfd/'),
  routes: [
    // ... existing routes ...
    {
      path: "/login",
      name: "login",
      component: LoggingPage,
      meta: {
        title: "Login|CMS",
        requiresAuth: false,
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
          },
          children: [
            {
              path: "members",
              name: "members-staff",
              component: StaffMember,
              meta: {
                title: "Staff Member",
                requiresAuth: true,
              },
            },
            {
              path: "category",
              name: "category-staff",
              component: StaffCategory,
              meta: {
                title: "Manage Category",
                requiresAuth: true,
              },
            },
            {
              path: "view-edit-staff",
              name: "view-edit-staff",
              component: EditStaff,
              meta: {
                title: "View Edit Staff",
                requiresAuth: true,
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
          },
        },
        {
          path: "view",
          name: "view-home",
          component: HomeView,
          meta: {
            title: "Home",
            requiresAuth: true,
          },
        },
        {
          path: "action",
          name: "action-home",
          component: ActionPlan,
          meta: {
            title: "Action Plan",
            requiresAuth: true,
          },
        },
        {
          path: "publications",
          name: "admin-publications",
          component: AdminPublicationsView,
          meta: {
            title: "Action Plans & Publications",
            requiresAuth: true,
          },
        },
        {
          path: "performance",
          name: "performance-home",
          component: PerformanceReport,
          meta: {
            title: "Performance Report",
            requiresAuth: true,
          },
        },
        {
          path: "event",
          name: "event-home",
          component: Events,
          meta: {
            title: "Events",
            requiresAuth: true,
          },
        },
        {
          path: "gallery",
          name: "admin-gallery-home",
          component: AdminGalleryView,
          meta: {
            title: "Gallery Management",
            requiresAuth: true,
          },
        },
        {
          path: "field-visits",
          name: "admin-field-visits-home",
          component: AdminFieldVisitsView,
          meta: {
            title: "Field Visits Management",
            requiresAuth: true,
          },
        },
        {
          path: "team",
          name: "manage-team",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
          },
        },
        {
          path: "manage-team",
          name: "manage-team-alt",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
          },
        },
        {
          path: "news",
          name: "news-home",
          component: ManageNewsView,
          meta: {
            title: "News Ticker Headlines",
            requiresAuth: true,
          },
        },
        {
          path: "manage-news",
          name: "manage-news",
          component: ManageNewsView,
          meta: {
            title: "Manage News",
            requiresAuth: true,
          },
        },
        {
          path: "schemes",
          name: "manage-schemes",
          component: ManageSchemes,
          meta: {
            title: "Manage Schemes",
            requiresAuth: true,
          },
        },
        {
          path: "services",
          name: "admin-services",
          component: ManageSchemes,
          meta: {
            title: "Manage Schemes",
            requiresAuth: true,
          },
        },
        {
          path: "admin-management",
          name: "admin-management",
          component: AdminManagement,
          meta: {
            title: "Admin Management",
            requiresAuth: true,
            requiresSuperAdmin: true,
          }
        },
        {
          path: "audit-logs",
          name: "audit-logs",
          component: AuditLogsView,
          meta: {
            title: "Audit Logs",
            requiresAuth: true,
          }
        }
      ],

    },
    {
      path: "/admin/gallery",
      component: HomePage,
      meta: {
        requiresAuth: true,
      },
      children: [
        {
          path: "",
          name: "admin-gallery",
          component: AdminGalleryView,
          meta: {
            title: "Gallery Management",
            requiresAuth: true,
          },
        },
      ],
    },
    {
      path: "/admin/field-visits",
      component: HomePage,
      meta: {
        requiresAuth: true,
      },
      children: [
        {
          path: "",
          name: "admin-field-visits",
          component: AdminFieldVisitsView,
          meta: {
            title: "Field Visits Management",
            requiresAuth: true,
          },
        },
      ],
    },
    {
      path: "/admin/team",
      component: HomePage,
      meta: {
        requiresAuth: true,
      },
      children: [
        {
          path: "",
          name: "admin-team-direct",
          component: ManageTeamView,
          meta: {
            title: "Our Team Management",
            requiresAuth: true,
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

    // 2. Check Role requirements
    if (to.meta.requiresSuperAdmin && !authStore.isSuperAdmin) {
      alert("Access Denied: Super Admin privileges required.");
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
