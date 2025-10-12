import React from "react";
import { Search, User, Filter, Edit, Ban, Mail } from "lucide-react";

// Mock Data for Member Table
const mockMembers = [
  {
    id: 1001,
    loginId: "user_fit_001",
    nickname: "운동매니아1",
    email: "user01@g.com",
    role: "일반",
    status: "정상",
    mileage: 12500,
    lastActive: "2025-10-10",
  },
  {
    id: 1002,
    loginId: "pro_trainer",
    nickname: "프로트레이너",
    email: "trainer@g.com",
    role: "일반",
    status: "정상",
    mileage: 2500,
    lastActive: "2025-10-09",
  },
  {
    id: 1003,
    loginId: "sleep_user",
    nickname: "휴면계정",
    email: "sleep@g.com",
    role: "일반",
    status: "휴면",
    mileage: 0,
    lastActive: "2025-09-01",
  },
  {
    id: 1004,
    loginId: "banned_user",
    nickname: "문제사용자",
    email: "banned@g.com",
    role: "영구정지",
    status: "정지",
    mileage: 500,
    lastActive: "2025-10-08",
  },
];

const MemberManagementPage = ({ onDetailClick }) => {
  // onDetailClick prop 추가
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">회원 관리</h2>

      {/* 1. 필터 및 검색 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <Filter size={20} className="mr-2 text-indigo-500" />
          회원 검색 및 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <User size={14} className="mr-1" /> 아이디 / 닉네임
            </label>
            <input
              type="text"
              placeholder="검색 키워드 입력"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <Mail size={14} className="mr-1" /> 이메일
            </label>
            <input
              type="email"
              placeholder="이메일 주소 입력"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <Ban size={14} className="mr-1" /> 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500 focus:border-indigo-500">
              <option>전체</option>
              <option>정상</option>
              <option>휴면</option>
              <option>정지</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 transition duration-150 flex items-center justify-center">
              <Search size={18} className="mr-1" />
              회원 조회
            </button>
          </div>
        </div>
      </div>

      {/* 2. 회원 목록 테이블 영역 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <div className="flex justify-between items-center mb-4 border-b pb-2">
          <h3 className="text-xl font-semibold text-gray-800">
            총 {mockMembers.length}명의 회원
          </h3>
          <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 transition duration-150 flex items-center">
            <User size={18} className="mr-1" />
            신규 회원 추가 (관리자용)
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
                  마일리지
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  최근 활동일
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
              {mockMembers.map((member) => (
                <tr
                  key={member.id}
                  className="hover:bg-gray-50 transition duration-100 cursor-pointer"
                >
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {member.id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600">
                    {member.loginId}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                    {member.nickname}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {member.mileage.toLocaleString()} P
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {member.lastActive}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full 
                      ${
                        member.status === "정상"
                          ? "bg-green-100 text-green-800"
                          : member.status === "정지"
                          ? "bg-red-100 text-red-800"
                          : "bg-yellow-100 text-yellow-800"
                      }`}
                    >
                      {member.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium">
                    {/* 상세 관리 페이지로 이동 버튼 */}
                    <button
                      onClick={() => onDetailClick(member.id)} // ID를 가지고 상세 페이지로 이동
                      className="text-indigo-600 hover:text-indigo-900 transition duration-150 p-1 rounded-full hover:bg-indigo-50"
                    >
                      <Edit size={18} title="상세 정보 수정" />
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
            총 {mockMembers.length}명의 회원 중 1-{mockMembers.length} 표시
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

export default MemberManagementPage;
