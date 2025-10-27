import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  UserIcon,
  FilterIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary.jsx";

/**
 * 5.2 MemberManagementPage (GET /api/admin/users - 154p, DELETE /api/admin/users/{userId} - 171p)
 */
const MemberManagementPage = ({ onDetailClick }) => {
  const [members, setMembers] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    page: 1,
    keyword: "", // 아이디/닉네임 검색
    status: "전체", // 상태 필터
  });

  // API 호출 함수: GET /api/admin/users (154p)
  // ⭐️ fetchMembers가 'currentFilter'를 인자로 받도록 수정
  const fetchMembers = async (currentFilter) => {
    setIsLoading(true);
    setError(null);

    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/users";

    // ⭐️ 수정된 부분:
    // API의 keyword 필터가 불완전하다고 가정하고, API에는 페이징 정보만 보냅니다.
    // 모든 필터링은 클라이언트 측에서 수행합니다.
    const params = {
      page: currentFilter.page,
      // keyword: currentFilter.keyword === "" ? undefined : currentFilter.keyword, // API 필터 제외
    };

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: params,
      });

      if (response.data.success && response.data.data.users) {
        // API DTO에 없는 필드는 임시로 기본값 설정 (기존 mock 데이터 참조)
        const memberList = response.data.data.users.map((user) => ({
          ...user,
          status: user.status || "정상", // API 명세(154p)에 status 없음. 임시값
        }));

        // ⭐️ 수정된 부분: 클라이언트 측에서 모든 필터링 수행
        let filteredList = memberList;

        // 1. 상태(Status) 필터
        if (currentFilter.status !== "전체") {
          filteredList = filteredList.filter(
            (member) => member.status === currentFilter.status
          );
        }

        // 2. 키워드(Keyword) 필터 (아이디 또는 닉네임)
        if (currentFilter.keyword.trim() !== "") {
          const lowerCaseKeyword = currentFilter.keyword.toLowerCase();
          filteredList = filteredList.filter(
            (member) =>
              member.login_id.toLowerCase().includes(lowerCaseKeyword) ||
              member.nickname.toLowerCase().includes(lowerCaseKeyword)
          );
        }

        setMembers(filteredList); // 최종 필터링된 목록을 상태에 저장
      } else {
        throw new Error(response.data.message || "회원 목록 조회 실패");
      }
    } catch (err) {
      console.error("회원 목록 API 오류:", err.response?.data || err.message);
      setError("회원 목록을 불러오는 데 실패했습니다. (콘솔 확인)");
      setMembers([]);
    } finally {
      setIsLoading(false);
    }
  };

  // API 호출 함수: DELETE /api/admin/users/{userId} (171p)
  const handleDeleteMember = async (userId, nickname) => {
    // ... (기존 코드와 동일) ...
    if (
      !window.confirm(
        `정말로 회원 [${nickname}]을(를) 영구 삭제하시겠습니까? (ID: ${userId})`
      )
    ) {
      return;
    }

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/users/${userId}`;

    try {
      // 삭제 요청
      const response = await axios.delete(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        console.log(`회원 [${nickname}] 삭제 성공.`);
        // 목록에서 삭제된 항목 제거
        setMembers((prev) => prev.filter((user) => user.user_id !== userId));
      } else {
        throw new Error(response.data.message || "회원 삭제 실패");
      }
    } catch (err) {
      console.error("회원 삭제 API 오류:", err.response?.data || err.message);
      setError(
        `회원 삭제에 실패했습니다: ${
          err.response?.data?.message || err.message
        }`
      );
    }
  };

  useEffect(() => {
    // 컴포넌트 마운트 시 초기 목록 로드
    // ⭐️ 현재(초기) filter 상태를 인자로 전달
    fetchMembers(filter);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // [] 의존성은 초기 1회 실행을 위함 (의도된 동작)

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value, page: 1 })); // 필터 변경 시 1페이지로 리셋
  };

  const handleSearch = () => {
    // '회원 조회' 버튼 클릭 시 fetchMembers 호출
    // ⭐️ 현재 filter 상태를 인자로 전달
    fetchMembers(filter);
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">회원 관리</h2>

      {/* 🔍 필터 및 검색 섹션 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 회원 검색 및
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 아이디 / 닉네임
            </label>
            <input
              type="text"
              name="keyword"
              placeholder="검색 키워드 입력 (아이디/닉네임)"
              value={filter.keyword}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <FilterIcon className="w-4 h-4 mr-1" /> 상태
            </label>
            <select
              name="status"
              value={filter.status}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              <option value="전체">전체</option>
              <option value="정상">정상</option>
              <option value="정지">정지</option>
            </select>
          </div>
          <div className="space-y-1 self-end lg:col-span-2">
            <button
              onClick={handleSearch}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
              disabled={isLoading}
            >
              <UserIcon className="w-5 h-5 mr-1" />
              {isLoading ? "조회 중..." : "회원 조회"}
            </button>
          </div>
        </div>
      </div>

      {/* 에러 메시지 */}
      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      {/* 로딩 상태 */}
      {isLoading && (
        <div className="text-center p-4 text-indigo-600 font-medium">
          회원 목록을 불러오는 중입니다...
        </div>
      )}

      {/* 회원 목록 테이블 */}
      {!isLoading && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="flex justify-between items-center mb-4 border-b pb-2">
            <h3 className="text-xl font-semibold text-gray-800">
              {/* ⭐️ 'members.length'는 이제 필터링된 결과의 수입니다. */}총{" "}
              {members.length}명의 회원
            </h3>
            {/* 신규 사용자 추가 버튼 (POST /api/admin/users - 166p)는 별도 모달/페이지 구현 필요 */}
            <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
              <PlusIcon className="w-5 h-5 mr-1" /> 신규 사용자 추가
            </button>
          </div>

          {members.length > 0 ? (
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      ID
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      로그인 ID
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      닉네임
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      가입일
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      상태
                    </th>
                    <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                      관리
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {members.map((member) => (
                    <tr key={member.user_id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {member.user_id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600">
                        {member.login_id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                        {member.nickname}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {member.created_at?.split(" ")[0]}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                            member.status === "정상"
                              ? "bg-green-100 text-green-800"
                              : member.status === "정지"
                              ? "bg-red-100 text-red-800"
                              : "bg-yellow-100 text-yellow-800" // 기타 상태 (예: 휴면)
                          }`}
                        >
                          {member.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                        <button
                          onClick={() => onDetailClick(member.user_id)}
                          className="text-indigo-600 hover:text-indigo-900 p-1 rounded-full hover:bg-indigo-50"
                        >
                          <EditIcon
                            className="w-5 h-5"
                            title="상세 정보 수정"
                          />
                        </button>
                        <button
                          onClick={() =>
                            handleDeleteMember(member.user_id, member.nickname)
                          }
                          className="text-red-600 hover:text-red-900 p-1 rounded-full hover:bg-red-50"
                          title="회원 삭제"
                        >
                          <Trash2Icon className="w-5 h-5" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="text-center p-10 text-gray-500">
              조회 조건에 맞는 회원이 없습니다.
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default MemberManagementPage;
