import React from "react";

// SVG Icons (Replacing lucide-react)
const HomeIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
    <polyline points="9 22 9 12 15 12 15 22" />
  </svg>
);
const BarChart2Icon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <line x1="18" x2="18" y1="20" y2="10" />
    <line x1="12" x2="12" y1="20" y2="4" />
    <line x1="6" x2="6" y1="20" y2="14" />
  </svg>
);
const LogsIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <rect width="18" height="18" x="3" y="3" rx="2" />
    <path d="M7 11h8" />
    <path d="M7 15h6" />
    <path d="M7 7h10" />
  </svg>
);
const UsersIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
  </svg>
);
const DumbbellIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="M14.4 14.4 9.6 9.6" />
    <path d="M18.4 6.4a2.83 2.83 0 0 0-4 0l-4 4a2.83 2.83 0 0 0 0 4l4 4a2.83 2.83 0 0 0 4 0l4-4a2.83 2.83 0 0 0 0-4z" />
    <path d="M2.5 21.5l1.5-1.5" />
    <path d="M20 4l1.5 1.5" />
  </svg>
);
const MessageSquareIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
  </svg>
);
const CpuIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <rect width="16" height="16" x="4" y="4" rx="2" />
    <rect width="6" height="6" x="9" y="9" rx="1" />
    <path d="M15 2V4" />
    <path d="M15 20v2" />
    <path d="M2 15h2" />
    <path d="M2 9h2" />
    <path d="M20 15h2" />
    <path d="M20 9h2" />
    <path d="M9 2v2" />
    <path d="M9 20v2" />
  </svg>
);

const navItems = [
  { name: "Dashboard", icon: HomeIcon, label: "대시보드" },
  { name: "Statistics", icon: BarChart2Icon, label: "통계" },
  { name: "ActivityLog", icon: LogsIcon, label: "활동 로그" },
  { name: "MemberManagement", icon: UsersIcon, label: "회원 관리" },
  { name: "ExerciseManagement", icon: DumbbellIcon, label: "운동 관리" },
  {
    name: "InquiryManagement",
    icon: MessageSquareIcon,
    label: "문의사항 관리",
  },
  { name: "AIManager", icon: CpuIcon, label: "AI 관리" },
];

const AdminSidebar = ({ currentPage, setCurrentPage }) => {
  return (
    <div className="w-64 space-y-4 bg-gray-800 text-white flex-shrink-0 hidden md:flex flex-col">
      <div className="p-6 text-2xl font-extrabold text-indigo-400 border-b border-gray-700">
        PerfectFit Admin
      </div>
      <nav className="flex-1 px-4 py-2">
        <div className="space-y-2">
          {navItems.map((item) => {
            const isActive = currentPage === item.name;
            return (
              <button
                key={item.name}
                onClick={() => setCurrentPage(item.name)}
                className={`flex items-center w-full px-4 py-2 rounded-lg transition duration-200 
                  ${
                    isActive
                      ? "bg-indigo-600 text-white shadow-lg font-bold"
                      : "text-gray-300 hover:bg-gray-700 hover:text-white"
                  }`}
              >
                <item.icon className="w-5 h-5 mr-3" />
                <span className="font-medium">{item.label}</span>
              </button>
            );
          })}
        </div>
      </nav>
      <div className="p-4 text-xs text-gray-500 border-t border-gray-700">
        &copy; 2025 PerfectFit Admin v0.1
      </div>
    </div>
  );
};

export default AdminSidebar;
