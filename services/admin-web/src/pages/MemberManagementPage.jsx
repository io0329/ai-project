import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import {
  UserIcon,
  FilterIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary";

const MemberManagementPage = ({ onDetailClick, onAddClick }) => {
  const [members, setMembers] = useState([]);
  const [filteredMembers, setFilteredMembers] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    keyword: "",
    status: "전체",
  });

  const fetchMembers = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true);
      setError(null);

      const token = localStorage.getItem("adminToken");
      const API_URL = "http://localhost:8080/api/admin/users";

      try {
        const response = await axios.get(API_URL, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        if (response.data.success && response.data.data.users) {
          const memberList = response.data.data.users.map((user) => ({
            ...user,
            status: user.status || "정상",
          }));
          setMembers(memberList);

          const currentFiltered = memberList.filter((member) => {
            const keywordLower = filter.keyword.toLowerCase();
            const matchKeyword =
              member.login_id.toLowerCase().includes(keywordLower) ||
              member.nickname.toLowerCase().includes(keywordLower);
            const matchStatus =
              filter.status === "전체" || member.status === filter.status;
            return matchKeyword && matchStatus;
          });
          setFilteredMembers(currentFiltered);
        } else {
          throw new Error(response.data.message || "회원 목록 조회 실패");
        }
      } catch (err) {
        console.error("회원 목록 API 오류:", err.response?.data || err.message);
        setError("회원 목록을 불러오는 데 실패했습니다. (콘솔 확인)");
        setMembers([]);
        setFilteredMembers([]);
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter]
  );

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

  useEffect(() => {
    fetchMembers(true);
  }, []);

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value }));
  };

  const handleFilterApply = () => {
    setIsLoading(true);
    const filtered = members.filter((member) => {
      const keywordLower = filter.keyword.toLowerCase();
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
              <option value="휴면">휴면</option>
              <option value="영구정지">영구정지</option>
            </select>
          </div>
          <div className="space-y-1 self-end lg:col-span-2">
            <button
              onClick={handleFilterApply}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
              disabled={isLoading}
            >
              <UserIcon className="w-5 h-5 mr-1" />
              {isLoading && filteredMembers.length === 0
                ? "조회 중..."
                : "회원 조회"}
            </button>
          </div>
        </div>
      </div>

      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      {isLoading && filteredMembers.length === 0 && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="text-center p-10 text-indigo-600 font-medium">
            회원 목록을 불러오는 중입니다...
          </div>
        </div>
      )}

      {!isLoading && (
        <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
          <div className="flex justify-between items-center mb-4 border-b pb-2">
            <h3 className="text-xl font-semibold text-gray-800">
              총 {filteredMembers.length}명의 회원
            </h3>
            <button
              onClick={onAddClick}
              className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center"
            >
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
                              : "bg-yellow-100 text-yellow-800"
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
