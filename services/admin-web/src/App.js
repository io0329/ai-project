import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";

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
import CreateExerciseModal from "./components/CreateExerciseModal.jsx";
import CreateUserModal from "./components/CreateUserModal.jsx";

const useAuth = () => {
  const [userId, setUserId] = useState(() => {
    const token = localStorage.getItem("adminToken");
    const username = localStorage.getItem("adminUsername");
    return token && username ? username : null;
  });

  const login = (id) => {
    if (id) {
      localStorage.setItem("adminUsername", id);
    }
    setUserId(id);
  };

  const logout = () => {
    localStorage.removeItem("adminToken");
    localStorage.removeItem("adminUsername");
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
  const [refreshKey, setRefreshKey] = useState(0);

  const [draftReplies, setDraftReplies] = useState({});
  const [inquiryFilter, setInquiryFilter] = useState({
    page: 1,
    inquiry_status: "전체",
    category: "전체",
    keyword: "",
  });

  const [showTokenExpiredAlert, setShowTokenExpiredAlert] = useState(false);

  useEffect(() => {
    const responseInterceptor = axios.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response) {
          const status = error.response.status;
          const errorMessage = error.response.data?.message || "";

          // ⭐️ [FIX] 401 오류 또는 (400 오류 + "JWT expired" 메시지)일 때 로그아웃 처리
          if (
            status === 401 ||
            (status === 400 && errorMessage.includes("JWT expired"))
          ) {
            console.error(`인증/권한 오류 (${status}):`, errorMessage);

            if (
              errorMessage.includes("JWT expired") ||
              errorMessage.includes("expired") ||
              errorMessage.includes("유효하지 않은 토큰")
            ) {
              // 팝업 중복 방지 (showTokenExpiredAlert 상태 확인)
              if (!showTokenExpiredAlert) {
                setShowTokenExpiredAlert(true);
                setTimeout(() => {
                  logout(); // 로그아웃 실행
                  setShowTokenExpiredAlert(false);
                }, 2000);
              }
            } else {
              // 401이지만 토큰 만료가 아닌 다른 이유
              logout();
            }
          } else if (status === 403) {
            console.error("권한 오류 (403). 강제 로그아웃합니다.");
            //logout();
          }
        } else if (error.message === "Network Error") {
          console.error("네트워크 오류: 서버에 연결할 수 없습니다.");
        }
        // 오류를 Interceptor 체인 밖으로 다시 전달
        return Promise.reject(error);
      }
    );

    return () => {
      axios.interceptors.response.eject(responseInterceptor);
    };
    // ⭐️ [FIX] logout과 showTokenExpiredAlert를 의존성에 추가하여
    // 상태 변경 시에도 인터셉터가 최신 상태를 참조하도록 함
  }, [logout, showTokenExpiredAlert]);

  const handlePageChange = useCallback((pageName) => {
    setDetailState(null);
    setCurrentPage(pageName);
  }, []);

  const handleDetailClick = useCallback((modalName, itemId) => {
    setDetailState({ name: modalName, id: itemId });
  }, []);

  const handleCloseDetail = useCallback(
    (didSaveOrWrite = false) => {
      setDetailState(null);
      if (didSaveOrWrite) {
        setRefreshKey((prevKey) => prevKey + 1);
      }
    },
    [] // ⭐️ [FIX] detailState 의존성 제거 (불필요)
  );

  const handleReplyChange = useCallback((inquiryId, content) => {
    setDraftReplies((prev) => ({
      ...prev,
      [inquiryId]: content,
    }));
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
            key={`member-${refreshKey}`}
            onDetailClick={(id) => handleDetailClick("MemberDetail", id)}
            onAddClick={() => handleDetailClick("AddUser", null)}
          />
        );
      case "ExerciseManagement":
        return (
          <ExerciseManagementPage
            key={`exercise-${refreshKey}`}
            onDetailClick={(id) => handleDetailClick("ExerciseDetail", id)}
            onAddClick={() => handleDetailClick("AddExercise", null)}
          />
        );
      case "InquiryManagement":
        return (
          <InquiryManagementPage
            key={`inquiry-${refreshKey}`}
            onReplyClick={(id) => handleDetailClick("InquiryReply", id)}
            draftReplies={draftReplies}
            filter={inquiryFilter}
            setFilter={setInquiryFilter}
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
            onReplyChange={handleReplyChange}
          />
        );
      case "AddExercise":
        return <CreateExerciseModal onClose={handleCloseDetail} />;
      case "AddUser":
        return <CreateUserModal onClose={handleCloseDetail} />;
      default:
        return null;
    }
  };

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

    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans">
        <LoginPage onLogin={login} onGoToSignup={handleGoToSignup} />
      </div>
    );
  }

  return (
    <div className="flex min-h-screen bg-gray-50 font-sans">
      {showTokenExpiredAlert && (
        <div className="fixed top-4 right-4 z-50 bg-red-500 text-white px-6 py-4 rounded-lg shadow-2xl animate-bounce">
          <div className="flex items-center space-x-3">
            <svg
              className="w-6 h-6"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
              />
            </svg>
            <div>
              <p className="font-bold">세션이 만료되었습니다</p>
              <p className="text-sm">다시 로그인해주세요...</p>
            </div>
          </div>
        </div>
      )}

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