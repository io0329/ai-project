import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  BarChart2Icon,
  CalendarIcon,
  UserIcon,
  FilterIcon,
} from "../components/IconLibrary.jsx";

/**
 * 5.5 StatisticsPage (GET /api/admin/stats/exercise-selections - 161p)
 */
const StatisticsPage = () => {
  const [stats, setStats] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  // 필터 상태를 관리 (API 명세 161p에 start_date, end_date만 명시되어 있으나, UI에 맞춰 임시 필터 구조 유지)
  const [filter, setFilter] = useState({
    period: "recent_month", // 임시 필터 값
  });

  // API 호출 함수: GET /api/admin/stats/exercise-selections (161p)
  const fetchStats = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/stats/exercise-selections";

    try {
      // **[API 연동 활성화]**
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: {
          // start_date, end_date 필터는 UI에서 구현이 필요합니다. 현재는 전체 기간으로 가정.
          // start_date: filter.startDate,
          // end_date: filter.endDate,
        },
      });

      if (response.data.success && response.data.stats_data?.selection_stats) {
        // 설계서 161p 응답 구조: stats_data.selection_stats
        const data = response.data.stats_data.selection_stats;
        setStats(data);
      } else {
        throw new Error(response.data.message || "통계 조회 실패");
      }
    } catch (err) {
      console.error("통계 API 오류:", err.response?.data || err.message);
      setError("통계 데이터를 불러오는 데 실패했습니다. (콘솔 확인 필요)");
      setStats([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchStats();
  }, []);

  // 총 선택 횟수를 기준으로 비율을 계산하는 헬퍼 함수 (API에서 비율을 제공하지 않을 경우)
  const calculateRatio = (selectionStats) => {
    if (selectionStats.length === 0) return [];
    const totalCount = selectionStats.reduce(
      (sum, stat) => sum + stat.selection_count,
      0
    );
    return selectionStats.map((stat, index) => ({
      rank: index + 1,
      name: stat.exercise_name,
      category: stat.category || "N/A", // DTO(161p)에 category 없음. 임시 필드.
      selection_count: stat.selection_count,
      ratio:
        totalCount > 0
          ? `${((stat.selection_count / totalCount) * 100).toFixed(1)}%`
          : "0.0%",
    }));
  };

  const processedStats = calculateRatio(stats);

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">통계</h2>

      {/* 1. 필터 및 검색 영역 */}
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
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>최근 1개월</option>
              <option>직접 선택</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 사용자 그룹
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체 사용자</option>
              <option>신규 가입자</option>
            </select>
          </div>
          <div className="space-y-1 lg:col-span-2 self-end">
            <button
              onClick={fetchStats} // 조회 버튼에 API 호출 함수 연결
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
              disabled={isLoading}
            >
              <FilterIcon className="w-5 h-5 mr-1" />{" "}
              {isLoading ? "조회 중..." : "통계 조회"}
            </button>
          </div>
        </div>
      </div>

      {error && (
        <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
          {error}
        </div>
      )}

      {/* 2. 통계 시각화 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          운동 선택률 시각화 (막대 그래프)
        </h3>
        <div className="h-48 flex items-center justify-center text-gray-400 border border-dashed rounded-lg">
          API 데이터가 시계열이 아니므로 그래프 시각화는 별도 구현이 필요합니다.
          (테이블 데이터 사용)
        </div>
      </div>

      {/* 3. 상세 데이터 테이블 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          상세 데이터 (운동 선택 통계)
        </h3>
        {isLoading && processedStats.length === 0 ? (
          <div className="text-center p-10 text-indigo-600 font-medium">
            통계 데이터를 불러오는 중입니다...
          </div>
        ) : processedStats.length === 0 ? (
          <div className="text-center p-10 text-gray-500">
            조회된 통계 데이터가 없습니다.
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
                    <td className="px-6 py-4 text-sm font-bold">{stat.rank}</td>
                    <td className="px-6 py-4 text-sm font-medium">
                      {stat.name}
                    </td>
                    <td className="px-6 py-4 text-sm">
                      {stat.category || "N/A"}
                    </td>
                    <td className="px-6 py-4 text-sm">
                      {stat.selection_count.toLocaleString()}회
                    </td>
                    <td className="px-6 py-4 text-sm">{stat.ratio}</td>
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
