import React from "react";
import { Search, Calendar, User, Database, Filter } from "lucide-react";

// Mock Data for Log Table
const mockLogs = [
  {
    id: 105,
    admin: "김선호 (AI)",
    target: "AI_MODELS",
    action: "CREATE",
    detail: "Squat v1.2.0 모델 생성",
    timestamp: "2025-10-10 14:30:00",
  },
  {
    id: 104,
    admin: "채동원",
    target: "EXERCISES",
    action: "UPDATE",
    detail: "런지 마일리지 가격 1000P로 변경",
    timestamp: "2025-10-10 10:05:00",
  },
  {
    id: 103,
    admin: "이준우 (백엔드)",
    target: "USERS",
    action: "ROLE_CHANGE",
    detail: "user045 계정 영구 정지",
    timestamp: "2025-10-09 18:00:00",
  },
  {
    id: 102,
    admin: "채동원",
    target: "INQUIRIES",
    action: "REPLY",
    detail: "문의사항 #23 답변 완료",
    timestamp: "2025-10-09 14:20:00",
  },
];

const ActivityLogPage = () => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">활동 로그</h2>

      {/* 1. 필터 및 검색 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <Filter size={20} className="mr-2 text-indigo-500" />
          감사 로그 검색 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <Calendar size={14} className="mr-1" /> 기간
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>최근 1주일</option>
              <option>최근 1개월</option>
              <option>전체 기간</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <User size={14} className="mr-1" /> 주체 (관리자 ID)
            </label>
            <input
              type="text"
              placeholder="예: admin_kim"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <Database size={14} className="mr-1" /> 대상 테이블
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>전체</option>
              <option>USERS (회원)</option>
              <option>EXERCISES (운동)</option>
              <option>AI_MODELS (AI 모델)</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 transition duration-150 flex items-center justify-center">
              <Search size={18} className="mr-1" />
              로그 검색
            </button>
          </div>
        </div>
      </div>

      {/* 2. 로그 테이블 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          감사 로그 결과
        </h3>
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
                  대상 값
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  상세 내역
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {mockLogs.map((log) => (
                <tr
                  key={log.id}
                  className="hover:bg-gray-50 transition duration-100"
                >
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {log.timestamp}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                    {log.admin}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 font-mono">
                    {log.target}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full 
                      ${
                        log.action === "CREATE"
                          ? "bg-green-100 text-green-800"
                          : log.action === "UPDATE"
                          ? "bg-yellow-100 text-yellow-800"
                          : "bg-red-100 text-red-800"
                      }`}
                    >
                      {log.action}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-normal text-sm text-gray-500 max-w-lg">
                    {log.detail}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {/* 페이지네이션 (임시) */}
        <div className="mt-4 flex justify-between items-center text-sm text-gray-600">
          <span>총 105건의 로그 중 1-4 표시</span>
          <div className="flex space-x-1">
            <button className="px-3 py-1 border rounded-lg hover:bg-gray-100">
              이전
            </button>
            <button className="px-3 py-1 border rounded-lg bg-indigo-500 text-white">
              1
            </button>
            <button className="px-3 py-1 border rounded-lg hover:bg-gray-100">
              2
            </button>
            <button className="px-3 py-1 border rounded-lg hover:bg-gray-100">
              다음
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ActivityLogPage;
