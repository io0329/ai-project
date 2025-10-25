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
// import { MEMBER_LIST_MOCK from "../data/mockData.js"; // Mock data removed

/**
 * 4.1 회원 상세 정보 조회 및 수정 모달 (GET: 155p, PUT: 168p)
 */
const MemberDetailModal = ({ memberId, onClose }) => {
  const [member, setMember] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  // API 호출 함수: GET /api/admin/users/{userId} (155p)
  const fetchMemberDetail = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    try {
      // **[API 연동 활성화]**
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success && response.data.user_detail) {
        const data = response.data.user_detail; // 설계서 155p, 최상위 키 user_detail
        setMember(data);
        setFormData({
          ...data,
          // 마일리지 값은 숫자로 변환될 수 있도록 처리
          balance_mileage:
            data.balance_mileage !== undefined ? data.balance_mileage : 0,
        });
      } else {
        throw new Error(response.data.message || "회원 상세 정보 조회 실패");
      }
    } catch (err) {
      console.error("회원 상세 API 오류:", err.response?.data || err.message);
      setError("회원 상세 정보를 불러오는 데 실패했습니다.");
      setMember(null);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (memberId) {
      fetchMemberDetail();
    }
  }, [memberId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    setError(null);
    // 저장 로직: PUT /api/admin/users/{userId} (168p)
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    // 설계서 168p에 명시된 필드만 Payload에 포함
    const payload = {
      nickname: formData.nickname,
      birth_date: formData.birth_date,
      sex: formData.sex,
      // role이 필수적으로 변경되는 필드는 아니지만, 관리자 기능이므로 포함 (설계서 168p에 명시된 필드 아님)
      role: formData.role,
      balance_mileage: Number(formData.balance_mileage), // 숫자형으로 변환
    };

    console.log("Saving member data (PUT /api/admin/users/):", payload);

    try {
      // **[API 연동 활성화]**
      const response = await axios.put(API_URL, payload, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        // 성공 시 상태 업데이트 및 재조회
        // setMember(formData); // API 응답으로 상태를 업데이트하는 것이 가장 정확하지만, 설계서에 updated_user_info가 data에 포함되어 있지 않아, 여기서는 임시적으로 formData로 업데이트합니다.
        await fetchMemberDetail(); // 재조회하여 최신 상태 반영
        setIsEditing(false);
        console.log("회원 정보 수정 성공!");
      } else {
        throw new Error(response.data.message || "회원 정보 수정 실패");
      }
    } catch (err) {
      console.error(
        "회원 정보 수정 API 오류:",
        err.response?.data || err.message
      );
      setError(
        "회원 정보 수정에 실패했습니다: " +
          (err.response?.data?.message || err.message)
      );
    }
  };

  if (isLoading)
    return (
      <ModalLayout onClose={onClose} title="로딩 중...">
        <div className="text-center py-10 text-indigo-600 font-medium">
          회원 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  if (error || !member)
    return (
      <ModalLayout onClose={onClose} title="오류 발생">
        <div className="text-center py-10 text-red-600 font-medium">
          {error || "회원 정보를 찾을 수 없습니다."}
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
    if (status === "정상") return "bg-green-100 text-green-800";
    if (status === "정지" || status === "영구정지")
      return "bg-red-100 text-red-800";
    return "bg-yellow-100 text-yellow-800";
  };

  // Sex: 0 (남자), 1 (여자) -> 표시용 변환
  const sexOptions = ["남자", "여자"];
  // 설계서 155p에 sex: 0(남자), 1(여자) 명시. status는 DTO에 없음. role은 DTO에 없음.
  // 기존 코드에 맞춰서 status와 role은 임시로 표시용으로 둡니다.
  const currentSex =
    member.sex === 0 ? "남자" : member.sex === 1 ? "여자" : "미지정";
  const displaySex =
    formData.sex === 0 ? "남자" : formData.sex === 1 ? "여자" : "미지정";

  // 상태와 역할 옵션은 백엔드 DTO에 명시되지 않았으므로 임시로 하드코딩된 상태로 유지
  const statusOptions = ["정상", "휴면", "정지", "영구정지"];
  const roleOptions = ["일반", "트레이너", "관리자", "영구정지"];

  return (
    <ModalLayout
      onClose={onClose}
      title={`회원 상세 관리 (ID: ${member.user_id})`}
    >
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800">
            {member.nickname} ({member.login_id})
          </h3>
          {/* status 필드는 DTO(p.155)에 없지만, 기존 UI를 유지하기 위해 임시로 member 객체의 status 필드 사용 가정 */}
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              member.status || "정상"
            )}`}
          >
            {member.status || "정상"}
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
                : Number(formData.balance_mileage || 0)?.toLocaleString()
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
            value={displaySex}
            name="sex"
            isEditing={isEditing}
            onChange={(e) => {
              // '남자' -> 0, '여자' -> 1 로 변환하여 저장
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
              {/* status 필드는 DTO(p.155)에 없지만, 기존 UI를 유지하기 위해 임시로 formData 객체의 status 필드 사용 가정 */}
              <DetailItem
                icon={FilterIcon}
                label="상태 (Status)"
                value={formData.status || "정상"}
                name="status"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={statusOptions}
              />
              {/* role 필드는 DTO(p.155)에 없지만, 기존 UI를 유지하기 위해 임시로 formData 객체의 role 필드 사용 가정 */}
              <DetailItem
                icon={FilterIcon}
                label="역할 (Role)"
                value={formData.role || "일반"}
                name="role"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={roleOptions}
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

export default MemberDetailModal;
