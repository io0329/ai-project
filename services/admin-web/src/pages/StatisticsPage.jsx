import React, { useState, useEffect, useCallback } from "react"; // ⭐️ useCallback 추가
import axios from "axios";
import { CalendarIcon, UserIcon, FilterIcon } from "../components/IconLibrary"; // ⭐️ BarChart2Icon 제거 및 .jsx 확장자 제거

/**
 * 5.5 StatisticsPage (GET /api/admin/stats/exercise-selections - 161p)
 *
 * ⭐️ [UPDATE]
 * - MemberManagementPage와 유사한 API 연동 패턴 적용 (useCallback, useEffect, state 관리)
 * - 필터 변경 시 API를 재호출하는 서버사이드 필터링 방식으로 구현 (데이터 특성상 클라이언트 필터링 불가)
 * - '운동 선택률 시각화' 섹션 삭제
 */

// 헬퍼 함수: 필터 기간에 따라 start_date, end_date 계산
const getDatesFromPeriod = (period, startDate, endDate) => {
  const end = new Date();
  let start = new Date();

  // 날짜를 YYYY-MM-DD 형식으로 포맷
  const formatDate = (d) => {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
  };

  if (period === "custom" && startDate && endDate) {
    return {
      start_date: startDate,
      end_date: endDate,
    };
  }

  if (period === "recent_month") {
    start.setMonth(start.getMonth() - 1);
  } else if (period === "recent_week") {
    start.setDate(start.getDate() - 7);
  } else {
    // "all" (전체 기간)
    return { start_date: undefined, end_date: undefined };
  }

  return {
    start_date: formatDate(start),
    end_date: formatDate(end),
  };
};

const StatisticsPage = () => {
  const [stats, setStats] = useState([]); // ⭐️ API 원본 데이터 (이전 stats)
  const [processedStats, setProcessedStats] = useState([]); // ⭐️ 화면 표시용 데이터
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // ⭐️ [UPDATE] 필터 상태 상세화
  const [filter, setFilter] = useState({
    period: "recent_month", // "all", "recent_week", "recent_month", "custom"
    userGroup: "all", // "all", "new" (API 명세에 userGroup은 없으나 UI 유지)
    startDate: "",
    endDate: "",
  });

  // 총 선택 횟수를 기준으로 비율을 계산하는 헬퍼 함수
  const calculateRatio = (selectionStats) => {
    if (!selectionStats || selectionStats.length === 0) return [];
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

  // ⭐️ [UPDATE] API 호출 함수: GET /api/admin/stats/exercise-selections (161p)
  const fetchStats = useCallback(
    async (showLoading = true) => {
      if (showLoading) setIsLoading(true);
      setError(null);
      const token = localStorage.getItem("adminToken");
      const API_URL =
        "http://localhost:8080/api/admin/stats/exercise-selections";

      // ⭐️ [UPDATE] 필터 상태에 따라 params 동적 생성
      const { start_date, end_date } = getDatesFromPeriod(
        filter.period,
        filter.startDate,
        filter.endDate
      );

      const params = {
        start_date: start_date,
        end_date: end_date,
        // ⭐️ 참고: API 명세(161p)에 userGroup 필터는 없습니다.
        // user_group: filter.userGroup === "all" ? undefined : filter.userGroup,
      };

      try {
        const response = await axios.get(API_URL, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
          params: params,
        });

        if (
          response.data.success &&
          response.data.stats_data?.selection_stats
        ) {
          const data = response.data.stats_data.selection_stats;
          setStats(data); // ⭐️ 원본 데이터 저장
          setProcessedStats(calculateRatio(data)); // ⭐️ 가공된 데이터 저장
        } else {
          throw new Error(response.data.message || "통계 조회 실패");
        }
      } catch (err) {
        console.error("통계 API 오류:", err.response?.data || err.message);
        setError("통계 데이터를 불러오는 데 실패했습니다. (콘솔 확인 필요)");
        setStats([]);
        setProcessedStats([]); // ⭐️ 에러 시 둘 다 비움
      } finally {
        if (showLoading) setIsLoading(false);
      }
    },
    [filter] // ⭐️ filter가 변경되면 fetchStats 함수가 재생성됨
  );

  // ⭐️ [UPDATE] 최초 로딩 시 1회만 실행
  useEffect(() => {
    fetchStats(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // ⭐️ 의존성 배열 비워서 마운트 시 1회만 호출

  // ⭐️ [ADD] 필터 변경 핸들러
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value }));
  };

  // ⭐️ [ADD] '통계 조회' 버튼 클릭 핸들러
  const handleFilterApply = () => {
    fetchStats(true); // ⭐️ 현재 filter state를 기반으로 API 재호출
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">통계</h2>

      {/* 1. 필터 및 검색 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 선택 통계
          필터
        </h3>
        {/* ⭐️ [UPDATE] 필터 UI에 state 연결 */}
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
          {/* "직접 선택" 시 날짜 입력 UI (필요시 활성화) */}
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
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 사용자 그룹 (API 미지원)
            </label>
            <select
              name="userGroup"
              value={filter.userGroup}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
              disabled // ⭐️ API에서 지원하지 않으므로 비활성화
            >
              <option value="all">전체 사용자</option>
              <option value="new">신규 가입자</option>
            </select>
          </div>
          <div className="space-y-1 lg:col-span-1 self-end">
            <button
              onClick={handleFilterApply} // ⭐️ [UPDATE] 조회 버튼에 API 재호출 함수 연결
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

      {/* ⭐️ [DELETE] 2. 통계 시각화 영역 (막대 그래프) 삭제 */}
      {/*
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          운동 선택률 시각화 (막대 그래프)
        </h3>
        <div className="h-48 flex items-center justify-center text-gray-400 border border-dashed rounded-lg">
          API 데이터가 시계열이 아니므로 그래프 시각화는 별도 구현이 필요합니다.
          (테이블 데이터 사용)
        </div>
      </div>
      */}

      {/* 3. 상세 데이터 테이블 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          상세 데이터 (운동 선택 통계)
        </h3>
        {/* ⭐️ [UPDATE] 로딩 및 데이터 없음 조건 변경 (processedStats 기준) */}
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
                {/* ⭐️ [UPDATE] processedStats.map으로 변경 */}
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
