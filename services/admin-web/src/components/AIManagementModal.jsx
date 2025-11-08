import React, { useState, useEffect } from "react";
import axios from "axios";

/**
 * AI 모델 신규 훈련 모달
 * API:
 * - GET /api/admin/exercises (운동 목록 불러오기)
 * - POST /api/admin/training-models (훈련 요청)
 */
const AIManagementModal = ({ isOpen, onClose, onTrainingStarted }) => {
  const [exercises, setExercises] = useState([]); // 운동 목록
  const [selectedExerciseId, setSelectedExerciseId] = useState("");
  const [version, setVersion] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // 모달이 열릴 때 운동 목록(exercises)을 백엔드에서 불러옵니다.
  useEffect(() => {
    if (isOpen) {
      const fetchExercises = async () => {
        const token = localStorage.getItem("adminToken");
        try {
          // [API] GET /api/admin/exercises
          const response = await axios.get(
            "http://localhost:8080/api/admin/exercises",
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );

          // [수정] 설계서 7.3절(165p) 응답 형식(data.exercises) 기준
          if (response.data.success && response.data.data?.exercises) {
            const exerciseList = response.data.data.exercises;
            setExercises(exerciseList);

            if (exerciseList.length > 0) {
              // [수정] id -> exercise_id (설계서 응답 기준)
              setSelectedExerciseId(exerciseList[0].exercise_id);
            }
          } else {
            setExercises([]);
          }
        } catch (err) {
          console.error("운동 목록 조회 실패:", err);
          setError("훈련시킬 운동 목록을 불러오는 데 실패했습니다.");
        }
      };
      fetchExercises();
    }
  }, [isOpen]);

  // "훈련 시작" 버튼 클릭 시
  const handleTrainSubmit = async (e) => {
    e.preventDefault();
    if (!selectedExerciseId || !version) {
      setError("운동과 버전을 모두 입력해야 합니다.");
      return;
    }

    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/training-models";

    try {
      // [API] POST /api/admin/training-models
      // [수정] exerciseId는 숫자로(parseInt), version은 문자열로 전송
      const response = await axios.post(
        API_URL,
        {
          exerciseId: parseInt(selectedExerciseId, 10), // 숫자(Number)
          version: version, // 문자열(String)
        },
        {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        }
      );

      // 202 Accepted 응답 확인
      if (response.status === 202 && response.data.job_id) {
        console.log("훈련 작업 요청 성공:", response.data);
        onTrainingStarted(); // 부모 컴포넌트에 훈련 시작 알림
        handleClose(); // 모달 닫기
      } else {
        throw new Error(response.data.message || "훈련 요청 실패");
      }
    } catch (err) {
      console.error(
        "AI 모델 훈련 API 오류:",
        err.response?.data || err.message
      );
      setError(
        `훈련 요청 실패: ${err.response?.data?.error || err.message}`
      );
    } finally {
      setIsLoading(false);
    }
  };

  // 모달 닫기 (상태 초기화)
  const handleClose = () => {
    setVersion("");
    setError(null);
    setIsLoading(false);
    onClose();
  };

  if (!isOpen) return null;

  return (
    // 모달 배경 (Backdrop)
    <div
      className="fixed inset-0 bg-black bg-opacity-50 z-40 flex justify-center items-center"
      onClick={handleClose}
    >
      {/* 모달 컨텐츠 */}
      <div
        className="bg-white rounded-lg shadow-xl p-6 w-full max-w-lg z-50"
        onClick={(e) => e.stopPropagation()} // 모달 클릭 시 닫히는 것 방지
      >
        <h2 className="text-2xl font-bold text-gray-800 mb-4">
          신규 AI 모델 훈련
        </h2>
        <form onSubmit={handleTrainSubmit}>
          {error && (
            <div className="p-3 mb-4 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
              {error}
            </div>
          )}
          <div className="space-y-4">
            <div>
              <label
                htmlFor="exercise"
                className="block text-sm font-medium text-gray-700"
              >
                훈련할 운동 선택
              </label>
              <select
                id="exercise"
                value={selectedExerciseId}
                onChange={(e) => setSelectedExerciseId(e.target.value)}
                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              >
                {exercises.length === 0 ? (
                  <option disabled>운동 목록 로딩 중...</option>
                ) : (
                  exercises.map((ex) => (
                    // [수정] key, value, text 모두 ex.exercise_id 사용
                    <option key={ex.exercise_id} value={ex.exercise_id}>
                      {ex.name} (ID: {ex.exercise_id})
                    </option>
                  ))
                )}
              </select>
            </div>
            <div>
              <label
                htmlFor="version"
                className="block text-sm font-medium text-gray-700"
              >
                모델 버전
              </label>
              <input
                type="text"
                id="version"
                value={version}
                onChange={(e) => setVersion(e.target.value)}
                placeholder="예: 1.2.0"
                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-indigo-500 focus:border-indigo-500"
              />
            </div>
          </div>
          <div className="mt-6 flex justify-end space-x-3">
            <button
              type="button"
              onClick={handleClose}
              disabled={isLoading}
              className="px-4 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300 disabled:opacity-50"
            >
              취소
            </button>
            <button
              type="submit"
              disabled={isLoading}
              className="px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 disabled:opacity-50 disabled:bg-indigo-400"
            >
              {isLoading ? "훈련 요청 중..." : "훈련 시작"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default AIManagementModal;