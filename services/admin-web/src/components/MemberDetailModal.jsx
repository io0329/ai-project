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
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${memberId}`;

    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("회원 상세 응답:", response.data);

      const success = response.data?.success ?? true; // success 없으면 true로 간주(선택)
      const userDetail =
        response.data?.user_detail ??
        response.data?.data?.user_detail ??
        response.data?.data; // 백엔드 래핑 대응

      if (success && userDetail) {
        const data = userDetail;
        setMember(data);
        setFormData({
          ...data,
          // DB에서 숫자가 아닌 문자열로 올 수 있어도, 숫자로 처리 가능하도록 설정
          balance_mileage:
            data.balance_mileage !== undefined
              ? Number(data.balance_mileage)
              : 0,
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

    // 설계서 168p 기준, 전송할 필드만 정의 (닉네임, 마일리지, 역할에 해당하는 role)
    const payload = {
      nickname: formData.nickname,
      balance_mileage: Number(formData.balance_mileage ?? 0),
      // Role과 Status는 DB/API 설계에 따라 nickname, balance_mileage와 함께 PUT 요청으로 처리
      // API 설계서 168p: PUT /api/admin/users/{userId}에 role 필드 수정 가능 명시되어 있음
      ...(formData.role && { role: formData.role }),
      // status는 설계서 168p의 PUT DTO에 없으므로 전송하지 않거나,
      // 백엔드에서 role 변경으로 status가 연동되도록 가정하고 role만 전송 (현재는 유지)
      ...(formData.status && { status: formData.status }),
    };

    // 불필요한 필드 (birth_date, sex 등)는 payload에서 제외했습니다.

    console.log("Saving member data (PUT):", payload);

    try {
      const response = await axios.put(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data?.success) {
        await fetchMemberDetail(); // 최신 정보 재조회
        setIsEditing(false);
        onClose(true); // ⭐️ [수정] 저장 성공 시 true 전달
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
      <ModalLayout onClose={() => onClose(false)} title="로딩 중...">
        {/* ⭐️ [수정] */}
        <div className="text-center py-10 text-indigo-600 font-medium">
          회원 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  if (error || !member)
    return (
      <ModalLayout onClose={() => onClose(false)} title="오류 발생">
        {/* ⭐️ [수정] */}
        <div className="text-center py-10 text-red-600 font-medium">
          {error || "회원 정보를 찾을 수 없습니다."}
          <button
            onClick={() => onClose(false)} // ⭐️ [수정]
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

  // displaySex는 데이터가 없거나 0/1이 아닐 때 "미지정"을 표시합니다.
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
      onClose={() => onClose(false)} // ⭐️ [수정] 기본 닫기(X)는 false 전달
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
          {/* 1. 닉네임: 수정 가능 (요청 사항) */}
          <DetailItem
            icon={UserIcon}
            label="닉네임"
            value={formData.nickname}
            name="nickname"
            isEditing={isEditing}
            onChange={handleChange}
          />
          {/* 2. 이메일: 읽기 전용 (요청 사항) */}
          <DetailItem
            icon={MailIcon}
            label="이메일"
            value={member.email ?? "N/A"}
            readOnly
            isEditing={false} // 명시적으로 수정 불가
          />
          {/* 3. 마일리지 잔액: 수정 가능 (요청 사항) */}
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
          {/* 4. 생년월일: 읽기 전용 (요청 사항) */}
          <DetailItem
            icon={CalendarIcon}
            label="생년월일"
            value={formData.birth_date ?? ""}
            name="birth_date"
            readOnly
            isEditing={false} // 명시적으로 수정 불가
          />
          {/* 5. 성별: 읽기 전용 (요청 사항) */}
          <DetailItem
            icon={UserIcon}
            label="성별"
            value={displaySex}
            name="sex"
            readOnly
            isEditing={false} // 명시적으로 수정 불가
          />
          {/* 6. 가입일: 읽기 전용 */}
          <DetailItem
            icon={CalendarIcon}
            label="가입일"
            value={member.created_at?.split(/[ T]/)[0] ?? ""}
            readOnly
            isEditing={false} // 명시적으로 수정 불가
          />
          {/* 7. 수정일: 읽기 전용 */}
          <DetailItem
            icon={CalendarIcon}
            label="수정일"
            value={member.updated_at?.split(/[ T]/)[0] ?? ""}
            readOnly
            isEditing={false} // 명시적으로 수정 불가
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <UserIcon className="w-5 h-5 mr-2" /> 계정 상태 및 역할 관리
            </h4>
            <div className="grid grid-cols-2 gap-4">
              {/* 8. 상태 (Status): 읽기 전용 (요청 사항) */}
              <DetailItem
                icon={FilterIcon}
                label="상태 (Status)"
                value={formData.status ?? "정상"}
                name="status"
                readOnly
                isEditing={false} // 명시적으로 수정 불가
              />
              {/* 9. 역할 (Role): 수정 가능 (요청 사항) */}
              <DetailItem
                icon={FilterIcon}
                label="역할 (Role)"
                value={formData.role ?? "일반"}
                name="role"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={isEditing} // 수정 모드에서만 드롭다운 표시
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
                  onClose(false); // ⭐️ [수정] 취소 시 false 전달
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
