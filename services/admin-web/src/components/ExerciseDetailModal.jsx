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
import { EXERCISE_LIST_MOCK } from "../data/mockData.js";

/**
 * 4.2 운동 상세 정보 조회 및 수정 모달 (GET: 157p, PUT: 169p)
 */
const ExerciseDetailModal = ({ exerciseId, onClose }) => {
  const [exercise, setExercise] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // API 호출 함수: GET /api/admin/exercises/{exerciseId} (157p)
  const fetchExerciseDetail = async () => {
    setIsLoading(true);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    const MOCK_DATA = EXERCISE_LIST_MOCK.find(
      (e) => e.exercise_id === exerciseId
    );

    try {
      // **[API 연동 코드]**
      /*
      const response = await axios.get(API_URL, {
        headers: {
          'Authorization': `Bearer ${token}` 
        }
      });

      if (response.data.success && response.data.data.exercise_detail) {
        const data = response.data.data.exercise_detail;
        setExercise(data);
        setFormData(data);
      } else {
        throw new Error("운동 상세 정보 조회 실패");
      }
      */

      // **[Mock 실행]**
      await new Promise((resolve) => setTimeout(resolve, 500));
      if (MOCK_DATA) {
        setExercise(MOCK_DATA);
        setFormData(MOCK_DATA);
      } else {
        throw new Error("Mock 데이터에서 운동을 찾을 수 없음");
      }
    } catch (err) {
      console.error("운동 상세 API 오류:", err);
      setExercise(null);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchExerciseDetail();
  }, [exerciseId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    // 저장 로직: PUT /api/admin/exercises/{exerciseId} (169p)
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;
    // 설계서 169p에 명시된 필드만 Payload에 포함
    const payload = {
      category: formData.category,
      description: formData.description,
      price_mileage: formData.price_mileage,
      // ai_model_id: formData.ai_model_id // 모델 변경은 다른 API나 로직이 필요할 수 있으므로, 현재는 제외
    };

    console.log("Saving exercise data (PUT /api/admin/exercises/):", payload);

    try {
      // **[API 연동 코드]**
      /*
        await axios.put(API_URL, payload, {
            headers: {
              'Authorization': `Bearer ${token}` 
            }
        });
        */

      // **[Mock 실행]**
      await new Promise((resolve) => setTimeout(resolve, 500));

      // 성공 시 상태 업데이트
      setExercise(formData);
      setIsEditing(false);
      console.log("운동 정보 수정 성공!");
    } catch (err) {
      console.error("운동 정보 수정 API 오류:", err);
      console.log("운동 정보 수정에 실패했습니다.");
    }
  };

  if (isLoading || !exercise)
    return (
      <ModalLayout
        onClose={onClose}
        title={isLoading ? "로딩 중..." : "오류"}
      />
    );

  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  return (
    <ModalLayout
      onClose={onClose}
      title={`운동 상세 관리 (ID: ${exercise.exercise_id})`}
    >
      <div className="space-y-6">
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
            options={["서서", "엎드린", "누운"]}
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 비용 (P)"
            value={
              isEditing
                ? formData.price_mileage
                : formData.price_mileage?.toLocaleString()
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
