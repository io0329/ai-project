import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  FilterIcon,
  MailIcon,
  UserIcon,
  CheckCircleIcon,
} from "../components/IconLibrary.jsx";
// import { INQUIRY_LIST_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 5.4 InquiryManagementPage (GET /api/admin/inquiries - 158p)
 */
const InquiryManagementPage = ({ onReplyClick }) => {
  const [inquiries, setInquiries] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState({
    page: 1,
    inquiry_status: "전체",
    category: "전체",
    keyword: "",
  });

  // API 호출 함수: GET /api/admin/inquiries (158p)
  const fetchInquiries = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/inquiries";

    const params = {
      page: filter.page,
      inquiry_status:
        filter.inquiry_status === "전체" ? undefined : filter.inquiry_status,
      category: filter.category === "전체" ? undefined : filter.category,
      keyword: filter.keyword === "" ? undefined : filter.keyword,
    };

    // API 명세(158p)에는 category, inquiry_status, keyword만 명시되어 있으므로 search_type은 제외함

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: params,
      });

      if (response.data.success && response.data.data.inquiries) {
        setInquiries(response.data.data.inquiries); // 설계서 158p
      } else {
        throw new Error(response.data.message || "문의 내역 조회 실패");
      }
    } catch (err) {
      console.error("문의 내역 API 오류:", err.response?.data || err.message);
      setError("문의 내역을 불러오는 데 실패했습니다. (콘솔 확인)");
      setInquiries([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchInquiries();
  }, []);

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilter((prev) => ({ ...prev, [name]: value, page: 1 }));
  };

  const handleSearch = () => {
    fetchInquiries();
  };

  const getStatusStyle = (status) => {
    if (status === "답변 완료") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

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
            <select
              name="inquiry_status"
              value={filter.inquiry_status}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              <option value="전체">전체</option>
              <option value="처리중">처리중</option>
              <option value="답변 완료">답변 완료</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 문의 유형
            </label>
            <select
              name="category"
              value={filter.category}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              <option value="전체">전체</option>
              <option value="QNA">QNA</option>
              <option value="REPORT">REPORT</option>
              <option value="FEEDBACK">FEEDBACK</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <FilterIcon className="w-4 h-4 mr-1" /> 제목 검색
            </label>
            <input
              type="text"
              name="keyword"
              placeholder="제목 키워드 입력"
              value={filter.keyword}
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1 self-end">
            <button
              onClick={handleSearch}
              disabled={isLoading}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
            >
              <FilterIcon className="w-5 h-5 mr-1" />{" "}
              {isLoading ? "조회 중..." : "문의 조회"}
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
          문의 내역 ({inquiries.length}건)
        </h3>

        {isLoading && inquiries.length === 0 ? (
          <div className="text-center p-10 text-indigo-600 font-medium">
            문의 내역을 불러오는 중입니다...
          </div>
        ) : inquiries.length === 0 ? (
          <div className="text-center p-10 text-gray-500">
            조회된 문의 내역이 없습니다.
          </div>
        ) : (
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
                {inquiries.map((inquiry) => (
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
                      {inquiry.created_at?.split(" ")[0]}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-center text-sm">
                      <span
                        className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getStatusStyle(
                          inquiry.status
                        )}`}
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
        )}
        {/* TODO: 페이지네이션 로직 추가 */}
      </div>
    </div>
  );
};

export default InquiryManagementPage;
