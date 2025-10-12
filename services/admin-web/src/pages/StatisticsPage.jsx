import React from "react";

// SVG Icons (Replacing lucide-react)
const SearchIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <circle cx="11" cy="11" r="8" />
    <line x1="21" x2="16.65" y1="21" y2="16.65" />
  </svg>
);
const CalendarIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <rect width="18" height="18" x="3" y="4" rx="2" ry="2" />
    <line x1="16" x2="16" y1="2" y2="6" />
    <line x1="8" x2="8" y1="2" y2="6" />
    <line x1="3" x2="21" y1="10" y2="10" />
  </svg>
);
const UserIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
  </svg>
);
const FilterIcon = (props) => (
  <svg
    {...props}
    xmlns="http://www.w3.org/2000/svg"
    width="24"
    height="24"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3" />
  </svg>
);

const StatisticsPage = () => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">통계</h2>

      {/* 1. 필터 및 검색 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" />
          운동 선택 통계 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>최근 1개월</option>
              <option>최근 3개월</option>
              <option>직접 선택</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 사용자 그룹
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>전체 사용자</option>
              <option>신규 가입자 (최근 30일)</option>
              <option>활성 사용자 (주 3회 이상)</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <FilterIcon className="w-4 h-4 mr-1" /> 통계 분류
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>운동 실행 횟수</option>
              <option>운동 시간 합산</option>
              <option>평균 정확도</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 transition duration-150 flex items-center justify-center">
              <SearchIcon className="w-5 h-5 mr-1" />
              통계 조회
            </button>
          </div>
        </div>
      </div>

      {/* 2. 통계 시각화 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          운동 선택률 시각화 (막대 그래프)
        </h3>
        <div className="h-96 flex items-center justify-center text-gray-400 border border-dashed rounded-lg">
          [차트 라이브러리 (e.g., Recharts)를 사용한 운동 선택 횟수 막대 그래프
          영역]
        </div>
      </div>

      {/* 3. 상세 데이터 테이블 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          상세 데이터 (운동 선택 통계)
        </h3>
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
              <tr className="hover:bg-gray-50">
                <td className="px-6 py-4 text-sm font-bold">1</td>
                <td className="px-6 py-4 text-sm font-medium">스쿼트</td>
                <td className="px-6 py-4 text-sm">서서</td>
                <td className="px-6 py-4 text-sm">5,020회</td>
                <td className="px-6 py-4 text-sm">35.4%</td>
              </tr>
              <tr className="hover:bg-gray-50">
                <td className="px-6 py-4 text-sm font-bold">2</td>
                <td className="px-6 py-4 text-sm font-medium">푸시업</td>
                <td className="px-6 py-4 text-sm">엎드린</td>
                <td className="px-6 py-4 text-sm">3,500회</td>
                <td className="px-6 py-4 text-sm">24.6%</td>
              </tr>
              <tr className="hover:bg-gray-50">
                <td className="px-6 py-4 text-sm font-bold">3</td>
                <td className="px-6 py-4 text-sm font-medium">크런치</td>
                <td className="px-6 py-4 text-sm">누운</td>
                <td className="px-6 py-4 text-sm">2,100회</td>
                <td className="px-6 py-4 text-sm">14.8%</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default StatisticsPage;
