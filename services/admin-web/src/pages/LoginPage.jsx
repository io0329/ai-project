import React, { useState } from "react";
import axios from "axios";
import { UserIcon, LockIcon } from "../components/IconLibrary.jsx";

const LoginPage = ({ onLogin, onGoToSignup }) => {
  const [loginId, setLoginId] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setIsLoading(true);

    try {
      // **[API 연동 코드]** (POST /api/admin/auth/login - 164p)
      const response = await axios.post(
        "http://localhost:8080/api/admin/auth/login",
        {
          login_id: loginId,
          password: password,
        }
      );

      // 설계서 164p: data 객체에 access_token과 admin_name이 포함됨.
      const responseDto = response.data.data;
      const { access_token, admin_name, login_id } = responseDto;

      if (!access_token) {
        throw new Error("서버 응답에 access_token이 포함되어 있지 않습니다.");
      }

      localStorage.setItem("adminToken", access_token);
      // 로그인 성공 시 onLogin 호출. 사용자 이름은 admin_name을 사용합니다.
      onLogin(admin_name || login_id || loginId);
    } catch (err) {
      if (err.response) {
        // 서버에서 온 에러 메시지 사용
        const serverErrorMessage =
          err.response?.data?.message || err.response?.data?.error?.message;
        setError(
          serverErrorMessage ||
            "로그인 처리 중 오류가 발생했습니다. (아이디/비밀번호 확인)"
        );
      } else {
        // 네트워크 또는 알 수 없는 오류
        setError("서버 연결 실패 또는 알 수 없는 오류가 발생했습니다.");
      }
      console.error("로그인 오류:", err);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="w-full max-w-md">
      <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-2">
          PerfectFit
        </h1>
        <h2 className="text-xl font-semibold text-center text-indigo-600 mb-8">
          관리자 시스템 로그인
        </h2>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              관리자 아이디
            </label>
            <div className="relative">
              <UserIcon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                value={loginId}
                onChange={(e) => setLoginId(e.target.value)}
                placeholder="아이디 입력"
                className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500"
                required
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              비밀번호
            </label>
            <div className="relative">
              <LockIcon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="비밀번호 입력"
                className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500"
                required
              />
            </div>
          </div>
          {error && (
            <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
              {error}
            </div>
          )}
          <button
            type="submit"
            disabled={isLoading}
            className="w-full py-3 bg-indigo-600 text-white font-bold rounded-lg shadow-md hover:bg-indigo-700 text-lg disabled:bg-indigo-400 disabled:cursor-not-allowed"
          >
            {isLoading ? "로그인 중..." : "로그인"}
          </button>
        </form>

        <p className="mt-6 text-sm text-center text-gray-500">
          계정 문의: {/* 실제 연락처가 없어 임시 URL을 유지합니다. */}
          <a href="#" className="text-indigo-600 hover:text-indigo-800">
            IT팀 문의
          </a>
        </p>
      </div>
    </div>
  );
};

export default LoginPage;
