import React, { useState } from "react";
import axios from "axios";
import { BellIcon, LogOutIcon } from "./IconLibrary.jsx";

const notifications = [
  { id: 1, message: "미처리 문의 2건이 도착했습니다.", time: "5분 전" },
];

const Header = ({ username, onLogout }) => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const handleBellClick = () => {
    setIsDropdownOpen((prev) => !prev);
  };

  const handleLogout = async () => {
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/auth/logout";

    console.log("Attempting Logout (POST /api/admin/auth/logout)...");

    try {
      // **[API 연동 코드]**
      /*
        // 1. 서버에 로그아웃 요청 (JWT 무효화)
        await axios.post(API_URL, {}, {
            headers: {
                'Authorization': `Bearer ${token}` 
            }
        });
        */

      // **[Mock 실행]** - 실제 백엔드 연동 전까지 Mock 실행
      await new Promise((resolve) => setTimeout(resolve, 300));

      // 2. 로컬 토큰 삭제
      localStorage.removeItem("adminToken");

      // 3. App 상태 초기화 (로그인 페이지로 이동)
      onLogout();
    } catch (err) {
      console.error("로그아웃 API 오류 또는 네트워크 문제:", err);

      // API 호출이 실패하더라도, 보안을 위해 로컬 토큰은 삭제하고 로그아웃 처리
      localStorage.removeItem("adminToken");
      onLogout();
    }
  };

  return (
    <header className="flex justify-between items-center bg-white p-4 shadow-sm border-b sticky top-0 z-10">
      <div className="text-xl font-semibold text-gray-800 hidden sm:block">
        PerfectFit 관리자 시스템
      </div>
      <div className="flex items-center space-x-4 relative">
        <div className="relative">
          <button
            onClick={handleBellClick}
            className="p-2 text-gray-500 hover:text-indigo-600 rounded-full hover:bg-indigo-50"
          >
            <BellIcon className="w-6 h-6" title="알림" />
            {notifications.length > 0 && (
              <span className="absolute top-0 right-0 block h-2 w-2 rounded-full ring-2 ring-white bg-red-500" />
            )}
          </button>
          {isDropdownOpen && (
            <div className="absolute right-0 mt-3 w-80 bg-white rounded-lg shadow-xl ring-1 ring-black ring-opacity-5 z-20">
              <div className="p-3 border-b">
                <h3 className="text-lg font-bold text-gray-900">
                  알림 ({notifications.length}개)
                </h3>
              </div>
              <div className="p-3 text-sm text-gray-500 text-center">
                알림 목록
              </div>
            </div>
          )}
        </div>
        <div className="flex items-center space-x-2">
          <div className="w-8 h-8 bg-indigo-500 rounded-full flex items-center justify-center text-white font-bold text-sm">
            {username[0]?.toUpperCase() || "A"}
          </div>
          <span className="font-medium text-gray-700 hidden sm:inline">
            {username}
          </span>
        </div>
        <button
          onClick={handleLogout}
          className="flex items-center px-3 py-2 bg-red-500 text-white text-sm font-medium rounded-lg shadow-md hover:bg-red-600"
        >
          <LogOutIcon className="w-5 h-5 mr-1" /> 로그아웃
        </button>
      </div>
    </header>
  );
};

export default Header;
