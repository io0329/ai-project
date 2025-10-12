import React, { useState, useEffect } from "react";
import {
  X,
  Dumbbell,
  Zap,
  Cpu,
  Video,
  Edit,
  Save,
  Slash,
  FileText,
} from "lucide-react";

// Mock Data (실제로는 API를 통해 가져와야 합니다.)
const mockExerciseData = {
  1: {
    id: 1,
    name: "스쿼트",
    category: "서서",
    price: 0,
    model: "Squat v1.2",
    modelId: 10,
    status: "사용 중",
    description:
      "대표적인 하체 운동으로 허벅지, 엉덩이 근육 강화 및 전신 근력 향상에 매우 효과적입니다.",
    sampleVideoUrl: "https://youtube.com/squat_guide",
  },
  3: {
    id: 3,
    name: "크로스 런지",
    category: "서서",
    price: 1000,
    model: "Lunge v1.1",
    modelId: 12,
    status: "사용 중",
    description:
      "다리를 교차하며 진행하는 런지 변형 운동으로, 엉덩이 바깥쪽 근육과 균형 감각 발달에 도움을 줍니다.",
    sampleVideoUrl: "https://youtube.com/cross_lunge",
  },
  // 다른 ID에 대한 데이터는 생략
};

/**
 * 운동 상세 정보 조회 및 수정 모달 (설계서 82페이지)
 * @param {number} exerciseId - 조회할 운동의 ID
 * @param {function} onClose - 모달을 닫는 함수
 */
const ExerciseDetailModal = ({ exerciseId, onClose }) => {
  const [exercise, setExercise] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // 데이터 로딩 시뮬레이션
  useEffect(() => {
    setIsLoading(true);
    // 실제 API 호출 로직 대신 Mock 데이터 사용
    const data = mockExerciseData[exerciseId];
    if (data) {
      setExercise(data);
      setFormData(data);
    }
    setTimeout(() => setIsLoading(false), 500); // 로딩 애니메이션 시간
  }, [exerciseId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = () => {
    // 실제: PUT /api/admin/exercises/{exerciseId} 호출 로직
    console.log("Saving exercise data:", formData);

    // 저장 성공 시뮬레이션
    setExercise(formData);
    setIsEditing(false);
    // onClose();
  };

  if (isLoading) {
    return (
      <ModalLayout onClose={onClose} title="운동 상세 정보 조회">
        <div className="flex justify-center items-center h-40">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600"></div>
          <span className="ml-3 text-gray-600">데이터 로딩 중...</span>
        </div>
      </ModalLayout>
    );
  }

  if (!exercise) {
    return (
      <ModalLayout onClose={onClose} title="오류">
        <div className="text-center p-4 text-red-500">
          운동 정보를 찾을 수 없습니다. (ID: {exerciseId})
        </div>
      </ModalLayout>
    );
  }

  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  return (
    <ModalLayout
      onClose={onClose}
      title={`운동 상세 관리 (ID: ${exercise.id})`}
    >
      <div className="space-y-6">
        {/* 헤더 및 상태 */}
        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800 flex items-center">
            <Dumbbell className="w-7 h-7 mr-3 text-indigo-600" />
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

        {/* 상세 정보 섹션 */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 기본 정보 */}
          <DetailItem
            icon={FileText}
            label="분류"
            value={exercise.category}
            name="category"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={Zap}
            label="마일리지 비용 (P)"
            value={formData.price.toLocaleString()}
            name="price"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          {/* AI 모델 정보 */}
          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <Cpu className="w-5 h-5 mr-2" />
              AI 모델 정보
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1">
                <label className="block text-xs font-medium text-gray-500">
                  적용 모델 버전
                </label>
                <select
                  name="model"
                  value={formData.model}
                  onChange={handleChange}
                  disabled={!isEditing}
                  className={`w-full border rounded-lg p-2 text-sm transition ${
                    isEditing ? "bg-white" : "bg-gray-50 text-gray-600"
                  }`}
                >
                  <option>Squat v1.2</option>
                  <option>Squat v1.1 (롤백)</option>
                  <option>Lunge v1.1</option>
                  <option>Lunge v1.0 (롤백)</option>
                </select>
              </div>
              <DetailItem
                icon={Cpu}
                label="모델 ID"
                value={exercise.modelId}
                readOnly={true}
              />
            </div>
          </div>

          {/* 운동 설명 (Description) */}
          <div className="md:col-span-2 space-y-1 mt-4">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <FileText className="w-4 h-4 mr-1 text-indigo-500" /> 운동 상세
              설명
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

          {/* 시연 영상 URL */}
          <DetailItem
            icon={Video}
            label="시연 영상 URL"
            value={formData.sampleVideoUrl}
            name="sampleVideoUrl"
            isEditing={isEditing}
            onChange={handleChange}
            type="url"
          />
        </div>

        {/* 푸터 버튼 */}
        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(exercise); // 수정 취소 시 기존 데이터로 복원
                }}
                className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              >
                <Slash className="w-5 h-5 mr-1" />
                취소
              </button>
              <button
                onClick={handleSave}
                className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
              >
                <Save className="w-5 h-5 mr-1" />
                수정 내용 저장
              </button>
            </>
          ) : (
            <button
              onClick={() => setIsEditing(true)}
              className="flex items-center px-4 py-2 bg-green-500 text-white font-medium rounded-lg shadow-md hover:bg-green-600 transition"
            >
              <Edit className="w-5 h-5 mr-1" />
              수정 모드
            </button>
          )}
        </div>
      </div>
    </ModalLayout>
  );
};

export default ExerciseDetailModal;

// ModalLayout 및 DetailItem 컴포넌트는 MemberDetailModal.jsx와 동일하다고 가정합니다.
const ModalLayout = ({ children, onClose, title }) => (
  <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex justify-center items-start pt-10 sm:items-center sm:pt-0">
    <div
      className="bg-white rounded-xl shadow-2xl m-4 max-w-4xl w-full transform transition-all duration-300 ease-out"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="p-6 sm:p-8">
        <div className="flex justify-between items-center pb-4 border-b">
          <h2
            id="modal-title"
            className="text-xl font-extrabold text-indigo-700"
          >
            {title}
          </h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 transition p-1 rounded-full hover:bg-gray-100"
          >
            <X className="w-6 h-6" />
          </button>
        </div>
        <div className="mt-6">{children}</div>
      </div>
    </div>
  </div>
);

const DetailItem = ({
  icon: Icon,
  label,
  value,
  name,
  isEditing,
  onChange,
  type = "text",
  readOnly = false,
}) => (
  <div className="flex items-center space-x-4 p-2 bg-gray-50 rounded-lg">
    <Icon className="w-5 h-5 text-indigo-500 flex-shrink-0" />
    <span className="text-xs font-medium text-gray-500 w-32">{label}</span>
    {isEditing && !readOnly ? (
      <input
        type={type}
        name={name}
        value={value}
        onChange={onChange}
        className="w-full border border-gray-300 rounded-lg p-1.5 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white"
      />
    ) : (
      <span className="font-semibold text-gray-800 flex-1 truncate">
        {value || "정보 없음"}
      </span>
    )}
  </div>
);
