import React, { useState, useEffect, useCallback } from "react";
import axios from "axios";
import {
  CpuIcon,
  UploadIcon,
  GaugeIcon,
  Trash2Icon,
  CheckCircleIcon,
} from "../components/IconLibrary.jsx";
import AIManagementModal from "../components/AIManagementModal.jsx";

/**
 * 5.7 AIManagerPage
 * [수정]
 * - "운영 배포" 텍스트를 "활성화"로 변경
 */
const AIManagerPage = () => {
  // ... (다른 state 선언 및 함수들은 이전과 동일) ...
  const [activeTab, setActiveTab] = useState("version");
  const [models, setModels] = useState([]);
  const [trainingJobs, setTrainingJobs] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedMetricsModelId, setSelectedMetricsModelId] = useState("");
  const [currentModelMetrics, setCurrentModelMetrics] = useState(null);
  const [isMetricsLoading, setIsMetricsLoading] = useState(false);
  const [metricsError, setMetricsError] = useState(null);
  const [plotImageUrl, setPlotImageUrl] = useState(null);

  // --- API 호출 함수들 (fetchAIModels, fetchTrainingJobs 등) ---
  // ... (이전과 동일한 내용) ...
  const fetchAIModels = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/ai-models";

    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (
        response.data.success &&
        response.data.ai_models &&
        response.data.exercises
      ) {
        // --- [ ⬇️ [수정] 활성화 상태 판별 로직 ⬇️ ] ---

        // 1. "활성화" 정보를 빠르게 찾기 위한 맵(Map) 생성
        //    (예: { "squat": 42, "pushup": 15 })
        //    (의미: "squat"의 활성 모델은 42번이다)
        const activeModelMap = new Map();
        response.data.exercises.forEach((ex) => {
          if (ex.aiModel) {
            // aiModel 필드가 null이 아니면
            // [수정] Key를 ex.id 대신 ex.name으로 변경
            activeModelMap.set(ex.name, ex.aiModel.id);
          }
        });

        // 2. 모델 목록을 순회하며 상태(status)를 결정
        const modelList = response.data.ai_models.map((model) => {
          // [수정] model.exercise.id 대신 model.exerciseName으로 조회
          // (AiModel.java는 exerciseName 필드를 JSON에 포함하고 있음)
          const activeModelId = activeModelMap.get(model.exerciseName);

          return {
            ...model,
            // 3. 내 ID(model.id)와 활성 모델 ID(activeModelId)가 같은지 비교
            status: activeModelId === model.id ? "운영 중" : "대기",
          };
        });
        // --- [ ⬆️ [수정] 활성화 상태 판별 로직 ⬆️ ] ---

        setModels(modelList);
        if (modelList.length > 0 && !selectedMetricsModelId) {
          setSelectedMetricsModelId(modelList[0].id);
        }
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
  }, [selectedMetricsModelId]);

  const fetchTrainingJobs = useCallback(async () => {
    const token = localStorage.getItem("adminToken");
    const API_URL = "http://localhost:8080/api/admin/training-models";
    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.success && response.data.jobs) {
        setTrainingJobs(response.data.jobs);
      } else {
        throw new Error(response.data.message || "훈련 작업 목록 조회 실패");
      }
    } catch (err) {
      console.error(
        "AI 훈련 작업 목록 API 오류:",
        err.response?.data || err.message
      );
    }
  }, []);

  // API 호출: POST /api/admin/ai-models/{modelId}/activate (모델 활성화)
  const handleActivateModel = async (modelId, version, exerciseName) => {
    if (
      !window.confirm(
        `[${exerciseName} v${version}] 모델 (ID: ${modelId})을(를) \n운영 환경에 배포(활성화)하시겠습니까?`
      )
    ) {
      return;
    }

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/ai-models/${modelId}/activate`;
    setError(null);

    try {
      const response = await axios.post(API_URL, null, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.status === 200 && response.data.message) {
        console.log(`AI 모델 [ID: ${modelId}] 활성화 성공.`);
        fetchAIModels();
      } else {
        throw new Error(response.data.message || "AI 모델 활성화 실패");
      }
    } catch (err) {
      console.error(
        "AI 모델 활성화 API 오류:",
        err.response?.data || err.message
      );
      setError(`모델 활성화 실패: ${err.response?.data?.error || err.message}`);
    }
  };

  // API 호출: DELETE /api/admin/ai-models/{modelId}
  const handleDeleteModel = async (modelId, version) => {
    if (
      !window.confirm(
        `정말로 AI 모델 [ID: ${modelId}, 버전: ${version}]을(를) 삭제하시겠습니까?\n(경고: 이 작업은 되돌길 수 없습니다.)`
      )
    ) {
      return;
    }

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/ai-models/${modelId}`;
    setError(null);

    try {
      const response = await axios.delete(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.status === 200 && response.data.message) {
        console.log(`AI 모델 [ID: ${modelId}] 삭제 성공.`);
        fetchAIModels();
      } else {
        throw new Error(response.data.message || "AI 모델 삭제 실패");
      }
    } catch (err) {
      console.error(
        "AI 모델 삭제 API 오류:",
        err.response?.data || err.message
      );
      setError(`삭제 실패: ${err.response?.data?.error || err.message}`);
    }
  };

  // API 호출: GET /api/admin/ai-models/{modelId} (지표 로드)
  const handleLoadMetrics = async () => {
    if (!selectedMetricsModelId) {
      setMetricsError("조회할 모델을 선택하세요.");
      return;
    }
    setIsMetricsLoading(true);
    setMetricsError(null);
    setCurrentModelMetrics(null);

    if (plotImageUrl) {
      URL.revokeObjectURL(plotImageUrl);
      setPlotImageUrl(null);
    }

    const token = localStorage.getItem("adminToken");
    const API_URL = `http://localhost:8080/api/admin/ai-models/${selectedMetricsModelId}`;

    try {
      const response = await axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.success && response.data.model) {
        const modelData = response.data.model;
        setCurrentModelMetrics(modelData);

        if (modelData.plotPath) {
          const imageApiUrl = `http://localhost:8080/${modelData.plotPath}`;

          const imageResponse = await axios.get(imageApiUrl, {
            headers: { Authorization: `Bearer ${token}` },
            responseType: "blob",
          });

          const imageUrl = URL.createObjectURL(imageResponse.data);
          setPlotImageUrl(imageUrl);
        }
      } else {
        throw new Error(response.data.message || "모델 지표 조회 실패");
      }
    } catch (err) {
      console.error("모델 지표 API 오류:", err.response?.data || err.message);
      setMetricsError("모델 지표를 불러오는 데 실패했습니다.");
    } finally {
      setIsMetricsLoading(false);
    }
  };

  // 컴포넌트 언마운트 시 Blob URL 메모리 해제
  useEffect(() => {
    return () => {
      if (plotImageUrl) {
        URL.revokeObjectURL(plotImageUrl);
      }
    };
  }, [plotImageUrl]);

  // 페이지 로드 시, 두 API 모두 호출
  useEffect(() => {
    fetchAIModels();
    fetchTrainingJobs();
  }, [fetchAIModels, fetchTrainingJobs]);

  // --- 헬퍼 함수 ---
  // ... (handleModalClose, handleTrainingStart, handleRefresh) ...
  const handleModalClose = () => {
    setIsModalOpen(false);
  };

  const handleTrainingStart = () => {
    setIsModalOpen(false);
    fetchTrainingJobs();
  };

  const handleRefresh = () => {
    fetchAIModels();
    fetchTrainingJobs();
  };

  // --- 렌더링 ---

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
            <h3 className="text-xl font-semibold text-gray-800">모델 관리</h3>
            <div className="flex space-x-2">
              <button
                onClick={handleRefresh}
                className="bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-2 px-4 rounded-lg flex items-center"
              >
                새로고침
              </button>
              <button
                onClick={() => setIsModalOpen(true)}
                className="bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2 px-4 rounded-lg flex items-center"
              >
                <UploadIcon className="w-5 h-5 mr-2" /> 신규 모델 훈련
              </button>
            </div>
          </div>

          <TrainingJobsList jobs={trainingJobs} onRefresh={fetchTrainingJobs} />

          {isLoading ? (
            <div className="text-center p-10 text-indigo-600 font-medium">
              완료된 AI 모델 목록을 불러오는 중입니다...
            </div>
          ) : models.length === 0 && !isLoading ? (
            <div className="text-center p-10 text-gray-500">
              훈련이 완료된 AI 모델이 없습니다.
            </div>
          ) : (
            <div className="bg-white p-6 rounded-lg shadow overflow-x-auto">
              <h4 className="text-lg font-semibold text-gray-800 mb-4">
                훈련 완료 모델 (총 {models.length}개)
              </h4>
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  {/* ... (테이블 헤더) ... */}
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
                        {/* [수정] model.exercise가 없을 수 있으므로 model.exerciseName을 우선 사용 */}
                        {model.exerciseName || model.exercise?.name}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {model.version}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                            model.status === "운영 중"
                              ? "bg-green-100 text-green-800"
                              : "bg-gray-100 text-gray-800"
                          }`}
                        >
                          {model.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {model.f1Macro ? model.f1Macro.toFixed(4) : "N/A"}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {model.createdAt
                          ? model.createdAt.split("T")[0]
                          : "N/A"}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                        {/* --- [ ⬇️ 수정된 부분 ⬇️ ] --- */}
                        {model.status !== "운영 중" && (
                          <button
                            onClick={() =>
                              handleActivateModel(
                                model.id,
                                model.version,
                                // [수정] model.exerciseName 우선 사용
                                model.exerciseName || model.exercise?.name
                              )
                            }
                            className="text-indigo-600 hover:text-indigo-900 mr-3"
                          >
                            활성화
                          </button>
                        )}
                        {/* --- [ ⬆️ 수정된 부분 ⬆️ ] --- */}
                        {model.status === "운영 중" && (
                          <span className="text-green-600 mr-3 font-semibold flex items-center">
                            <CheckCircleIcon className="w-5 h-5 mr-1" />
                            운영 중
                          </span>
                        )}
                        <button
                          onClick={() =>
                            handleDeleteModel(model.id, model.version)
                          }
                          className="text-gray-500 hover:text-red-600"
                          title="모델 삭제"
                          disabled={model.status === "운영 중"}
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
      // --- "모델 지표 확인" 탭 ---
      return (
        <div className="space-y-6">
          <div className="p-4 bg-white rounded-lg shadow-md border-l-4 border-purple-500">
            <h3 className="text-xl font-semibold text-gray-800">
              AI 모델 지표 확인
            </h3>
          </div>
          {metricsError && (
            <div className="p-3 bg-red-100 text-red-700 font-medium rounded-lg border border-red-200">
              {metricsError}
            </div>
          )}
          <div className="flex space-x-4">
            <select
              value={selectedMetricsModelId}
              onChange={(e) => setSelectedMetricsModelId(e.target.value)}
              className="p-2 border border-gray-300 rounded-lg flex-grow"
            >
              {models.length === 0 ? (
                <option>모델 없음</option>
              ) : (
                models.map((model) => (
                  <option key={model.id} value={model.id}>
                    {/* [수정] model.exerciseName 우선 사용 */}
                    {model.exerciseName || model.exercise?.name} v
                    {model.version} (ID: {model.id})
                  </option>
                ))
              )}
            </select>
            <button
              onClick={handleLoadMetrics}
              disabled={isMetricsLoading}
              className="bg-purple-600 hover:bg-purple-700 text-white font-bold py-2 px-4 rounded-lg disabled:opacity-50"
            >
              <GaugeIcon className="w-5 h-5 inline mr-1" />
              {isMetricsLoading ? "로드 중..." : "지표 로드"}
            </button>
          </div>

          {/* 지표 표시 영역 */}
          {currentModelMetrics ? (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {/* 텍스트 지표 */}
              <div className="bg-white p-6 rounded-lg shadow">
                <h4 className="text-lg font-medium mb-4">
                  최종 훈련 지표 (Model ID: {currentModelMetrics.id})
                </h4>
                <div className="space-y-3">
                  <div className="flex justify-between">
                    <span className="text-gray-600">운동명:</span>
                    <span className="font-semibold text-gray-900">
                      {/* [수정] model.exerciseName 우선 사용 */}
                      {currentModelMetrics.exerciseName ||
                        currentModelMetrics.exercise?.name}
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">버전:</span>
                    <span className="font-semibold text-gray-900">
                      {currentModelMetrics.version}
                    </span>
                  </div>
                  <hr className="my-2" />
                  <div className="flex justify-between text-blue-600">
                    <span className="font-medium">정확도 (Accuracy):</span>
                    <span className="font-bold text-xl">
                      {currentModelMetrics.accuracy?.toFixed(2) || "N/A"} %
                    </span>
                  </div>
                  <div className="flex justify-between text-green-600">
                    <span className="font-medium">F1-Score (Macro):</span>
                    <span className="font-bold text-xl">
                      {currentModelMetrics.f1Macro?.toFixed(4) || "N/A"}
                    </span>
                  </div>
                  <div className="flex justify-between text-red-600">
                    <span className="font-medium">손실값 (Loss):</span>
                    <span className="font-bold text-xl">
                      {currentModelMetrics.loss?.toFixed(4) || "N/A"}
                    </span>
                  </div>
                </div>
              </div>
              {/* 그래프 이미지 */}
              <div className="bg-white p-6 rounded-lg shadow">
                <h4 className="text-lg font-medium mb-4">훈련 과정 그래프</h4>
                {isMetricsLoading ? (
                  <div className="h-64 flex items-center justify-center text-gray-400">
                    그래프 이미지 로딩 중...
                  </div>
                ) : plotImageUrl ? (
                  <img
                    src={plotImageUrl} // Blob URL 사용
                    alt="모델 훈련 그래프"
                    className="w-full h-auto border rounded"
                  />
                ) : (
                  <div className="h-64 flex items-center justify-center text-gray-400 border border-dashed p-4">
                    저장된 그래프 이미지가 없습니다. (plot_path is null or
                    empty)
                  </div>
                )}
              </div>
            </div>
          ) : (
            !isMetricsLoading && (
              <div className="text-center p-10 text-gray-500 bg-white rounded-lg shadow">
                확인할 모델을 선택한 후 '지표 로드' 버튼을 클릭하세요.
              </div>
            )
          )}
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

      {/* 모달 렌더링 (페이지 최하단) */}
      <AIManagementModal
        isOpen={isModalOpen}
        onClose={handleModalClose}
        onTrainingStarted={handleTrainingStart}
      />
    </div>
  );
};

export default AIManagerPage;

// --- 훈련 작업 목록을 표시하는 별도 컴포넌트 ---
const TrainingJobsList = ({ jobs, onRefresh }) => {
  if (jobs.length === 0) {
    return (
      <div className="p-4 bg-white rounded-lg shadow">
        <h4 className="text-lg font-semibold text-gray-800 mb-2">
          현재 진행 중인 훈련 작업
        </h4>
        <p className="text-gray-500">
          현재 대기 중이거나 실행 중인 훈련 작업이 없습니다.
        </p>
      </div>
    );
  }

  const getStatusClass = (status) => {
    switch (status) {
      case "RUNNING":
        return "bg-blue-100 text-blue-800 animate-pulse";
      case "PENDING":
        return "bg-yellow-100 text-yellow-800";
      case "FAILED":
        return "bg-red-100 text-red-800";
      case "COMPLETED":
        return "bg-green-100 text-green-800";
      default:
        return "bg-gray-100 text-gray-800";
    }
  };

  return (
    <div className="bg-white p-6 rounded-lg shadow">
      <div className="flex justify-between items-center mb-4">
        <h4 className="text-lg font-semibold text-gray-800">
          현재 진행 중인 훈련 작업 (총 {jobs.length}개)
        </h4>
        <button
          onClick={onRefresh}
          className="text-sm text-indigo-600 hover:text-indigo-800"
        >
          목록 새로고침
        </button>
      </div>
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                상태
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                운동명
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                버전
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                요청 시각
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                오류
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {jobs.map((job) => (
              <tr key={job.jobId}>
                <td className="px-6 py-4">
                  <span
                    className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${getStatusClass(
                      job.status
                    )}`}
                  >
                    {job.status}
                  </span>
                </td>
                <td className="px-6 py-4 text-sm">{job.exerciseName}</td>
                <td className="px-6 py-4 text-sm">{job.version}</td>
                <td className="px-6 py-4 text-sm">
                  {new Date(job.createdAt).toLocaleString()}
                </td>
                <td className="px-6 py-4 text-sm text-red-600">
                  {job.errorMessage}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
