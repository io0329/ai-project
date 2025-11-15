import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import { LogsIcon, CalendarIcon, UserIcon } from "../components/IconLibrary";

/**
 * 5.6 ActivityLogPage (GET /api/admin/logs/activities - 162p)
 * 6개 필터 구현: 기간, 주체(관리자 ID), 대상 테이블, 대상 ID, 변경 컬럼, 행동
 */
const ActivityLogPage = () => {
  const [logs, setLogs] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // 페이지네이션 상태
  const [currentPage, setCurrentPage] = useState(0); // 0부터 시작
  const [totalPages, setTotalPages] = useState(0);

  const [filter, setFilter] = useState({
    period: "all", // all, week, month, custom
    startDate: "",
    endDate: "",
    admin_id: "",
    target_table: "전체",
    target_id: "",
    target_column: "",
    action: "전체", // 전체, UPDATE, DELETE
  });

  // API 호출 함수: GET /api/admin/logs/activities
  const fetchActivityLogs = useCallback(
    async (page = 0, showLoading = true) => {
      if (showLoading) setIsLoading(true);
      setError(null);
      const token = localStorage.getItem("adminToken");
      const API_URL = "http://localhost:8080/api/admin/logs/activities";

      // 백엔드 API 명세에 맞게 파라미터 구성
      const params = {
        page: page, // 0부터 시작
      };

      // admin_id가 입력된 경우에만 추가 (숫자 ID)
      if (filter.admin_id && filter.admin_id.trim() !== "") {
        params.admin_id = parseInt(filter.admin_id.trim());
      }

      try {
        const response = await axios.get(API_URL, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
          params: params,
        });

        // ActivityLogResponseDto 구조에 맞게 응답 처리
        if (response.data.success && response.data.data) {
          const { logs: logData, total_pages } = response.data.data;

          // 프론트엔드에서 필터링 처리
          let filteredLogs = logData || [];

          // 1. 기간 필터링
          if (filter.period !== "all") {
            const now = new Date();
            let startDate = null;

            if (filter.period === "week") {
              startDate = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
            } else if (filter.period === "month") {
              startDate = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
            } else if (
              filter.period === "custom" &&
              filter.startDate &&
              filter.endDate
            ) {
              startDate = new Date(filter.startDate);
              const endDate = new Date(filter.endDate);
              endDate.setHours(23, 59, 59, 999); // 종료일의 끝까지 포함

              filteredLogs = filteredLogs.filter((log) => {
                const logDate = new Date(log.edited_at);
                return logDate >= startDate && logDate <= endDate;
              });
            }

            if (startDate && filter.period !== "custom") {
              filteredLogs = filteredLogs.filter((log) => {
                const logDate = new Date(log.edited_at);
                return logDate >= startDate;
              });
            }
          }

          // 2. 대상 테이블 필터링
          if (filter.target_table !== "전체") {
            filteredLogs = filteredLogs.filter(
              (log) => log.target_table === filter.target_table
            );
          }

          // 3. 대상 ID 필터링
          if (filter.target_id && filter.target_id.trim() !== "") {
            filteredLogs = filteredLogs.filter(
              (log) =>
                log.target_id &&
                log.target_id.toString().includes(filter.target_id.trim())
            );
          }

          // 4. 변경 컬럼 필터링
          if (filter.target_column && filter.target_column.trim() !== "") {
            filteredLogs = filteredLogs.filter(
              (log) =>
                log.target_column &&
                log.target_column
                  .toLowerCase()
                  .includes(filter.target_column.trim().toLowerCase())
            );
          }

          // 5. 행동(Action) 필터링
          if (filter.action !== "전체") {
            filteredLogs = filteredLogs.filter((log) => {
              const action = getActionType(log);
              return action === filter.action;
            });
          }

          setLogs(filteredLogs);
          setTotalPages(total_pages || 0);
          setCurrentPage(page);
        } else {
          throw new Error(response.data.message || "활동 로그 조회 실패");
        }
      } catch (err) {
        console.error("활동 로그 API 오류:", err.response?.data || err.message);
        setError(
          err.response?.data?.message || "활동 로그를 불러오는 데 실패했습니다."
        );
        setLogs([]);
        setTotalPages(0);
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter]
  );

  // 최초 로드 시 1회만 실행
  useEffect(() => {
    fetchActivityLogs(0, true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value }));
  };

  // '로그 검색' 버튼 클릭 핸들러
  const handleSearch = () => {
    setCurrentPage(0);
    fetchActivityLogs(0, true);
  };

  // 필터 초기화 핸들러
  const handleResetFilter = () => {
    setFilter({
      period: "all",
      startDate: "",
      endDate: "",
      admin_id: "",
      target_table: "전체",
      target_id: "",
      target_column: "",
      action: "전체",
    });
    setCurrentPage(0);
    // 초기화 후 바로 조회
    setTimeout(() => {
      fetchActivityLogs(0, true);
    }, 100);
  };

  // 페이지 변경 핸들러
  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      fetchActivityLogs(newPage, true);
    }
  };

  // action 타입 결정 함수 (target_column 기반)
  const getActionType = (log) => {
    if (log.target_column === "DELETE") {
      return "DELETE";
    }
    // log_id가 새로 생성된 것이면 CREATE, 아니면 UPDATE로 추정
    return "UPDATE";
  };

  const getActionStyle = (log) => {
    const action = getActionType(log);
    if (action === "CREATE") return "bg-green-100 text-green-800";
    if (action === "UPDATE") return "bg-yellow-100 text-yellow-800";
    if (action === "DELETE") return "bg-red-100 text-red-800";
    return "bg-gray-100 text-gray-800";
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

      {/* 필터 섹션 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <LogsIcon className="w-5 h-5 mr-2 text-indigo-500" /> 감사 로그 검색
          필터
        </h3>

        {/* 첫 번째 줄: 기간, 시작일, 종료일 */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            <select
              name="period"
              value={filter.period}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="all">전체 기간</option>
              <option value="week">최근 1주일</option>
              <option value="month">최근 1개월</option>
              <option value="custom">직접 선택</option>
            </select>
          </div>

          {filter.period === "custom" && (
            <>
              <div className="space-y-1">
                <label className="text-sm font-medium text-gray-700">
                  시작일
                </label>
                <input
                  type="date"
                  name="startDate"
                  value={filter.startDate}
                  onChange={handleFilterChange}
                  className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>
              <div className="space-y-1">
                <label className="text-sm font-medium text-gray-700">
                  종료일
                </label>
                <input
                  type="date"
                  name="endDate"
                  value={filter.endDate}
                  onChange={handleFilterChange}
                  className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>
            </>
          )}
        </div>

        {/* 두 번째 줄: 관리자 ID, 대상 테이블, 대상 ID */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 주체 (관리자 ID)
            </label>
            <input
              type="number"
              name="admin_id"
              placeholder="예: 1"
              value={filter.admin_id}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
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
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              {tableOptions.map((opt) => (
                <option key={opt} value={opt}>
                  {opt}
                </option>
              ))}
            </select>
          </div>

          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <LogsIcon className="w-4 h-4 mr-1" /> 대상 ID
            </label>
            <input
              type="text"
              name="target_id"
              placeholder="예: 123"
              value={filter.target_id}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>
        </div>

        {/* 세 번째 줄: 변경 컬럼, 행동, 버튼 */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <LogsIcon className="w-4 h-4 mr-1" /> 변경 컬럼
            </label>
            <input
              type="text"
              name="target_column"
              placeholder="예: username"
              value={filter.target_column}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>

          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <LogsIcon className="w-4 h-4 mr-1" /> 행동 (Action)
            </label>
            <select
              name="action"
              value={filter.action}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            >
              <option value="전체">전체</option>
              <option value="UPDATE">UPDATE</option>
              <option value="DELETE">DELETE</option>
            </select>
          </div>

          <div className="space-y-1 self-end">
            <button
              onClick={handleSearch}
              disabled={isLoading}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400 transition-colors"
            >
              <LogsIcon className="w-5 h-5 mr-1" />
              {isLoading ? "검색 중..." : "로그 검색"}
            </button>
          </div>

          <div className="space-y-1 self-end">
            <button
              onClick={handleResetFilter}
              disabled={isLoading}
              className="w-full px-4 py-2 bg-gray-500 text-white font-medium rounded-lg shadow hover:bg-gray-600 flex items-center justify-center disabled:bg-gray-400 transition-colors"
            >
              초기화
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
        ) : !isLoading && logs.length === 0 ? (
          <div className="text-center p-10 text-gray-500">
            조회된 활동 로그가 없습니다.
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      시간
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      주체 (Admin)
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      대상 테이블
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      대상 ID
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      변경 컬럼
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      행동 (Action)
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      상세 내역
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
                        {log.admin_name || log.admin_id}
                        {log.admin_id && (
                          <span className="text-gray-500 text-xs block">
                            ({log.admin_id})
                          </span>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 font-mono">
                        {log.target_table}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600">
                        {log.target_id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 font-mono">
                        {log.target_column}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getActionStyle(
                            log
                          )}`}
                        >
                          {getActionType(log)}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-500 max-w-md">
                        <div className="line-clamp-2" title={log.comment}>
                          {log.comment}
                        </div>
                        {log.target_value && (
                          <div className="text-xs text-gray-400 mt-1">
                            변경값: {log.target_value}
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* 페이지네이션 */}
            {totalPages > 1 && (
              <div className="mt-6 flex items-center justify-center space-x-2">
                <button
                  onClick={() => handlePageChange(currentPage - 1)}
                  disabled={currentPage === 0}
                  className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 disabled:bg-gray-100 disabled:text-gray-400 disabled:cursor-not-allowed"
                >
                  이전
                </button>

                <div className="flex items-center space-x-1">
                  {[...Array(totalPages)].map((_, idx) => {
                    const pageNum = idx;
                    // 현재 페이지 기준으로 앞뒤 2페이지씩만 표시
                    if (
                      pageNum === 0 ||
                      pageNum === totalPages - 1 ||
                      (pageNum >= currentPage - 2 && pageNum <= currentPage + 2)
                    ) {
                      return (
                        <button
                          key={pageNum}
                          onClick={() => handlePageChange(pageNum)}
                          className={`px-3 py-2 text-sm font-medium rounded-lg ${
                            currentPage === pageNum
                              ? "bg-indigo-600 text-white"
                              : "text-gray-700 bg-white border border-gray-300 hover:bg-gray-50"
                          }`}
                        >
                          {pageNum + 1}
                        </button>
                      );
                    } else if (
                      pageNum === currentPage - 3 ||
                      pageNum === currentPage + 3
                    ) {
                      return (
                        <span key={pageNum} className="px-2 text-gray-500">
                          ...
                        </span>
                      );
                    }
                    return null;
                  })}
                </div>

                <button
                  onClick={() => handlePageChange(currentPage + 1)}
                  disabled={currentPage === totalPages - 1}
                  className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 disabled:bg-gray-100 disabled:text-gray-400 disabled:cursor-not-allowed"
                >
                  다음
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default ActivityLogPage;
