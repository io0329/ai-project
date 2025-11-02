import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import {
  FilterIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary"; // ⭐️ [FIX] 경로 수정 (.jsx 확장자 제거)
import ExerciseDetailModal from "../components/ExerciseDetailModal"; // ⭐️ [FIX] 경로 수정 (.jsx 확장자 제거)

const convertKoreanToCategoryKey = (koreanCategory) => {
  switch (koreanCategory) {
    case "서서":
      return "STAND";
    case "앉아서":
      return "SIT";
    case "누워서":
      return "LIE";
    default:
      return "";
  }
};

const ExerciseManagementPage = () => {
  const [exercises, setExercises] = useState([]); // 전체 데이터
  const [filteredExercises, setFilteredExercises] = useState([]); // 화면에 표시할 데이터
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    keyword: "",
    category: "전체",
    price: "전체",
  });

  // --- Modal State ---
  // ⭐️ [ADD] 모달 상태 추가 (ChatGPT 코드에 누락된 부분)
  const [detailModalOpen, setDetailModalOpen] = useState(false);
  const [selectedExerciseId, setSelectedExerciseId] = useState(null);

  // 운동 데이터 가져오기
  const fetchExercises = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true); // ⭐️ [FIX] 로딩 제어
      setError(null);
      const token = localStorage.getItem("adminToken");
      const API_URL = "http://localhost:8080/api/admin/exercises";

      try {
        const response = await axios.get(API_URL, {
          headers: { Authorization: `Bearer ${token}` },
        });

        if (response.data.success && response.data.data) {
          const list = response.data.data.exercises || [];
          setExercises(list);
          // ⭐️ [FIX] 필터링된 목록도 함께 업데이트 (삭제 후 재조회 시)
          // 현재 필터 기준으로 다시 적용
          const currentFiltered = list.filter((ex) => {
            const matchKeyword = ex.name
              ?.toLowerCase()
              .includes(filter.keyword.toLowerCase());
            const matchCategory =
              filter.category === "전체" ||
              ex.category === convertKoreanToCategoryKey(filter.category);
            const matchPrice =
              filter.price === "전체" ||
              (filter.price === "무료" &&
                (!ex.price_mileage || ex.price_mileage === 0)) ||
              (filter.price === "유료" && ex.price_mileage > 0);
            return matchKeyword && matchCategory && matchPrice;
          });
          setFilteredExercises(currentFiltered);
        } else {
          throw new Error(response.data.message || "운동 목록 조회 실패");
        }
      } catch (err) {
        console.error("운동 목록 API 오류:", err);
        setError("운동 목록을 불러오는 데 실패했습니다.");
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter]
  ); // ⭐️ [FIX] filter를 의존성에 추가 (삭제 후 재조회 시 최신 필터 반영)

  // 최초 로딩 시 운동 목록 가져오기
  useEffect(() => {
    fetchExercises(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // ⭐️ [FIX] fetchExercises를 의존성에서 제거하여 최초 1회만 실행

  // ✅ “운동 조회” 버튼 클릭 시 필터 적용
  const handleFilterApply = () => {
    setIsLoading(true); // ⭐️ [ADD] 필터 적용 시 로딩 표시
    const filtered = exercises.filter((ex) => {
      const matchKeyword = ex.name
        ?.toLowerCase()
        .includes(filter.keyword.toLowerCase());

      const matchCategory =
        filter.category === "전체" ||
        ex.category === convertKoreanToCategoryKey(filter.category);

      const matchPrice =
        filter.price === "전체" ||
        (filter.price === "무료" &&
          (!ex.price_mileage || ex.price_mileage === 0)) ||
        (filter.price === "유료" && ex.price_mileage > 0);

      return matchKeyword && matchCategory && matchPrice;
    });

    setFilteredExercises(filtered);
    setIsLoading(false); // ⭐️ [ADD] 로딩 완료
  };

  // 필터 입력 변경 시
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value }));
  };

  // 운동 삭제
  const handleDeleteExercise = async (exerciseId, exerciseName) => {
    if (!window.confirm(`정말로 [${exerciseName}]을(를) 삭제하시겠습니까?`))
      return;

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    try {
      const response = await axios.delete(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.success) {
        // ⭐️ [FIX] alert 제거
        fetchExercises(false); // ⭐️ [FIX] 삭제 후 다시 조회 (로딩 없이)
      } else {
        throw new Error(response.data.message || "삭제 실패");
      }
    } catch (err) {
      setError(`삭제 실패: ${err.response?.data?.message || err.message}`); // ⭐️ [FIX] alert 대신 error state 사용
    }
  };

  // ⭐️ [ADD] 모달 핸들러 (ChatGPT 코드에 누락된 부분)
  const handleDetailClick = (id) => {
    setSelectedExerciseId(id);
    setDetailModalOpen(true);
  };

  const handleCloseDetailModal = (isSaved) => {
    setDetailModalOpen(false);
    setSelectedExerciseId(null);
    if (isSaved) {
      fetchExercises(false); // 수정 저장 시 목록 새로고침 (로딩 없이)
    }
  };

  const categoryOptions = ["전체", "서서", "앉아서", "누워서"];
  const priceOptions = ["전체", "무료", "유료"];

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">운동 관리</h2>

      {/* 필터 섹션 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 검색 및
          필터
        </h3>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label
              className="text-sm font-medium text-gray-700"
              htmlFor="keyword" // ⭐️ [ADD] htmlFor
            >
              운동명 검색
            </label>
            <input
              type="text"
              id="keyword" // ⭐️ [ADD] id
              name="keyword"
              value={filter.keyword}
              onChange={handleFilterChange}
              placeholder="운동 이름 입력..."
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>

          <div className="space-y-1">
            <label
              className="text-sm font-medium text-gray-700"
              htmlFor="category" // ⭐️ [ADD] htmlFor
            >
              분류
            </label>
            <select
              id="category" // ⭐️ [ADD] id
              name="category"
              value={filter.category}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              {categoryOptions.map((opt) => (
                <option key={opt} value={opt}>
                  {opt}
                </option>
              ))}
            </select>
          </div>

          <div className="space-y-1">
            <label
              className="text-sm font-medium text-gray-700"
              htmlFor="price" // ⭐️ [ADD] htmlFor
            >
              마일리지 비용
            </label>
            <select
              id="price" // ⭐️ [ADD] id
              name="price"
              value={filter.price}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              {priceOptions.map((opt) => (
                <option key={opt} value={opt}>
                  {opt}
                </option>
              ))}
            </select>
          </div>

          {/* ✅ 운동 조회 버튼 (스타일 복원) */}
          <div className="space-y-1 self-end">
            <button
              onClick={handleFilterApply}
              disabled={isLoading} // ⭐️ [ADD] isLoading
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400" // ⭐️ [STYLE] 스타일 복원
            >
              <FilterIcon className="w-5 h-5 mr-1" />
              {isLoading ? "조회 중..." : "운동 조회"}
            </button>
          </div>
        </div>
      </div>

      {/* ⭐️ [ADD] 에러 메시지 표시 */}
      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200 text-center text-sm">
          {error}
        </div>
      )}

      {/* ⭐️ [ADD] 로딩 상태 표시 */}
      {isLoading && filteredExercises.length === 0 && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="text-center p-10 text-indigo-600 font-medium">
            운동 목록을 불러오는 중입니다...
          </div>
        </div>
      )}

      {/* 운동 목록 테이블 */}
      {/* ⭐️ [FIX] !isLoading 조건 추가 */}
      {!isLoading && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="flex justify-between items-center mb-4 border-b pb-2">
            <h3 className="text-xl font-semibold text-gray-800">
              총 {filteredExercises.length}개의 운동
            </h3>
            {/* ⭐️ [ADD] 신규 운동 추가 버튼 복원 */}
            <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
              <PlusIcon className="w-5 h-5 mr-1" /> 신규 운동 추가
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  {/* ⭐️ [STYLE] px-6 py-3, tracking-wider 스타일 복원 */}
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    ID
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    운동명
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    분류
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    마일리지(P)
                  </th>
                  <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                    관리
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {filteredExercises.length > 0 ? (
                  filteredExercises.map((exercise) => (
                    <tr key={exercise.exercise_id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {exercise.exercise_id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                        {exercise.name}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {exercise.category}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {exercise.price_mileage != null &&
                        exercise.price_mileage > 0
                          ? `${exercise.price_mileage.toLocaleString()} P`
                          : "무료"}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                        <button
                          onClick={() =>
                            handleDetailClick(exercise.exercise_id)
                          }
                          className="text-indigo-600 hover:text-indigo-900 p-1 rounded-full hover:bg-indigo-50" // ⭐️ [STYLE] 스타일 복원
                          title="상세/수정"
                        >
                          <EditIcon className="w-5 h-5" />
                        </button>
                        <button
                          onClick={() =>
                            handleDeleteExercise(
                              exercise.exercise_id,
                              exercise.name
                            )
                          }
                          className="text-red-600 hover:text-red-900 p-1 rounded-full hover:bg-red-50" // ⭐️ [STYLE] 스타일 복원
                          title="삭제"
                        >
                          <Trash2Icon className="w-5 h-5" />
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td
                      colSpan="5"
                      className="px-6 py-10 text-center text-sm text-gray-500"
                    >
                      {/* ⭐️ [FIX] 메시지 수정 */}
                      {filter.keyword ||
                      filter.category !== "전체" ||
                      filter.price !== "전체"
                        ? "검색 결과가 없습니다."
                        : "등록된 운동이 없습니다."}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ⭐️ [ADD] 모달 렌더링 (ChatGPT 코드에 누락된 부분) */}
      {detailModalOpen && selectedExerciseId && (
        <ExerciseDetailModal
          exerciseId={selectedExerciseId}
          onClose={handleCloseDetailModal}
        />
      )}
    </div>
  );
};

export default ExerciseManagementPage;
