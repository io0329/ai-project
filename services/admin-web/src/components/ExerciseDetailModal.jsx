import React, { useState, useEffect } from "react";
import axios from "axios";
// Corrected import paths using './' for files in the same directory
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
} from "./IconLibrary.jsx"; // Corrected import paths using './' for files in the same directory

/**
 * 4.2 운동 상세 정보 조회 및 수정 모달 (GET: 157p, PUT: 169p)
 * 수정 완료 시 onClose(true)를 호출하여 부모 컴포넌트에 알림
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
    // Ensure API endpoint is correct
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      // Check response structure based on API documentation (p.157)
      if (response.data.success && response.data.exercise_detail) {
        const data = response.data.exercise_detail;
        // Set default values for fields potentially missing in the API response
        const completeData = {
          ...data,
          ai_model_version: "v1.0.0", // Temporary value as per previous context
          status: "사용 중", // Temporary value as per previous context
          // Initialize sample_video_url to empty string if null/undefined
          sample_video_url: data.sample_video_url || "",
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

  // Fetch exercise details when exerciseId changes
  useEffect(() => {
    if (exerciseId) {
      fetchExerciseDetail();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [exerciseId]);

  // Handle changes in form inputs
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Handle saving the edited exercise details: PUT /api/admin/exercises/{exerciseId} (169p)
  const handleSave = async () => {
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/exercises/${exerciseId}`;

    // Define payload based on API documentation (p.169)
    const payload = {
      category: formData.category,
      description: formData.description,
      // Ensure price_mileage is a number, default to 0 if invalid
      price_mileage: Number(formData.price_mileage) || 0,
      // sample_video_url is not included in the PUT request payload according to p.169
      // ai_model_id is also not included for now as editing logic might be complex
    };

    console.log("Saving exercise data (PUT /api/admin/exercises/):", payload);

    try {
      // Make the PUT request
      const response = await axios.put(API_URL, payload, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      // Handle successful response
      if (response.data.success) {
        // Refetch details to show updated data
        await fetchExerciseDetail();
        setIsEditing(false); // Exit editing mode
        console.log("운동 정보 수정 성공!");
        onClose(true); // Notify parent component of successful save
      } else {
        // Handle backend error response
        throw new Error(response.data.message || "운동 정보 수정 실패");
      }
    } catch (err) {
      // Handle network or other errors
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

  // 로딩 중 표시
  if (isLoading)
    return (
      <ModalLayout onClose={() => onClose(false)} title="로딩 중...">
        {/* ⭐️ 기본 닫기는 false 전달 */}
        <div className="text-center py-10 text-indigo-600 font-medium">
          운동 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  // 에러 또는 데이터 없음 표시
  if (error || !exercise)
    return (
      <ModalLayout onClose={() => onClose(false)} title="오류 발생">
        {/* ⭐️ 기본 닫기는 false 전달 */}
        <div className="text-center py-10 text-red-600 font-medium">
          {error || "운동 정보를 찾을 수 없습니다."}
          <button
            onClick={() => onClose(false)} // ⭐️ 기본 닫기는 false 전달
            className="mt-4 px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition"
          >
            닫기
          </button>
        </div>
      </ModalLayout>
    );

  // 상태(Status) 스타일 반환 함수
  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    if (status === "대기") return "bg-yellow-100 text-yellow-800";
    return "bg-gray-100 text-gray-800";
  };

  // 분류(Category) 옵션
  const categoryOptions = ["서서", "앉아서", "누워서"]; // ⭐️ [FIX] API 명세(p.156) 및 오류 메시지 기준으로 "엎드린", "누운" -> "앉아서", "누워서"로 수정

  return (
    <ModalLayout
      onClose={() => onClose(false)} // ⭐️ 기본 닫기는 false 전달
      title={`운동 상세 관리 (ID: ${exercise.exercise_id})`}
    >
      <div className="space-y-6">
        {/* 에러 메시지 표시 */}
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        {/* 헤더: 운동명 및 상태 */}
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

        {/* 상세 정보 필드 */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 분류 (수정 가능) */}
          <DetailItem
            icon={FileTextIcon}
            label="분류 (Category)"
            value={formData.category}
            name="category"
            isEditing={isEditing}
            onChange={handleChange}
            isSelect={isEditing} // 수정 모드에서만 드롭다운
            options={categoryOptions}
          />
          {/* 마일리지 비용 (수정 가능) */}
          <DetailItem
            icon={ZapIcon}
            label="마일리지 비용 (P)"
            value={
              isEditing
                ? formData.price_mileage ?? 0 // nullish coalescing으로 0 처리
                : Number(formData.price_mileage ?? 0).toLocaleString()
            }
            name="price_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          {/* AI 모델 정보 (읽기 전용) */}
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
                value={exercise.ai_model_version} // 임시 필드
                readOnly={true}
              />
            </div>
          </div>

          {/* 운동 상세 설명 (수정 가능) */}
          <div className="md:col-span-2 space-y-1 mt-4">
            <label
              htmlFor="description"
              className="block text-sm font-medium text-gray-700 flex items-center"
            >
              <FileTextIcon className="w-4 h-4 mr-1 text-indigo-500" /> 운동
              상세 설명 (Description)
            </label>
            {isEditing ? (
              <textarea
                id="description"
                name="description"
                rows="4"
                value={formData.description}
                onChange={handleChange}
                className="w-full border border-gray-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white"
              />
            ) : (
              <p className="p-3 bg-gray-50 rounded-lg text-gray-700 whitespace-pre-wrap">
                {exercise.description || "설명 없음"}
              </p>
            )}
          </div>

          {/* 시연 영상 URL (읽기 전용 - PUT 명세에 없으므로) */}
          <DetailItem
            icon={VideoIcon}
            label="시연 영상 URL"
            value={formData.sample_video_url || "URL 없음"} // 빈 값 처리
            name="sample_video_url"
            isEditing={false} // 읽기 전용으로 설정
            readOnly={true}
            type="url"
          />
        </div>

        {/* 액션 버튼: 수정 모드 전환 / 저장 / 취소 */}
        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              {/* 취소 버튼 */}
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(exercise); // 원래 데이터로 복구
                  setError(null); // 에러 메시지 초기화
                  // onClose(false) 호출은 ModalLayout의 X 버튼과 동일하게 동작하므로 생략 가능
                }}
                className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              >
                <SlashIcon className="w-5 h-5 mr-1" /> 취소
              </button>
              {/* 저장 버튼 */}
              <button
                onClick={handleSave}
                className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
              >
                <SaveIcon className="w-5 h-5 mr-1" /> 수정 내용 저장
              </button>
            </>
          ) : (
            // 수정 모드 진입 버튼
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
