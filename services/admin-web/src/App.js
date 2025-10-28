import React, { useState, useEffect, useCallback } from "react";
// import axios from "axios"; // 실제 API 연동 시 주석 해제

// Components and Pages Imports
import AdminSidebar from "./components/AdminSidebar.jsx";
import Header from "./components/Header.jsx";

// Pages
import LoginPage from "./pages/LoginPage.jsx";
import AdminSignupPage from "./pages/AdminSignupPage.jsx";
import DashboardPage from "./pages/DashboardPage.jsx";
import StatisticsPage from "./pages/StatisticsPage.jsx";
import ActivityLogPage from "./pages/ActivityLogPage.jsx";
import MemberManagementPage from "./pages/MemberManagementPage.jsx";
import ExerciseManagementPage from "./pages/ExerciseManagementPage.jsx";
import InquiryManagementPage from "./pages/InquiryManagementPage.jsx";
import AIManagerPage from "./pages/AIManagerPage.jsx";

// Modals
import MemberDetailModal from "./components/MemberDetailModal.jsx";
import ExerciseDetailModal from "./components/ExerciseDetailModal.jsx";
import InquiryReplyModal from "./components/InquiryReplyModal.jsx";

// *******************************************************************
// 7. Main Application Logic
// *******************************************************************

const useAuth = () => {
  const [userId, setUserId] = useState(null);
  const login = (id) => setUserId(id);
  const logout = () => setUserId(null);
  return { userId, login, logout };
};

const App = () => {
  // Tailwind CSS CDN 스크립트 로드
  useEffect(() => {
    const script = document.createElement("script");
    script.src = "https://cdn.tailwindcss.com";
    document.head.appendChild(script);
  }, []);

  const { userId, login, logout } = useAuth();
  const [currentPage, setCurrentPage] = useState("Dashboard");
  const [detailState, setDetailState] = useState(null);

  const handlePageChange = useCallback((pageName) => {
    setDetailState(null);
    setCurrentPage(pageName);
  }, []);

  const handleDetailClick = useCallback((modalName, itemId) => {
    setDetailState({ name: modalName, id: itemId });
  }, []);

  const handleCloseDetail = useCallback(() => {
    setDetailState(null);
  }, []);

  const handleGoToLoginPage = useCallback(() => {
    setCurrentPage("LoginPage");
    setDetailState(null);
    login(null);
  }, [login]);

  const handleGoToSignup = useCallback((e) => {
    e.preventDefault();
    setCurrentPage("AdminSignup");
  }, []);

  const renderPage = () => {
    switch (currentPage) {
      case "Dashboard":
        return <DashboardPage onPageChange={handlePageChange} />;
      case "Statistics":
        return <StatisticsPage />;
      case "ActivityLog":
        return <ActivityLogPage />;
      case "MemberManagement":
        return (
          <MemberManagementPage
            onDetailClick={(id) => handleDetailClick("MemberDetail", id)}
          />
        );
      case "ExerciseManagement":
        return (
          <ExerciseManagementPage
            onDetailClick={(id) => handleDetailClick("ExerciseDetail", id)}
          />
        );
      case "InquiryManagement":
        return (
          <InquiryManagementPage
            onReplyClick={(id) => handleDetailClick("InquiryReply", id)}
          />
        );
      case "AIManager":
        return <AIManagerPage />;
      default:
        return <DashboardPage onPageChange={handlePageChange} />;
    }
  };

  const renderDetailModal = () => {
    if (!detailState) return null;
    const { name, id } = detailState;
    switch (name) {
      case "MemberDetail":
        return <MemberDetailModal memberId={id} onClose={handleCloseDetail} />;
      case "ExerciseDetail":
        return (
          <ExerciseDetailModal exerciseId={id} onClose={handleCloseDetail} />
        );
      case "InquiryReply":
        return (
          <InquiryReplyModal
            inquiryId={id}
            onClose={handleCloseDetail}
            username={userId}
          />
        );
      default:
        return null;
    }
  };

  // 로그인 이전 페이지 처리
  if (!userId) {
    if (currentPage === "AdminSignup") {
      return (
        <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans p-4">
          <AdminSignupPage onSignupSuccess={handleGoToLoginPage} />
          <button
            onClick={handleGoToLoginPage}
            className="mt-4 text-sm text-indigo-600 hover:text-indigo-800"
          >
            로그인 페이지로 돌아가기
          </button>
        </div>
      );
    }

    // 기본 로그인 페이지
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans">
        <LoginPage onLogin={login} onGoToSignup={handleGoToSignup} />
      </div>
    );
  }

  // 로그인 후 관리자 페이지 레이아웃
  return (
    <div className="flex min-h-screen bg-gray-50 font-sans">
      <AdminSidebar
        currentPage={currentPage}
        setCurrentPage={handlePageChange}
      />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header username={userId} onLogout={logout} />
        <main className="flex-1 overflow-x-hidden overflow-y-auto p-4 md:p-8">
          {renderPage()}
          {renderDetailModal()}
        </main>
      </div>
    </div>
  );
};

export default App;
