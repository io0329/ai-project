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
} from "../components/IconLibrary.jsx";
// import { EXERCISE_LIST_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 5.3 ExerciseManagementPage (GET /api/admin/exercises - 156p, POST/PUT/DELETE - 167p, 172p)
 */
const ExerciseManagementPage = ({ onDetailClick }) => {
  const [exercises, setExercises] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // API 호출 함수: GET /api/admin/exercises (156p)
  const fetchExercises = async () => {
    setIsLoading(true);
    setError(null);

    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/exercises";

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: {
          page: 1, // 페이지네이션 기본값
        },
      });

      if (response.data.success && response.data.data.exercises) {
        // AI 모델 버전 정보를 명세에 따라 DTO에 추가해야함
        // DTO (p.156)에는 ai_model_id만 있으므로, 모델 버전은 임시로 'v1.0.0'으로 가정하여 mock up
        const exerciseList = response.data.data.exercises.map((ex) => ({
          ...ex,
          ai_model_version: "v1.0.0", // API 명세(156p)에 ai_model_version 없음. 임시값
          status: "사용 중", // API 명세(156p)에 status 없음. 임시값
        }));
        setExercises(exerciseList);
      } else {
        throw new Error(response.data.message || "운동 목록 조회 실패");
      }
    } catch (err) {
      console.error("운동 목록 API 오류:", err.response?.data || err.message);
      setError("운동 목록을 불러오는 데 실패했습니다. (콘솔 확인)");
      setExercises([]);
    } finally {
      setIsLoading(false);
    }
  };

  // API 호출 함수: DELETE /api/admin/exercises/{exerciseId} (172p)
  const handleDeleteExercise = async (exerciseId, exerciseName) => {
    if (
      !window.confirm(
        `정말로 운동 [${exerciseName}]을(를) 삭제하시겠습니까? (ID: ${exerciseId})`
      )
    ) {
      return;
    }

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
        // 목록에서 삭제된 항목 제거
        setExercises((prev) =>
          prev.filter((ex) => ex.exercise_id !== exerciseId)
        );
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

  useEffect(() => {
    fetchExercises();
  }, []);

  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">운동 관리</h2>

      {/* 🔍 필터 및 검색 섹션 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 목록 검색
          및 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <DumbbellIcon className="w-4 h-4 mr-1" /> 운동명
            </label>
            <input
              type="text"
              placeholder="예: 스쿼트"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <ZapIcon className="w-4 h-4 mr-1" /> 마일리지 가격
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>0 P (무료)</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CpuIcon className="w-4 h-4 mr-1" /> AI 모델 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>사용 중</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button
              onClick={() => fetchExercises()}
              disabled={isLoading}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
            >
              <FilterIcon className="w-5 h-5 mr-1" />{" "}
              {isLoading ? "조회 중..." : "운동 조회"}
            </button>
          </div>
        </div>
      </div>

      {/* 에러 메시지 */}
      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      {/* 운동 목록 테이블 */}
      {!isLoading && exercises.length > 0 && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="flex justify-between items-center mb-4 border-b pb-2">
            <h3 className="text-xl font-semibold text-gray-800">
              총 {exercises.length}개 운동 목록
            </h3>
            {/* 신규 운동 추가 버튼 - POST /api/admin/exercises (167p)는 별도 모달/페이지 구현 필요 */}
            <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
              <PlusIcon className="w-5 h-5 mr-1" /> 신규 운동 추가
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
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
                    마일리지 비용
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    적용 AI 모델
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    상태
                  </th>
                  <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                    관리
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {exercises.map((exercise) => (
                  <tr key={exercise.exercise_id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {exercise.exercise_id}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                      {exercise.name}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                      {exercise.category}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-semibold">
                      {exercise.price_mileage?.toLocaleString() || 0} P
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-blue-500">
                      ID:{exercise.ai_model_id} ({exercise.ai_model_version})
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm">
                      <span
                        className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getStatusStyle(
                          exercise.status
                        )}`}
                      >
                        {exercise.status}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                      <button
                        onClick={() => onDetailClick(exercise.exercise_id)}
                        className="text-indigo-600 hover:text-indigo-900 p-1 rounded-full hover:bg-indigo-50"
                      >
                        <EditIcon className="w-5 h-5" title="상세 정보 수정" />
                      </button>
                      <button
                        onClick={() =>
                          handleDeleteExercise(
                            exercise.exercise_id,
                            exercise.name
                          )
                        }
                        className="text-red-600 hover:text-red-900 p-1 rounded-full hover:bg-red-50"
                        title="운동 삭제"
                      >
                        <Trash2Icon className="w-5 h-5" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default ExerciseManagementPage;
