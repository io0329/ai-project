import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import { CalendarIcon, UserIcon, FilterIcon } from "../components/IconLibrary";

// 헬퍼 함수: 날짜 포맷
const formatDate = (d) => {
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

// 헬퍼 함수: 필터 기간에 따라 start_date, end_date 계산
const getDatesFromPeriod = (period, startDate, endDate) => {
  const end = new Date();
  let start = new Date();

  if (period === "custom" && startDate && endDate) {
    return { start_date: startDate, end_date: endDate };
  }

  if (period === "recent_month") {
    start.setMonth(start.getMonth() - 1);
  } else if (period === "recent_week") {
    start.setDate(start.getDate() - 7);
  } else {
    return { start_date: undefined, end_date: undefined };
  }

  return { start_date: formatDate(start), end_date: formatDate(end) };
};

const StatisticsPage = () => {
  const [stats, setStats] = useState([]);
  const [processedStats, setProcessedStats] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [period, setPeriod] = useState(""); // 백엔드에서 받은 기간 정보

  const [filter, setFilter] = useState({
    period: "recent_month",
    userGroup: "all",
    startDate: "",
    endDate: "",
  });

  // 총 선택 횟수 기반 비율 계산
  const calculateRatio = (selectionStats) => {
    if (!selectionStats || selectionStats.length === 0) return [];

    const totalCount = selectionStats.reduce(
      (sum, stat) => sum + stat.selection_count,
      0
    );

    return selectionStats.map((stat, index) => ({
      rank: index + 1,
      name: stat.exercise_name,
      category: stat.category || "N/A",
      selection_count: stat.selection_count,
      ratio:
        totalCount > 0
          ? `${((stat.selection_count / totalCount) * 100).toFixed(1)}%`
          : "0.0%",
    }));
  };

  // ⭐️ [FIX] API 호출 함수 - 백엔드 구조에 맞게 수정
  const fetchStats = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true);
      setError(null);

      const token = localStorage.getItem("adminToken");
      // ⭐️ [FIX] API 엔드포인트 수정: /exercise-selections → /exercise-selection
      const API_URL =
        "http://localhost:8080/api/admin/stats/exercise-selection";

      const { start_date, end_date } = getDatesFromPeriod(
        filter.period,
        filter.startDate,
        filter.endDate
      );

      const params = {
        start_date: start_date,
        end_date: end_date,
      };

      try {
        const response = await axios.get(API_URL, {
          headers: { Authorization: `Bearer ${token}` },
          params: params,
        });

        console.log("통계 API 응답:", response.data);

        // ⭐️ [FIX] 백엔드 응답 구조에 맞게 처리
        // ExerciseSelectionStatsResponseDto 구조:
        // {
        //   success: true,
        //   result_code: 200,
        //   message: "운동 선택 통계 조회 성공",
        //   stats_data: {
        //     period: "2025-01-01 ~ 2025-02-01",
        //     selection_stats: [
        //       { exercise_name: "스쿼트", selection_count: 150, category: "서서" }
        //     ]
        //   }
        // }

        if (response.data.success && response.data.stats_data) {
          const statsData = response.data.stats_data;
          const selectionStats = statsData.selection_stats || [];

          setPeriod(statsData.period || ""); // 기간 정보 저장
          setStats(selectionStats);
          setProcessedStats(calculateRatio(selectionStats));
        } else {
          throw new Error(response.data.message || "통계 조회 실패");
        }
      } catch (err) {
        console.error("통계 API 오류:", err.response?.data || err.message);
        setError(
          err.response?.data?.message ||
            "통계 데이터를 불러오는 데 실패했습니다."
        );
        setStats([]);
        setProcessedStats([]);
        setPeriod("");
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter]
  );

  useEffect(() => {
    fetchStats(true);
  }, []);

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value }));
  };

  const handleFilterApply = () => {
    fetchStats(true);
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">통계</h2>

      {/* 필터 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 선택 통계
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            <select
              name="period"
              value={filter.period}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              <option value="all">전체 기간</option>
              <option value="recent_week">최근 1주일</option>
              <option value="recent_month">최근 1개월</option>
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
                  className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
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
                  className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
                />
              </div>
            </>
          )}

          {/* <div className="space-y-1">
              <label className="text-sm font-medium text-gray-700 flex items-center">
                <UserIcon className="w-4 h-4 mr-1" /> 사용자 그룹 (API 미지원)
              </label>
              <select
                name="userGroup"
                value={filter.userGroup}
                onChange={handleFilterChange}
                className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
                disabled
              >
                <option value="all">전체 사용자</option>
                <option value="new">신규 가입자</option>
              </select>
            </div>
          */}

          <div className="space-y-1 lg:col-span-1 self-end">
            <button
              onClick={handleFilterApply}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
              disabled={isLoading}
            >
              <FilterIcon className="w-5 h-5 mr-1" />
              {isLoading ? "조회 중..." : "통계 조회"}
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

      {/* 통계 테이블 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <div className="flex justify-between items-center mb-4 border-b pb-2">
          <h3 className="text-xl font-semibold text-gray-800">
            상세 데이터 (운동 선택 통계)
          </h3>
          {/* ⭐️ [ADD] 백엔드에서 받은 기간 정보 표시 */}
          {period && (
            <span className="text-sm text-gray-600 bg-indigo-50 px-3 py-1 rounded-full">
              조회 기간: {period}
            </span>
          )}
        </div>

        {isLoading && processedStats.length === 0 ? (
          <div className="text-center p-10 text-indigo-600 font-medium">
            통계 데이터를 불러오는 중입니다...
          </div>
        ) : !isLoading && processedStats.length === 0 ? (
          <div className="text-center p-10 text-gray-500">
            {filter.period !== "all"
              ? "필터 결과에 해당하는 통계 데이터가 없습니다."
              : "조회된 통계 데이터가 없습니다."}
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    순위
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    운동명
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    분류
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    총 선택 횟수
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    비율
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {processedStats.map((stat, index) => (
                  <tr key={index} className="hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm font-bold text-gray-900">
                      {stat.rank}
                    </td>
                    <td className="px-6 py-4 text-sm font-medium text-gray-800">
                      {stat.name}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-600">
                      {stat.category}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-700">
                      {stat.selection_count.toLocaleString()}회
                    </td>
                    <td className="px-6 py-4 text-sm font-medium text-indigo-600">
                      {stat.ratio}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default StatisticsPage;
