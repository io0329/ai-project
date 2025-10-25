import React from "react";
import {
  FilterIcon,
  MailIcon,
  UserIcon,
  CheckCircleIcon,
} from "../components/IconLibrary.jsx";
import { INQUIRY_LIST_MOCK } from "../data/mockData.js";

/**
 * 5.4 InquiryManagementPage (GET /api/admin/inquiries - 158p, PUT /api/admin/inquiries/{inquiryId} - 170p)
 */
const InquiryManagementPage = ({ onReplyClick }) => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">문의사항 관리</h2>
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 문의 내역 검색
          및 필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <MailIcon className="w-4 h-4 mr-1" /> 답변 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>처리중</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 문의 유형
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>QNA</option>
              <option>REPORT</option>
            </select>
          </div>
          <div className="space-y-1 lg:col-span-2 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center">
              <FilterIcon className="w-5 h-5 mr-1" /> 문의 조회
            </button>
          </div>
        </div>
      </div>

      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          문의 내역 ({INQUIRY_LIST_MOCK.length}건)
        </h3>
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  ID
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  유형
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  제목
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  작성자
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  접수일
                </th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                  상태
                </th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                  답변
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {INQUIRY_LIST_MOCK.map((inquiry) => (
                <tr
                  key={inquiry.inquiry_id}
                  className="hover:bg-gray-50 cursor-pointer"
                >
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    #{inquiry.inquiry_id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                    {inquiry.category}
                  </td>
                  <td
                    className="px-6 py-4 whitespace-nowrap text-sm font-medium text-indigo-600"
                    onClick={() => onReplyClick(inquiry.inquiry_id)}
                  >
                    {inquiry.title}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {inquiry.user_nickname}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {inquiry.created_at.split(" ")[0]}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        inquiry.status === "답변 완료"
                          ? "bg-green-100 text-green-800"
                          : "bg-yellow-100 text-yellow-800"
                      }`}
                    >
                      {inquiry.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium">
                    <button
                      onClick={() => onReplyClick(inquiry.inquiry_id)}
                      className={`p-1 rounded-full transition ${
                        inquiry.status === "처리중"
                          ? "text-indigo-600 hover:bg-indigo-50"
                          : "text-green-600 hover:bg-green-50"
                      }`}
                      title="답변 등록/조회"
                    >
                      <CheckCircleIcon className="w-5 h-5" />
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

export default InquiryManagementPage;
