import React from "react";
import {
  HomeIcon,
  BarChart2Icon,
  LogsIcon,
  UsersIcon,
  DumbbellIcon,
  MessageSquareIcon,
  CpuIcon,
} from "./IconLibrary.jsx";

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
                className={`flex items-center w-full px-4 py-2 rounded-lg transition ${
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
        &copy; 2025 PerfectFit Admin v0.7
      </div>
    </div>
  );
};

export default AdminSidebar;
