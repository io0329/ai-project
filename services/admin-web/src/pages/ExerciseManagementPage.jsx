import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  DumbbellIcon,
  FilterIcon,
  ZapIcon,
  CpuIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary.jsx"; // Corrected import path if necessary, but "../" is standard

/**
 * 5.3 ExerciseManagementPage (GET /api/admin/exercises - 156p, POST/PUT/DELETE - 167p, 172p)
 * 회원 관리 페이지 로직을 참고하여 클라이언트 측 필터링 구현
 */
const ExerciseManagementPage = ({ onDetailClick }) => {
  const [allExercises, setAllExercises] = useState([]); // API에서 가져온 원본 목록
  const [filteredExercises, setFilteredExercises] = useState([]); // 화면에 보여줄 필터링된 목록
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    page: 1, // 페이지네이션은 현재 미구현 상태 유지
    keyword: "", // 운동명 검색
    category: "전체", // 분류 필터
    status: "전체", // 상태 필터 (API 명세에는 없지만 UI 유지)
    price: "전체", // 마일리지 비용 필터
  });

  // API 호출 함수: GET /api/admin/exercises (156p)
  // 모든 운동 데이터를 가져온 후 클라이언트에서 필터링
  const fetchAllExercises = async () => {
    setIsLoading(true);
    setError(null);

    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/exercises";

    try {
      // API 호출 시에는 페이징 정보만 보냄 (필터는 클라이언트에서)
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: {
          page: 1, // 우선 첫 페이지만 가져옴 (추후 페이지네이션 구현 시 수정)
          // size: 1000 // 모든 데이터를 가져오기 위한 파라미터 (백엔드 지원 필요)
        },
      });

      if (response.data.success && response.data.data.exercises) {
        // API 응답 데이터를 가공 (임시 필드 추가)
        const exerciseList = response.data.data.exercises.map((ex) => ({
          ...ex,
          ai_model_version: "v1.0.0", // API 명세(156p)에 ai_model_version 없음. 임시값
          status: "사용 중", // API 명세(156p)에 status 없음. 임시값
        }));
        setAllExercises(exerciseList); // 원본 데이터 저장
        applyFilters(exerciseList, filter); // 현재 필터 기준으로 화면 목록 업데이트
      } else {
        throw new Error(response.data.message || "운동 목록 조회 실패");
      }
    } catch (err) {
      console.error("운동 목록 API 오류:", err.response?.data || err.message);
      setError("운동 목록을 불러오는 데 실패했습니다. (콘솔 확인)");
      setAllExercises([]);
      setFilteredExercises([]);
    } finally {
      setIsLoading(false);
    }
  };

  // 클라이언트 측 필터링 적용 함수
  const applyFilters = (exercisesToFilter, currentFilter) => {
    let filteredList = [...exercisesToFilter]; // 원본 배열 복사

    // 1. 키워드(운동명) 필터
    if (currentFilter.keyword.trim() !== "") {
      const lowerCaseKeyword = currentFilter.keyword.toLowerCase();
      filteredList = filteredList.filter((exercise) =>
        exercise.name.toLowerCase().includes(lowerCaseKeyword)
      );
    }

    // 2. 분류(Category) 필터
    if (currentFilter.category !== "전체") {
      filteredList = filteredList.filter(
        (exercise) => exercise.category === currentFilter.category
      );
    }

    // 3. 상태(Status) 필터
    if (currentFilter.status !== "전체") {
      filteredList = filteredList.filter(
        (exercise) => exercise.status === currentFilter.status
      );
    }

    // 4. 마일리지 비용(Price) 필터
    if (currentFilter.price === "무료") {
      filteredList = filteredList.filter(
        (exercise) => exercise.price_mileage === 0
      );
    } else if (currentFilter.price === "유료") {
      filteredList = filteredList.filter(
        (exercise) => exercise.price_mileage > 0
      );
    } // '전체'는 필터링 안 함

    setFilteredExercises(filteredList); // 필터링된 결과로 화면 업데이트
  };

  // API 호출 함수: DELETE /api/admin/exercises/{exerciseId} (172p)
  const handleDeleteExercise = async (exerciseId, exerciseName) => {
    // 사용자 확인 (confirm은 프로덕션에서 커스텀 모달로 대체 권장)
    if (
      !window.confirm(
        `정말로 운동 [${exerciseName}]을(를) 삭제하시겠습니까? (ID: ${exerciseId})`
      )
    ) {
      return;
    }

    setError(null); // 에러 메시지 초기화
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    try {
      // 삭제 요청
      const response = await axios.delete(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        console.log(`운동 [${exerciseName}] 삭제 성공.`);
        // 삭제 성공 시, 원본 목록과 필터링된 목록 모두에서 해당 항목 제거
        const updatedAllExercises = allExercises.filter(
          (ex) => ex.exercise_id !== exerciseId
        );
        setAllExercises(updatedAllExercises);
        applyFilters(updatedAllExercises, filter); // 필터 다시 적용하여 화면 갱신
      } else {
        throw new Error(response.data.message || "운동 삭제 실패");
      }
    } catch (err) {
      console.error("운동 삭제 API 오류:", err.response?.data || err.message);
      setError(
        `운동 삭제에 실패했습니다: ${
          err.response?.data?.message || err.message
        }`
      );
    }
  };

  // 컴포넌트 마운트 시 전체 운동 목록 로드
  useEffect(() => {
    fetchAllExercises();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // [] 의존성은 초기 1회 실행을 위함 (의도된 동작)

  // 필터 상태 변경 핸들러
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({
      ...prev,
      [name]: value,
      page: 1, // 필터 변경 시 1페이지로 리셋 (페이지네이션 구현 시 중요)
    }));
  };

  // '운동 조회' 버튼 클릭 핸들러
  const handleSearch = () => {
    // API 재호출 대신, 현재 원본 목록(allExercises)에 현재 필터(filter)를 적용
    applyFilters(allExercises, filter);
  };

  // 상태(Status) 스타일 반환 함수
  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    if (status === "대기") return "bg-yellow-100 text-yellow-800"; // 예시 상태
    return "bg-gray-100 text-gray-800"; // 기타 상태
  };

  const categoryOptions = ["전체", "서서", "엎드린", "누운"]; // API 명세(p.156) 기반 + '전체' 추가
  const statusOptions = ["전체", "사용 중", "대기"]; // 임시 상태값 + '전체' 추가
  const priceOptions = ["전체", "무료", "유료"];

  return (
    <div className="space-y-8">
      {/* ... existing code ... */}

      {/* 🔍 필터 및 검색 섹션 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        {/* ... existing code ... */}
      </div>

      {/* 에러 메시지 */}
      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200 text-center">
          {error}
        </div>
      )}

      {/* 로딩 상태 */}
      {isLoading && allExercises.length === 0 && (
        <div className="text-center p-10 text-indigo-600 font-medium">
          운동 목록을 불러오는 중입니다...
        </div>
      )}

      {/* 운동 목록 테이블 */}
      {!isLoading && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          {/* ... existing code ... */}
        </div>
      )}
      {/* TODO: 페이지네이션 컴포넌트 추가 */}
    </div>
  );
};

export default ExerciseManagementPage;
