import React, { useState, useEffect, useCallback } from "react"; // ⭐️ [MODIFIED] useCallback 추가
import axios from "axios";
import {
  FilterIcon,
  MailIcon,
  UserIcon,
  CheckCircleIcon,
} from "../components/IconLibrary.jsx";

/**
 * 5.4 InquiryManagementPage (GET /api/admin/inquiries - 158p)
 * ⭐️ [MODIFIED]
 * - App.js로부터 'draftReplies', 'filter', 'setFilter' props를 받아 사용
 * - 'filter' state를 App.js로 상향 이동 (State Hoisting)
 * - 'useEffect'는 마운트 시 'filter' prop 기준으로 데이터를 가져오도록 수정
 * - 'handleSearch'는 'fetchInquiries'를 호출하여 필터링된 데이터를 다시 가져옴
 * - fetchInquiries와 handleSearch를 useCallback으로 래핑
 */
const InquiryManagementPage = ({
  onReplyClick,
  draftReplies = {},
  filter,
  setFilter,
}) => {
  const [inquiries, setInquiries] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // ⭐️ [REMOVED] 내부 filter state 제거. App.js의 prop을 사용합니다.
  /*
  const [filter, setFilter] = useState({
    page: 1,
    inquiry_status: "전체", 
    category: "전체",
    keyword: "",
  });
  */

  // ⭐️ [MODIFIED] API 호출 함수를 useCallback으로 래핑 (filter 의존)
  const fetchInquiries = useCallback(async () => {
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

    console.log("Fetching inquiries with params:", params); // ⭐️ 디버깅용 로그

    try {
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
        params: params,
      });

      console.log("문의 내역 API 응답:", response.data);

      let inquiryList = [];

      if (response.data.success && response.data.data?.inquiries) {
        inquiryList = response.data.data.inquiries;
      } else if (response.data.inquiries) {
        inquiryList = response.data.inquiries;
      } else if (Array.isArray(response.data)) {
        inquiryList = response.data;
      } else {
        throw new Error("예상치 못한 응답 구조입니다.");
      }

      const processedInquiries = inquiryList.map((inquiry) => ({
        ...inquiry,
        status: inquiry.status || "처리중",
      }));

      setInquiries(processedInquiries);
    } catch (err) {
      console.error("문의 내역 API 오류:", err.response?.data || err.message);
      setError(
        err.response?.data?.message || "문의 내역을 불러오는 데 실패했습니다."
      );
      setInquiries([]);
    } finally {
      setIsLoading(false);
    }
  }, [filter]); // ⭐️ filter가 변경될 때마다 이 함수가 새로 생성됨

  // ⭐️ [MODIFIED] 마운트 시 현재 prop(filter) 기준으로 fetch
  useEffect(() => {
    // 마운트 시점의 fetchInquiries (초기 filter 값)를 호출
    fetchInquiries();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []); // ⭐️ 최초 1회만 실행 (의도적으로 fetchInquiries를 의존성에 추가하지 않음)

  // ⭐️ [REMOVED] handleReplyClickWithRefresh (App.js의 refreshKey가 처리)

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    // ⭐️ [MODIFIED] App.js의 state를 업데이트
    setFilter((prev) => ({ ...prev, [name]: value, page: 1 }));
  };

  // ⭐️ [MODIFIED] handleSearch를 useCallback으로 래핑 (fetchInquiries 의존)
  const handleSearch = useCallback(() => {
    // ⭐️ [MODIFIED] 현재 filter state 기준으로 다시 fetch
    // 이 시점의 fetchInquiries는 최신 filter를 반영하고 있음
    fetchInquiries();
  }, [fetchInquiries]); // ⭐️ fetchInquiries가 변경될 때마다 이 함수도 새로 생성

  const getStatusStyle = (status) => {
    if (status === "답변 완료" || status === "등록")
      return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  const getStatusText = (inquiry) => {
    const draftContent = draftReplies[inquiry.inquiry_id];
    if (draftContent && draftContent.trim() !== "") {
      return "등록";
    }

    // ⭐️ [MODIFIED] API 응답의 'status' 필드를 신뢰
    // 백엔드 API가 inquiry_status='등록'으로 필터링하면 '답변 완료' 문의만 보냄
    // 'status' 필드가 DTO에 없으므로, 'replies_detail' 유무로 판단해야 하나
    // 현재 코드는 'status'를 '처리중'으로 강제 주입하고 있음 (fetchInquiries)
    // -> 이 로직을 유지하되, draftReplies를 우선시

    // ⭐️ [FIX] 백엔드 DTO(158p)에 status가 없으므로, API 응답에 status 필드가 없을 수 있음
    // fetchInquiries에서 '처리중'으로 기본값을 설정한 것을 사용
    if (filter.inquiry_status === "등록") return "답변 완료";
    if (filter.inquiry_status === "미등록") return "처리중";

    // '전체' 조회 시
    // ⭐️ DTO(158p)에 답변 여부 필드가 없으므로, '전체' 조회 시
    // ⭐️ draft 상태가 아니면 '처리중'으로 표시되는 것은 현재 DTO의 한계입니다.
    return inquiry.status || "처리중"; // fetchInquiries에서 주입된 status
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">문의사항 관리</h2>

      {/* 필터 섹션 */}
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
              value={filter.inquiry_status} // ⭐️ prop filter 사용
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            >
              <option value="전체">전체</option>
              <option value="미등록">미등록 (처리중)</option>
              <option value="등록">등록 (답변 완료)</option>
            </select>
          </div>

          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 문의 유형
            </label>
            <select
              name="category"
              value={filter.category} // ⭐️ prop filter 사용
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
              value={filter.keyword} // ⭐️ prop filter 사용
              onChange={handleFilterChange}
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>

          <div className="space-y-1 self-end">
            <button
              onClick={handleSearch} // ⭐️ '문의 조회' 버튼
              disabled={isLoading}
              className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center disabled:bg-indigo-400"
            >
              <FilterIcon className="w-5 h-5 mr-1" />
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

      {/* 문의 목록 테이블 */}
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
            {filter.keyword ||
            filter.inquiry_status !== "전체" ||
            filter.category !== "전체"
              ? "필터 결과에 해당하는 문의가 없습니다."
              : "조회된 문의 내역이 없습니다."}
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
                {inquiries.map((inquiry) => {
                  const statusText = getStatusText(inquiry);
                  return (
                    <tr key={inquiry.inquiry_id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        #{inquiry.inquiry_id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                        {inquiry.category}
                      </td>
                      <td
                        className="px-6 py-4 whitespace-nowrap text-sm font-medium text-indigo-600 hover:text-indigo-800 cursor-pointer"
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
                            statusText
                          )}`}
                        >
                          {statusText}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium">
                        <button
                          onClick={() => onReplyClick(inquiry.inquiry_id)}
                          className={`p-1 rounded-full transition ${
                            statusText === "처리중"
                              ? "text-indigo-600 hover:bg-indigo-50"
                              : "text-green-600 hover:bg-green-50"
                          }`}
                          title="답변 등록/조회"
                        >
                          <CheckCircleIcon className="w-5 h-5" />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default InquiryManagementPage;
