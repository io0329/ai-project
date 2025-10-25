import React, { useState, useEffect } from "react";
import axios from "axios";
import { ModalLayout, InfoPill } from "./CommonUI.jsx";
import {
  XIcon,
  SendIcon,
  UserIcon,
  MailIcon,
  CalendarIcon,
  MessageSquareIcon,
} from "./IconLibrary.jsx";
// import { INQUIRY_LIST_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 4.3 문의사항 답변 및 상세 조회 모달 (GET: 159p, PUT: 170p)
 */
const InquiryReplyModal = ({ inquiryId, onClose, username }) => {
  const [inquiry, setInquiry] = useState(null);
  const [replyContent, setReplyContent] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [isReplied, setIsReplied] = useState(false);
  const [error, setError] = useState(null);

  // API 호출 함수: GET /api/admin/inquiries/{inquiryId} (159p)
  const fetchInquiryDetail = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/inquiries/${inquiryId}`;

    try {
      // **[API 연동 활성화]**
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.success && response.data.inquiry_detail) {
        const data = response.data.inquiry_detail; // 설계서 159p
        setInquiry(data);
        setReplyContent(data.replies_detail?.replied_content || "");
        setIsReplied(data.replies_detail ? true : false);
      } else {
        throw new Error(response.data.message || "문의 상세 정보 조회 실패");
      }
    } catch (err) {
      console.error("문의 상세 API 오류:", err.response?.data || err.message);
      setError("문의 상세 정보를 불러오는 데 실패했습니다.");
      setInquiry(null);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (inquiryId) {
      fetchInquiryDetail();
    }
  }, [inquiryId]);

  const handleReplySubmit = async () => {
    setError(null);
    if (!replyContent.trim()) {
      setError("답변 내용을 입력해주세요.");
      return;
    }

    // 답변 로직: PUT /api/admin/inquiries/{inquiryId} (170p)
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/inquiries/${inquiryId}`;
    const payload = {
      replied_content: replyContent, // 설계서 170p 필드
    };

    console.log(
      "Submitting reply (PUT /api/admin/inquiries/):",
      inquiryId,
      replyContent
    );

    try {
      // **[API 연동 활성화]**
      const response = await axios.put(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.success) {
        // 성공 시 상태 업데이트 및 재조회하여 최신 상태 반영
        await fetchInquiryDetail();
        setIsReplied(true);
        console.log("답변 등록 성공!");
      } else {
        throw new Error(response.data.message || "답변 등록 실패");
      }
    } catch (err) {
      console.error("답변 등록 API 오류:", err.response?.data || err.message);
      setError(
        "답변 등록에 실패했습니다: " +
          (err.response?.data?.message || err.message)
      );
    }
  };

  if (isLoading)
    return (
      <ModalLayout onClose={onClose} title="로딩 중...">
        <div className="text-center py-10 text-indigo-600 font-medium">
          문의 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  if (error || !inquiry)
    return (
      <ModalLayout onClose={onClose} title="오류 발생">
        <div className="text-center py-10 text-red-600 font-medium">
          {error || "문의 정보를 찾을 수 없습니다."}
          <button
            onClick={onClose}
            className="mt-4 px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition"
          >
            닫기
          </button>
        </div>
      </ModalLayout>
    );

  const getStatusStyle = (status) => {
    if (status === "답변 완료") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  // API 응답 구조 (160p)에 맞춘 데이터 접근
  const inquiryDetail = inquiry;
  const replyDetail = inquiry.replies_detail;
  const userInfo = inquiryDetail.user_info;

  // status가 명시되지 않은 경우, replies_detail 존재 여부로 판단
  const currentStatus = replyDetail ? "답변 완료" : "처리중";

  return (
    <ModalLayout
      onClose={onClose}
      title={`문의사항 답변 (ID: #${inquiry.inquiry_id})`}
    >
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        <div className="p-4 bg-gray-50 rounded-xl border border-gray-200 space-y-3">
          <div className="flex justify-between items-start border-b pb-2 mb-2">
            <h3 className="text-xl font-bold text-gray-800 flex-1">
              {inquiryDetail.title}
            </h3>
            <span
              className={`px-3 py-1 text-sm font-semibold rounded-full flex-shrink-0 ${getStatusStyle(
                currentStatus
              )}`}
            >
              {currentStatus}
            </span>
          </div>
          <div className="flex flex-wrap text-xs text-gray-600">
            <InfoPill
              icon={UserIcon}
              label="작성자"
              value={userInfo?.nickname || "N/A"}
            />
            <InfoPill
              icon={MailIcon}
              label="유형"
              value={inquiryDetail.category}
            />
            <InfoPill
              icon={CalendarIcon}
              label="접수일"
              value={inquiryDetail.created_at?.split(" ")[0]}
            />
          </div>
        </div>

        <div className="space-y-2">
          <h4 className="text-lg font-semibold text-gray-800 flex items-center">
            <MessageSquareIcon className="w-5 h-5 mr-2" /> 문의 내용
          </h4>
          <p className="p-4 bg-white border rounded-lg text-gray-700 whitespace-pre-wrap min-h-[100px] shadow-sm">
            {inquiryDetail.content}
          </p>
        </div>

        <div className="space-y-2 pt-4 border-t border-indigo-200">
          <h4 className="text-lg font-semibold text-indigo-700 flex items-center">
            <SendIcon className="w-5 h-5 mr-2" /> 관리자 답변
          </h4>
          <textarea
            rows="5"
            value={replyContent}
            onChange={(e) => setReplyContent(e.target.value)}
            placeholder={
              isReplied ? "답변 내용 수정" : "답변 내용을 입력해주세요..."
            }
            className="w-full border border-indigo-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white shadow-md"
          />
        </div>

        <div className="pt-2">
          {isReplied && replyDetail && (
            <div className="text-xs text-gray-500 mb-3 p-2 bg-indigo-50 rounded-lg border border-indigo-200">
              최종 답변 등록일:{" "}
              <span className="font-medium text-indigo-700">
                {replyDetail.replied_at}
              </span>{" "}
              | 작성 관리자:{" "}
              <span className="font-medium text-indigo-700">
                {replyDetail.admin_name || "N/A"}
              </span>
            </div>
          )}
          <div className="flex justify-end space-x-3">
            <button
              onClick={onClose}
              className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
            >
              <XIcon className="w-5 h-5 mr-1" /> 닫기
            </button>
            <button
              onClick={handleReplySubmit}
              disabled={!replyContent.trim()}
              className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition disabled:bg-indigo-400"
            >
              <SendIcon className="w-5 h-5 mr-1" />{" "}
              {currentStatus === "답변 완료" ? "답변 수정" : "답변 등록"}
            </button>
          </div>
        </div>
      </div>
    </ModalLayout>
  );
};

export default InquiryReplyModal;
