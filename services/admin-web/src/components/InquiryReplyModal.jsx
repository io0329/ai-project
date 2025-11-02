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

/**
 * 4.3 문의사항 답변 및 상세 조회 모달 (GET: 159p, PUT: 170p)
 * ⭐️ [MODIFIED]
 * - 답변 내용 변경 시 onReplyChange 콜백을 호출하여 부모(App.js)의 draftReplies 상태 업데이트
 * - 답변 등록/수정 성공 시 onClose(true)를 호출하여 모달을 닫고 부모 페이지 새로고침
 * - 답변 수정 실패 시 (백엔드 제한) 더 명확한 에러 메시지 표시
 */
const InquiryReplyModal = ({
  inquiryId,
  onClose,
  username,
  onReplyChange, // ⭐️ [ADD] 부모로부터 상태 변경 콜백 수신
}) => {
  const [inquiry, setInquiry] = useState(null);
  const [replyContent, setReplyContent] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [isReplied, setIsReplied] = useState(false);
  const [error, setError] = useState(null);
  const [isSaving, setIsSaving] = useState(false);

  // API 호출 함수: GET /api/admin/inquiries/{inquiryId} (159p)
  const fetchInquiryDetail = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/inquiries/${inquiryId}`;

    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("문의 상세 API 응답:", response.data);

      let inquiryDetail = null;

      if (response.data.success && response.data.inquiry_detail) {
        inquiryDetail = response.data.inquiry_detail;
      } else if (response.data.inquiry_detail) {
        inquiryDetail = response.data.inquiry_detail;
      } else if (response.data.data?.inquiry_detail) {
        inquiryDetail = response.data.data.inquiry_detail;
      } else {
        throw new Error("예상치 못한 응답 구조입니다.");
      }

      setInquiry(inquiryDetail);

      const hasReply =
        inquiryDetail.replies_detail !== null &&
        inquiryDetail.replies_detail !== undefined;

      setIsReplied(hasReply);

      if (hasReply && inquiryDetail.replies_detail.admin_info) {
        setReplyContent(
          inquiryDetail.replies_detail.admin_info.replied_content || ""
        );
      } else {
        setReplyContent("");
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
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [inquiryId]);

  const handleReplySubmit = async () => {
    setError(null);

    if (!replyContent.trim()) {
      setError("답변 내용을 입력해주세요.");
      return;
    }

    setIsSaving(true);

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/inquiries/${inquiryId}`;
    const payload = {
      replied_content: replyContent,
    };

    console.log("답변 등록/수정 요청:", payload);

    try {
      const response = await axios.put(API_URL, payload, {
        headers: { Authorization: `Bearer ${token}` },
      });

      console.log("답변 등록/수정 응답:", response.data);

      if (response.data.success) {
        // ⭐️ [MODIFIED] 성공 시 즉시 재조회 (필요시)
        // await fetchInquiryDetail(); // onClose(true)가 부모를 새로고침하므로 중복일 수 있음

        // ⭐️ [MODIFIED] alert 대신 onClose(true) 호출
        // alert("답변이 성공적으로 등록되었습니다.");

        // ⭐️ [MODIFIED] 부모 컴포넌트에 저장 성공 알림 (목록 새로고침용)
        onClose(true); // 모달을 닫고 부모 페이지(InquiryManagementPage) 새로고침
      } else {
        throw new Error(response.data.message || "답변 등록/수정 실패");
      }
    } catch (err) {
      console.error(
        "답변 등록/수정 API 오류:",
        err.response?.data || err.message
      );

      // ⭐️ [MODIFIED] 백엔드 오류 메시지(답변 수정 불가)를 사용자에게 더 명확하게 전달
      let errMsg = err.response?.data?.message || err.message;
      if (errMsg.includes("이미 답변이 등록된 문의")) {
        errMsg =
          "답변 수정에 실패했습니다. (서버에서 기존 답변 수정을 지원하지 않을 수 있습니다)";
      } else {
        errMsg = "답변 등록/수정에 실패했습니다: " + errMsg;
      }

      setError(errMsg);
    } finally {
      setIsSaving(false);
    }
  };

  // ⭐️ [ADD] 답변 내용 실시간 변경 핸들러
  const handleReplyChange = (e) => {
    const newContent = e.target.value;
    setReplyContent(newContent);

    // ⭐️ [ADD] 부모(App.js)에 변경된 내용을 알려 상태(draftReplies) 업데이트
    if (onReplyChange) {
      onReplyChange(inquiryId, newContent);
    }
  };

  const handleClose = () => {
    // ⭐️ [MODIFIED] 닫을 때 'isReplied' (저장된 상태) 또는 'replyContent' (작성 중인 상태) 여부 전달
    // 부모가 새로고침(refreshKey)을 결정함
    const didSaveOrWrite =
      isReplied || (replyContent && replyContent.trim() !== "");
    onClose(didSaveOrWrite);
  };

  if (isLoading)
    return (
      <ModalLayout onClose={() => onClose(false)} title="로딩 중...">
        <div className="text-center py-10 text-indigo-600 font-medium">
          문의 상세 정보를 불러오는 중입니다...
        </div>
      </ModalLayout>
    );

  if (error && !inquiry)
    return (
      <ModalLayout onClose={() => onClose(false)} title="오류 발생">
        <div className="text-center py-10 text-red-600 font-medium">
          {error}
          <button
            onClick={() => onClose(false)}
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

  const inquiryDetail = inquiry;
  const replyDetail = inquiry?.replies_detail;
  const userInfo = inquiryDetail?.user_info;

  const currentStatus = replyDetail ? "답변 완료" : "처리중";

  return (
    <ModalLayout
      onClose={handleClose}
      title={`문의사항 답변 (ID: #${inquiry.inquiry_id})`}
    >
      <div className="space-y-6">
        {error && (
          <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
            {error}
          </div>
        )}

        {isReplied && !isSaving && !error && (
          <div className="text-sm text-green-600 bg-green-50 p-3 rounded-lg border border-green-200 text-center">
            ✓ 답변이 등록되었습니다. (수정 가능)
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
            onChange={handleReplyChange} // ⭐️ [MODIFIED] 실시간 변경 핸들러
            placeholder={
              isReplied ? "답변 내용 수정" : "답변 내용을 입력해주세요..."
            }
            disabled={isSaving}
            className="w-full border border-indigo-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white shadow-md disabled:bg-gray-100"
          />
        </div>

        <div className="pt-2">
          {isReplied && replyDetail?.admin_info && (
            <div className="text-xs text-gray-500 mb-3 p-2 bg-indigo-50 rounded-lg border border-indigo-200">
              최종 답변 등록일:{" "}
              <span className="font-medium text-indigo-700">
                {replyDetail.admin_info.replied_at}
              </span>{" "}
              | 작성 관리자:{" "}
              <span className="font-medium text-indigo-700">
                {replyDetail.admin_info.admin_name || "N/A"}
              </span>
            </div>
          )}
          <div className="flex justify-end space-x-3">
            <button
              onClick={handleClose}
              className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              disabled={isSaving}
            >
              <XIcon className="w-5 h-5 mr-1" /> 닫기
            </button>
            <button
              onClick={handleReplySubmit}
              disabled={!replyContent.trim() || isSaving}
              className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition disabled:bg-indigo-400"
            >
              <SendIcon className="w-5 h-5 mr-1" />
              {isSaving
                ? "저장 중..."
                : currentStatus === "답변 완료"
                ? "답변 수정" // 버튼 텍스트는 '수정' 유지
                : "답변 등록"}
            </button>
          </div>
        </div>
      </div>
    </ModalLayout>
  );
};

export default InquiryReplyModal;
