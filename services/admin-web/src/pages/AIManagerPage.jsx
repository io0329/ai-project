import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  CpuIcon,
  UploadIcon,
  GaugeIcon,
  Trash2Icon,
} from "../components/IconLibrary.jsx";
// import { AI_MODEL_LIST_MOCK } from "../data/mockData.js"; // Mock data removed

/**
 * 5.7 AIManagerPage (GET /api/admin/ai-models - 173p, AI 지표 GET /api/admin/ai-models/{modelId} - 174p)
 */
const AIManagerPage = () => {
  const [activeTab, setActiveTab] = useState("version");
  const [models, setModels] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // API 호출 함수: GET /api/admin/ai-models (173p)
  const fetchAIModels = async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/ai-models";

    try {
      // **[API 연동 활성화]**
      const response = await axios.get(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success && response.data.ai_models) {
        // 설계서 173p 응답 구조
        const modelList = response.data.ai_models.map((model) => ({
          ...model,
          // API 명세(173p)에 status 필드가 없으므로, 임시로 설정
          status:
            model.version === "1.1.0" || model.version === "1.0.0"
              ? "운영 중"
              : "대기",
        }));
        setModels(modelList);
      } else {
        throw new Error(response.data.message || "AI 모델 목록 조회 실패");
      }
    } catch (err) {
      console.error(
        "AI 모델 목록 API 오류:",
        err.response?.data || err.message
      );
      setError("AI 모델 목록을 불러오는 데 실패했습니다.");
      setModels([]);
    } finally {
      setIsLoading(false);
    }
  };

  // AI 모델 삭제 로직 (DELETE /api/admin/ai-models/{modelId} - 177p)
  const handleDeleteModel = async (modelId, version) => {
    if (
      !window.confirm(
        `정말로 AI 모델 [ID: ${modelId}, 버전: ${version}]을(를) 삭제하시겠습니까?`
      )
    ) {
      return;
    }

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/ai-models/${modelId}`;

    try {
      const response = await axios.delete(API_URL, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data.success) {
        console.log(`AI 모델 [ID: ${modelId}] 삭제 성공.`);
        fetchAIModels(); // 목록 새로고침
      } else {
        throw new Error(response.data.message || "AI 모델 삭제 실패");
      }
    } catch (err) {
      console.error(
        "AI 모델 삭제 API 오류:",
        err.response?.data || err.message
      );
      setError(
        `AI 모델 삭제에 실패했습니다: ${
          err.response?.data?.message || err.message
        }`
      );
    }
  };

  useEffect(() => {
    fetchAIModels();
  }, []);

  const renderContent = () => {
    if (activeTab === "version") {
      return (
        <div className="space-y-6">
          {error && (
            <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
              {error}
            </div>
          )}
          <div className="flex justify-between items-center p-4 bg-white rounded-lg shadow-md border-l-4 border-indigo-500">
            <h3 className="text-xl font-semibold text-gray-800">
              모델 버전 관리 (총 {models.length}개)
            </h3>
            {/* 신규 모델 업로드/훈련 로직 (POST /api/admin/training-models - 176p)은 별도 구현 필요 */}
            <button className="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-4 rounded-lg flex items-center">
              <UploadIcon className="w-5 h-5 mr-2" /> 신규 모델 업로드/훈련
            </button>
          </div>

          {isLoading ? (
            <div className="text-center p-10 text-indigo-600 font-medium">
              AI 모델 목록을 불러오는 중입니다...
            </div>
          ) : models.length === 0 ? (
            <div className="text-center p-10 text-gray-500">
              등록된 AI 모델 버전이 없습니다.
            </div>
          ) : (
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
                  {models.map((model) => (
                    <tr
                      key={model.id}
                      className={
                        model.status === "운영 중" ? "bg-indigo-50" : ""
                      }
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
                        {model.created_at.split("T")[0]}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                        {/* 운영 배포 로직 (PUT /api/admin/ai-models/{modelId}/activate - 명세에 없음) */}
                        <button className="text-indigo-600 hover:text-indigo-900 mr-3">
                          운영 배포
                        </button>
                        <button
                          onClick={() =>
                            handleDeleteModel(model.id, model.version)
                          }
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
          )}
        </div>
      );
    } else {
      // 모델 지표 확인 탭 (GET /api/admin/ai-models/{modelId} - 174p)
      return (
        <div className="space-y-6">
          <div className="p-4 bg-white rounded-lg shadow-md border-l-4 border-purple-500">
            <h3 className="text-xl font-semibold text-gray-800">
              AI 모델 지표 확인
            </h3>
          </div>
          <div className="flex space-x-4">
            <select className="p-2 border border-gray-300 rounded-lg">
              {models.map((model) => (
                <option key={model.id}>
                  {model.exercise_name} v{model.version} ({model.status})
                </option>
              ))}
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
                API 미지원 또는 미연동으로 그래프 시각화 불가
              </div>
            </div>
            <div className="bg-white p-6 rounded-lg shadow">
              <h4 className="text-lg font-medium mb-4">
                F1-Score / 재현율 비교
              </h4>
              <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                API 미지원 또는 미연동으로 그래프 시각화 불가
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

export default AIManagerPage;
