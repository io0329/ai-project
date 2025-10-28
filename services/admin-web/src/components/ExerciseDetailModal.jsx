import React, { useState, useEffect } from "react";
import axios from "axios";
import { ModalLayout, DetailItem } from "./CommonUI.jsx";
import {
  DumbbellIcon,
  ZapIcon,
  CpuIcon,
  VideoIcon,
  FileTextIcon,
  EditIcon,
  SaveIcon,
  SlashIcon,
} from "./IconLibrary.jsx";
// import { EXERCISE_LIST_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 4.2 운동 상세 정보 조회 및 수정 모달 (GET: 157p, PUT: 169p)
 */
const ExerciseDetailModal = ({ exerciseId, onClose }) => {
  const [exercise, setExercise] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  // API 호출 함수: GET /api/admin/exercises/{exerciseId} (157p)
  const fetchExerciseDetail = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    try {
      // **[API 연동 활성화]**
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success && response.data.exercise_detail) {
        const data = response.data.exercise_detail; // 설계서 157p
        // API DTO에 없는 필드는 임시로 기본값 설정 (기존 mock 데이터 참조)
        const completeData = {
          ...data,
          ai_model_version: "v1.0.0", // API 명세(157p)에 없음. 임시값
          status: "사용 중", // API 명세(157p)에 없음. 임시값
        };
        setExercise(completeData);
        setFormData(completeData);
      } else {
        throw new Error(response.data.message || "운동 상세 정보 조회 실패");
      }
    } catch (err) {
      console.error("운동 상세 API 오류:", err.response?.data || err.message);
      setError("운동 상세 정보를 불러오는 데 실패했습니다.");
      setExercise(null);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (exerciseId) {
      fetchExerciseDetail();
    }
  }, [exerciseId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    setError(null);
    // 저장 로직: PUT /api/admin/exercises/{exerciseId} (169p)
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    // 설계서 169p에 명시된 필드만 Payload에 포함
    const payload = {
      category: formData.category,
      description: formData.description,
      price_mileage: Number(formData.price_mileage),
      // ai_model_id는 설계서에 있지만, 수정 로직은 복잡하여 현재는 제외하고 목록에서 관리한다고 가정
    };

    console.log("Saving exercise data (PUT /api/admin/exercises/):", payload);

    try {
      // **[API 연동 활성화]**
      const response = await axios.put(API_URL, payload, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        // 성공 시 재조회하여 최신 상태 반영
        await fetchExerciseDetail();
        setIsEditing(false);
        console.log("운동 정보 수정 성공!");
      } else {
        throw new Error(response.data.message || "운동 정보 수정 실패");
      }
    } catch (err) {
      console.error(
        "운동 정보 수정 API 오류:",
        err.response?.data || err.message
      );
      setError(
        "운동 정보 수정에 실패했습니다: " +
          (err.response?.data?.message || err.message)
      );
    }
  };

  if (isLoading)
    return (
      <ModalLayout onClose={onClose} title="로딩 중...">
        <div className="text-center py-10 text-indigo-600 font-medium">
          운동 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  if (error || !exercise)
    return (
      <ModalLayout onClose={onClose} title="오류 발생">
        <div className="text-center py-10 text-red-600 font-medium">
          {error || "운동 정보를 찾을 수 없습니다."}
          <button
            onClick={onClose}
            className="mt-4 px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition"
          >
            닫기
          </button>
        </div>
      </ModalLayout>
    );

  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  const categoryOptions = ["서서", "엎드린", "누운"];

  return (
    <ModalLayout
      onClose={onClose}
      title={`운동 상세 관리 (ID: ${exercise.exercise_id})`}
    >
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800 flex items-center">
            <DumbbellIcon className="w-7 h-7 mr-3 text-indigo-600" />
            {exercise.name}
          </h3>
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              exercise.status
            )}`}
          >
            {exercise.status}
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          <DetailItem
            icon={FileTextIcon}
            label="분류 (Category)"
            value={formData.category}
            name="category"
            isEditing={isEditing}
            onChange={handleChange}
            isSelect={true}
            options={categoryOptions}
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 비용 (P)"
            value={
              isEditing
                ? formData.price_mileage
                : Number(formData.price_mileage || 0)?.toLocaleString()
            }
            name="price_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <CpuIcon className="w-5 h-5 mr-2" /> AI 모델 정보
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <DetailItem
                icon={CpuIcon}
                label="모델 ID"
                value={exercise.ai_model_id}
                readOnly={true}
              />
              <DetailItem
                icon={CpuIcon}
                label="버전"
                value={exercise.ai_model_version}
                readOnly={true}
              />
            </div>
          </div>

          <div className="md:col-span-2 space-y-1 mt-4">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <FileTextIcon className="w-4 h-4 mr-1 text-indigo-500" /> 운동
              상세 설명 (Description)
            </label>
            {isEditing ? (
              <textarea
                name="description"
                rows="4"
                value={formData.description}
                onChange={handleChange}
                className="w-full border border-gray-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              />
            ) : (
              <p className="p-3 bg-gray-50 rounded-lg text-gray-700 whitespace-pre-wrap">
                {exercise.description}
              </p>
            )}
          </div>

          <DetailItem
            icon={VideoIcon}
            label="시연 영상 URL"
            value={formData.sample_video_url}
            name="sample_video_url"
            isEditing={isEditing}
            onChange={handleChange}
            type="url"
          />
        </div>

        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(exercise);
                  setError(null);
                }}
                className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              >
                <SlashIcon className="w-5 h-5 mr-1" /> 취소
              </button>
              <button
                onClick={handleSave}
                className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
              >
                <SaveIcon className="w-5 h-5 mr-1" /> 수정 내용 저장
              </button>
            </>
          ) : (
            <button
              onClick={() => setIsEditing(true)}
              className="flex items-center px-4 py-2 bg-green-500 text-white font-medium rounded-lg shadow-md hover:bg-green-600 transition"
            >
              <EditIcon className="w-5 h-5 mr-1" /> 수정 모드
            </button>
          )}
        </div>
      </div>
    </ModalLayout>
  );
};

export default ExerciseDetailModal;
