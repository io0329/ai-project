import React, { useState, useEffect, useCallback } from "react";
import axios from "axios"; // ⭐️ 1. Axios import 활성화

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
  // ⭐️ [수정] localStorage에서 토큰과 사용자 이름을 확인
  const [userId, setUserId] = useState(() => {
    const token = localStorage.getItem("adminToken"); // ✅ localStorage로 변경
    const username = localStorage.getItem("adminUsername"); // ✅ localStorage로 변경
    // 토큰과 사용자 이름이 모두 존재해야 로그인 상태로 인정
    return token && username ? username : null;
  });

  const login = (id) => {
    // ⭐️ [수정] 로그인 시 localStorage에 사용자 이름 저장
    // (토큰은 LoginPage에서 이미 localStorage에 저장한다고 가정)
    if (id) {
      localStorage.setItem("adminUsername", id); // ✅ localStorage로 변경
    }
    setUserId(id);
  };

  const logout = () => {
    // ⭐️ [수정] 로그아웃 시 localStorage에서 토큰과 사용자 이름 모두 제거
    localStorage.removeItem("adminToken"); // ✅ localStorage로 변경
    localStorage.removeItem("adminUsername"); // ✅ localStorage로 변경
    setUserId(null);
  };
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

  // ⭐️ [수정] 1. 페이지 새로고침을 위한 key state 추가
  const [refreshKey, setRefreshKey] = useState(0);

  // ⭐️ 5. Axios 전역 인터셉터 설정 (API 에러 시 자동 로그아웃)
  useEffect(() => {
    const responseInterceptor = axios.interceptors.response.use(
      (response) => response,
      (error) => {
        // 401(Unauthorized) 또는 403(Forbidden) 에러 응답을 받으면
        if (
          error.response &&
          (error.response.status === 401 || error.response.status === 403)
        ) {
          console.error("인증 오류 (401/403). 강제 로그아웃합니다.");
          logout(); // 훅의 logout 함수 호출
        }
        return Promise.reject(error);
      }
    );

    // 컴포넌트 언마운트 시 인터셉터 정리
    return () => {
      axios.interceptors.response.eject(responseInterceptor);
    };
  }, [logout]); // logout 함수를 의존성 배열에 추가

  const handlePageChange = useCallback((pageName) => {
    setDetailState(null);
    setCurrentPage(pageName);
  }, []);

  const handleDetailClick = useCallback((modalName, itemId) => {
    setDetailState({ name: modalName, id: itemId });
  }, []);

  // ⭐️ [수정] 2. handleCloseDetail이 'didSave' 인자를 받도록 수정
  const handleCloseDetail = useCallback((didSave = false) => {
    setDetailState(null);
    // ⭐️ [수정] 3. 저장이 성공적으로 이루어졌다면 refreshKey를 업데이트하여 페이지 강제 리렌더링
    if (didSave) {
      setRefreshKey((prevKey) => prevKey + 1);
    }
  }, []); // 의존성 배열 비워둠

  const handleGoToLoginPage = useCallback(() => {
    setCurrentPage("LoginPage");
    setDetailState(null);
    login(null); // login(null)은 userId를 null로만 설정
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
        // ⭐️ [수정] 4. MemberManagementPage에 key prop 전달
        return (
          <MemberManagementPage
            key={`member-${refreshKey}`} // 키를 전달하여 강제 리렌더링
            onDetailClick={(id) => handleDetailClick("MemberDetail", id)}
          />
        );
      case "ExerciseManagement":
        // ⭐️ [수정] 5. ExerciseManagementPage에도 동일하게 적용 (일관성)
        return (
          <ExerciseManagementPage
            key={`exercise-${refreshKey}`}
            onDetailClick={(id) => handleDetailClick("ExerciseDetail", id)}
          />
        );
      case "InquiryManagement":
        // ⭐️ [수정] 6. InquiryManagementPage에도 동일하게 적용 (일관성)
        return (
          <InquiryManagementPage
            key={`inquiry-${refreshKey}`}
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
        // ⭐️ [수정] 7. onClose prop이 handleCloseDetail을 참조
        return <MemberDetailModal memberId={id} onClose={handleCloseDetail} />;
      case "ExerciseDetail":
        // ⭐️ [수정] 7. onClose prop이 handleCloseDetail을 참조
        return (
          <ExerciseDetailModal exerciseId={id} onClose={handleCloseDetail} />
        );
      case "InquiryReply":
        // ⭐️ [수정] 7. onClose prop이 handleCloseDetail을 참조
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
