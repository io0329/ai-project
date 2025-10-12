import React, { useState, useEffect } from "react";
import {
  X,
  User,
  Mail,
  Zap,
  Calendar,
  Ban,
  Edit,
  Save,
  Slash,
} from "lucide-react";

// Mock Data (실제로는 API를 통해 가져와야 합니다.)
const mockMemberData = {
  1001: {
    id: 1001,
    loginId: "user_fit_001",
    nickname: "운동매니아1",
    email: "user01@g.com",
    role: "일반",
    status: "정상",
    mileage: 12500,
    lastActive: "2025-10-10",
    joinDate: "2024-05-20",
    birthDate: "1995-08-04",
  },
  // 다른 ID에 대한 데이터는 생략
};

/**
 * 회원 상세 정보 조회 및 수정 모달 (설계서 80페이지)
 * @param {number} memberId - 조회할 회원의 ID
 * @param {function} onClose - 모달을 닫는 함수
 */
const MemberDetailModal = ({ memberId, onClose }) => {
  const [member, setMember] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // 데이터 로딩 시뮬레이션
  useEffect(() => {
    setIsLoading(true);
    // 실제 API 호출 로직 대신 Mock 데이터 사용
    const data = mockMemberData[memberId];
    if (data) {
      setMember(data);
      setFormData(data);
    }
    setTimeout(() => setIsLoading(false), 500); // 로딩 애니메이션 시간
  }, [memberId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = () => {
    // 실제: PUT /api/admin/users/{userId} 호출 로직
    console.log("Saving member data:", formData);

    // 저장 성공 시뮬레이션
    setMember(formData);
    setIsEditing(false);
    // 모달 닫기 (또는 성공 메시지 표시)
    // onClose();
  };

  const getStatusStyle = (status) => {
    if (status === "정상") return "bg-green-100 text-green-800";
    if (status === "정지" || status === "영구정지")
      return "bg-red-100 text-red-800";
    return "bg-yellow-100 text-yellow-800";
  };

  if (isLoading) {
    return (
      <ModalLayout onClose={onClose} title="회원 상세 정보 조회">
        <div className="flex justify-center items-center h-40">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600"></div>
          <span className="ml-3 text-gray-600">데이터 로딩 중...</span>
        </div>
      </ModalLayout>
    );
  }

  if (!member) {
    return (
      <ModalLayout onClose={onClose} title="오류">
        <div className="text-center p-4 text-red-500">
          회원 정보를 찾을 수 없습니다. (ID: {memberId})
        </div>
      </ModalLayout>
    );
  }

  return (
    <ModalLayout onClose={onClose} title={`회원 상세 관리 (ID: ${member.id})`}>
      <div className="space-y-6">
        {/* 헤더 및 상태 */}
        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800">
            {member.nickname} ({member.loginId})
          </h3>
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              member.status
            )}`}
          >
            {member.status}
          </span>
        </div>

        {/* 상세 정보 섹션 */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 좌측 정보 */}
          <DetailItem
            icon={User}
            label="닉네임"
            value={member.nickname}
            name="nickname"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={Mail}
            label="이메일"
            value={member.email}
            name="email"
            isEditing={isEditing}
            onChange={handleChange}
            type="email"
            readOnly={true} // 이메일은 수정 불가로 가정
          />
          <DetailItem
            icon={Zap}
            label="마일리지 잔액 (P)"
            value={member.mileage.toLocaleString()}
            name="mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />
          <DetailItem
            icon={Calendar}
            label="가입일"
            value={member.joinDate}
            readOnly={true}
          />
          <DetailItem
            icon={Calendar}
            label="최근 활동일"
            value={member.lastActive}
            readOnly={true}
          />

          {/* 우측 관리 항목 */}
          <div className="space-y-4 md:col-span-2 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <Ban className="w-5 h-5 mr-2" />
              계정 상태 및 역할 관리
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1">
                <label className="block text-xs font-medium text-gray-500">
                  상태 (Status)
                </label>
                <select
                  name="status"
                  value={formData.status}
                  onChange={handleChange}
                  disabled={!isEditing}
                  className={`w-full border rounded-lg p-2 text-sm transition ${
                    isEditing ? "bg-white" : "bg-gray-50 text-gray-600"
                  }`}
                >
                  <option>정상</option>
                  <option>휴면</option>
                  <option>정지</option>
                  <option>영구정지</option>
                </select>
              </div>
              <div className="space-y-1">
                <label className="block text-xs font-medium text-gray-500">
                  역할 (Role)
                </label>
                <select
                  name="role"
                  value={formData.role}
                  onChange={handleChange}
                  disabled={!isEditing}
                  className={`w-full border rounded-lg p-2 text-sm transition ${
                    isEditing ? "bg-white" : "bg-gray-50 text-gray-600"
                  }`}
                >
                  <option>일반</option>
                  <option>트레이너</option>
                  <option>관리자</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        {/* 푸터 버튼 */}
        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(member); // 수정 취소 시 기존 데이터로 복원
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

export default MemberDetailModal;

// ================== Sub Components ==================

const ModalLayout = ({ children, onClose, title }) => (
  <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex justify-center items-start pt-10 sm:items-center sm:pt-0">
    <div
      className="bg-white rounded-xl shadow-2xl m-4 max-w-4xl w-full transform transition-all duration-300 ease-out"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      onClick={(e) => e.stopPropagation()} // 모달 내부 클릭 시 닫히지 않게 방지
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
    <span className="text-xs font-medium text-gray-500 w-24">{label}</span>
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
