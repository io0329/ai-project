import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import {
  UsersIcon,
  DumbbellIcon,
  MessageSquareIcon,
} from "../components/IconLibrary.jsx";

/**
 * 5.1 DashboardPage (GET /api/admin/dashboard - 153p)
 * ⭐️ [UPDATE]
 * - 백엔드 응답 래핑(Wrapping)이 일정하지 않은 문제에 대응
 * - 400/401 오류 발생 시 Interceptor가 처리할 수 있도록 오류를 re-throw
 */
const DashboardPage = ({ onPageChange }) => {
  const [kpiData, setKpiData] = useState([]);
  const [pendingInquiriesCount, setPendingInquiriesCount] = useState(0);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchDashboardData = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/dashboard";

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      const success = response.data?.success ?? true;
      const data =
        response.data?.dashboard_data ??
        response.data?.data?.dashboard_data ??
        response.data?.data;

      if (success && data) {
        // KPI 데이터 구성
        const newKpiData = [
          {
            title: "총 회원수",
            value: `${data.total_users?.toLocaleString() || 0}명`,
            change: `+${data.new_signups_today || 0}`,
            icon: UsersIcon,
            color: "text-blue-600",
            trend: "up",
          },
          {
            title: "오늘 신규 가입",
            value: `${data.new_signups_today || 0}명`,
            change: `+${data.new_signups_today || 0}`,
            icon: UsersIcon,
            color: "text-green-600",
            trend: "up",
          },
          {
            title: "총 운동 실행 수",
            value: `${data.total_exercises_served?.toLocaleString() || 0}회`,
            change: "+0",
            icon: DumbbellIcon,
            color: "text-indigo-600",
            trend: "up",
          },
          {
            title: "처리 대기 문의",
            value: `${data.pending_inquiries || 0}건`,
            change: "0",
            icon: MessageSquareIcon,
            color: "text-yellow-600",
            trend: "neutral",
          },
        ];

        setKpiData(newKpiData);
        setPendingInquiriesCount(data.pending_inquiries || 0);
      } else {
        throw new Error(response.data?.message || "대시보드 조회 실패");
      }
    } catch (err) {
      console.error("대시보드 API 오류:", err.response?.data || err.message);

      // ⭐️ [FIX] 401 또는 (400 + 'JWT expired')일 때 적절한 오류 메시지 설정
      const status = err.response ? err.response.status : 0;
      const msg = err.response ? err.response.data?.message || "" : "";

      if (status === 401 || (status === 400 && msg.includes("JWT expired"))) {
        setError("세션이 만료되었습니다. 로그아웃됩니다...");
      } else {
        setError("대시보드 정보를 불러오는 데 실패했습니다.");
      }

      // ⭐️ [FIX] Interceptor(App.js)로 오류를 다시 던져서 전역 로그아웃 처리 실행
      return Promise.reject(err);

    } finally {
      setIsLoading(false);
    }
  }, []); // 의존성 배열 (내부 의존성 없으므로 빈 배열)

  useEffect(() => {
    fetchDashboardData();
  }, [fetchDashboardData]); // fetchDashboardData를 의존성 배열에 추가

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

      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      {isLoading ? (
        <div className="text-center p-10 text-indigo-600 font-medium">
          대시보드 데이터를 불러오는 중입니다...
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {kpiData.map((kpi, index) => (
            <KpiCard key={index} {...kpi} />
          ))}
        </div>
      )}

      <div className="grid grid-cols-1 gap-6">
        <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
          <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
            처리 대기 문의 현황
          </h3>
          <p className="text-4xl font-bold text-yellow-600 my-6 text-center">
            {pendingInquiriesCount}건
          </p>
          <p className="text-center text-gray-600 mb-4">
            미처리된 문의사항이 {pendingInquiriesCount}건 있습니다. 빠른 처리가
            필요합니다.
          </p>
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