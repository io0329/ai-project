import React, { useState } from "react";

// 인라인 SVG 아이콘 정의
const CpuIcon = (props) => (
  <svg
    {...props}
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
    <path d="M15 9h1a2 2 0 0 1 2 2v2a2 2 0 0 1-2 2h-1" />
    <path d="M9 15h-1a2 2 0 0 1-2-2v-2a2 2 0 0 1 2-2h1" />
    <path d="M15 15v1a2 2 0 0 1-2 2h-2a2 2 0 0 1-2-2v-1" />
    <path d="M9 9V8a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v1" />
  </svg>
);
const UploadIcon = (props) => (
  <svg
    {...props}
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
const GaugeIcon = (props) => (
  <svg
    {...props}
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

const AIManagerPage = () => {
  // 'version' 또는 'metrics' 탭 상태 관리
  const [activeTab, setActiveTab] = useState("version");

  const renderContent = () => {
    if (activeTab === "version") {
      // 설계서 2.6. 5) AI 버전관리: 모델 버전 리스트, 업로드, 운영 배포 기능
      return (
        <div className="space-y-6">
          <div className="flex justify-between items-center p-4 bg-white rounded-lg shadow-md border-l-4 border-indigo-500">
            <h3 className="text-xl font-semibold text-gray-800">
              모델 버전 관리 ({"AI_MODELS"})
            </h3>
            <button className="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-4 rounded-lg flex items-center transition duration-200">
              <UploadIcon className="w-5 h-5 mr-2" />
              신규 모델 업로드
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
                {/* 임시 데이터 */}
                {["스쿼트", "런지", "푸시업"].map((exercise, index) => (
                  <tr key={index} className={index === 0 ? "bg-indigo-50" : ""}>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {exercise}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{`v1.0.${
                      3 - index
                    }`}</td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                          index === 0
                            ? "bg-green-100 text-green-800"
                            : "bg-yellow-100 text-yellow-800"
                        }`}
                      >
                        {index === 0 ? "운영 중" : "대기"}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{`0.9${
                      9 - index
                    }`}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{`2025-10-1${
                      5 - index
                    }`}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                      <button className="text-indigo-600 hover:text-indigo-900 mr-3">
                        재훈련
                      </button>
                      <button className="text-gray-500 hover:text-gray-900">
                        상세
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
      // 설계서 2.6. 6) AI 모델 지표 확인: 버전 선택, 차트, 샘플 로그 테이블
      return (
        <div className="space-y-6">
          <div className="p-4 bg-white rounded-lg shadow-md border-l-4 border-purple-500">
            <h3 className="text-xl font-semibold text-gray-800">
              AI 모델 지표 확인
            </h3>
          </div>

          <div className="flex space-x-4">
            <select className="p-2 border border-gray-300 rounded-lg">
              <option>스쿼트 v1.0.3 (운영 중)</option>
              <option>스쿼트 v1.0.2 (대기)</option>
              <option>런지 v1.1.0 (운영 중)</option>
            </select>
            <select className="p-2 border border-gray-300 rounded-lg">
              <option>지난 7일</option>
              <option>지난 30일</option>
              <option>전체 기간</option>
            </select>
            <button className="bg-purple-600 hover:bg-purple-700 text-white font-bold py-2 px-4 rounded-lg transition duration-200">
              <GaugeIcon className="w-5 h-5 inline mr-1" />
              지표 로드
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-white p-6 rounded-lg shadow">
              <h4 className="text-lg font-medium mb-4">
                정확도 (Accuracy) 추이
              </h4>
              <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                {/* Recharts/D3 차트 영역 대체 */}
                그래프 시각화 영역 (Accuracy)
              </div>
            </div>
            <div className="bg-white p-6 rounded-lg shadow">
              <h4 className="text-lg font-medium mb-4">
                F1-Score / 재현율 비교
              </h4>
              <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                {/* Recharts/D3 차트 영역 대체 */}
                그래프 시각화 영역 (F1, Recall)
              </div>
            </div>
          </div>

          <div className="bg-white p-6 rounded-lg shadow">
            <h4 className="text-lg font-medium mb-4">최근 예측 샘플 로그</h4>
            <p className="text-gray-500">
              모델이 실제 환경에서 판단한 최신 로그 샘플
            </p>
          </div>
        </div>
      );
    }
  };

  return (
    <div className="p-8 bg-gray-50 min-h-screen">
      <h1 className="text-3xl font-bold text-gray-800 mb-6 flex items-center">
        <CpuIcon className="w-8 h-8 mr-3 text-indigo-600" />
        AI 모델 관리
      </h1>

      <div className="flex space-x-1 mb-6 border-b border-gray-200">
        <button
          onClick={() => setActiveTab("version")}
          className={`py-2 px-4 text-lg font-medium transition duration-200 ${
            activeTab === "version"
              ? "border-b-4 border-indigo-600 text-indigo-600"
              : "text-gray-500 hover:text-gray-700"
          }`}
        >
          버전 관리 (배포/롤백)
        </button>
        <button
          onClick={() => setActiveTab("metrics")}
          className={`py-2 px-4 text-lg font-medium transition duration-200 ${
            activeTab === "metrics"
              ? "border-b-4 border-indigo-600 text-indigo-600"
              : "text-gray-500 hover:text-gray-700"
          }`}
        >
          모델 지표 확인 (모니터링)
        </button>
      </div>

      {renderContent()}
    </div>
  );
};

export default AIManagerPage;
