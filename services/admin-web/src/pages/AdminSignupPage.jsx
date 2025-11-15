import React, { useState } from "react";
import {
  UserIcon,
  LockIcon,
  MailIcon,
  CheckIcon,
} from "../components/IconLibrary.jsx";
import axios from "axios"; // 실제 API 연동 시 주석 해제

const InputGroup = ({
  icon: Icon,
  label,
  name,
  value,
  onChange,
  placeholder,
  type,
}) => (
  <div>
    <label className="block text-sm font-medium text-gray-700 mb-1">
      {label}
    </label>
    <div className="relative">
      <Icon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
      <input
        type={type}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 text-base transition"
        required
      />
    </div>
  </div>
);

/**
 * 5.8 AdminSignupPage (POST /api/admin/auth/signup - 163p)
 */
const AdminSignupPage = ({ onSignupSuccess }) => {
  const [formData, setFormData] = useState({
    login_id: "",
    password: "",
    name: "",
    email: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [signupResult, setSignupResult] = useState(null); // 성공 응답을 저장할 상태

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSignup = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    setSignupResult(null);

    if (Object.values(formData).some((v) => v === "")) {
      setError("모든 필수 정보를 입력해주세요.");
      setLoading(false);
      return;
    }

    // 관리자 계정 생성 API 로직 (POST /api/admin/auth/signup - 163p)
    console.log("Attempting Admin Signup with:", formData);

    try {
      // **[API 연동 활성화]**
      const response = await axios.post(
        "http://localhost:8080/api/admin/auth/signup",
        formData
      );

      if (response.data.success) {
        setSignupResult(response.data);
      } else {
        throw new Error(response.data.message || "계정 생성에 실패했습니다.");
      }
    } catch (e) {
      if (e.response) {
        const serverErrorMessage =
          e.response.data?.message || e.response.data?.error?.message;
        setError(serverErrorMessage || "계정 생성 중 오류가 발생했습니다.");
      } else {
        setError(
          e.message || "서버 연결 실패 또는 알 수 없는 오류가 발생했습니다."
        );
      }
    } finally {
      setLoading(false);
    }
  };

  // 회원가입 성공 결과 표시
  if (signupResult) {
    // 설계서 163p 기반으로 data.new_admin_info에서 id와 login_id를 가져옴
    const new_admin_info = signupResult.data.new_admin_info || {};
    const message = signupResult.message || "계정 생성이 완료되었습니다.";

    return (
      <div className="w-full max-w-md mx-auto">
        <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100 text-center">
          <CheckIcon className="w-16 h-16 mx-auto text-green-500 mb-4" />
          <h1 className="text-2xl font-bold text-gray-800 mb-2">
            계정 생성 성공!
          </h1>
          <p className="text-green-600 font-medium mb-6">{message}</p>

          <div className="space-y-3 p-4 bg-green-50 border border-green-200 rounded-lg">
            <p className="text-sm font-semibold text-gray-700">
              생성된 관리자 정보
            </p>
            <p className="text-lg font-bold text-indigo-700">
              {new_admin_info.login_id}
              <span className="text-sm text-gray-500 ml-2">
                (ID: {new_admin_info.id})
              </span>
            </p>
          </div>

          <button
            onClick={onSignupSuccess}
            className="mt-6 w-full py-3 bg-indigo-600 text-white font-bold rounded-lg shadow-md hover:bg-indigo-700"
          >
            로그인 페이지로 이동
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="w-full max-w-md mx-auto">
      <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-2">
          PerfectFit
        </h1>
        <h2 className="text-xl font-semibold text-center text-indigo-600 mb-8">
          관리자 계정 생성
        </h2>

        <form onSubmit={handleSignup} className="space-y-4">
          <InputGroup
            icon={UserIcon}
            label="로그인 아이디 (login_id)"
            name="login_id"
            value={formData.login_id}
            onChange={handleChange}
            placeholder="아이디"
            type="text"
          />
          <InputGroup
            icon={LockIcon}
            label="비밀번호 (password)"
            name="password"
            value={formData.password}
            onChange={handleChange}
            placeholder="비밀번호"
            type="password"
          />
          <InputGroup
            icon={UserIcon}
            label="이름 (name)"
            name="name"
            value={formData.name}
            onChange={handleChange}
            placeholder="실명"
            type="text"
          />
          <InputGroup
            icon={MailIcon}
            label="이메일 (email)"
            name="email"
            value={formData.email}
            onChange={handleChange}
            placeholder="이메일 주소"
            type="email"
          />

          {error && (
            <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
              {error}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full py-3 bg-green-600 text-white font-bold rounded-lg shadow-md hover:bg-green-700 transition disabled:bg-gray-400"
          >
            {loading ? "생성 중..." : "계정 생성"}
          </button>
        </form>
      </div>
    </div>
  );
};

export default AdminSignupPage;
