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
const DumbbellIcon = (props) => (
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
    <path d="M14.4 14.4 9.6 9.6" />
    <path d="M18.4 6.4a2.83 2.83 0 0 0-4 0l-4 4a2.83 2.83 0 0 0 0 4l4 4a2.83 2.83 0 0 0 4 0l4-4a2.83 2.83 0 0 0 0-4z" />
    <path d="M2.5 21.5l1.5-1.5" />
    <path d="M20 4l1.5 1.5" />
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
const EditIcon = (props) => (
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
    <path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z" />
  </svg>
);
const PlusIcon = (props) => (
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
    <line x1="12" x2="12" y1="5" y2="19" />
    <line x1="5" x2="19" y1="12" y2="12" />
  </svg>
);
const Trash2Icon = (props) => (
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
    <path d="M3 6h18" />
    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" />
    <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
  </svg>
);
const ZapIcon = (props) => (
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
    <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2" />
  </svg>
);

// Mock Data for Exercise Table
const mockExercises = [
  {
    id: 1,
    name: "스쿼트",
    category: "서서",
    price: 0,
    model: "Squat v1.2",
    status: "사용 중",
    date: "2025-09-01",
  },
  {
    id: 2,
    name: "플랭크",
    category: "엎드린",
    price: 0,
    model: "Plank v1.0",
    status: "사용 중",
    date: "2025-09-15",
  },
  {
    id: 3,
    name: "크로스 런지",
    category: "서서",
    price: 1000,
    model: "Lunge v1.1",
    status: "사용 중",
    date: "2025-09-20",
  },
  {
    id: 4,
    name: "Y-Exercise",
    category: "서서",
    price: 5000,
    model: "Y-Ex v0.9",
    status: "대기",
    date: "2025-10-01",
  },
];

const ExerciseManagementPage = ({ onDetailClick }) => {
  // onDetailClick prop을 받아 모달을 띄우는 역할 수행
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">운동 관리</h2>

      {/* 1. 필터 및 검색 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" />
          운동 목록 검색 및 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <DumbbellIcon className="w-4 h-4 mr-1" /> 운동명
            </label>
            <input
              type="text"
              placeholder="예: 스쿼트"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <ZapIcon className="w-4 h-4 mr-1" /> 마일리지 가격
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>전체</option>
              <option>0 P (무료)</option>
              <option>유료</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <ZapIcon className="w-4 h-4 mr-1" /> AI 모델 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>전체</option>
              <option>사용 중</option>
              <option>대기</option>
              <option>비활성</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 transition duration-150 flex items-center justify-center">
              <SearchIcon className="w-5 h-5 mr-1" />
              운동 조회
            </button>
          </div>
        </div>
      </div>

      {/* 2. 운동 목록 테이블 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <div className="flex justify-between items-center mb-4 border-b pb-2">
          <h3 className="text-xl font-semibold text-gray-800">
            총 {mockExercises.length}개 운동 목록
          </h3>
          <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 transition duration-150 flex items-center">
            <PlusIcon className="w-5 h-5 mr-1" />
            신규 운동 추가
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
                  운동명
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  분류
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  마일리지 비용
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  적용 AI 모델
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
              {mockExercises.map((exercise) => (
                <tr
                  key={exercise.id}
                  className="hover:bg-gray-50 transition duration-100"
                >
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {exercise.id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                    {exercise.name}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                    {exercise.category}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-semibold">
                    {exercise.price.toLocaleString()} P
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-blue-500">
                    {exercise.model}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full 
                      ${
                        exercise.status === "사용 중"
                          ? "bg-green-100 text-green-800"
                          : "bg-yellow-100 text-yellow-800"
                      }`}
                    >
                      {exercise.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                    {/* 상세 관리 모달을 띄우는 버튼 */}
                    <button
                      onClick={() => onDetailClick(exercise.id)}
                      className="text-indigo-600 hover:text-indigo-900 transition duration-150 p-1 rounded-full hover:bg-indigo-50"
                    >
                      <EditIcon className="w-5 h-5" title="상세 정보 및 수정" />
                    </button>
                    <button className="text-red-600 hover:text-red-900 transition duration-150 p-1 rounded-full hover:bg-red-50">
                      <Trash2Icon className="w-5 h-5" title="운동 삭제" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {/* 페이지네이션 (임시) */}
        <div className="mt-4 flex justify-between items-center text-sm text-gray-600">
          <span>
            총 {mockExercises.length}개 운동 중 1-{mockExercises.length} 표시
          </span>
          <div className="flex space-x-1">
            <button className="px-3 py-1 border rounded-lg bg-indigo-500 text-white">
              1
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ExerciseManagementPage;
