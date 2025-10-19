import React, { useState, useEffect, useCallback } from "react";

// *******************************************************************
// 1. Icon Definitions (SVG for simplicity and single-file mandate)
// *******************************************************************
const HomeIcon = (p) => (
  <svg
    {...p}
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
    <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
    <polyline points="9 22 9 12 15 12 15 22" />
  </svg>
);
const BarChart2Icon = (p) => (
  <svg
    {...p}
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
    <line x1="18" x2="18" y1="20" y2="10" />
    <line x1="12" x2="12" y1="20" y2="4" />
    <line x1="6" x2="6" y1="20" y2="14" />
  </svg>
);
const LogsIcon = (p) => (
  <svg
    {...p}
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
    <rect width="18" height="18" x="3" y="3" rx="2" />
    <path d="M7 11h8" />
    <path d="M7 15h6" />
    <path d="M7 7h10" />
  </svg>
);
const UsersIcon = (p) => (
  <svg
    {...p}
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
    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
  </svg>
);
const DumbbellIcon = (p) => (
  <svg
    {...p}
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
const MessageSquareIcon = (p) => (
  <svg
    {...p}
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
    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
  </svg>
);
const CpuIcon = (p) => (
  <svg
    {...p}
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
    <rect width="16" height="16" x="4" y="4" rx="2" />
    <rect width="6" height="6" x="9" y="9" rx="1" />
    <path d="M15 2V4" />
    <path d="M15 20v2" />
    <path d="M2 15h2" />
    <path d="M2 9h2" />
    <path d="M20 15h2" />
    <path d="M20 9h2" />
    <path d="M9 2v2" />
    <path d="M9 20v2" />
  </svg>
);
const BellIcon = (p) => (
  <svg
    {...p}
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
    <path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
    <path d="M10.375 22h3.25" />
    <path d="M12 22a2 2 0 0 0 2-2H10a2 0 0 0 2 2z" />
  </svg>
);
const LogOutIcon = (p) => (
  <svg
    {...p}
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
    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
    <polyline points="16 17 21 12 16 7" />
    <line x1="21" x2="9" y1="12" y2="12" />
  </svg>
);
const UserIcon = (p) => (
  <svg
    {...p}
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
    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
  </svg>
);
const LockIcon = (p) => (
  <svg
    {...p}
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
    <rect width="18" height="11" x="3" y="11" rx="2" ry="2" />
    <path d="M7 11V7a5 5 0 0 1 10 0v4" />
  </svg>
);
const FilterIcon = (p) => (
  <svg
    {...p}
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
const EditIcon = (p) => (
  <svg
    {...p}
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
const Trash2Icon = (p) => (
  <svg
    {...p}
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
const MailIcon = (p) => (
  <svg
    {...p}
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
    <rect width="20" height="16" x="2" y="4" rx="2" />
    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
  </svg>
);
const CheckCircleIcon = (p) => (
  <svg
    {...p}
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
    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
    <path d="m9 11 3 3L22 4" />
  </svg>
);
const XIcon = (p) => (
  <svg
    {...p}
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
    <path d="M18 6 6 18" />
    <path d="m6 6 12 12" />
  </svg>
);
const SaveIcon = (p) => (
  <svg
    {...p}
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
    <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z" />
    <polyline points="17 21 17 13 7 13 7 21" />
    <polyline points="7 3 7 8 15 8" />
  </svg>
);
const SlashIcon = (p) => (
  <svg
    {...p}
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
    <circle cx="12" cy="12" r="10" />
    <line x1="4.93" x2="19.07" y1="19.07" y2="4.93" />
  </svg>
);
const CalendarIcon = (p) => (
  <svg
    {...p}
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
    <rect width="18" height="18" x="3" y="4" rx="2" ry="2" />
    <line x1="16" x2="16" y1="2" y2="6" />
    <line x1="8" x2="8" y1="2" y2="6" />
    <line x1="3" x2="21" y1="10" y2="10" />
  </svg>
);
const ZapIcon = (p) => (
  <svg
    {...p}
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
const VideoIcon = (p) => (
  <svg
    {...p}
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
    <path d="m22 8-6 4 6 4V8Z" />
    <rect width="14" height="12" x="2" y="6" rx="2" ry="2" />
  </svg>
);
const FileTextIcon = (p) => (
  <svg
    {...p}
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
    <path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" />
    <path d="M14 2v4a2 2 0 0 0 2 2h4" />
    <line x1="10" x2="14" y1="12" y2="12" />
    <line x1="10" x2="14" y1="16" y2="16" />
  </svg>
);
const SendIcon = (p) => (
  <svg
    {...p}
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
    <path d="m22 2-7 20-4-9-9-4Z" />
    <path d="M22 2 11 13" />
  </svg>
);
const PlusIcon = (p) => (
  <svg
    {...p}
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
const GaugeIcon = (p) => (
  <svg
    {...p}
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
    <path d="M12 18S7 16 7 12V4" />
    <path d="M12 18S17 16 17 12V4" />
    <path d="M8 12h8" />
    <path d="M12 18v-6" />
    <path d="M4 12h16" />
  </svg>
);
const UploadIcon = (p) => (
  <svg
    {...p}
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
    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
    <polyline points="17 8 12 3 7 8" />
    <line x1="12" x2="12" y1="3" y2="15" />
  </svg>
);
const CheckIcon = (p) => (
  <svg
    {...p}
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
    <path d="M20 6 9 17l-5-5" />
  </svg>
);

// *******************************************************************
// 2. Mock Data (설계서 API 명세 153p ~ 162p 기반)
// *******************************************************************

// 2.1 대시보드 (153p) - API 필드 4개에 맞춤
const DASHBOARD_MOCK = {
  total_users: 1502,
  new_signups_today: 12,
  pending_inquiries: 4,
  total_exercises_served: 20,
};

// 2.2 회원 목록 (154p) - 상세 정보 필드 반영 (155p)
const MEMBER_LIST_MOCK = [
  {
    user_id: 1001,
    login_id: "user_fit_001",
    nickname: "운동매니아1",
    email: "user01@g.com",
    birth_date: "1990-05-15",
    sex: 0,
    balance_mileage: 12500,
    created_at: "2025-10-01 10:00:00",
    updated_at: "2025-10-05 14:20:00",
    role: "일반",
    status: "정상",
  },
  {
    user_id: 1002,
    login_id: "pro_trainer",
    nickname: "프로트레이너",
    email: "trainer@g.com",
    birth_date: "1988-11-20",
    sex: 1,
    balance_mileage: 2500,
    created_at: "2025-10-01 10:00:02",
    updated_at: "2025-10-05 14:20:00",
    role: "일반",
    status: "정상",
  },
  {
    user_id: 1003,
    login_id: "sleep_user",
    nickname: "휴면계정",
    email: "sleep@g.com",
    birth_date: "1995-09-01",
    sex: 0,
    balance_mileage: 0,
    created_at: "2025-09-01 12:00:00",
    updated_at: "2025-10-05 14:20:00",
    role: "일반",
    status: "휴면",
  },
  {
    user_id: 1004,
    login_id: "banned_user",
    nickname: "문제사용자",
    email: "banned@g.com",
    birth_date: "2000-01-01",
    sex: 1,
    balance_mileage: 500,
    created_at: "2025-10-08 10:00:00",
    updated_at: "2025-10-05 14:20:00",
    role: "영구정지",
    status: "정지",
  },
];

// 2.3 운동 목록 (156p)
const EXERCISE_LIST_MOCK = [
  {
    exercise_id: 1,
    name: "스쿼트",
    category: "서서",
    price_mileage: 0,
    ai_model_id: 15,
    ai_model_version: "v1.1.0",
    status: "사용 중",
    description:
      "대표적인 하체 운동으로 허벅지, 엉덩이 근육 강화에 효과적입니다.",
    sample_video_url: "https://youtube.com/squat_sample",
  },
  {
    exercise_id: 2,
    name: "플랭크",
    category: "엎드린",
    price_mileage: 0,
    ai_model_id: 16,
    ai_model_version: "v1.0.0",
    status: "사용 중",
    description: "코어 근육을 단련하는 대표적인 운동입니다.",
    sample_video_url: "https://youtube.com/plank_sample",
  },
  {
    exercise_id: 3,
    name: "크로스 런지",
    category: "서서",
    price_mileage: 1000,
    ai_model_id: 18,
    ai_model_version: "v1.0.0",
    status: "사용 중",
    description: "다리를 교차하며 진행하는 런지 변형 운동입니다.",
    sample_video_url: "https://youtube.com/crosslunge_sample",
  },
  {
    exercise_id: 4,
    name: "Y-Exercise",
    category: "서서",
    price_mileage: 5000,
    ai_model_id: 19,
    ai_model_version: "v0.9.0",
    status: "대기",
    description: "어깨와 등 근육을 강화하는 운동입니다.",
    sample_video_url: "https://youtube.com/yexercise_sample",
  },
];

// 2.4 문의 목록 (158p)
const INQUIRY_LIST_MOCK = [
  {
    inquiry_id: 25,
    title: "자세 분석 센서 오류 문의",
    category: "REPORT",
    user_nickname: "운동매니아1",
    created_at: "2025-10-05 11:20:00",
    status: "답변 완료",
    content:
      "스쿼트 자세 분석 시 왼쪽 무릎 각도가 이상하게 측정됩니다. 영상 확인 부탁드립니다.",
    reply: {
      admin_name: "김선호 (AI팀)",
      replied_content:
        "안녕하세요. AI팀입니다. 해당 문제 확인 후, v2.1 모델에서 개선하도록 하겠습니다. 불편을 드려 죄송합니다.",
      replied_at: "2025-10-06 09:00:00",
    },
  },
  {
    inquiry_id: 26,
    title: "마일리지 사용법 질문",
    category: "QNA",
    user_nickname: "프로트레이너",
    created_at: "2025-10-07 18:00:00",
    status: "처리중",
    content:
      "마일리지를 어떻게 사용하고, 어떤 기준으로 적립되는지 궁금합니다. 유료 운동 해금 외에 다른 사용처가 있나요?",
  },
  {
    inquiry_id: 27,
    title: "튜토리얼 영상 끊김 현상",
    category: "FEEDBACK",
    user_nickname: "문제사용자",
    created_at: "2025-10-08 10:00:00",
    status: "답변 완료",
    content: "모바일 앱에서 튜토리얼 영상이 자주 끊기는 현상이 있습니다.",
    reply: {
      admin_name: "채동원",
      replied_content:
        "영상 인코딩 품질을 개선하여 재배포 완료했습니다. 이용에 불편을 드려 죄송합니다.",
      replied_at: "2025-10-09 10:00:00",
    },
  },
  {
    inquiry_id: 28,
    title: "새로운 운동 추가 요청",
    category: "FEEDBACK",
    user_nickname: "헬스보이",
    created_at: "2025-10-12 10:00:00",
    status: "처리중",
    content: "푸시업 변형 동작을 추가해 주시면 좋을 것 같습니다.",
  },
];

// 2.5 활동 로그 (162p)
const ACTIVITY_LOG_MOCK = [
  {
    log_id: 105,
    admin_id: "admin_kim",
    admin_name: "김선호",
    target_table: "AI_MODELS",
    action: "CREATE",
    comment: "Squat v1.2.0 모델 생성",
    edited_at: "2025-10-10 14:30:00",
  },
  {
    log_id: 104,
    admin_id: "admin_chae",
    admin_name: "채동원",
    target_table: "EXERCISES",
    action: "UPDATE",
    comment: "런지 마일리지 가격 1000P로 변경",
    edited_at: "2025-10-10 10:05:00",
  },
  {
    log_id: 103,
    admin_id: "admin_lee",
    admin_name: "이준우",
    target_table: "USERS",
    action: "ROLE_CHANGE",
    comment: "user045 계정 영구 정지",
    edited_at: "2025-10-09 18:00:00",
  },
];

// 2.6 AI 모델 목록 (173p)
const AI_MODEL_LIST_MOCK = [
  {
    id: 18,
    exercise_name: "cross_lunge",
    version: "1.0.0",
    f1_macro: 0.982,
    created_at: "2025-10-11 16:30:00",
    status: "운영 중",
  },
  {
    id: 15,
    exercise_name: "squat",
    version: "1.1.0",
    f1_macro: 0.987,
    created_at: "2025-10-10 14:00:00",
    status: "운영 중",
  },
  {
    id: 12,
    exercise_name: "squat",
    version: "1.0.0",
    f1_macro: 0.975,
    created_at: "2025-10-09 11:00:00",
    status: "대기",
  },
];

// *******************************************************************
// 3. Common Components: ModalLayout & DetailItem
// *******************************************************************

/**
 * 범용 모달 레이아웃 컴포넌트
 */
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
            <XIcon className="w-6 h-6" />
          </button>
        </div>
        <div className="mt-6">{children}</div>
      </div>
    </div>
  </div>
);

/**
 * 상세 정보 항목 컴포넌트 (수정 가능/불가능)
 */
const DetailItem = ({
  icon: Icon,
  label,
  value,
  name,
  isEditing,
  onChange,
  type = "text",
  readOnly = false,
  isSelect = false,
  options = [],
}) => (
  <div className="flex items-center space-x-4 p-2 bg-gray-50 rounded-lg">
    <Icon className="w-5 h-5 text-indigo-500 flex-shrink-0" />
    <span className="text-xs font-medium text-gray-500 w-24">{label}</span>
    {isEditing && !readOnly ? (
      isSelect ? (
        <select
          name={name}
          value={value}
          onChange={onChange}
          className="w-full border border-gray-300 rounded-lg p-1.5 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white"
        >
          {options.map((opt) => (
            <option key={opt} value={opt}>
              {opt}
            </option>
          ))}
        </select>
      ) : (
        <input
          type={type}
          name={name}
          // type=number일 경우, value가 string이 아닌 숫자로 전달되어야 함.
          value={
            type === "number" && !isNaN(value) ? Number(value) : value || ""
          }
          onChange={(e) => {
            const val =
              type === "number" ? Number(e.target.value) : e.target.value;
            onChange({ target: { name: e.target.name, value: val } });
          }}
          className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 text-base transition"
        />
      )
    ) : (
      <span className="font-semibold text-gray-800 flex-1 truncate">
        {value || "정보 없음"}
      </span>
    )}
  </div>
);

/**
 * 4.1 회원 상세 정보 조회 및 수정 모달 (PUT /api/admin/users/{userId} - 168p)
 */
const MemberDetailModal = ({ memberId, onClose }) => {
  const [member, setMember] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // 데이터 로딩 시뮬레이션: GET /api/admin/users/{userId} (155p) - 상세 필드 반영
  useEffect(() => {
    setIsLoading(true);
    const data = MEMBER_LIST_MOCK.find((m) => m.user_id === memberId);
    if (data) {
      setMember(data);
      // 마일리지의 경우 숫자형으로 유지
      setFormData({ ...data, balance_mileage: data.balance_mileage });
    }
    setTimeout(() => setIsLoading(false), 500);
  }, [memberId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = () => {
    // 저장 로직: PUT /api/admin/users/{userId} (168p)
    console.log("Saving member data (PUT /api/admin/users/):", formData);
    setMember(formData);
    setIsEditing(false);
  };

  if (isLoading || !member)
    return <ModalLayout onClose={onClose} title="로딩 중..." />;

  const getStatusStyle = (status) => {
    if (status === "정상") return "bg-green-100 text-green-800";
    if (status === "정지" || status === "영구정지")
      return "bg-red-100 text-red-800";
    return "bg-yellow-100 text-yellow-800";
  };

  // Sex: 0 (남자), 1 (여자) -> 표시용 변환
  const sexOptions = ["남자", "여자"];
  const currentSex =
    member.sex === 0 ? "남자" : member.sex === 1 ? "여자" : "미지정";
  const displaySex =
    formData.sex === 0 ? "남자" : formData.sex === 1 ? "여자" : "미지정";

  return (
    <ModalLayout
      onClose={onClose}
      title={`회원 상세 관리 (ID: ${member.user_id})`}
    >
      <div className="space-y-6">
        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800">
            {member.nickname} ({member.login_id})
          </h3>
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              member.status
            )}`}
          >
            {member.status}
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          {/* 닉네임, 이메일, 마일리지 */}
          <DetailItem
            icon={UserIcon}
            label="닉네임"
            value={formData.nickname}
            name="nickname"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={MailIcon}
            label="이메일"
            value={member.email || "N/A"}
            readOnly={true}
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 잔액 (P)"
            value={
              isEditing
                ? formData.balance_mileage
                : formData.balance_mileage?.toLocaleString()
            }
            name="balance_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          {/* 추가된 상세 필드: 생년월일, 성별 (birth_date, sex) */}
          <DetailItem
            icon={CalendarIcon}
            label="생년월일"
            value={formData.birth_date}
            name="birth_date"
            isEditing={isEditing}
            onChange={handleChange}
          />
          <DetailItem
            icon={UserIcon}
            label="성별"
            value={isEditing ? displaySex : currentSex}
            name="sex"
            isEditing={isEditing}
            onChange={(e) => {
              const selectedSex = e.target.value === "남자" ? 0 : 1;
              handleChange({ target: { name: "sex", value: selectedSex } });
            }}
            isSelect={isEditing}
            options={sexOptions}
            readOnly={!isEditing}
          />

          {/* 가입일, 수정일 (readOnly) */}
          <DetailItem
            icon={CalendarIcon}
            label="가입일"
            value={member.created_at?.split(" ")[0]}
            readOnly={true}
          />
          <DetailItem
            icon={CalendarIcon}
            label="수정일"
            value={member.updated_at?.split(" ")[0]}
            readOnly={true}
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <UserIcon className="w-5 h-5 mr-2" /> 계정 상태 및 역할 관리
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <DetailItem
                icon={FilterIcon}
                label="상태 (Status)"
                value={formData.status}
                name="status"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={["정상", "휴면", "정지", "영구정지"]}
              />
              <DetailItem
                icon={FilterIcon}
                label="역할 (Role)"
                value={formData.role}
                name="role"
                isEditing={isEditing}
                onChange={handleChange}
                isSelect={true}
                options={["일반", "트레이너", "관리자", "영구정지"]}
              />
            </div>
          </div>
        </div>

        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(member);
                }}
                className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              >
                <SlashIcon className="w-5 h-5 mr-1" /> 취소
              </button>
              <button
                onClick={handleSave}
                className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
              >
                <SaveIcon className="w-5 h-5 mr-1" /> 수정 내용 저장
              </button>
            </>
          ) : (
            <button
              onClick={() => setIsEditing(true)}
              className="flex items-center px-4 py-2 bg-green-500 text-white font-medium rounded-lg shadow-md hover:bg-green-600 transition"
            >
              <EditIcon className="w-5 h-5 mr-1" /> 수정 모드
            </button>
          )}
        </div>
      </div>
    </ModalLayout>
  );
};

/**
 * 4.2 운동 상세 정보 조회 및 수정 모달 (PUT /api/admin/exercises/{exerciseId} - 169p)
 */
const ExerciseDetailModal = ({ exerciseId, onClose }) => {
  const [exercise, setExercise] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({});
  const [isLoading, setIsLoading] = useState(true);

  // 데이터 로딩 시뮬레이션: GET /api/admin/exercises/{exerciseId} (157p)
  useEffect(() => {
    setIsLoading(true);
    const data = EXERCISE_LIST_MOCK.find((e) => e.exercise_id === exerciseId);
    if (data) {
      setExercise(data);
      setFormData(data);
    }
    setTimeout(() => setIsLoading(false), 500);
  }, [exerciseId]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = () => {
    // 저장 로직: PUT /api/admin/exercises/{exerciseId} (169p)
    console.log("Saving exercise data (PUT /api/admin/exercises/):", formData);
    setExercise(formData);
    setIsEditing(false);
  };

  if (isLoading || !exercise)
    return <ModalLayout onClose={onClose} title="로딩 중..." />;

  const getStatusStyle = (status) => {
    if (status === "사용 중") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  return (
    <ModalLayout
      onClose={onClose}
      title={`운동 상세 관리 (ID: ${exercise.exercise_id})`}
    >
      <div className="space-y-6">
        <div className="flex justify-between items-center border-b pb-4">
          <h3 className="text-2xl font-bold text-gray-800 flex items-center">
            <DumbbellIcon className="w-7 h-7 mr-3 text-indigo-600" />
            {exercise.name}
          </h3>
          <span
            className={`px-3 py-1 text-sm font-semibold rounded-full ${getStatusStyle(
              exercise.status
            )}`}
          >
            {exercise.status}
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4 text-sm">
          <DetailItem
            icon={FileTextIcon}
            label="분류 (Category)"
            value={formData.category}
            name="category"
            isEditing={isEditing}
            onChange={handleChange}
            isSelect={true}
            options={["서서", "엎드린", "누운"]}
          />
          <DetailItem
            icon={ZapIcon}
            label="마일리지 비용 (P)"
            value={
              isEditing
                ? formData.price_mileage
                : formData.price_mileage?.toLocaleString()
            }
            name="price_mileage"
            isEditing={isEditing}
            onChange={handleChange}
            type="number"
          />

          <div className="md:col-span-2 space-y-4 pt-4 border-t">
            <h4 className="text-lg font-semibold text-indigo-600 flex items-center">
              <CpuIcon className="w-5 h-5 mr-2" /> AI 모델 정보
            </h4>
            <div className="grid grid-cols-2 gap-4">
              <DetailItem
                icon={CpuIcon}
                label="모델 ID"
                value={exercise.ai_model_id}
                readOnly={true}
              />
              <DetailItem
                icon={CpuIcon}
                label="버전"
                value={exercise.ai_model_version}
                readOnly={true}
              />
            </div>
          </div>

          <div className="md:col-span-2 space-y-1 mt-4">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <FileTextIcon className="w-4 h-4 mr-1 text-indigo-500" /> 운동
              상세 설명 (Description)
            </label>
            {isEditing ? (
              <textarea
                name="description"
                rows="4"
                value={formData.description}
                onChange={handleChange}
                className="w-full border border-gray-300 rounded-lg p-3 text-sm focus:ring-indigo-500 focus:border-indigo-500"
              />
            ) : (
              <p className="p-3 bg-gray-50 rounded-lg text-gray-700 whitespace-pre-wrap">
                {exercise.description}
              </p>
            )}
          </div>

          <DetailItem
            icon={VideoIcon}
            label="시연 영상 URL"
            value={formData.sample_video_url}
            name="sample_video_url"
            isEditing={isEditing}
            onChange={handleChange}
            type="url"
          />
        </div>

        <div className="flex justify-end space-x-3 pt-6 border-t">
          {isEditing ? (
            <>
              <button
                onClick={() => {
                  setIsEditing(false);
                  setFormData(exercise);
                }}
                className="flex items-center px-4 py-2 bg-gray-300 text-gray-800 font-medium rounded-lg hover:bg-gray-400 transition"
              >
                <SlashIcon className="w-5 h-5 mr-1" /> 취소
              </button>
              <button
                onClick={handleSave}
                className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
              >
                <SaveIcon className="w-5 h-5 mr-1" /> 수정 내용 저장
              </button>
            </>
          ) : (
            <button
              onClick={() => setIsEditing(true)}
              className="flex items-center px-4 py-2 bg-green-500 text-white font-medium rounded-lg shadow-md hover:bg-green-600 transition"
            >
              <EditIcon className="w-5 h-5 mr-1" /> 수정 모드
            </button>
          )}
        </div>
      </div>
    </ModalLayout>
  );
};

/**
 * 4.3 문의사항 답변 및 상세 조회 모달 (PUT /api/admin/inquiries/{inquiryId} - 170p)
 */
const InquiryReplyModal = ({ inquiryId, onClose, username }) => {
  const [inquiry, setInquiry] = useState(null);
  const [replyContent, setReplyContent] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [isReplied, setIsReplied] = useState(false);

  // 데이터 로딩 시뮬레이션: GET /api/admin/inquiries/{inquiryId} (159p)
  useEffect(() => {
    setIsLoading(true);
    const data = INQUIRY_LIST_MOCK.find((i) => i.inquiry_id === inquiryId);
    if (data) {
      setInquiry(data);
      setReplyContent(data.reply?.replied_content || "");
      setIsReplied(data.status === "답변 완료");
    }
    setTimeout(() => setIsLoading(false), 500);
  }, [inquiryId]);

  const handleReplySubmit = () => {
    if (!replyContent.trim()) {
      console.log("답변 내용을 입력해주세요.");
      return;
    }

    // 답변 로직: PUT /api/admin/inquiries/{inquiryId} (170p)
    console.log(
      "Submitting reply (PUT /api/admin/inquiries/):",
      inquiryId,
      replyContent
    );

    // 답변 성공 시뮬레이션
    setInquiry((prev) => ({
      ...prev,
      status: "답변 완료",
      reply: {
        admin_name: username,
        replied_content: replyContent,
        replied_at: new Date().toLocaleString("ko-KR", {
          timeZone: "Asia/Seoul",
        }),
      },
    }));
    setIsReplied(true);
  };

  if (isLoading || !inquiry)
    return <ModalLayout onClose={onClose} title="로딩 중..." />;

  const getStatusStyle = (status) => {
    if (status === "답변 완료") return "bg-green-100 text-green-800";
    return "bg-yellow-100 text-yellow-800";
  };

  const InfoPill = ({ icon: Icon, label, value }) => (
    <div className="flex items-center mr-6">
      <Icon className="w-3 h-3 mr-1 text-gray-400" />
      <span className="font-medium mr-1">{label}:</span>
      <span className="font-semibold text-gray-800">{value}</span>
    </div>
  );

  return (
    <ModalLayout
      onClose={onClose}
      title={`문의사항 답변 (ID: #${inquiry.inquiry_id})`}
    >
      <div className="space-y-6">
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
            <InfoPill
              icon={UserIcon}
              label="작성자"
              value={inquiry.user_nickname}
            />
            <InfoPill icon={MailIcon} label="유형" value={inquiry.category} />
            <InfoPill
              icon={CalendarIcon}
              label="접수일"
              value={inquiry.created_at?.split(" ")[0]}
            />
          </div>
        </div>

        <div className="space-y-2">
          <h4 className="text-lg font-semibold text-gray-800 flex items-center">
            <MessageSquareIcon className="w-5 h-5 mr-2 text-indigo-500" /> 문의
            내용
          </h4>
          <p className="p-4 bg-white border rounded-lg text-gray-700 whitespace-pre-wrap min-h-[100px] shadow-sm">
            {inquiry.content}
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
          {isReplied && (
            <div className="text-xs text-gray-500 mb-3 p-2 bg-indigo-50 rounded-lg border border-indigo-200">
              최종 답변 등록일:{" "}
              <span className="font-medium text-indigo-700">
                {inquiry.reply?.replied_at}
              </span>{" "}
              | 작성 관리자:{" "}
              <span className="font-medium text-indigo-700">
                {inquiry.reply?.admin_name}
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
              className="flex items-center px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow-md hover:bg-indigo-700 transition"
            >
              <SendIcon className="w-5 h-5 mr-1" />{" "}
              {isReplied ? "답변 수정" : "답변 등록"}
            </button>
          </div>
        </div>
      </div>
    </ModalLayout>
  );
};

// *******************************************************************
// 5. Page Components (설계서 75p ~ 86p 기반)
// *******************************************************************

/**
 * 5.1 DashboardPage (GET /api/admin/dashboard - 153p)
 */
const DashboardPage = ({ onPageChange }) => {
  // 설계서 API 필드 4개에 엄격하게 맞춘 KPI 데이터
  const KPI_DATA = [
    {
      title: "총 회원수",
      value: `${DASHBOARD_MOCK.total_users}명`,
      change: `+${DASHBOARD_MOCK.new_signups_today}`,
      icon: UsersIcon,
      color: "text-blue-600",
      trend: "up",
    },
    {
      title: "오늘 신규 가입",
      value: `${DASHBOARD_MOCK.new_signups_today}명`,
      change: `+${DASHBOARD_MOCK.new_signups_today}`,
      icon: UsersIcon,
      color: "text-green-600",
      trend: "up",
    },
    {
      title: "총 운동 실행 수",
      value: `${DASHBOARD_MOCK.total_exercises_served.toLocaleString()}회`,
      change: "+20",
      icon: DumbbellIcon,
      color: "text-indigo-600",
      trend: "up",
    },
    {
      title: "처리 대기 문의",
      value: `${DASHBOARD_MOCK.pending_inquiries}건`,
      change: "0",
      icon: MessageSquareIcon,
      color: "text-yellow-600",
      trend: "neutral",
    },
  ];

  const KpiCard = ({ title, value, change, icon: Icon, color, trend }) => (
    <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-gray-500">{title}</p>
        <Icon className={`w-6 h-6 ${color}`} />
      </div>
      <p className="text-3xl font-bold text-gray-900 mt-1">{value}</p>
      <div className="flex items-center mt-3 text-sm">
        <span
          className={`font-semibold ${
            trend === "up"
              ? "text-green-600"
              : trend === "down"
              ? "text-red-600"
              : "text-gray-600"
          }`}
        >
          {change} (오늘)
        </span>
      </div>
    </div>
  );

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">관리자 대시보드</h2>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {KPI_DATA.map((kpi, index) => (
          <KpiCard key={index} {...kpi} />
        ))}
      </div>

      <div className="grid grid-cols-1 gap-6">
        <div className="bg-white p-6 rounded-xl shadow-lg border border-gray-100">
          <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
            최근 미처리 문의
          </h3>
          <ul className="space-y-3">
            {INQUIRY_LIST_MOCK.filter((i) => i.status === "처리중")
              .slice(0, 3)
              .map((item, index) => (
                <li
                  key={index}
                  className="flex justify-between items-center text-sm text-gray-700 hover:bg-gray-50 p-2 rounded-lg transition duration-150 cursor-pointer"
                  onClick={() => onPageChange("InquiryManagement")}
                >
                  <span>
                    [{item.category}] {item.title}
                  </span>
                  <span className="text-xs text-yellow-600 font-medium bg-yellow-100 px-2 py-1 rounded-full">
                    대기
                  </span>
                </li>
              ))}
          </ul>
          <button
            className="mt-4 w-full text-center text-indigo-600 text-sm font-medium hover:text-indigo-800 transition duration-150"
            onClick={() => onPageChange("InquiryManagement")}
          >
            전체 문의사항 관리 &gt;
          </button>
        </div>
      </div>
    </div>
  );
};

/**
 * 5.2 MemberManagementPage (GET /api/admin/users - 154p, PUT /api/admin/users/{userId} - 168p)
 */
const MemberManagementPage = ({ onDetailClick }) => {
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">회원 관리</h2>

      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 회원 검색 및
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 아이디 / 닉네임
            </label>
            <input
              type="text"
              placeholder="검색 키워드 입력"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <FilterIcon className="w-4 h-4 mr-1" /> 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>정상</option>
              <option>정지</option>
            </select>
          </div>
          <div className="space-y-1 self-end lg:col-span-2">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center">
              <UserIcon className="w-5 h-5 mr-1" /> 회원 조회
            </button>
          </div>
        </div>
      </div>

      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <div className="flex justify-between items-center mb-4 border-b pb-2">
          <h3 className="text-xl font-semibold text-gray-800">
            총 {MEMBER_LIST_MOCK.length}명의 회원
          </h3>
          <button className="px-4 py-2 bg-green-500 text-white text-sm font-medium rounded-lg shadow hover:bg-green-600 flex items-center">
            <PlusIcon className="w-5 h-5 mr-1" /> 신규 사용자 추가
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
                  가입일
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
              {MEMBER_LIST_MOCK.map((member) => (
                <tr key={member.user_id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {member.user_id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600">
                    {member.login_id}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                    {member.nickname}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {member.created_at.split(" ")[0]}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        member.status === "정상"
                          ? "bg-green-100 text-green-800"
                          : "bg-red-100 text-red-800"
                      }`}
                    >
                      {member.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center text-sm font-medium space-x-2">
                    <button
                      onClick={() => onDetailClick(member.user_id)}
                      className="text-indigo-600 hover:text-indigo-900 p-1 rounded-full hover:bg-indigo-50"
                    >
                      <EditIcon className="w-5 h-5" title="상세 정보 수정" />
                    </button>
                    <button
                      className="text-red-600 hover:text-red-900 p-1 rounded-full hover:bg-red-50"
                      title="회원 삭제"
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
            <label className="block text-sm font-medium text-gray-700 flex items-center">
              <MailIcon className="w-4 h-4 mr-1" /> 답변 상태
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>처리중</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700 flex items-center">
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

/**
 * 5.5 StatisticsPage (GET /api/admin/stats/exercise-selections - 161p)
 */
const StatisticsPage = () => {
  const STATS_MOCK = [
    {
      rank: 1,
      name: "스쿼트",
      category: "서서",
      selection_count: 5020,
      ratio: "35.4%",
    },
    {
      rank: 2,
      name: "푸시업",
      category: "엎드린",
      selection_count: 3500,
      ratio: "24.6%",
    },
    {
      rank: 3,
      name: "크런치",
      category: "누운",
      selection_count: 2100,
      ratio: "14.8%",
    },
  ];
  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">통계</h2>
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <FilterIcon className="w-5 h-5 mr-2 text-indigo-500" /> 운동 선택 통계
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>최근 1개월</option>
              <option>직접 선택</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 사용자 그룹
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체 사용자</option>
              <option>신규 가입자</option>
            </select>
          </div>
          <div className="space-y-1 lg:col-span-2 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center">
              <FilterIcon className="w-5 h-5 mr-1" /> 통계 조회
            </button>
          </div>
        </div>
      </div>

      {/* API 명세에 명시된 상세 데이터 테이블만 유지 */}
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 border-b pb-2">
          상세 데이터 (운동 선택 통계)
        </h3>
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  순위
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  운동명
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  분류
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  총 선택 횟수
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  비율
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {STATS_MOCK.map((stat, index) => (
                <tr key={index} className="hover:bg-gray-50">
                  <td className="px-6 py-4 text-sm font-bold">{stat.rank}</td>
                  <td className="px-6 py-4 text-sm font-medium">{stat.name}</td>
                  <td className="px-6 py-4 text-sm">{stat.category}</td>
                  <td className="px-6 py-4 text-sm">
                    {stat.selection_count.toLocaleString()}회
                  </td>
                  <td className="px-6 py-4 text-sm">{stat.ratio}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

/**
 * 5.6 ActivityLogPage (GET /api/admin/logs/activities - 162p)
 */
const ActivityLogPage = () => {
  const getActionStyle = (action) => {
    if (action === "CREATE") return "bg-green-100 text-green-800";
    if (action === "UPDATE") return "bg-yellow-100 text-yellow-800";
    return "bg-red-100 text-red-800";
  };

  return (
    <div className="space-y-8">
      <h2 className="text-3xl font-bold text-gray-800">활동 로그</h2>
      <div className="bg-white p-6 rounded-xl shadow-md border border-gray-100">
        <h3 className="text-xl font-semibold text-gray-800 mb-4 flex items-center">
          <LogsIcon className="w-5 h-5 mr-2 text-indigo-500" /> 감사 로그 검색
          필터
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <CalendarIcon className="w-4 h-4 mr-1" /> 기간
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>최근 1주일</option>
              <option>전체 기간</option>
            </select>
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <UserIcon className="w-4 h-4 mr-1" /> 주체 (관리자 ID)
            </label>
            <input
              type="text"
              placeholder="예: admin_kim"
              className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500"
            />
          </div>
          <div className="space-y-1">
            <label className="text-sm font-medium text-gray-700 flex items-center">
              <LogsIcon className="w-4 h-4 mr-1" /> 대상 테이블
            </label>
            <select className="w-full border border-gray-300 rounded-lg p-2 text-sm focus:ring-indigo-500">
              <option>전체</option>
              <option>USERS (회원)</option>
            </select>
          </div>
          <div className="space-y-1 self-end">
            <button className="w-full px-4 py-2 bg-indigo-600 text-white font-medium rounded-lg shadow hover:bg-indigo-700 flex items-center justify-center">
              <LogsIcon className="w-5 h-5 mr-1" /> 로그 검색
            </button>
          </div>
        </div>
      </div>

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
                  행동
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  상세 내역
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {ACTIVITY_LOG_MOCK.map((log) => (
                <tr key={log.log_id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {log.edited_at}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-indigo-600 font-medium">
                    {log.admin_name} ({log.admin_id})
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 font-mono">
                    {log.target_table}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm">
                    <span
                      className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getActionStyle(
                        log.action
                      )}`}
                    >
                      {log.action}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-normal text-sm text-gray-500 max-w-lg">
                    {log.comment}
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

/**
 * 5.7 AIManagerPage (GET /api/admin/ai-models - 173p)
 */
const AIManagerPage = () => {
  const [activeTab, setActiveTab] = useState("version");

  const renderContent = () => {
    if (activeTab === "version") {
      return (
        <div className="space-y-6">
          <div className="flex justify-between items-center p-4 bg-white rounded-lg shadow-md border-l-4 border-indigo-500">
            <h3 className="text-xl font-semibold text-gray-800">
              모델 버전 관리
            </h3>
            <button className="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-4 rounded-lg flex items-center">
              <UploadIcon className="w-5 h-5 mr-2" /> 신규 모델 업로드
            </button>
          </div>

          <div className="bg-white p-6 rounded-lg shadow overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    운동명
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    버전
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    상태
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    F1-Score
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    생성일
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    관리
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {AI_MODEL_LIST_MOCK.map((model, index) => (
                  <tr
                    key={index}
                    className={model.status === "운영 중" ? "bg-indigo-50" : ""}
                  >
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {model.exercise_name}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {model.version}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                          model.status === "운영 중"
                            ? "bg-green-100 text-green-800"
                            : "bg-yellow-100 text-yellow-800"
                        }`}
                      >
                        {model.status}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {model.f1_macro}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {model.created_at.split(" ")[0]}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                      <button className="text-indigo-600 hover:text-indigo-900 mr-3">
                        운영 배포
                      </button>
                      <button
                        className="text-gray-500 hover:text-red-600"
                        title="모델 삭제"
                      >
                        <Trash2Icon className="w-5 h-5 inline" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      );
    } else {
      return (
        <div className="space-y-6">
          <div className="p-4 bg-white rounded-lg shadow-md border-l-4 border-purple-500">
            <h3 className="text-xl font-semibold text-gray-800">
              AI 모델 지표 확인
            </h3>
          </div>
          <div className="flex space-x-4">
            <select className="p-2 border border-gray-300 rounded-lg">
              <option>스쿼트 v1.1.0 (운영 중)</option>
              <option>런지 v1.0.0 (운영 중)</option>
            </select>
            <button className="bg-purple-600 hover:bg-purple-700 text-white font-bold py-2 px-4 rounded-lg">
              <GaugeIcon className="w-5 h-5 inline mr-1" /> 지표 로드
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-white p-6 rounded-lg shadow">
              <h4 className="text-lg font-medium mb-4">
                정확도 (Accuracy) 추이
              </h4>
              <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                API 미지원으로 그래프 시각화 불가
              </div>
            </div>
            <div className="bg-white p-6 rounded-lg shadow">
              <h4 className="text-lg font-medium mb-4">
                F1-Score / 재현율 비교
              </h4>
              <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                API 미지원으로 그래프 시각화 불가
              </div>
            </div>
          </div>
        </div>
      );
    }
  };

  return (
    <div className="space-y-8">
      <h1 className="text-3xl font-bold text-gray-800 mb-6 flex items-center">
        <CpuIcon className="w-8 h-8 mr-3 text-indigo-600" /> AI 모델 관리
      </h1>
      <div className="flex space-x-1 mb-6 border-b border-gray-200">
        <button
          onClick={() => setActiveTab("version")}
          className={`py-2 px-4 text-lg font-medium ${
            activeTab === "version"
              ? "border-b-4 border-indigo-600 text-indigo-600"
              : "text-gray-500 hover:text-gray-700"
          }`}
        >
          버전 관리
        </button>
        <button
          onClick={() => setActiveTab("metrics")}
          className={`py-2 px-4 text-lg font-medium ${
            activeTab === "metrics"
              ? "border-b-4 border-indigo-600 text-indigo-600"
              : "text-gray-500 hover:text-gray-700"
          }`}
        >
          모델 지표 확인
        </button>
      </div>
      {renderContent()}
    </div>
  );
};

/**
 * 5.8 AdminSignupPage (POST /api/admin/auth/signup - 163p)
 */
const AdminSignupPage = ({ onSignupSuccess }) => {
  const [formData, setFormData] = useState({
    login_id: "",
    password: "",
    name: "",
    email: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [signupResult, setSignupResult] = useState(null); // 성공 응답을 저장할 상태

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSignup = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    setSignupResult(null); // 새로운 시도 시 결과 초기화

    if (Object.values(formData).some((v) => v === "")) {
      setError("모든 필수 정보를 입력해주세요.");
      setLoading(false);
      return;
    }

    // 관리자 계정 생성 API 로직 (POST /api/admin/auth/signup - 163p)
    console.log("Attempting Admin Signup with:", formData);

    try {
      await new Promise((resolve) => setTimeout(resolve, 1000));

      if (formData.login_id === "admin_test") {
        // Mock Conflict: 아이디 중복 시뮬레이션
        throw new Error("이미 사용 중인 아이디입니다.");
      }

      // Mock 성공 응답 (설계서 163p 기반)
      const mockResponse = {
        success: true,
        result_code: 201,
        message: "관리자 계정이 성공적으로 생성되었습니다.",
        data: {
          new_admin_info: {
            id: 5, // 임의의 ID
            login_id: formData.login_id, // 사용자가 입력한 로그인 ID 반영
          },
        },
      };

      setSignupResult(mockResponse);
    } catch (e) {
      setError(e.message || "계정 생성 중 알 수 없는 오류가 발생했습니다.");
    } finally {
      setLoading(false);
    }
  };

  // 회원가입 성공 결과 표시
  if (signupResult) {
    const { new_admin_info, message } = signupResult.data;
    return (
      <div className="w-full max-w-md mx-auto">
        <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100 text-center">
          <CheckIcon className="w-16 h-16 mx-auto text-green-500 mb-4" />
          <h1 className="text-2xl font-bold text-gray-800 mb-2">
            계정 생성 성공!
          </h1>
          <p className="text-green-600 font-medium mb-6">{message}</p>

          <div className="space-y-3 p-4 bg-green-50 border border-green-200 rounded-lg">
            <p className="text-sm font-semibold text-gray-700">
              생성된 관리자 정보
            </p>
            <p className="text-lg font-bold text-indigo-700">
              {new_admin_info.login_id}
              <span className="text-sm text-gray-500 ml-2">
                (ID: {new_admin_info.id})
              </span>
            </p>
          </div>

          <button
            onClick={onSignupSuccess}
            className="mt-6 w-full py-3 bg-indigo-600 text-white font-bold rounded-lg shadow-md hover:bg-indigo-700"
          >
            로그인 페이지로 이동
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="w-full max-w-md mx-auto">
      <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-2">
          PerfectFit
        </h1>
        <h2 className="text-xl font-semibold text-center text-indigo-600 mb-8">
          관리자 계정 생성
        </h2>

        <form onSubmit={handleSignup} className="space-y-4">
          <InputGroup
            icon={UserIcon}
            label="로그인 아이디 (login_id)"
            name="login_id"
            value={formData.login_id}
            onChange={handleChange}
            placeholder="아이디"
            type="text"
          />
          <InputGroup
            icon={LockIcon}
            label="비밀번호 (password)"
            name="password"
            value={formData.password}
            onChange={handleChange}
            placeholder="비밀번호"
            type="password"
          />
          <InputGroup
            icon={UserIcon}
            label="이름 (name)"
            name="name"
            value={formData.name}
            onChange={handleChange}
            placeholder="실명"
            type="text"
          />
          <InputGroup
            icon={MailIcon}
            label="이메일 (email)"
            name="email"
            value={formData.email}
            onChange={handleChange}
            placeholder="이메일 주소"
            type="email"
          />

          {error && (
            <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
              {error}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full py-3 bg-green-600 text-white font-bold rounded-lg shadow-md hover:bg-green-700 transition disabled:bg-gray-400"
          >
            {loading ? "생성 중..." : "계정 생성 (POST /api/admin/auth/signup)"}
          </button>
        </form>
      </div>
    </div>
  );
};

const InputGroup = ({
  icon: Icon,
  label,
  name,
  value,
  onChange,
  placeholder,
  type,
}) => (
  <div>
    <label className="block text-sm font-medium text-gray-700 mb-1">
      {label}
    </label>
    <div className="relative">
      <Icon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
      <input
        type={type}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 text-base transition"
        required
      />
    </div>
  </div>
);

// *******************************************************************
// 6. Layout Components: LoginPage, AdminSidebar, Header
// *******************************************************************

/**
 * 6.1 LoginPage (POST /api/admin/auth/login - 164p)
 */
const LoginPage = ({ onLogin, onGoToSignup }) => {
  const [loginId, setLoginId] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const handleSubmit = (e) => {
    e.preventDefault();
    setError("");

    if (loginId === "ato" && password === "1234") {
      onLogin("admin_ato");
    } else {
      setError("아이디 또는 비밀번호가 올바르지 않습니다.");
    }
  };

  return (
    <div className="w-full max-w-md">
      <div className="bg-white p-8 rounded-xl shadow-2xl border border-gray-100">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-2">
          PerfectFit
        </h1>
        <h2 className="text-xl font-semibold text-center text-indigo-600 mb-8">
          관리자 시스템 로그인
        </h2>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              관리자 아이디
            </label>
            <div className="relative">
              <UserIcon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                value={loginId}
                onChange={(e) => setLoginId(e.target.value)}
                placeholder="ato"
                className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500"
                required
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              비밀번호
            </label>
            <div className="relative">
              <LockIcon className="w-5 h-5 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="1234"
                className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500"
                required
              />
            </div>
          </div>
          {error && (
            <div className="text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200 text-center">
              {error}
            </div>
          )}
          <button
            type="submit"
            className="w-full py-3 bg-indigo-600 text-white font-bold rounded-lg shadow-md hover:bg-indigo-700 text-lg"
          >
            로그인
          </button>
        </form>

        <p className="mt-6 text-sm text-center text-gray-500">
          관리자 계정 생성:{" "}
          <a
            href="#"
            onClick={onGoToSignup}
            className="text-green-600 hover:text-green-800 font-semibold ml-2"
          >
            계정 생성
          </a>
          <span className="mx-2 text-gray-400">|</span>
          계정 문의:{" "}
          <a href="#" className="text-indigo-600 hover:text-indigo-800">
            IT팀 문의
          </a>
        </p>
      </div>
    </div>
  );
};

/**
 * 6.2 AdminSidebar (설계서 72p 기반 메뉴)
 */
const AdminSidebar = ({ currentPage, setCurrentPage }) => {
  const navItems = [
    { name: "Dashboard", icon: HomeIcon, label: "대시보드" },
    { name: "Statistics", icon: BarChart2Icon, label: "통계" },
    { name: "ActivityLog", icon: LogsIcon, label: "활동 로그" },
    { name: "MemberManagement", icon: UsersIcon, label: "회원 관리" },
    { name: "ExerciseManagement", icon: DumbbellIcon, label: "운동 관리" },
    {
      name: "InquiryManagement",
      icon: MessageSquareIcon,
      label: "문의사항 관리",
    },
    { name: "AIManager", icon: CpuIcon, label: "AI 관리" },
  ];
  return (
    <div className="w-64 space-y-4 bg-gray-800 text-white flex-shrink-0 hidden md:flex flex-col">
      <div className="p-6 text-2xl font-extrabold text-indigo-400 border-b border-gray-700">
        PerfectFit Admin
      </div>
      <nav className="flex-1 px-4 py-2">
        <div className="space-y-2">
          {navItems.map((item) => {
            const isActive = currentPage === item.name;
            return (
              <button
                key={item.name}
                onClick={() => setCurrentPage(item.name)}
                className={`flex items-center w-full px-4 py-2 rounded-lg transition ${
                  isActive
                    ? "bg-indigo-600 text-white shadow-lg font-bold"
                    : "text-gray-300 hover:bg-gray-700 hover:text-white"
                }`}
              >
                <item.icon className="w-5 h-5 mr-3" />
                <span className="font-medium">{item.label}</span>
              </button>
            );
          })}
        </div>
      </nav>
      <div className="p-4 text-xs text-gray-500 border-t border-gray-700">
        &copy; 2025 PerfectFit Admin v0.7
      </div>
    </div>
  );
};

/**
 * 6.3 Header (POST /api/admin/auth/logout - 165p)
 */
const Header = ({ username, onLogout }) => {
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const notifications = [
    { id: 1, message: "미처리 문의 2건이 도착했습니다.", time: "5분 전" },
  ];

  return (
    <header className="flex justify-between items-center bg-white p-4 shadow-sm border-b sticky top-0 z-10">
      <div className="text-xl font-semibold text-gray-800 hidden sm:block">
        PerfectFit 관리자 시스템
      </div>
      <div className="flex items-center space-x-4 relative">
        <div className="relative">
          <button
            onClick={() => setIsDropdownOpen((p) => !p)}
            className="p-2 text-gray-500 hover:text-indigo-600 rounded-full hover:bg-indigo-50"
          >
            <BellIcon className="w-6 h-6" title="알림" />
            {notifications.length > 0 && (
              <span className="absolute top-0 right-0 block h-2 w-2 rounded-full ring-2 ring-white bg-red-500" />
            )}
          </button>
          {isDropdownOpen && (
            <div className="absolute right-0 mt-3 w-80 bg-white rounded-lg shadow-xl ring-1 ring-black ring-opacity-5 z-20">
              <div className="p-3 border-b">
                <h3 className="text-lg font-bold text-gray-900">
                  알림 ({notifications.length}개)
                </h3>
              </div>
              <div className="p-3 text-sm text-gray-500 text-center">
                알림 목록
              </div>
            </div>
          )}
        </div>
        <div className="flex items-center space-x-2">
          <div className="w-8 h-8 bg-indigo-500 rounded-full flex items-center justify-center text-white font-bold text-sm">
            {username[6]?.toUpperCase() || "A"}
          </div>
          <span className="font-medium text-gray-700 hidden sm:inline">
            {username}
          </span>
        </div>
        <button
          onClick={onLogout}
          className="flex items-center px-3 py-2 bg-red-500 text-white text-sm font-medium rounded-lg shadow-md hover:bg-red-600"
        >
          <LogOutIcon className="w-5 h-5 mr-1" /> 로그아웃
        </button>
      </div>
    </header>
  );
};

// *******************************************************************
// 7. Main Application Logic
// *******************************************************************

const useAuth = () => {
  const [userId, setUserId] = useState(null);
  const login = (id) => setUserId(id);
  const logout = () => setUserId(null);
  return { userId, login, logout };
};

const App = () => {
  // Tailwind CSS CDN 스크립트 로드
  useEffect(() => {
    const script = document.createElement("script");
    script.src = "https://cdn.tailwindcss.com";
    document.head.appendChild(script);
  }, []);

  const { userId, login, logout } = useAuth();
  const [currentPage, setCurrentPage] = useState("Dashboard");
  const [detailState, setDetailState] = useState(null);

  const handlePageChange = useCallback((pageName) => {
    setDetailState(null);
    setCurrentPage(pageName);
  }, []);

  const handleDetailClick = useCallback((modalName, itemId) => {
    setDetailState({ name: modalName, id: itemId });
  }, []);

  const handleCloseDetail = useCallback(() => {
    setDetailState(null);
  }, []);

  const handleGoToLoginPage = useCallback(() => {
    setCurrentPage("LoginPage");
    setDetailState(null);
    login(null);
  }, [login]);

  const handleGoToSignup = useCallback((e) => {
    e.preventDefault();
    setCurrentPage("AdminSignup");
  }, []);

  const renderPage = () => {
    // 로그인 페이지는 userId가 없을 때만 렌더링되므로, 이 곳에서는 로그인 후 페이지/기능만 처리
    switch (currentPage) {
      case "Dashboard":
        return <DashboardPage onPageChange={handlePageChange} />;
      case "Statistics":
        return <StatisticsPage />;
      case "ActivityLog":
        return <ActivityLogPage />;
      case "MemberManagement":
        return (
          <MemberManagementPage
            onDetailClick={(id) => handleDetailClick("MemberDetail", id)}
          />
        );
      case "ExerciseManagement":
        return (
          <ExerciseManagementPage
            onDetailClick={(id) => handleDetailClick("ExerciseDetail", id)}
          />
        );
      case "InquiryManagement":
        return (
          <InquiryManagementPage
            onReplyClick={(id) => handleDetailClick("InquiryReply", id)}
          />
        );
      case "AIManager":
        return <AIManagerPage />;
      default:
        return <DashboardPage onPageChange={handlePageChange} />;
    }
  };

  const renderDetailModal = () => {
    if (!detailState) return null;
    const { name, id } = detailState;
    switch (name) {
      case "MemberDetail":
        return <MemberDetailModal memberId={id} onClose={handleCloseDetail} />;
      case "ExerciseDetail":
        return (
          <ExerciseDetailModal exerciseId={id} onClose={handleCloseDetail} />
        );
      case "InquiryReply":
        return (
          <InquiryReplyModal
            inquiryId={id}
            onClose={handleCloseDetail}
            username={userId}
          />
        );
      default:
        return null;
    }
  };

  // 로그인 이전 페이지 처리
  if (!userId) {
    if (currentPage === "AdminSignup") {
      return (
        <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans p-4">
          <AdminSignupPage
            onSignupSuccess={() => {
              // alert 대신 console.log 사용
              console.log(
                "계정 생성이 완료되었습니다. 로그인 페이지로 이동합니다."
              );
              setCurrentPage("LoginPage");
            }}
          />
          <button
            onClick={() => setCurrentPage("LoginPage")}
            className="mt-4 text-sm text-indigo-600 hover:text-indigo-800"
          >
            로그인 페이지로 돌아가기
          </button>
        </div>
      );
    }

    // 기본 로그인 페이지
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center font-sans">
        <LoginPage onLogin={login} onGoToSignup={handleGoToSignup} />
      </div>
    );
  }

  // 로그인 후 관리자 페이지 레이아웃
  return (
    <div className="flex min-h-screen bg-gray-50 font-sans">
      <AdminSidebar
        currentPage={currentPage}
        setCurrentPage={handlePageChange}
      />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header username={userId} onLogout={logout} />
        <main className="flex-1 overflow-x-hidden overflow-y-auto p-4 md:p-8">
          {renderPage()}
          {renderDetailModal()}
        </main>
      </div>
    </div>
  );
};

export default App;
