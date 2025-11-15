import React, { useState } from "react";
import axios from "axios";
import { ModalLayout, DetailItem } from "./CommonUI.jsx";
import {
  UserIcon,
  MailIcon,
  CalendarIcon,
  LockIcon,
  SaveIcon,
  SlashIcon,
} from "./IconLibrary.jsx";

/**
 * 신규 사용자 추가 모달 (POST /api/admin/users)
 */
const CreateUserModal = ({ onClose }) => {
  const [formData, setFormData] = useState({
    login_id: "",
    password: "",
    nickname: "",
    email: "",
    birth_date: "",
    sex: 0,
  });

  const [error, setError] = useState(null);
  const [isSaving, setIsSaving] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === "sex" ? Number(value) : value,
    }));
  };

  const validateForm = () => {
    if (!formData.login_id.trim()) {
      setError("로그인 ID를 입력해주세요.");
      return false;
    }
    if (!formData.password.trim()) {
      setError("비밀번호를 입력해주세요.");
      return false;
    }
    if (!formData.nickname.trim()) {
      setError("닉네임을 입력해주세요.");
      return false;
    }
    if (!formData.email.trim()) {
      setError("이메일을 입력해주세요.");
      return false;
    }
    if (!formData.birth_date) {
      setError("생년월일을 입력해주세요.");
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
    const API_URL = "http://localhost:8080/api/admin/users";

    const payload = {
      login_id: formData.login_id,
      password: formData.password,
      nickname: formData.nickname,
      email: formData.email,
      birth_date: formData.birth_date,
      sex: formData.sex,
    };

    console.log("신규 사용자 추가 요청:", payload);

    try {
      const response = await axios.post(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("신규 사용자 추가 응답:", response.data);

      if (response.data.success) {
        alert(
          `사용자 계정이 생성되었습니다!\n로그인 ID: ${response.data.data.login_id}`
        );
        onClose(true); // 저장 성공
      } else {
        throw new Error(response.data.message || "사용자 추가 실패");
      }
    } catch (err) {
      console.error("사용자 추가 API 오류:", err.response?.data || err.message);
      setError(
        err.response?.data?.message ||
          "사용자 추가에 실패했습니다: " + err.message
      );
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <ModalLayout onClose={() => onClose(false)} title="신규 사용자 추가">
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 로그인 ID */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1 text-indigo-500" /> 로그인 ID *
            </label>
            <input
              type="text"
              name="login_id"
              value={formData.login_id}
              onChange={handleChange}
              placeholder="예: user123"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 비밀번호 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <LockIcon className="w-4 h-4 mr-1 text-indigo-500" /> 비밀번호 *
            </label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              placeholder="비밀번호 입력"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 닉네임 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1 text-indigo-500" /> 닉네임 *
            </label>
            <input
              type="text"
              name="nickname"
              value={formData.nickname}
              onChange={handleChange}
              placeholder="예: 홍길동"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 이메일 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <MailIcon className="w-4 h-4 mr-1 text-indigo-500" /> 이메일 *
            </label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="example@email.com"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 생년월일 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1 text-indigo-500" /> 생년월일
              *
            </label>
            <input
              type="date"
              name="birth_date"
              value={formData.birth_date}
              onChange={handleChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              required
            />
          </div>

          {/* 성별 */}
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1 text-indigo-500" /> 성별 *
            </label>
            <select
              name="sex"
              value={formData.sex}
              onChange={handleChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value={0}>남자</option>
              <option value={1}>여자</option>
            </select>
          </div>
        </div>

        {/* 안내 메시지 */}
        <div className="text-xs text-gray-500 bg-blue-50 p-3 rounded-lg border border-blue-200">
          <strong>안내:</strong> 신규 사용자는 기본 마일리지 0으로 생성되며,
          이메일 인증 없이 즉시 사용 가능합니다.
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
            {isSaving ? "생성 중..." : "사용자 생성"}
          </button>
        </div>
      </div>
    </ModalLayout>
  );
};

export default CreateUserModal;
