import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import {
  // 사용하지 않는 아이콘은 주석 처리 또는 제거
  // DumbbellIcon,
  // FilterIcon,
  // ZapIcon,
  // CpuIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary.jsx";

// 상세 보기 모달 import
import ExerciseDetailModal from "../components/ExerciseDetailModal.jsx";
// 필요시 운동 추가 모달 import
// import CreateExerciseModal from "../components/CreateExerciseModal.jsx";

/**
 * 5.3 ExerciseManagementPage
 * 서버 측 필터링/페이지네이션을 사용하도록 수정
 */
const ExerciseManagementPage = () => {
  // State 변경: allExercises, filteredExercises -> exercises
  const [exercises, setExercises] = useState([]); // API에서 받아온 (필터링된) 목록
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    page: 0, // ⭐️ 페이지는 0부터 시작하도록 변경 (Spring Data JPA 기본값)
    keyword: "",
    category: "전체",
    // status 필터 제거
    price: "전체",
  });
  const [totalPages, setTotalPages] = useState(1); // ⭐️ 페이지네이션을 위한 상태 추가

  // --- Modal State ---
  const [detailModalOpen, setDetailModalOpen] = useState(false);
  const [selectedExerciseId, setSelectedExerciseId] = useState(null);
  // const [createModalOpen, setCreateModalOpen] = useState(false); // 추가 모달용

  // API 호출 함수: GET /api/admin/exercises (서버 측 필터링)
  const fetchExercises = useCallback(async (currentFilter) => {
    setIsLoading(true);
    setError(null);

    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/exercises";

    // 서버 API가 받을 파라미터 구성
    const params = {
      page: currentFilter.page, // ⭐️ 0부터 시작하는 페이지 번호
      // keyword가 비어있지 않으면 파라미터 추가
      ...(currentFilter.keyword.trim() !== "" && { keyword: currentFilter.keyword.trim() }),
      // category가 '전체'가 아니면 파라미터 추가 (백엔드가 Enum 이름(STAND 등)을 받는다고 가정)
      ...(currentFilter.category !== "전체" && { category: convertKoreanToCategoryKey(currentFilter.category) }),
      // price 필터 파라미터 추가 (백엔드가 'priceType'을 받는다고 가정 - 예시)
      ...(currentFilter.price === "무료" && { priceType: 'FREE' }),
      ...(currentFilter.price === "유료" && { priceType: 'PAID' }),
      size: 10, // 페이지 당 개수 (예시, 필요시 조정)
    };

    try {
      console.log("Fetching exercises with params:", params); // 요청 파라미터 로그 추가
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
        params: params, // 필터 파라미터 전송
      });
      console.log("API Response:", response.data); // 응답 로그 추가

      // 백엔드 응답 구조 확인 (totalPages 포함 가정)
      if (response.data.success && response.data.data) {
        // ⭐️ 임시 필드(ai_model_version, status) 추가 로직 제거
        setExercises(response.data.data.exercises || []);
        // ⭐️ 백엔드 응답에서 totalPages 가져오기 (API DTO 수정 필요)
        // 예시: setTotalPages(response.data.data.totalPages || 1);
        setTotalPages(response.data.data.totalPages ? response.data.data.totalPages : 1); // 임시 totalPages 처리
      } else {
        throw new Error(response.data.message || "운동 목록 조회 실패");
      }
    } catch (err) {
      // 403 오류 등 처리
      console.error("운동 목록 API 오류:", err.response?.data || err.message);
      // 403 Forbidden 에러 메시지 개선
      if (err.response?.status === 403) {
         setError("운동 목록 조회 권한이 없습니다. 다시 로그인하거나 관리자에게 문의하세요.");
      } else {
         setError("운동 목록을 불러오는 데 실패했습니다.");
      }
      setExercises([]);
      setTotalPages(1);
    } finally {
      setIsLoading(false);
    }
  }, []); // useCallback 의존성 없음

  // 컴포넌트 마운트 시 및 필터 변경 시 운동 목록 로드
  useEffect(() => {
    console.log("Filter changed or component mounted, fetching exercises:", filter); // 필터 변경 로그 추가
    fetchExercises(filter);
  }, [fetchExercises, filter]); // ⭐️ filter가 변경될 때마다 fetchExercises 호출

  // 필터 상태 변경 핸들러
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({
      ...prev,
      [name]: value,
      page: 0, // ⭐️ 필터 변경 시 첫 페이지(0)로 리셋
    }));
  };

  // '운동 조회' 버튼 클릭 핸들러 (명시적 재조회)
  const handleSearch = () => {
    // page를 0으로 리셋하고 현재 필터 기준으로 다시 조회
    setFilter(prev => ({ ...prev, page: 0 }));
    // useEffect가 filter 변경을 감지하고 fetchExercises를 호출함
  };

  // API 호출 함수: DELETE /api/admin/exercises/{exerciseId}
  const handleDeleteExercise = async (exerciseId, exerciseName) => {
    if (!window.confirm(`정말로 운동 [${exerciseName}] (ID: ${exerciseId})을(를) 삭제하시겠습니까?`)) {
      return;
    }
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    try {
      const response = await axios.delete(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.success) {
        console.log(`운동 [${exerciseName}] 삭제 성공.`);
        // 삭제 성공 시 목록 새로고침 (현재 페이지 유지 또는 첫 페이지로 이동)
        fetchExercises(filter);
      } else {
        throw new Error(response.data.message || "운동 삭제 실패");
      }
    } catch (err) {
      console.error("운동 삭제 API 오류:", err.response?.data || err.message);
      setError(`운동 삭제 실패: ${err.response?.data?.message || err.message}`);
    }
  };

  // 상세 보기 모달 열기
  const handleDetailClick = (id) => {
    setSelectedExerciseId(id);
    setDetailModalOpen(true);
  };

  // 상세 보기 모달 닫기
  const handleCloseDetailModal = (isSaved) => {
    setDetailModalOpen(false);
    setSelectedExerciseId(null);
    if (isSaved) {
      fetchExercises(filter); // 수정 저장 시 목록 새로고침
    }
  };

  // --- Helper Functions ---
  const convertKoreanToCategoryKey = (koreanCategory) => {
    // 실제 ExerciseCategory Enum 값과 일치하도록 수정
    switch (koreanCategory) {
      case "서서": return "STAND";
      case "앉아서": return "SIT";
      case "누워서": return "LIE";
      default: return "";
    }
  };

  // --- Options for Filters ---
  const categoryOptions = ["전체", "서서", "앉아서", "누워서"]; // Enum 기준 + '전체'
  // statusOptions 제거
  const priceOptions = ["전체", "무료", "유료"];

  return (
    <div className="space-y-6 p-4 md:p-6">
      <h1 className="text-2xl font-bold text-gray-800">운동 관리</h1>

      {/* 🔍 필터 및 검색 섹션 */}
      <div className="bg-white p-4 md:p-6 rounded-lg shadow border border-gray-200">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 items-end">
          {/* 운동명 검색 */}
          <div>
            <label htmlFor="keyword" className="block text-sm font-medium text-gray-700 mb-1">운동명 검색</label>
            <input
              type="text"
              id="keyword"
              name="keyword"
              value={filter.keyword}
              onChange={handleFilterChange} // 입력 시 바로 filter state 업데이트
              placeholder="운동 이름 입력..."
              className="w-full border border-gray-300 rounded-md shadow-sm p-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm"
            />
          </div>
          {/* 분류 필터 */}
          <div>
            <label htmlFor="category" className="block text-sm font-medium text-gray-700 mb-1">분류</label>
            <select
              id="category"
              name="category"
              value={filter.category}
              onChange={handleFilterChange} // 선택 시 바로 filter state 업데이트
              className="w-full border border-gray-300 rounded-md shadow-sm p-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm"
            >
              {categoryOptions.map(opt => <option key={opt} value={opt}>{opt}</option>)}
            </select>
          </div>
          {/* 마일리지 비용 필터 */}
          <div>
            <label htmlFor="price" className="block text-sm font-medium text-gray-700 mb-1">마일리지 비용</label>
            <select
              id="price"
              name="price"
              value={filter.price}
              onChange={handleFilterChange} // 선택 시 바로 filter state 업데이트
              className="w-full border border-gray-300 rounded-md shadow-sm p-2 focus:ring-indigo-500 focus:border-indigo-500 text-sm"
            >
              {priceOptions.map(opt => <option key={opt} value={opt}>{opt}</option>)}
            </select>
          </div>
          {/* 조회 버튼 (명시적 재조회용) */}
          <button
            onClick={handleSearch}
            disabled={isLoading}
            className="w-full sm:w-auto justify-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-md shadow hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:opacity-50 transition text-sm"
          >
            운동 조회
          </button>
        </div>
      </div>

      {/* 에러 메시지 */}
      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200 text-center text-sm">
          {error}
        </div>
      )}

      {/* 로딩 상태 */}
      {isLoading && exercises.length === 0 && (
        <div className="text-center p-10 text-indigo-600 font-medium">
          운동 목록을 불러오는 중입니다...
        </div>
      )}

      {/* 운동 목록 테이블 */}
      {!isLoading && (
        <div className="bg-white overflow-hidden shadow rounded-lg border border-gray-200">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th scope="col" className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                <th scope="col" className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">운동명</th>
                <th scope="col" className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">분류</th>
                <th scope="col" className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">마일리지(P)</th>
                {/* Status 컬럼 제거 */}
                <th scope="col" className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">관리</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {exercises.length > 0 ? (
                exercises.map((exercise) => (
                  <tr key={exercise.exercise_id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 whitespace-nowrap text-sm font-medium text-gray-900">{exercise.exercise_id}</td>
                    <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-700">{exercise.name}</td>
                    <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-500">{exercise.category}</td>
                    <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-500">
                      {/* price_mileage가 null일 수도 있음을 고려 */}
                      {exercise.price_mileage != null && exercise.price_mileage > 0
                        ? `${exercise.price_mileage.toLocaleString()} P`
                        : '무료'}
                    </td>
                    {/* Status 셀 제거 */}
                    <td className="px-4 py-3 whitespace-nowrap text-center text-sm font-medium space-x-2">
                      <button
                        onClick={() => handleDetailClick(exercise.exercise_id)}
                        className="text-indigo-600 hover:text-indigo-900 transition"
                        title="상세/수정"
                      >
                        <EditIcon className="w-4 h-4 inline" />
                      </button>
                      <button
                        onClick={() => handleDeleteExercise(exercise.exercise_id, exercise.name)}
                        className="text-red-600 hover:text-red-900 transition"
                        title="삭제"
                      >
                        <Trash2Icon className="w-4 h-4 inline" />
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  {/* colSpan을 5로 수정 */}
                  <td colSpan="5" className="px-4 py-10 text-center text-sm text-gray-500">
                    {filter.keyword || filter.category !== '전체' || filter.price !== '전체' ? '검색 결과가 없습니다.' : '등록된 운동이 없습니다.'}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* TODO: 페이지네이션 컴포넌트 추가 */}
      {/* 예시: <Pagination currentPage={filter.page} totalPages={totalPages} onPageChange={(newPage) => setFilter(prev => ({ ...prev, page: newPage }))} /> */}


      {/* 상세 정보 모달 */}
      {detailModalOpen && selectedExerciseId && (
        <ExerciseDetailModal
          exerciseId={selectedExerciseId}
          onClose={handleCloseDetailModal}
        />
      )}

      {/* 신규 운동 추가 모달 (필요시 활성화) */}
      {/* {createModalOpen && (
        <CreateExerciseModal
          onClose={(isSaved) => {
            setCreateModalOpen(false);
            if (isSaved) fetchExercises(filter);
          }}
        />
      )} */}
    </div>
  );
};

export default ExerciseManagementPage;