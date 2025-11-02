import React, { useState, useEffect, useCallback } from "react"; // ⭐️ useCallback 추가
import axios from "axios";
import { LogsIcon, CalendarIcon, UserIcon } from "../components/IconLibrary"; // ⭐️ .jsx 확장자 제거
// import { ACTIVITY_LOG_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 5.6 ActivityLogPage (GET /api/admin/logs/activities - 162p)
 * ⭐️ [UPDATE]
 * - MemberManagementPage/StatisticsPage와 동일한 API 연동 패턴 적용 (useCallback, useEffect)
 * - 필터 변경 시 '로그 검색' 버튼을 눌러 API를 재호출하는 서버사이드 필터링 방식
 */
const ActivityLogPage = () => {
  const [logs, setLogs] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    page: 1,
    admin_id: "",
    target_table: "전체",
  });

  // ⭐️ [UPDATE] API 호출 함수: GET /api/admin/logs/activities (162p)
  // useCallback으로 래핑하고, filter state에 의존
  const fetchActivityLogs = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true); // ⭐️ showLoading 파라미터 적용
      setError(null);
      const token = localStorage.getItem("adminToken");
      const API_URL = "http://localhost:8080/api/admin/logs/activities";

      // ⭐️ [UPDATE] 인수 대신 state(filter)를 직접 사용
      const params = {
        page: filter.page,
        admin_id: filter.admin_id === "" ? undefined : filter.admin_id,
        // target_table 필터링 로직은 백엔드 구현에 따라 달라질 수 있으므로, '전체'가 아닐 경우에만 전송
        target_table:
          filter.target_table === "전체" ? undefined : filter.target_table,
      };

      try {
        const response = await axios.get(API_URL, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
          params: params,
        });

        if (response.data.success && response.data.data.logs) {
          setLogs(response.data.data.logs); // 설계서 162p
        } else {
          throw new Error(response.data.message || "활동 로그 조회 실패");
        }
      } catch (err) {
        console.error("활동 로그 API 오류:", err.response?.data || err.message);
        setError("활동 로그를 불러오는 데 실패했습니다.");
        setLogs([]);
      } finally {
        if (showLoading) setIsLoading(false); // ⭐️ showLoading 파라미터 적용
      }
    },
    [filter] // ⭐️ filter가 변경되면 함수가 재생성됨 (handleSearch에서 최신 filter 사용 보장)
  );

  // ⭐️ [UPDATE] 최초 로드 시 1회만 실행
  useEffect(() => {
    // 초기 로드 시 필터에 따라 데이터 조회
    fetchActivityLogs(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // ⭐️ 의존성 배열을 비워서 마운트 시 1회만 호출

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value, page: 1 })); // 필터 변경 시 1페이지로 리셋
  };

  // ⭐️ [UPDATE] '로그 검색' 버튼 클릭 핸들러
  const handleSearch = () => {
    fetchActivityLogs(true); // ⭐️ 현재 filter state를 기반으로 API 재호출
  };

  const getActionStyle = (action) => {
    if (action === "CREATE") return "bg-green-100 text-green-800";
    if (action === "UPDATE") return "bg-yellow-100 text-yellow-800";
    if (action === "DELETE") return "bg-red-100 text-red-800";
    return "bg-gray-100 text-gray-800"; // 기타 action type
  };

  const tableOptions = [
    "전체",
    "USERS",
    "EXERCISES",
    "AI_MODELS",
    "SUGGESTIONS",
  ];

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">활동 로그</h2>
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <LogsIcon className="w-5 h-5 mr-2 text-indigo-500" /> 감사 로그 검색
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            {/* 기간 필터는 현재 백엔드 API 명세(162p)에 포함되지 않았으므로, 임시로 더미 Select 유지 */}
            <select
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
              disabled // ⭐️ API 명세에 없으므로 비활성화
            >
              <option>최근 1주일</option>
              <option>전체 기간</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 주체 (관리자 ID)
            </label>
            <input
              type="text"
              name="admin_id"
              placeholder="예: admin_kim"
              value={filter.admin_id}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <LogsIcon className="w-4 h-4 mr-1" /> 대상 테이블
            </label>
            <select
              name="target_table"
              value={filter.target_table}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              {tableOptions.map((opt) => (
                <option key={opt} value={opt}>
                  {opt}
                </option>
              ))}
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button
              onClick={handleSearch}
              disabled={isLoading}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
            >
              <LogsIcon className="w-5 h-5 mr-1" />{" "}
              {isLoading ? "검색 중..." : "로그 검색"}
            </button>
          </div>
        </div>
      </div>

      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          감사 로그 결과 (총 {logs.length}건)
        </h3>
        {isLoading && logs.length === 0 ? (
          <div className="text-center p-10 text-indigo-600 font-medium">
            활동 로그를 불러오는 중입니다...
          </div>
        ) : !isLoading && logs.length === 0 ? ( // ⭐️ !isLoading 조건 추가
          <div className="text-center p-10 text-gray-500">
            {filter.admin_id || filter.target_table !== "전체"
              ? "필터 결과에 해당하는 로그가 없습니다."
              : "조회된 활동 로그가 없습니다."}
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    시간
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    주체 (Admin ID)
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    대상 테이블
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    행동 (Action)
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    상세 내역 (Comment)
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {logs.map((log) => (
                  <tr key={log.log_id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {log.edited_at}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                      {log.admin_name || log.admin_id} ({log.admin_id})
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 font-mono">
                      {log.target_table}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm">
                      <span
                        className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getActionStyle(
                          log.action
                        )}`}
                      >
                        {log.action}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-normal text-sm text-gray-500 max-w-lg">
                      {log.comment}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {/* TODO: 페이지네이션 로직 추가 */}
      </div>
    </div>
  );
};

export default ActivityLogPage;
