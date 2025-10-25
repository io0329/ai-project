import React from "react";
import {
  UsersIcon,
  DumbbellIcon,
  MessageSquareIcon,
} from "../components/IconLibrary.jsx";
import { DASHBOARD_MOCK, INQUIRY_LIST_MOCK } from "../data/mockData.js";

/**
 * 5.1 DashboardPage (GET /api/admin/dashboard - 153p)
 */
const DashboardPage = ({ onPageChange }) => {
  // 설계서 API 필드 4개에 엄격하게 맞춘 KPI 데이터
  const KPI_DATA = [
    {
      title: "총 회원수",
      value: `${DASHBOARD_MOCK.total_users}명`,
      change: `+${DASHBOARD_MOCK.new_signups_today}`,
      icon: UsersIcon,
      color: "text-blue-600",
      trend: "up",
    },
    {
      title: "오늘 신규 가입",
      value: `${DASHBOARD_MOCK.new_signups_today}명`,
      change: `+${DASHBOARD_MOCK.new_signups_today}`,
      icon: UsersIcon,
      color: "text-green-600",
      trend: "up",
    },
    {
      title: "총 운동 실행 수",
      value: `${DASHBOARD_MOCK.total_exercises_served.toLocaleString()}회`,
      change: "+20",
      icon: DumbbellIcon,
      color: "text-indigo-600",
      trend: "up",
    },
    {
      title: "처리 대기 문의",
      value: `${DASHBOARD_MOCK.pending_inquiries}건`,
      change: "0",
      icon: MessageSquareIcon,
      color: "text-yellow-600",
      trend: "neutral",
    },
  ];

  const KpiCard = ({ title, value, change, icon: Icon, color, trend }) => (
    <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-gray-500">{title}</p>
        <Icon className={`w-6 h-6 ${color}`} />
      </div>
      <p className="text-3xl font-bold text-gray-900 mt-1">{value}</p>
      <div className="flex items-center mt-3 text-sm">
        <span
          className={`font-semibold ${
            trend === "up"
              ? "text-green-600"
              : trend === "down"
              ? "text-red-600"
              : "text-gray-600"
          }`}
        >
          {change} (오늘)
        </span>
      </div>
    </div>
  );

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">관리자 대시보드</h2>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {KPI_DATA.map((kpi, index) => (
          <KpiCard key={index} {...kpi} />
        ))}
      </div>

      <div className="grid grid-cols-1 gap-6">
        <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
          <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
            최근 미처리 문의
          </h3>
          <ul className="space-y-3">
            {INQUIRY_LIST_MOCK.filter((i) => i.status === "처리중")
              .slice(0, 3)
              .map((item, index) => (
                <li
                  key={index}
                  className="flex justify-between items-center text-sm text-gray-700 hover:bg-gray-50 p-2 rounded-lg transition duration-150 cursor-pointer"
                  onClick={() => onPageChange("InquiryManagement")}
                >
                  <span>
                    [{item.category}] {item.title}
                  </span>
                  <span className="text-xs text-yellow-600 font-medium bg-yellow-100 px-2 py-1 rounded-full">
                    대기
                  </span>
                </li>
              ))}
          </ul>
          <button
            className="mt-4 w-full text-center text-indigo-600 text-sm font-medium hover:text-indigo-800 transition duration-150"
            onClick={() => onPageChange("InquiryManagement")}
          >
            전체 문의사항 관리 &gt;
          </button>
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
