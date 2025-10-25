import React from "react";
import {
  DumbbellIcon,
  FilterIcon,
  ZapIcon,
  CpuIcon,
  EditIcon,
  Trash2Icon,
  PlusIcon,
} from "../components/IconLibrary.jsx";
import { EXERCISE_LIST_MOCK } from "../data/mockData.js";

/**
 * 5.3 ExerciseManagementPage (GET /api/admin/exercises - 156p, POST/PUT/DELETE - 167p, 169p, 172p)
 */
const ExerciseManagementPage = ({ onDetailClick }) => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">운동 관리</h2>
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 목록 검색
          및 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <DumbbellIcon className="w-4 h-4 mr-1" /> 운동명
            </label>
            <input
              type="text"
              placeholder="예: 스쿼트"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <ZapIcon className="w-4 h-4 mr-1" /> 마일리지 가격
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>0 P (무료)</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CpuIcon className="w-4 h-4 mr-1" /> AI 모델 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>사용 중</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center">
              <FilterIcon className="w-5 h-5 mr-1" /> 운동 조회
            </button>
          </div>
        </div>
      </div>

      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <div className="flex justify-between items-center mb-4 border-b pb-2">
          <h3 className="text-xl font-semibold text-gray-800">
            총 {EXERCISE_LIST_MOCK.length}개 운동 목록
          </h3>
          <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
            <PlusIcon className="w-5 h-5 mr-1" /> 신규 운동 추가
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
              {EXERCISE_LIST_MOCK.map((exercise) => (
                <tr key={exercise.exercise_id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {exercise.exercise_id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                    {exercise.name}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                    {exercise.category}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 font-semibold">
                    {exercise.price_mileage.toLocaleString()} P
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-blue-500">
                    ID:{exercise.ai_model_id} ({exercise.ai_model_version})
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        exercise.status === "사용 중"
                          ? "bg-green-100 text-green-800"
                          : "bg-yellow-100 text-yellow-800"
                      }`}
                    >
                      {exercise.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                    <button
                      onClick={() => onDetailClick(exercise.exercise_id)}
                      className="text-indigo-600 hover:text-indigo-900 p-1 rounded-full hover:bg-indigo-50"
                    >
                      <EditIcon className="w-5 h-5" title="상세 정보 수정" />
                    </button>
                    <button
                      className="text-red-600 hover:text-red-900 p-1 rounded-full hover:bg-red-50"
                      title="운동 삭제"
                    >
                      <Trash2Icon className="w-5 h-5" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default ExerciseManagementPage;
