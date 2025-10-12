import React, { useState } from "react";
import Header from "./components/Header.jsx";
import AdminSidebar from "./components/AdminSidebar.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import DashboardPage from "./pages/DashboardPage.jsx";
import StatisticsPage from "./pages/StatisticsPage.jsx";
import ActivityLogPage from "./pages/ActivityLogPage.jsx";
import MemberManagementPage from "./pages/MemberManagementPage.jsx";
import ExerciseManagementPage from "./pages/ExerciseManagementPage.jsx";
import InquiryManagementPage from "./pages/InquiryManagementPage.jsx";
import AIManagerPage from "./pages/AIManagerPage.jsx";

// 새로 생성된 상세 관리 모달 컴포넌트들을 import 합니다.
import MemberDetailModal from "./components/MemberDetailModal.jsx";
import ExerciseDetailModal from "./components/ExerciseDetailModal.jsx";
import InquiryReplyModal from "./components/InquiryReplyModal.jsx";

// 사용자 ID를 위한 임시 상태 관리 (실제는 Firebase Auth를 사용해야 합니다.)
const useAuth = () => {
  const [userId, setUserId] = useState(null); // null이면 로그아웃 상태

  // 임시 로그인/로그아웃 함수
  const login = () => setUserId("admin_test_123");
  const logout = () => setUserId(null);

  return { userId, login, logout };
};

const App = () => {
  const { userId, login, logout } = useAuth();
  // 현재 페이지 상태 관리 (URL 라우팅 대신 임시로 사용)
  const [currentPage, setCurrentPage] = useState("Dashboard");

  // 상세 페이지/모달 관리를 위한 상태 (예: { name: 'MemberDetail', id: 1001 })
  const [detailState, setDetailState] = useState(null);

  /**
   * 페이지 전환 또는 모달 활성화 핸들러. itemId가 있으면 모달을 띄웁니다.
   * @param {string} pageName - 전환할 페이지 이름 또는 모달 이름 (e.g., 'MemberDetail')
   * @param {number|string|null} itemId - 상세 페이지/모달로 넘겨줄 항목 ID (선택 사항)
   */
  const handlePageChange = (pageName, itemId = null) => {
    // 모달을 띄워야 하는 경우
    if (itemId) {
      setDetailState({ name: pageName, id: itemId });
    } else {
      // 일반 페이지 전환
      setDetailState(null);
      setCurrentPage(pageName);
    }
  };

  // 모달 닫기 핸들러
  const handleCloseDetail = () => {
    setDetailState(null);
  };

  // 일반 페이지 매핑
  const renderPage = () => {
    switch (currentPage) {
      case "Dashboard":
        return <DashboardPage onPageChange={handlePageChange} />;
      case "Statistics":
        return <StatisticsPage />;
      case "ActivityLog":
        return <ActivityLogPage />;
      case "MemberManagement":
        // 회원 목록 페이지에 상세 관리 클릭 핸들러 전달
        // 클릭 시 detailState를 설정하여 모달을 띄움
        return (
          <MemberManagementPage
            onDetailClick={(id) => handlePageChange("MemberDetail", id)}
          />
        );
      case "ExerciseManagement":
        // 운동 목록 페이지에 상세 관리 클릭 핸들러 전달
        // 클릭 시 detailState를 설정하여 모달을 띄움
        return (
          <ExerciseManagementPage
            onDetailClick={(id) => handlePageChange("ExerciseDetail", id)}
          />
        );
      case "InquiryManagement":
        // 문의 목록 페이지에 답변 클릭 핸들러 전달
        // 클릭 시 detailState를 설정하여 모달을 띄움
        return (
          <InquiryManagementPage
            onReplyClick={(id) => handlePageChange("InquiryReply", id)}
          />
        );
      case "AIManager":
        return <AIManagerPage />;
      default:
        return <DashboardPage />;
    }
  };

  // 모달 렌더링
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
        return <InquiryReplyModal inquiryId={id} onClose={handleCloseDetail} />;
      default:
        return null; // 정의되지 않은 모달 타입
    }
  };

  if (!userId) {
    // 로그인이 필요하면 로그인 페이지를 렌더링
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <LoginPage onLogin={login} />
      </div>
    );
  }

  // 로그인 후 관리자 페이지 레이아웃
  return (
    <div className="flex min-h-screen bg-gray-50">
      <AdminSidebar currentPage={currentPage} setCurrentPage={setCurrentPage} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header username={userId} onLogout={logout} />
        <main className="flex-1 overflow-x-hidden overflow-y-auto p-4 md:p-8">
          {renderPage()}
          {/* 모달을 페이지 내용 위에 렌더링 */}
          {renderDetailModal()}
        </main>
      </div>
    </div>
  );
};

export default App;
