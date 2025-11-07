import React, { useState } from "react";
import axios from "axios";
import { ModalLayout } from "./CommonUI.jsx";
import {
  DumbbellIcon,
  FileTextIcon,
  ZapIcon,
  CpuIcon,
  VideoIcon,
  SaveIcon,
  SlashIcon,
} from "./IconLibrary.jsx";

/**
 * 신규 운동 추가 모달 (POST /api/admin/exercises)
 */
const CreateExerciseModal = ({ onClose }) => {
  const [formData, setFormData] = useState({
    name: "",
    category: "서서",
    description: "",
    price_mileage: 500,
    ai_model_id: 1,
    sample_video_url: "",
  });

  const [error, setError] = useState(null);
  const [isSaving, setIsSaving] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]:
        name === "price_mileage" || name === "ai_model_id"
          ? Number(value)
          : value,
    }));
  };

  const validateForm = () => {
    if (!formData.name.trim()) {
      setError("운동 이름을 입력해주세요.");
      return false;
    }
    if (!formData.description.trim()) {
      setError("운동 설명을 입력해주세요.");
      return false;
    }
    if (formData.price_mileage < 0) {
      setError("마일리지는 0 이상이어야 합니다.");
      return false;
    }
    if (!formData.ai_model_id) {
      setError("AI 모델 ID를 입력해주세요.");
      return false;
    }
    return true;
  };

  const handleSave = async () => {
    setError(null);

    if (!validateForm()) {
      return;
    }

    setIsSaving(true);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/exercises";

    const payload = {
      name: formData.name,
      category: formData.category,
      description: formData.description,
      price_mileage: formData.price_mileage,
      ai_model_id: formData.ai_model_id,
      sample_video_url: formData.sample_video_url || undefined,
    };

    console.log("신규 운동 추가 요청:", payload);

    try {
      const response = await axios.post(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("신규 운동 추가 응답:", response.data);

      if (response.data.success) {
        alert(
          `운동이 생성되었습니다!\n운동명: ${response.data.data.new_exercise_info.name} (ID: ${response.data.data.new_exercise_info.id})`
        );
        onClose(true); // 저장 성공
      } else {
        throw new Error(response.data.message || "운동 추가 실패");
      }
    } catch (err) {
      console.error("운동 추가 API 오류:", err.response?.data || err.message);
      setError(
        err.response?.data?.message ||
          "운동 추가에 실패했습니다: " + err.message
      );
    } finally {
      setIsSaving(false);
    }
  };

  const categoryOptions = ["서서", "앉아서", "누워서"];

  return (
    <ModalLayout onClose={() => onClose(false)} title="신규 운동 추가">
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 운동 이름 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <DumbbellIcon className="w-4 h-4 mr-1 text-indigo-500" /> 운동
              이름 *
            </label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              placeholder="예: 스쿼트"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 분류 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <FileTextIcon className="w-4 h-4 mr-1 text-indigo-500" /> 분류 *
            </label>
            <select
              name="category"
              value={formData.category}
              onChange={handleChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              {categoryOptions.map((opt) => (
                <option key={opt} value={opt}>
                  {opt}
                </option>
              ))}
            </select>
          </div>

          {/* 마일리지 비용 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <ZapIcon className="w-4 h-4 mr-1 text-indigo-500" /> 마일리지 비용
              (P) *
            </label>
            <input
              type="number"
              name="price_mileage"
              value={formData.price_mileage}
              onChange={handleChange}
              min="0"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* AI 모델 ID */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <CpuIcon className="w-4 h-4 mr-1 text-indigo-500" /> AI 모델 ID *
            </label>
            <input
              type="number"
              name="ai_model_id"
              value={formData.ai_model_id}
              onChange={handleChange}
              min="1"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 시연 영상 URL */}
          <div className="md:col-span-2 space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <VideoIcon className="w-4 h-4 mr-1 text-indigo-500" /> 시연 영상
              URL (선택)
            </label>
            <input
              type="url"
              name="sample_video_url"
              value={formData.sample_video_url}
              onChange={handleChange}
              placeholder="https://example.com/video.mp4 (비어있으면 기본값 사용)"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          {/* 운동 상세 설명 */}
          <div className="md:col-span-2 space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <FileTextIcon className="w-4 h-4 mr-1 text-indigo-500" /> 운동
              상세 설명 *
            </label>
            <textarea
              name="description"
              value={formData.description}
              onChange={handleChange}
              rows="4"
              placeholder="운동에 대한 상세한 설명을 입력하세요..."
              className="w-full border border-gray-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>
        </div>

        {/* 안내 메시지 */}
        <div className="text-xs text-gray-500 bg-blue-50 p-3 rounded-lg border border-blue-200">
          <strong>안내:</strong> AI 모델 ID는 기존에 등록된 모델의 ID를 입력해야
          합니다. 시연 영상 URL을 입력하지 않으면 기본값이 설정됩니다.
        </div>

        {/* 액션 버튼 */}
        <div className="flex justify-end space-x-3 pt-6 border-t">
          <button
            onClick={() => onClose(false)}
            className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
            disabled={isSaving}
          >
            <SlashIcon className="w-5 h-5 mr-1" /> 취소
          </button>
          <button
            onClick={handleSave}
            disabled={isSaving}
            className="flex items-center px-4 py-2 bg-green-600 text-white font-medium rounded-lg shadow-md hover:bg-green-700 transition disabled:bg-green-400"
          >
            <SaveIcon className="w-5 h-5 mr-1" />
            {isSaving ? "생성 중..." : "운동 생성"}
          </button>
        </div>
      </div>
    </ModalLayout>
  );
};

export default CreateExerciseModal;
