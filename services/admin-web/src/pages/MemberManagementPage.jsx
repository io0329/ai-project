import React, { useState, useEffect, useCallback } from "react"; // ⭐️ useCallback 추가
import axios from "axios";
import {
  UserIcon,
  FilterIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary"; // ⭐️ [FIX] 경로에서 .jsx 제거
// ⭐️ MemberDetailModal은 App.js에서 관리하므로 여기서 import할 필요가 없습니다.

const MemberManagementPage = ({ onDetailClick }) => {
  const [members, setMembers] = useState([]); // ⭐️ 전체 마스터 목록
  const [filteredMembers, setFilteredMembers] = useState([]); // ⭐️ 화면에 표시할 필터링된 목록
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    // page: 1, // ⭐️ 클라이언트 필터링으로 변경하며 page 상태 제거
    keyword: "", // 아이디/닉네임 검색
    status: "전체", // 상태 필터
  });

  // API 호출 함수: GET /api/admin/users (⭐️ 전체 목록 조회로 변경)
  const fetchMembers = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true);
      setError(null);

      const token = localStorage.getItem("adminToken");
      const API_URL = "http://localhost:8080/api/admin/users";

      // ⭐️ [FIX] API 명세(154p)에 따라 쿼리 파라미터 제거 (전체 목록 가정)
      //    만약 API가 전체 조회를 지원하지 않으면, 페이지네이션 로직이 다시 필요합니다.
      //    우선 ExerciseManagementPage와 동일하게 전체 조회 로직으로 갑니다.

      try {
        const response = await axios.get(API_URL, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
          // params: params, // ⭐️ 파라미터 제거
        });

        if (response.data.success && response.data.data.users) {
          const memberList = response.data.data.users.map((user) => ({
            ...user,
            status: user.status || "정상",
          }));
          setMembers(memberList); // ⭐️ 마스터 목록 설정

          // ⭐️ [FIX] 삭제 또는 추가 후 재조회 시, 현재 필터 유지
          const currentFiltered = memberList.filter((member) => {
            const keywordLower = filter.keyword.toLowerCase();
            const matchKeyword =
              member.login_id.toLowerCase().includes(keywordLower) ||
              member.nickname.toLowerCase().includes(keywordLower);
            const matchStatus =
              filter.status === "전체" || member.status === filter.status;
            return matchKeyword && matchStatus;
          });
          setFilteredMembers(currentFiltered); // ⭐️ 필터링된 목록 설정
        } else {
          throw new Error(response.data.message || "회원 목록 조회 실패");
        }
      } catch (err) {
        console.error("회원 목록 API 오류:", err.response?.data || err.message);
        setError("회원 목록을 불러오는 데 실패했습니다. (콘솔 확인)");
        setMembers([]);
        setFilteredMembers([]); // ⭐️ 에러 시 필터 목록도 비움
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter] // ⭐️ filter 의존성 추가
  );

  // API 호출 함수: DELETE /api/admin/users/{userId} (171p)
  const handleDeleteMember = async (userId, nickname) => {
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
      const response = await axios.delete(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        console.log(`회원 [${nickname}] 삭제 성공.`);
        // ⭐️ [FIX] 목록에서 즉시 제거 대신 fetchMembers 호출 (로딩 없이)
        fetchMembers(false);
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

  // ⭐️ [FIX] 최초 로딩 시 1회만 실행
  useEffect(() => {
    fetchMembers(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // ⭐️ 의존성 배열 비워서 마운트 시 1회만 호출

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value })); // ⭐️ page: 1 리셋 제거
  };

  // ⭐️ [FIX] handleSearch -> handleFilterApply로 변경 (클라이언트 필터링)
  const handleFilterApply = () => {
    setIsLoading(true);
    const filtered = members.filter((member) => {
      const keywordLower = filter.keyword.toLowerCase();
      // ⭐️ 닉네임 또는 로그인 ID 검색
      const matchKeyword =
        member.login_id.toLowerCase().includes(keywordLower) ||
        member.nickname.toLowerCase().includes(keywordLower);

      const matchStatus =
        filter.status === "전체" || member.status === filter.status;

      return matchKeyword && matchStatus;
    });

    setFilteredMembers(filtered);
    setIsLoading(false);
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
              {/* ⭐️ [FIX] ExerciseManagementPage에는 없는 옵션이므로 일단 유지 */}
              <option value="휴면">휴면</option>
              <option value="영구정지">영구정지</option>
            </select>
          </div>
          <div className="space-y-1 self-end lg:col-span-2">
            <button
              onClick={handleFilterApply} // ⭐️ [FIX] handleFilterApply로 변경
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
              disabled={isLoading}
            >
              <UserIcon className="w-5 h-5 mr-1" />
              {/* ⭐️ [FIX] 로딩 텍스트 조건 변경 */}
              {isLoading && filteredMembers.length === 0
                ? "조회 중..."
                : "회원 조회"}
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
      {/* ⭐️ [FIX] 로딩 조건 변경 */}
      {isLoading && filteredMembers.length === 0 && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="text-center p-10 text-indigo-600 font-medium">
            회원 목록을 불러오는 중입니다...
          </div>
        </div>
      )}

      {/* 회원 목록 테이블 */}
      {/* ⭐️ [FIX] !isLoading 조건 추가 */}
      {!isLoading && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="flex justify-between items-center mb-4 border-b pb-2">
            <h3 className="text-xl font-semibold text-gray-800">
              총 {filteredMembers.length}명의 회원
            </h3>
            <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
              <PlusIcon className="w-5 h-5 mr-1" /> 신규 사용자 추가
            </button>
          </div>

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
                {/* ⭐️ [FIX] filteredMembers.length > 0 조건 추가 */}
                {filteredMembers.length > 0 ? (
                  filteredMembers.map((member) => (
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
                              : member.status === "정지" ||
                                member.status === "영구정지"
                              ? "bg-red-100 text-red-800"
                              : "bg-yellow-100 text-yellow-800" // ⭐️ 휴면 등 기타 상태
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
                  ))
                ) : (
                  // ⭐️ [FIX] 결과 없음 행 추가
                  <tr>
                    <td
                      colSpan="6"
                      className="px-6 py-10 text-center text-sm text-gray-500"
                    >
                      {filter.keyword || filter.status !== "전체"
                        ? "검색 결과가 없습니다."
                        : "등록된 회원이 없습니다."}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default MemberManagementPage;
