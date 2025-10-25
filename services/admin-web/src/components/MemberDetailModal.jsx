import React, { useState, useEffect } from "react";
import axios from "axios";
import { ModalLayout, DetailItem } from "./CommonUI.jsx";
import {
  UserIcon,
  MailIcon,
  ZapIcon,
  CalendarIcon,
  FilterIcon,
  EditIcon,
  SaveIcon,
  SlashIcon,
  CpuIcon,
} from "./IconLibrary.jsx";
import { MEMBER_LIST_MOCK } from "../data/mockData.js";

/**
 * 4.1 회원 상세 정보 조회 및 수정 모달 (GET: 155p, PUT: 168p)
 */
const MemberDetailModal = ({ memberId, onClose }) => {
  const [member, setMember] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // API 호출 함수: GET /api/admin/users/{userId} (155p)
  const fetchMemberDetail = async () => {
    setIsLoading(true);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    // Mock 데이터 응답 구조: 155p 명세 참고
    const MOCK_DATA = MEMBER_LIST_MOCK.find((m) => m.user_id === memberId);

    try {
      // **[API 연동 코드]**
      /*
      const response = await axios.get(API_URL, {
        headers: {
          'Authorization': `Bearer ${token}` 
        }
      });

      if (response.data.success && response.data.data.user_detail) {
        const data = response.data.data.user_detail;
        setMember(data);
        setFormData({ ...data, balance_mileage: data.balance_mileage });
      } else {
        throw new Error("회원 상세 정보 조회 실패");
      }
      */

      // **[Mock 실행]**
      await new Promise((resolve) => setTimeout(resolve, 500));
      if (MOCK_DATA) {
        setMember(MOCK_DATA);
        setFormData({
          ...MOCK_DATA,
          balance_mileage: MOCK_DATA.balance_mileage,
        });
      } else {
        throw new Error("Mock 데이터에서 회원을 찾을 수 없음");
      }
    } catch (err) {
      console.error("회원 상세 API 오류:", err);
      setMember(null);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchMemberDetail();
  }, [memberId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    // 저장 로직: PUT /api/admin/users/{userId} (168p)
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;
    // 설계서 168p에 명시된 필드만 Payload에 포함
    const payload = {
      nickname: formData.nickname,
      birth_date: formData.birth_date,
      sex: formData.sex,
      role: formData.role, // 역할(Role)은 PUT /api/admin/users/{userId}로 처리 가능 (168p)
      balance_mileage: formData.balance_mileage,
      // status(상태)는 role 변경으로 처리되거나, 별도의 API가 필요할 수 있으나, 현재는 role에 통합하여 처리 가정
    };

    console.log("Saving member data (PUT /api/admin/users/):", payload);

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
      setMember(formData);
      setIsEditing(false);
      console.log("회원 정보 수정 성공!");
    } catch (err) {
      console.error("회원 정보 수정 API 오류:", err);
      // 사용자에게 오류 메시지 표시
      console.log("회원 정보 수정에 실패했습니다.");
    }
  };

  if (isLoading || !member)
    return (
      <ModalLayout
        onClose={onClose}
        title={isLoading ? "로딩 중..." : "오류"}
      />
    );

  const getStatusStyle = (status) => {
    if (status === "정상") return "bg-green-100 text-green-800";
    if (status === "정지" || status === "영구정지")
      return "bg-red-100 text-red-800";
    return "bg-yellow-100 text-yellow-800";
  };

  // Sex: 0 (남자), 1 (여자) -> 표시용 변환
  const sexOptions = ["남자", "여자"];
  const currentSex =
    member.sex === 0 ? "남자" : member.sex === 1 ? "여자" : "미지정";
  const displaySex =
    formData.sex === 0 ? "남자" : formData.sex === 1 ? "여자" : "미지정";

  return (
    <ModalLayout
      onClose={onClose}
      title={`회원 상세 관리 (ID: ${member.user_id})`}
    >
      <div className="space-y-6">
        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800">
            {member.nickname} ({member.login_id})
          </h3>
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              member.status
            )}`}
          >
            {member.status}
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 닉네임, 이메일, 마일리지 */}
          <DetailItem
            icon={UserIcon}
            label="닉네임"
            value={formData.nickname}
            name="nickname"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={MailIcon}
            label="이메일"
            value={member.email || "N/A"}
            readOnly={true}
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 잔액 (P)"
            value={
              isEditing
                ? formData.balance_mileage
                : formData.balance_mileage?.toLocaleString()
            }
            name="balance_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          {/* 추가된 상세 필드: 생년월일, 성별 (birth_date, sex) */}
          <DetailItem
            icon={CalendarIcon}
            label="생년월일"
            value={formData.birth_date}
            name="birth_date"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={UserIcon}
            label="성별"
            value={isEditing ? displaySex : currentSex}
            name="sex"
            isEditing={isEditing}
            onChange={(e) => {
              const selectedSex = e.target.value === "남자" ? 0 : 1;
              handleChange({ target: { name: "sex", value: selectedSex } });
            }}
            isSelect={isEditing}
            options={sexOptions}
            readOnly={!isEditing}
          />

          {/* 가입일, 수정일 (readOnly) */}
          <DetailItem
            icon={CalendarIcon}
            label="가입일"
            value={member.created_at?.split(" ")[0]}
            readOnly={true}
          />
          <DetailItem
            icon={CalendarIcon}
            label="수정일"
            value={member.updated_at?.split(" ")[0]}
            readOnly={true}
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <UserIcon className="w-5 h-5 mr-2" /> 계정 상태 및 역할 관리
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <DetailItem
                icon={FilterIcon}
                label="상태 (Status)"
                value={formData.status}
                name="status"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={["정상", "휴면", "정지", "영구정지"]}
              />
              <DetailItem
                icon={FilterIcon}
                label="역할 (Role)"
                value={formData.role}
                name="role"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={["일반", "트레이너", "관리자", "영구정지"]}
              />
            </div>
          </div>
        </div>

        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(member);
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

export default MemberDetailModal;
