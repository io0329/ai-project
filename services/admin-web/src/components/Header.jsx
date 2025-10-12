import React, { useState } from "react";

// SVG Icons (Replacing lucide-react)
const BellIcon = (props) => (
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
    <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
    <path d="M10.375 22h3.25" />
    <path d="M12 22a2 2 0 0 0 2-2H10a2 0 0 0 2 2z" />
  </svg>
);
const LogOutIcon = (props) => (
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
    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
    <polyline points="16 17 21 12 16 7" />
    <line x1="21" x2="9" y1="12" y2="12" />
  </svg>
);

const notifications = [
  {
    id: 1,
    type: "new_inquiry",
    message: "미처리 문의 2건이 도착했습니다.",
    time: "5분 전",
  },
  {
    id: 2,
    type: "ai_error",
    message: "AI 모델(Squat v1.2)에서 오류가 감지되었습니다.",
    time: "1시간 전",
  },
  {
    id: 3,
    type: "new_member",
    message: "신규 회원 12명이 가입했습니다.",
    time: "오늘",
  },
];

const Header = ({ username, onLogout }) => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const handleBellClick = () => {
    setIsDropdownOpen((prev) => !prev);
  };

  // 알림 목록 항목 렌더링
  const renderNotifications = () => {
    if (notifications.length === 0) {
      return (
        <div className="p-4 text-sm text-gray-500 text-center">
          새로운 알림이 없습니다.
        </div>
      );
    }

    return (
      <div className="divide-y divide-gray-100 max-h-80 overflow-y-auto">
        {notifications.map((notif) => (
          <div key={notif.id} className="p-3 hover:bg-gray-50 cursor-pointer">
            <p className="text-sm font-medium text-gray-800">{notif.message}</p>
            <p className="text-xs text-gray-500 mt-0.5">{notif.time}</p>
          </div>
        ))}
        <div className="p-2 text-center bg-gray-100 text-indigo-600 text-xs font-medium cursor-pointer hover:bg-gray-200 rounded-b-lg">
          모든 알림 보기
        </div>
      </div>
    );
  };

  return (
    <header className="flex justify-between items-center bg-white p-4 shadow-sm border-b border-gray-200 sticky top-0 z-10">
      <div className="text-xl font-semibold text-gray-800 hidden sm:block">
        PerfectFit 관리자 시스템
      </div>
      <div className="flex items-center space-x-4 relative">
        {" "}
        {/* relative 추가 */}
        {/* 알림 버튼 및 드롭다운 컨테이너 */}
        <div className="relative">
          <button
            onClick={handleBellClick}
            className="p-2 text-gray-500 hover:text-indigo-600 transition duration-150 rounded-full hover:bg-indigo-50"
          >
            <BellIcon className="w-6 h-6" title="알림" />
            {notifications.length > 0 && (
              <span className="absolute top-0 right-0 block h-2 w-2 rounded-full ring-2 ring-white bg-red-500" />
            )}
          </button>

          {isDropdownOpen && (
            <div
              className="absolute right-0 mt-3 w-80 bg-white rounded-lg shadow-xl ring-1 ring-black ring-opacity-5 focus:outline-none transform transition duration-200 origin-top-right z-20"
              style={{ minWidth: "300px" }}
            >
              <div className="p-3 border-b">
                <h3 className="text-lg font-bold text-gray-900">
                  알림 ({notifications.length}개)
                </h3>
              </div>
              {renderNotifications()}
            </div>
          )}
        </div>
        {/* 알림 드롭다운 끝 */}
        <div className="flex items-center space-x-2">
          <div className="w-8 h-8 bg-indigo-500 rounded-full flex items-center justify-center text-white font-bold text-sm">
            {username ? username[0].toUpperCase() : "A"}
          </div>
          <span className="font-medium text-gray-700 hidden sm:inline">
            {username}
          </span>
        </div>
        <button
          onClick={onLogout}
          className="flex items-center px-3 py-2 bg-red-500 text-white text-sm font-medium rounded-lg shadow-md hover:bg-red-600 transition duration-150"
        >
          <LogOutIcon className="w-5 h-5 mr-1" />
          로그아웃
        </button>
      </div>
    </header>
  );
};

export default Header;
