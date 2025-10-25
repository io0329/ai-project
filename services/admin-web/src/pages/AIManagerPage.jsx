import React, { useState } from "react";
import {
  CpuIcon,
  UploadIcon,
  GaugeIcon,
  Trash2Icon,
} from "../components/IconLibrary.jsx";
import { AI_MODEL_LIST_MOCK } from "../data/mockData.js";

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

export default AIManagerPage;
