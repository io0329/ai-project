import React from "react";

// SVG Icons (Replacing lucide-react)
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
const AlertCircleIcon = (props) => (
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
    <circle cx="12" cy="12" r="10" />
    <line x1="12" x2="12" y1="8" y2="12" />
    <line x1="12" x2="12.01" y1="16" y2="16" />
  </svg>
);
const ArrowUpRightIcon = (props) => (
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
    <path d="M7 7h10v10" />
    <path d="M7 17L17 7" />
  </svg>
);

// 임시 KPI 데이터
const KPI_data = [
  {
    title: "총 회원수",
    value: "1,502명",
    change: "+12",
    icon: UsersIcon,
    color: "bg-blue-500",
    iconBg: "bg-blue-100",
    trend: "up",
  },
  {
    title: "총 운동 실행 수",
    value: "2,450회",
    change: "+450",
    icon: DumbbellIcon,
    color: "bg-indigo-500",
    iconBg: "bg-indigo-100",
    trend: "up",
  },
  {
    title: "처리 대기 문의",
    value: "4건",
    change: "0",
    icon: MessageSquareIcon,
    color: "bg-yellow-500",
    iconBg: "bg-yellow-100",
    trend: "neutral",
  },
  {
    title: "AI 오류 알림",
    value: "0건",
    change: "-2",
    icon: AlertCircleIcon,
    color: "bg-red-500",
    iconBg: "bg-red-100",
    trend: "down",
  },
];

// KPI 카드 컴포넌트 (페이지 이동 로직 제거, 커서만 유지)
const KpiCard = ({
  title,
  value,
  change,
  icon: Icon,
  color,
  iconBg,
  trend,
}) => {
  return (
    <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100 hover:shadow-xl transition duration-300 cursor-default">
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-gray-500">{title}</p>
        <div className={`p-2 rounded-full ${iconBg}`}>
          <Icon className={`w-5 h-5 ${color.replace("bg-", "text-")}`} />
        </div>
      </div>
      <p className="text-3xl font-bold text-gray-900 mt-1">{value}</p>
      <div className="flex items-center mt-3 text-sm">
        <ArrowUpRightIcon
          className={`w-4 h-4 mr-1 ${
            trend === "up"
              ? "text-green-500 rotate-0"
              : trend === "down"
              ? "text-red-500 rotate-180"
              : "text-gray-500 rotate-45"
          }`}
        />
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
};

const DashboardPage = ({ onPageChange }) => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">관리자 대시보드</h2>

      {/* 1. 핵심 지표 (KPI Cards) */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {KPI_data.map((kpi, index) => (
          <KpiCard key={index} {...kpi} />
        ))}
      </div>

      {/* 2. 상세 섹션 (차트 및 목록) */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* 트렌드 차트 (Placeholder) */}
        <div className="lg:col-span-2 bg-white p-6 rounded-xl shadow-lg border border-gray-100">
          <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
            일일 운동 실행 트렌드 (최근 7일)
          </h3>
          <div className="h-80 flex items-center justify-center text-gray-400 border border-dashed rounded-lg">
            [차트 라이브러리 (e.g., Recharts) 영역]
          </div>
        </div>

        {/* 최근 문의 목록 */}
        <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
          <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
            최근 미처리 문의
          </h3>
          <ul className="space-y-3">
            {[
              "[오류] 푸시업 카운팅 오류",
              "[Q&A] 마일리지 사용법",
              "[피드백] 튜토리얼 개선 요청",
            ].map((item, index) => (
              // 개별 목록 항목에는 이동 로직 제거, 커서만 유지
              <li
                key={index}
                className="flex justify-between items-center text-sm text-gray-700 hover:bg-gray-50 p-2 rounded-lg transition duration-150 cursor-default"
              >
                <span>{item}</span>
                <span className="text-xs text-yellow-600 font-medium bg-yellow-100 px-2 py-1 rounded-full">
                  대기
                </span>
              </li>
            ))}
          </ul>
          {/* 오직 이 버튼만 문의사항 관리 페이지로 이동 */}
          <button
            className="mt-4 w-full text-center text-indigo-600 text-sm font-medium hover:text-indigo-800 transition duration-150"
            onClick={() => onPageChange("InquiryManagementPage")}
          >
            전체 문의사항 관리 &gt;
          </button>
        </div>
      </div>

      {/* 3. 시스템 알림/공지 (Placeholder) */}
      <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          시스템 알림 및 공지
        </h3>
        <p className="text-gray-500 text-sm">
          2025-10-15일 오전 2시, AI 모델 정기 업데이트가 예정되어 있습니다.
          서비스 이용에 참고 바랍니다.
        </p>
      </div>
    </div>
  );
};

export default DashboardPage;
