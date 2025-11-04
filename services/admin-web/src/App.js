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

// ⭐️ [MODIFIED] useAuth 훅 수정
const useAuth = () => {
  // ⭐️ [MODIFIED] userId는 null로, isLoading은 true로 초기화
  const [userId, setUserId] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // ⭐️ [MODIFIED] logout 함수를 useCallback으로 래핑 (useEffect 의존성)
  const logout = useCallback(() => {
    localStorage.removeItem("adminToken");
    localStorage.removeItem("adminUsername");
    setUserId(null);
  }, []);

  const login = (id) => {
    if (id) {
      localStorage.setItem("adminUsername", id);
    }
    setUserId(id);
  };

  // ⭐️ [NEW] 앱 로드 시 토큰 유효성 검사
  useEffect(() => {
    const validateToken = async () => {
      const token = localStorage.getItem("adminToken");
      const username = localStorage.getItem("adminUsername");

      if (!token || !username) {
        // 토큰이 없으면 즉시 로딩 종료 (로그인 페이지 표시)
        setIsLoading(false);
        return;
      }

      try {
        // ⭐️ 가장 가벼운 API (대시보드)로 토큰 유효성 검사 시도
        // (참고: 이 요청이 401을 반환하면 아래의 axios 인터셉터가 자동으로 logout()을 호출합니다)
        await axios.get("http://localhost:8080/api/admin/dashboard", {
          headers: { Authorization: `Bearer ${token}` },
        });

        // ⭐️ 요청 성공 = 토큰 유효. 사용자 ID 설정
        setUserId(username);
      } catch (error) {
        // ⭐️ 요청 실패 = 토큰 만료 또는 무효.
        // (axios 인터셉터가 이미 logout()을 처리했겠지만, 안전장치로 한 번 더 호출)
        console.error("초기 토큰 검증 실패:", error);
        logout();
      } finally {
        // ⭐️ 검증 완료. 로딩 종료
        setIsLoading(false);
      }
    };

    validateToken();
  }, [logout]); // ⭐️ logout 함수를 의존성 배열에 추가

  // ⭐️ [MODIFIED] isLoading 상태 반환
  return { userId, login, logout, isLoading };
};

const App = () => {
  // Tailwind CSS CDN 스크립트 로드
  useEffect(() => {
    const script = document.createElement("script");
    script.src = "https://cdn.tailwindcss.com";
    document.head.appendChild(script);
  }, []);

  // ⭐️ [MODIFIED] isLoading 상태 가져오기
  const { userId, login, logout, isLoading } = useAuth();
  const [currentPage, setCurrentPage] = useState("Dashboard");
  const [detailState, setDetailState] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);

  // ⭐️ [ADD] 문의사항 답변 임시 저장 (실시간 상태 변경용)
  const [draftReplies, setDraftReplies] = useState({});

  // ⭐️ [ADD] 문의사항 관리 페이지 필터 상태 (State Hoisting)
  const [inquiryFilter, setInquiryFilter] = useState({
    page: 1,
    inquiry_status: "전체",
    category: "전체",
    keyword: "",
  });

  const [showTokenExpiredAlert, setShowTokenExpiredAlert] = useState(false);

  // ⭐️ [MODIFIED] Axios 인터셉터 (logout 의존성 추가)
  useEffect(() => {
    const responseInterceptor = axios.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response) {
          const status = error.response.status;
          const errorMessage = error.response.data?.message || "";

          if (status === 401) {
            console.error("인증 오류 (401):", errorMessage);
            if (
              errorMessage.includes("JWT expired") ||
              errorMessage.includes("expired") ||
              errorMessage.includes("유효하지 않은 토큰")
            ) {
              setShowTokenExpiredAlert(true);
              setTimeout(() => {
                logout();
                setShowTokenExpiredAlert(false);
              }, 2000);
            } else {
              logout();
            }
          } else if (status === 403) {
            console.error("권한 오류 (403). 강제 로그아웃합니다.");
            logout();
          }
        } else if (error.message === "Network Error") {
          console.error("네트워크 오류: 서버에 연결할 수 없습니다.");
        }
        return Promise.reject(error);
      }
    );

    return () => {
      axios.interceptors.response.eject(responseInterceptor);
    };
  }, [logout]); // ⭐️ [MODIFIED] logout 의존성 추가

  const handlePageChange = useCallback((pageName) => {
    setDetailState(null);
    setCurrentPage(pageName);
  }, []);

  const handleDetailClick = useCallback((modalName, itemId) => {
    setDetailState({ name: modalName, id: itemId });
  }, []);

  // ⭐️ [MODIFIED] 모달 닫기 핸들러
  const handleCloseDetail = useCallback(
    (didSaveOrWrite = false) => {
      setDetailState(null);
      if (didSaveOrWrite) {
        // ⭐️ [MODIFIED] 저장 또는 '작성 중' 상태였으면 새로고침
        setRefreshKey((prevKey) => prevKey + 1);

        // ⭐️ [MODIFIED] draft 상태를 닫을 때 초기화하는 로직 제거
        /*
      if (detailState?.name === "InquiryReply") {
         setDraftReplies(prev => {
           const newDrafts = {...prev};
           delete newDrafts[detailState.id];
           return newDrafts;
         });
      }
      */
      }
    },
    [detailState]
  ); // ⭐️ [ADD] detailState 의존성 추가

  // ⭐️ [ADD] 문의사항 답변 실시간 변경 핸들러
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
          />
        );
      case "ExerciseManagement":
        return (
          <ExerciseManagementPage
            key={`exercise-${refreshKey}`}
            onDetailClick={(id) => handleDetailClick("ExerciseDetail", id)}
          />
        );
      case "InquiryManagement":
        return (
          <InquiryManagementPage
            key={`inquiry-${refreshKey}`}
            onReplyClick={(id) => handleDetailClick("InquiryReply", id)}
            draftReplies={draftReplies} // ⭐️ [ADD] draftReplies 전달
            filter={inquiryFilter} // ⭐️ [ADD] 필터 state 전달
            setFilter={setInquiryFilter} // ⭐️ [ADD] 필터 setter 전달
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
            onReplyChange={handleReplyChange} // ⭐️ [ADD] 실시간 변경 핸들러 전달
          />
        );
      default:
        return null;
    }
  };

  // ⭐️ [NEW] 로딩 중일 때 로딩 화면 표시
  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans">
        <p className="text-xl font-medium text-indigo-600 animate-pulse">
          인증 상태를 확인 중입니다...
        </p>
      </div>
    );
  }

  // ⭐️ [MODIFIED] 이 로직은 이제 정상 작동합니다.
  // (isLoading이 false가 된 후, userId가 null이면 로그인 페이지 표시)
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

  // ⭐️ [MODIFIED] 이 로직도 정상 작동합니다.
  // (isLoading이 false가 된 후, userId가 존재하면 대시보드 표시)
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