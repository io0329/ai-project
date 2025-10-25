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
} from "./IconLibrary.jsx";

const MemberDetailModal = ({ memberId, onClose }) => {
  const [member, setMember] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  // GET 회원 상세 정보
  const fetchMemberDetail = async () => {
    console.log(memberId);
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("회원 상세 응답:", response.data);

      if (response.data?.success && response.data?.user_detail) {
        const data = response.data.user_detail;
        setMember(data);
        setFormData({
          ...data,
          balance_mileage: data.balance_mileage ?? 0,
          sex: data.sex ?? null,
          role: data.role ?? "일반",
          status: data.status ?? "정상",
        });
      } else {
        throw new Error(response.data?.message || "회원 상세 정보 조회 실패");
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
    if (memberId) fetchMemberDetail();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [memberId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    const payload = {
      nickname: formData.nickname,
      birth_date: formData.birth_date,
      sex: formData.sex,
      balance_mileage: Number(formData.balance_mileage ?? 0),
      ...(formData.role && { role: formData.role }),
      ...(formData.status && { status: formData.status }),
    };

    console.log("Saving member data (PUT):", payload);

    try {
      const response = await axios.put(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data?.success) {
        await fetchMemberDetail(); // 최신 정보 재조회
        setIsEditing(false);
      } else {
        throw new Error(response.data?.message || "회원 정보 수정 실패");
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

  const sexOptions = ["남자", "여자"];
  const statusOptions = ["정상", "휴면", "정지", "영구정지"];
  const roleOptions = ["일반", "트레이너", "관리자", "영구정지"];

  const displaySex =
    formData.sex === 0 ? "남자" : formData.sex === 1 ? "여자" : "미지정";

  const getStatusStyle = (status) => {
    if (status === "정상") return "bg-green-100 text-green-800";
    if (status === "정지" || status === "영구정지")
      return "bg-red-100 text-red-800";
    return "bg-yellow-100 text-yellow-800";
  };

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
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              member.status ?? "정상"
            )}`}
          >
            {member.status ?? "정상"}
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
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
            value={member.email ?? "N/A"}
            readOnly
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 잔액 (P)"
            value={
              isEditing
                ? formData.balance_mileage ?? 0
                : Number(formData.balance_mileage ?? 0).toLocaleString()
            }
            name="balance_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />
          <DetailItem
            icon={CalendarIcon}
            label="생년월일"
            value={formData.birth_date ?? ""}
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
            isSelect={isEditing}
            options={sexOptions}
            onChange={(e) => {
              const value = e.target.value;
              const selectedSex =
                value === "남자" ? 0 : value === "여자" ? 1 : null;
              handleChange({ target: { name: "sex", value: selectedSex } });
            }}
            readOnly={!isEditing}
          />
          <DetailItem
            icon={CalendarIcon}
            label="가입일"
            value={member.created_at?.split(/[ T]/)[0] ?? ""}
            readOnly
          />
          <DetailItem
            icon={CalendarIcon}
            label="수정일"
            value={member.updated_at?.split(/[ T]/)[0] ?? ""}
            readOnly
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <UserIcon className="w-5 h-5 mr-2" /> 계정 상태 및 역할 관리
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <DetailItem
                icon={FilterIcon}
                label="상태 (Status)"
                value={formData.status ?? "정상"}
                name="status"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={statusOptions}
              />
              <DetailItem
                icon={FilterIcon}
                label="역할 (Role)"
                value={formData.role ?? "일반"}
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
