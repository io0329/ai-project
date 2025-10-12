import React, { useState, useEffect } from "react";
import {
  X,
  Mail,
  MessageSquare,
  User,
  Calendar,
  CornerDownLeft,
  Send,
} from "lucide-react";

// Mock Data (실제로는 API를 통해 가져와야 합니다.)
const mockInquiryData = {
  26: {
    id: 26,
    title: "마일리지 사용법 질문",
    category: "QNA",
    user: "프로트레이너 (user02)",
    userId: 1002,
    content:
      "마일리지를 어떻게 사용하고, 어떤 기준으로 적립되는지 궁금합니다. 유료 운동 해금 외에 다른 사용처가 있나요?",
    status: "처리중",
    date: "2025-10-07",
    reply: {
      admin: "미등록",
      content: "",
      date: "",
    },
  },
  25: {
    id: 25,
    title: "자세 분석 센서 오류 문의",
    category: "REPORT",
    user: "운동매니아1 (user01)",
    userId: 1001,
    content:
      "스쿼트 자세 분석 시 왼쪽 무릎 각도가 이상하게 측정됩니다. 영상 확인 부탁드립니다.",
    status: "답변 완료",
    date: "2025-10-05",
    reply: {
      admin: "김선호 (AI팀)",
      content:
        "안녕하세요. AI팀입니다. 해당 문제 확인 후, v2.1 모델에서 개선하도록 하겠습니다. 불편을 드려 죄송합니다.",
      date: "2025-10-06 09:00:00",
    },
  },
};

/**
 * 문의사항 상세 조회 및 답변 모달 (설계서 84페이지)
 * @param {number} inquiryId - 조회할 문의 ID
 * @param {function} onClose - 모달을 닫는 함수
 */
const InquiryReplyModal = ({ inquiryId, onClose }) => {
  const [inquiry, setInquiry] = useState(null);
  const [replyContent, setReplyContent] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [isReplied, setIsReplied] = useState(false); // 답변 완료 상태

  // 데이터 로딩 시뮬레이션
  useEffect(() => {
    setIsLoading(true);
    const data = mockInquiryData[inquiryId];
    if (data) {
      setInquiry(data);
      setReplyContent(data.reply.content);
      setIsReplied(data.status === "답변 완료");
    }
    setTimeout(() => setIsLoading(false), 500);
  }, [inquiryId]);

  const handleReplySubmit = () => {
    if (!replyContent.trim()) {
      console.log("답변 내용을 입력해주세요.");
      return;
    }

    // 실제: PUT /api/admin/inquiries/{inquiryId} 호출 로직
    console.log(
      "Submitting reply for inquiry:",
      inquiryId,
      "Content:",
      replyContent
    );

    // 답변 성공 시뮬레이션
    setInquiry((prev) => ({
      ...prev,
      status: "답변 완료",
      reply: {
        admin: "관리자 (채동원)", // 임시 관리자 이름
        content: replyContent,
        date: new Date().toLocaleString("ko-KR", { timeZone: "Asia/Seoul" }),
      },
    }));
    setIsReplied(true);
    // onClose(); // 답변 등록 후 모달 닫기
  };

  if (isLoading) {
    return (
      <ModalLayout onClose={onClose} title="문의 상세 조회">
        <div className="flex justify-center items-center h-40">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600"></div>
          <span className="ml-3 text-gray-600">문의 내역 로딩 중...</span>
        </div>
      </ModalLayout>
    );
  }

  if (!inquiry) {
    return (
      <ModalLayout onClose={onClose} title="오류">
        <div className="text-center p-4 text-red-500">
          문의 내역을 찾을 수 없습니다. (ID: {inquiryId})
        </div>
      </ModalLayout>
    );
  }

  const getStatusStyle = (status) => {
    if (status === "답변 완료") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  return (
    <ModalLayout onClose={onClose} title={`문의사항 답변 (ID: ${inquiry.id})`}>
      <div className="space-y-6">
        {/* 문의 제목 및 정보 */}
        <div className="p-4 bg-gray-50 rounded-xl border border-gray-200 space-y-3">
          <div className="flex justify-between items-start border-b pb-2 mb-2">
            <h3 className="text-xl font-bold text-gray-800 flex-1">
              {inquiry.title}
            </h3>
            <span
              className={`px-3 py-1 text-sm font-semibold rounded-full flex-shrink-0 ${getStatusStyle(
                inquiry.status
              )}`}
            >
              {inquiry.status}
            </span>
          </div>
          <div className="flex flex-wrap text-xs text-gray-600">
            <InfoPill icon={User} label="작성자" value={inquiry.user} />
            <InfoPill icon={Mail} label="유형" value={inquiry.category} />
            <InfoPill icon={Calendar} label="접수일" value={inquiry.date} />
          </div>
        </div>

        {/* 사용자 문의 내용 */}
        <div className="space-y-2">
          <h4 className="text-lg font-semibold text-gray-800 flex items-center">
            <MessageSquare className="w-5 h-5 mr-2 text-indigo-500" />
            문의 내용
          </h4>
          <p className="p-4 bg-white border rounded-lg text-gray-700 whitespace-pre-wrap min-h-[100px] shadow-sm">
            {inquiry.content}
          </p>
        </div>

        {/* 관리자 답변 영역 */}
        <div className="space-y-2 pt-4 border-t border-indigo-200">
          <h4 className="text-lg font-semibold text-indigo-700 flex items-center">
            <CornerDownLeft className="w-5 h-5 mr-2" />
            관리자 답변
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

        {/* 답변 현황 및 버튼 */}
        <div className="pt-2">
          {isReplied && (
            <div className="text-xs text-gray-500 mb-3 p-2 bg-indigo-50 rounded-lg border border-indigo-200">
              최종 답변 등록일:{" "}
              <span className="font-medium text-indigo-700">
                {inquiry.reply.date}
              </span>{" "}
              | 작성 관리자:{" "}
              <span className="font-medium text-indigo-700">
                {inquiry.reply.admin}
              </span>
            </div>
          )}
          <div className="flex justify-end space-x-3">
            <button
              onClick={onClose}
              className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
            >
              <X className="w-5 h-5 mr-1" />
              닫기
            </button>
            <button
              onClick={handleReplySubmit}
              className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
            >
              <Send className="w-5 h-5 mr-1" />
              {isReplied ? "답변 수정" : "답변 등록"}
            </button>
          </div>
        </div>
      </div>
    </ModalLayout>
  );
};

export default InquiryReplyModal;

// ================== Sub Components ==================

const ModalLayout = ({ children, onClose, title }) => (
  <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex justify-center items-start pt-10 sm:items-center sm:pt-0">
    <div
      className="bg-white rounded-xl shadow-2xl m-4 max-w-4xl w-full transform transition-all duration-300 ease-out"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="p-6 sm:p-8">
        <div className="flex justify-between items-center pb-4 border-b">
          <h2
            id="modal-title"
            className="text-xl font-extrabold text-indigo-700"
          >
            {title}
          </h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 transition p-1 rounded-full hover:bg-gray-100"
          >
            <X className="w-6 h-6" />
          </button>
        </div>
        <div className="mt-6">{children}</div>
      </div>
    </div>
  </div>
);

const InfoPill = ({ icon: Icon, label, value }) => (
  <div className="flex items-center mr-6">
    <Icon className="w-3 h-3 mr-1 text-gray-400" />
    <span className="font-medium mr-1">{label}:</span>
    <span className="font-semibold text-gray-800">{value}</span>
  </div>
);
